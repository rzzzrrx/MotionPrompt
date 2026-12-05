package com.motionprompt.byok.data.mapper

import com.motionprompt.byok.data.local.db.ProjectEntity
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.PromptPack
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class ProjectEntityMapper @Inject constructor(
    private val json: Json,
) {
    fun toDomain(entity: ProjectEntity): Project {
        val promptPack = json.decodeFromString<PromptPack>(entity.promptPackJson)
        val completedIds = try {
            json.decodeFromString<List<String>>(entity.completedStepIdsJson).toSet()
        } catch (_: Exception) {
            emptySet()
        }
        return Project(
            id = entity.id,
            title = entity.title,
            topic = entity.topic,
            durationSeconds = entity.durationSeconds,
            aspectRatio = entity.aspectRatio,
            visualStyle = entity.visualStyle,
            language = entity.language,
            modelUsed = entity.modelUsed,
            createdAtMillis = entity.createdAtMillis,
            isSample = entity.isSample,
            promptPack = promptPack,
            completedStepIds = completedIds,
        )
    }

    fun toEntity(project: Project): ProjectEntity {
        return ProjectEntity(
            id = project.id,
            title = project.title,
            topic = project.topic,
            durationSeconds = project.durationSeconds,
            aspectRatio = project.aspectRatio,
            visualStyle = project.visualStyle,
            language = project.language,
            modelUsed = project.modelUsed,
            createdAtMillis = project.createdAtMillis,
            isSample = project.isSample,
            promptPackJson = json.encodeToString(project.promptPack),
            completedStepIdsJson = json.encodeToString(project.completedStepIds.toList()),
        )
    }
}
