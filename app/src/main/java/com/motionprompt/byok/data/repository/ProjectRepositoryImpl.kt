package com.motionprompt.byok.data.repository

import com.motionprompt.byok.data.local.db.ProjectDao
import com.motionprompt.byok.data.local.sample.SampleProjectSeed
import com.motionprompt.byok.data.mapper.ProjectEntityMapper
import com.motionprompt.byok.data.remote.GeminiApiClient
import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.EnhanceMode
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.RateLimitReason
import com.motionprompt.byok.domain.model.RefineTarget
import com.motionprompt.byok.domain.model.UsageActionType
import com.motionprompt.byok.domain.repository.ProjectRepository
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.domain.repository.UsageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
    private val mapper: ProjectEntityMapper,
    private val settingsRepository: SettingsRepository,
    private val usageRepository: UsageRepository,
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

    override suspend fun getProjectById(projectId: String): Project? {
        val entity = projectDao.getById(projectId) ?: return null
        return runCatching { mapper.toDomain(entity) }.getOrNull()
    }

    override suspend fun enhanceTopicIdea(
        roughTopic: String,
        contentMode: ContentMode,
        language: LanguageOption,
        onStatusUpdate: (String) -> Unit,
    ): Result<String> {
        val apiKey = settingsRepository.getApiKey()
            ?: return Result.failure(DomainError.MissingApiKey)
        return runCatching {
            val callResult = geminiApiClient.enhanceIdea(
                apiKey = apiKey,
                roughTopic = roughTopic,
                contentMode = contentMode,
                language = language,
                onStatusUpdate = onStatusUpdate,
            )
            runCatching {
                usageRepository.recordUsage(
                    projectId = null,
                    modelId = GeminiModel.GEMINI_4_HYDROGEN.apiId,
                    actionType = UsageActionType.ENHANCE_IDEA,
                    usage = callResult.usage,
                )
            }
            callResult.data
        }.onFailure { error ->
            if (error is CancellationException) throw error
            if (error is DomainError.RateLimited && error.reason == RateLimitReason.PER_DAY) {
                runCatching {
                    usageRepository.markModelExhaustedToday(
                        error.modelId ?: GeminiModel.GEMINI_4_HYDROGEN.apiId
                    )
                }
            }
        }
    }

    override suspend fun saveImportedProject(
        promptPack: PromptPack,
        topic: String,
        durationSeconds: Int,
        aspectRatio: String,
        visualStyle: String,
        language: String,
        modelUsed: String,
    ): Project {
        val projectId = UUID.randomUUID().toString()
        val resolvedTitle = promptPack.projectTitle.ifBlank {
            topic.trim().ifBlank { "Imported Storyboard" }
        }
        val project = Project(
            id = projectId,
            title = resolvedTitle,
            topic = topic.trim().ifBlank { resolvedTitle },
            durationSeconds = durationSeconds,
            aspectRatio = aspectRatio,
            visualStyle = visualStyle.ifBlank {
                promptPack.styleBible?.themeName?.ifBlank { "Gemini App" } ?: "Gemini App"
            },
            language = language,
            modelUsed = modelUsed,
            createdAtMillis = System.currentTimeMillis(),
            isSample = false,
            promptPack = promptPack,
            completedStepIds = emptySet(),
        )
        projectDao.upsert(mapper.toEntity(project))
        return project
    }

    override suspend fun ensureSampleProjectSeeded() {
        if (projectDao.count() == 0) {
            val sample = SampleProjectSeed.createSampleProject()
            projectDao.upsert(mapper.toEntity(sample))
            return
        }
        val existingSampleEntity = projectDao.getById(SampleProjectSeed.SAMPLE_PROJECT_ID) ?: return
        val existingSample = runCatching { mapper.toDomain(existingSampleEntity) }.getOrNull() ?: return
        if (existingSample.promptPack.finalAssembly.assemblyPromptWithAudio.isBlank()) {
            val freshSample = SampleProjectSeed.createSampleProject()
            val upgraded = existingSample.copy(
                promptPack = existingSample.promptPack.copy(
                    finalAssembly = freshSample.promptPack.finalAssembly,
                ),
            )
            projectDao.upsert(mapper.toEntity(upgraded))
        }
    }

    override suspend fun createAndGenerateProject(
        request: CreateProjectRequest,
        modelOverride: GeminiModel?,
        onStatusUpdate: (String) -> Unit,
    ): Result<Project> {
        val apiKey = settingsRepository.getApiKey()
            ?: return Result.failure(DomainError.MissingApiKey)
        val model = modelOverride ?: settingsRepository.getSelectedModel()
        val thinkingDepth = settingsRepository.getThinkingDepth()

        return runCatching {
            val callResult = geminiApiClient.generatePromptPack(
                apiKey = apiKey,
                model = model,
                thinkingDepth = thinkingDepth,
                request = request,
                onStatusUpdate = onStatusUpdate,
            )
            val promptPack = callResult.data
            val projectId = UUID.randomUUID().toString()
            val project = Project(
                id = projectId,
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
            runCatching {
                usageRepository.recordUsage(
                    projectId = projectId,
                    modelId = model.apiId,
                    actionType = UsageActionType.GENERATE,
                    usage = callResult.usage,
                )
            }
            project
        }.onFailure { error ->
            if (error is CancellationException) throw error
            if (error is DomainError.RateLimited && error.reason == RateLimitReason.PER_DAY) {
                runCatching {
                    usageRepository.markModelExhaustedToday(error.modelId ?: model.apiId)
                }
            }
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
        onStatusUpdate: (String) -> Unit,
    ): Result<Project> {
        val apiKey = settingsRepository.getApiKey()
            ?: return Result.failure(DomainError.MissingApiKey)
        val entity = projectDao.getById(projectId)
            ?: return Result.failure(DomainError.ApiError("Project not found."))
        val project = mapper.toDomain(entity)

        return runCatching {
            val (updatedPack, tokenUsage) = when (target) {
                RefineTarget.DesignBibleTarget -> {
                    val callResult = geminiApiClient.refineDesignBible(
                        apiKey = apiKey,
                        project = project,
                        instruction = instruction.trim(),
                        onStatusUpdate = onStatusUpdate,
                    )
                    project.promptPack.copy(designBible = callResult.data) to callResult.usage
                }

                is RefineTarget.SceneTarget -> {
                    val existingScene = project.promptPack.scenePrompts
                        .firstOrNull { it.sceneNumber == target.sceneNumber }
                        ?: throw DomainError.ApiError("Scene ${target.sceneNumber} not found.")
                    val callResult = geminiApiClient.refineScenePrompt(
                        apiKey = apiKey,
                        project = project,
                        scene = existingScene,
                        instruction = instruction.trim(),
                        onStatusUpdate = onStatusUpdate,
                    )
                    val refinedScene = callResult.data.copy(sceneNumber = existingScene.sceneNumber)
                    val updatedScenes = project.promptPack.scenePrompts.map { scene ->
                        if (scene.sceneNumber == target.sceneNumber) refinedScene else scene
                    }
                    project.promptPack.copy(scenePrompts = updatedScenes) to callResult.usage
                }

                is RefineTarget.FinalAssemblyTarget -> {
                    val callResult = geminiApiClient.refineFinalAssembly(
                        apiKey = apiKey,
                        project = project,
                        mode = target.mode,
                        instruction = instruction.trim(),
                        onStatusUpdate = onStatusUpdate,
                    )
                    val existing = project.promptPack.finalAssembly
                    val refined = callResult.data
                    val mergedAssembly = when (target.mode) {
                        FinalAssemblyMode.NO_AUDIO_MIX -> existing.copy(
                            title = refined.title.ifBlank { existing.title },
                            stitchingNotes = refined.stitchingNotes.ifBlank { existing.stitchingNotes },
                            assemblyPromptNoAudio = refined.assemblyPromptNoAudio.ifBlank { existing.assemblyPromptNoAudio },
                        )
                        FinalAssemblyMode.WITH_AUDIO_MIX -> existing.copy(
                            title = refined.title.ifBlank { existing.title },
                            stitchingNotes = refined.stitchingNotes.ifBlank { existing.stitchingNotes },
                            audioAndCaptionSyncNotes = refined.audioAndCaptionSyncNotes.ifBlank { existing.audioAndCaptionSyncNotes },
                            assemblyPromptWithAudio = refined.assemblyPromptWithAudio.ifBlank { existing.assemblyPromptWithAudio },
                        )
                    }
                    project.promptPack.copy(finalAssembly = mergedAssembly) to callResult.usage
                }
            }
            val updatedProject = project.copy(promptPack = updatedPack)
            projectDao.upsert(mapper.toEntity(updatedProject))
            runCatching {
                usageRepository.recordUsage(
                    projectId = projectId,
                    modelId = GeminiModel.REFINEMENT.apiId,
                    actionType = UsageActionType.REFINE,
                    usage = tokenUsage,
                )
            }
            updatedProject
        }.onFailure { error ->
            if (error is CancellationException) throw error
            if (error is DomainError.RateLimited && error.reason == RateLimitReason.PER_DAY) {
                runCatching {
                    usageRepository.markModelExhaustedToday(error.modelId ?: GeminiModel.REFINEMENT.apiId)
                }
            }
        }
    }

    override suspend fun polishScene(
        projectId: String,
        sceneNumber: Int,
        mode: EnhanceMode,
        tweak: String,
        onStatusUpdate: (String) -> Unit,
    ): Result<Project> {
        val apiKey = settingsRepository.getApiKey()
            ?: return Result.failure(DomainError.MissingApiKey)
        val entity = projectDao.getById(projectId)
            ?: return Result.failure(DomainError.ApiError("Project not found."))
        val project = mapper.toDomain(entity)
        val scenes = project.promptPack.scenePrompts
        val targetIndex = scenes.indexOfFirst { it.sceneNumber == sceneNumber }
        if (targetIndex < 0) {
            return Result.failure(DomainError.ApiError("Scene $sceneNumber not found."))
        }
        val targetScene = scenes[targetIndex]
        val prevSummary = scenes.getOrNull(targetIndex - 1)?.let { prev ->
            "Scene ${prev.sceneNumber} (${prev.timeRange}, ${prev.narrativeRole.ifBlank { "beat" }}): ${prev.title} — ${prev.transitionCue.ifBlank { prev.fullAnimationPrompt.take(120) }}"
        }
        val nextSummary = scenes.getOrNull(targetIndex + 1)?.let { next ->
            "Scene ${next.sceneNumber} (${next.timeRange}, ${next.narrativeRole.ifBlank { "beat" }}): ${next.title} — ${next.transitionIn.ifBlank { next.fullAnimationPrompt.take(120) }}"
        }

        return runCatching {
            val callResult = geminiApiClient.polishScene(
                apiKey = apiKey,
                project = project,
                targetScene = targetScene,
                previousSceneSummary = prevSummary,
                nextSceneSummary = nextSummary,
                mode = mode,
                tweak = tweak.trim(),
                onStatusUpdate = onStatusUpdate,
            )
            val polishedScene = callResult.data.copy(
                sceneNumber = targetScene.sceneNumber,
                timeRange = callResult.data.timeRange.ifBlank { targetScene.timeRange },
            )
            val updatedScenes = scenes.map { scene ->
                if (scene.sceneNumber == sceneNumber) polishedScene else scene
            }
            val updatedStoryboard = project.promptPack.storyboard.map { sb ->
                if (sb.sceneNumber == sceneNumber) {
                    sb.copy(
                        title = polishedScene.title.ifBlank { sb.title },
                        narrativeRole = polishedScene.narrativeRole.ifBlank { sb.narrativeRole },
                        cameraMovement = polishedScene.cameraMovement.ifBlank { sb.cameraMovement },
                        transitionCue = polishedScene.transitionCue.ifBlank { sb.transitionCue },
                        audioSfxCue = polishedScene.audioSfxCue.ifBlank { sb.audioSfxCue },
                        avoidCue = polishedScene.avoidCue.ifBlank { sb.avoidCue },
                    )
                } else {
                    sb
                }
            }
            val updatedProject = project.copy(
                promptPack = project.promptPack.copy(
                    scenePrompts = updatedScenes,
                    storyboard = updatedStoryboard,
                ),
            )
            projectDao.upsert(mapper.toEntity(updatedProject))
            runCatching {
                usageRepository.recordUsage(
                    projectId = projectId,
                    modelId = GeminiModel.GEMINI_4_HYDROGEN.apiId,
                    actionType = UsageActionType.POLISH,
                    usage = callResult.usage,
                )
            }
            updatedProject
        }.onFailure { error ->
            if (error is CancellationException) throw error
            if (error is DomainError.RateLimited && error.reason == RateLimitReason.PER_DAY) {
                runCatching {
                    usageRepository.markModelExhaustedToday(
                        error.modelId ?: GeminiModel.GEMINI_4_HYDROGEN.apiId
                    )
                }
            }
        }
    }

    override suspend fun polishFullChain(
        projectId: String,
        mode: EnhanceMode,
        tweak: String,
        onStatusUpdate: (String) -> Unit,
    ): Result<Project> {
        val apiKey = settingsRepository.getApiKey()
            ?: return Result.failure(DomainError.MissingApiKey)
        val entity = projectDao.getById(projectId)
            ?: return Result.failure(DomainError.ApiError("Project not found."))
        val project = mapper.toDomain(entity)
        val thinkingDepth = settingsRepository.getThinkingDepth()

        return runCatching {
            val callResult = geminiApiClient.polishFullChain(
                apiKey = apiKey,
                project = project,
                thinkingDepth = thinkingDepth,
                mode = mode,
                tweak = tweak.trim(),
                onStatusUpdate = onStatusUpdate,
            )
            val polishedPack = callResult.data
            val updatedProject = project.copy(
                title = polishedPack.projectTitle.ifBlank { project.title },
                promptPack = polishedPack,
            )
            projectDao.upsert(mapper.toEntity(updatedProject))
            runCatching {
                usageRepository.recordUsage(
                    projectId = projectId,
                    modelId = GeminiModel.GEMINI_4_HYDROGEN.apiId,
                    actionType = UsageActionType.POLISH,
                    usage = callResult.usage,
                )
            }
            updatedProject
        }.onFailure { error ->
            if (error is CancellationException) throw error
            if (error is DomainError.RateLimited && error.reason == RateLimitReason.PER_DAY) {
                runCatching {
                    usageRepository.markModelExhaustedToday(
                        error.modelId ?: GeminiModel.GEMINI_4_HYDROGEN.apiId
                    )
                }
            }
        }
    }

    override suspend fun updatePromptPack(
        projectId: String,
        promptPack: PromptPack,
    ): Result<Project> {
        val entity = projectDao.getById(projectId)
            ?: return Result.failure(DomainError.ApiError("Project not found."))
        val project = mapper.toDomain(entity)
        val updated = project.copy(
            title = promptPack.projectTitle.ifBlank { project.title },
            promptPack = promptPack,
        )
        projectDao.upsert(mapper.toEntity(updated))
        return Result.success(updated)
    }

    override suspend fun deleteProject(projectId: String) {
        projectDao.deleteById(projectId)
    }
}
