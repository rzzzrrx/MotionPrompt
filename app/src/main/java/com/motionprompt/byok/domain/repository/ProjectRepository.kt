package com.motionprompt.byok.domain.repository

import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.EnhanceMode
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.RefineTarget
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeProjects(): Flow<List<Project>>
    fun observeProject(projectId: String): Flow<Project?>
    suspend fun getProjectById(projectId: String): Project?
    suspend fun ensureSampleProjectSeeded()
    suspend fun enhanceTopicIdea(
        roughTopic: String,
        contentMode: ContentMode,
        language: LanguageOption,
        onStatusUpdate: (String) -> Unit = {},
    ): Result<String>
    suspend fun createAndGenerateProject(
        request: CreateProjectRequest,
        modelOverride: GeminiModel? = null,
        onStatusUpdate: (String) -> Unit = {},
    ): Result<Project>
    suspend fun saveImportedProject(
        promptPack: PromptPack,
        topic: String,
        durationSeconds: Int,
        aspectRatio: String,
        visualStyle: String,
        language: String,
        modelUsed: String = "Gemini App",
    ): Project
    suspend fun toggleStepCompleted(projectId: String, stepId: String)
    suspend fun refinePromptStep(
        projectId: String,
        target: RefineTarget,
        instruction: String,
        onStatusUpdate: (String) -> Unit = {},
    ): Result<Project>
    suspend fun polishScene(
        projectId: String,
        sceneNumber: Int,
        mode: EnhanceMode,
        tweak: String,
        onStatusUpdate: (String) -> Unit = {},
    ): Result<Project>
    suspend fun polishFullChain(
        projectId: String,
        mode: EnhanceMode,
        tweak: String,
        onStatusUpdate: (String) -> Unit = {},
    ): Result<Project>
    suspend fun updatePromptPack(
        projectId: String,
        promptPack: PromptPack,
    ): Result<Project>
    suspend fun deleteProject(projectId: String)
}
