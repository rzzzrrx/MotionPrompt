package com.motionprompt.byok.data.repository

import com.motionprompt.byok.data.local.db.ProjectDao
import com.motionprompt.byok.data.local.sample.SampleProjectSeed
import com.motionprompt.byok.data.mapper.ProjectEntityMapper
import com.motionprompt.byok.data.remote.GeminiApiClient
import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.RefineTarget
import com.motionprompt.byok.domain.repository.ProjectRepository
import com.motionprompt.byok.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
    private val mapper: ProjectEntityMapper,
    private val settingsRepository: SettingsRepository,
    private val geminiApiClient: GeminiApiClient,
) : ProjectRepository {

    override fun observeProjects(): Flow<List<Project>> =
        projectDao.observeAll().map { entities ->
            entities.mapNotNull { entity ->
                runCatching { mapper.toDomain(entity) }.getOrNull()
            }
        }

    override fun observeProject(projectId: String): Flow<Project?> =
        projectDao.observeById(projectId).map { entity ->
            entity?.let { runCatching { mapper.toDomain(it) }.getOrNull() }
        }

    override suspend fun ensureSampleProjectSeeded() {
        if (projectDao.count() == 0) {
            val sample = SampleProjectSeed.createSampleProject()
            projectDao.upsert(mapper.toEntity(sample))
        }
    }

    override suspend fun createAndGenerateProject(request: CreateProjectRequest): Result<Project> {
        val apiKey = settingsRepository.getApiKey()
            ?: return Result.failure(DomainError.MissingApiKey)
        val model = settingsRepository.getSelectedModel()

        return runCatching {
            val promptPack = geminiApiClient.generatePromptPack(
                apiKey = apiKey,
                model = model,
                request = request,
            )
            val project = Project(
                id = UUID.randomUUID().toString(),
                title = promptPack.projectTitle.ifBlank {
                    "${request.topic.trim()} - ${request.duration.label}"
                },
                topic = request.topic.trim(),
                durationSeconds = request.duration.seconds,
                aspectRatio = request.aspectRatio.value,
                visualStyle = request.resolvedStyleLabel,
                language = request.language.label,
                modelUsed = model.apiId,
                createdAtMillis = System.currentTimeMillis(),
                isSample = false,
                promptPack = promptPack,
                completedStepIds = emptySet(),
            )
            projectDao.upsert(mapper.toEntity(project))
            project
        }
    }

    override suspend fun toggleStepCompleted(projectId: String, stepId: String) {
        val entity = projectDao.getById(projectId) ?: return
        val project = mapper.toDomain(entity)
        val updatedSteps = project.completedStepIds.toMutableSet().apply {
            if (!add(stepId)) remove(stepId)
        }
        val updatedProject = project.copy(completedStepIds = updatedSteps)
        projectDao.upsert(mapper.toEntity(updatedProject))
    }

    override suspend fun refinePromptStep(
        projectId: String,
        target: RefineTarget,
        instruction: String,
    ): Result<Project> {
        val apiKey = settingsRepository.getApiKey()
            ?: return Result.failure(DomainError.MissingApiKey)
        val entity = projectDao.getById(projectId)
            ?: return Result.failure(DomainError.ApiError("Project not found."))
        val project = mapper.toDomain(entity)

        return runCatching {
            val updatedPack = when (target) {
                RefineTarget.DesignBibleTarget -> {
                    val refinedBible = geminiApiClient.refineDesignBible(
                        apiKey = apiKey,
                        project = project,
                        instruction = instruction.trim(),
                    )
                    project.promptPack.copy(designBible = refinedBible)
                }

                is RefineTarget.SceneTarget -> {
                    val existingScene = project.promptPack.scenePrompts
                        .firstOrNull { it.sceneNumber == target.sceneNumber }
                        ?: throw DomainError.ApiError("Scene ${target.sceneNumber} not found.")
                    val refinedScene = geminiApiClient.refineScenePrompt(
                        apiKey = apiKey,
                        project = project,
                        scene = existingScene,
                        instruction = instruction.trim(),
                    ).copy(sceneNumber = existingScene.sceneNumber)
                    val updatedScenes = project.promptPack.scenePrompts.map { scene ->
                        if (scene.sceneNumber == target.sceneNumber) refinedScene else scene
                    }
                    project.promptPack.copy(scenePrompts = updatedScenes)
                }

                RefineTarget.FinalAssemblyTarget -> {
                    val refinedAssembly = geminiApiClient.refineFinalAssembly(
                        apiKey = apiKey,
                        project = project,
                        instruction = instruction.trim(),
                    )
                    project.promptPack.copy(finalAssembly = refinedAssembly)
                }
            }
            val updatedProject = project.copy(promptPack = updatedPack)
            projectDao.upsert(mapper.toEntity(updatedProject))
            updatedProject
        }
    }

    override suspend fun deleteProject(projectId: String) {
        projectDao.deleteById(projectId)
    }
}
