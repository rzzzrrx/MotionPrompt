package com.motionprompt.byok.domain.repository

import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.RefineTarget
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeProjects(): Flow<List<Project>>
    fun observeProject(projectId: String): Flow<Project?>
    suspend fun ensureSampleProjectSeeded()
    suspend fun createAndGenerateProject(
        request: CreateProjectRequest,
        modelOverride: GeminiModel? = null,
        onStatusUpdate: (String) -> Unit = {},
    ): Result<Project>
    suspend fun toggleStepCompleted(projectId: String, stepId: String)
    suspend fun refinePromptStep(
        projectId: String,
        target: RefineTarget,
        instruction: String,
        onStatusUpdate: (String) -> Unit = {},
    ): Result<Project>
    suspend fun deleteProject(projectId: String)
}
