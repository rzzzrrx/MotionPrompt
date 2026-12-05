package com.motionprompt.byok.domain.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class DesignBible(
    val summary: String,
    val colorPaletteHex: List<String>,
    val backgroundRules: String,
    val easingRules: String,
    val captionSafeZoneRule: String,
    val typographyAndStyleNotes: String,
    @JsonNames("museAiPrompt")
    val animationPrompt: String,
)

@Serializable
data class StoryboardScene(
    val sceneNumber: Int,
    val startTime: String,
    val endTime: String,
    val title: String,
    val voiceoverLine: String,
    val visualBeat: String,
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ScenePrompt(
    val sceneNumber: Int,
    val title: String,
    val timeRange: String,
    val transitionIn: String,
    val placement: String,
    val motionBeats: List<String>,
    val negativeConstraints: List<String>,
    val captionSync: String,
    @JsonNames("fullMuseAiPrompt")
    val fullAnimationPrompt: String,
)

enum class FinalAssemblyMode(
    val label: String,
    val helperHint: String,
) {
    NO_AUDIO_MIX(
        label = "No Audio Mix",
        helperHint = "Best if you'll add voiceover & captions externally (CapCut, ElevenLabs, etc.)",
    ),
    WITH_AUDIO_MIX(
        label = "With Audio Mix",
        helperHint = "Best if your AI agent generates voiceover, BGM & synced captions directly",
    ),
}

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class FinalAssemblyPrompt(
    val title: String,
    val stitchingNotes: String,
    val audioAndCaptionSyncNotes: String,
    @JsonNames("fullAssemblyPrompt")
    val assemblyPromptNoAudio: String = "",
    val assemblyPromptWithAudio: String = "",
) {
    fun promptFor(mode: FinalAssemblyMode): String = when (mode) {
        FinalAssemblyMode.NO_AUDIO_MIX -> {
            assemblyPromptNoAudio.ifBlank { assemblyPromptWithAudio }
        }
        FinalAssemblyMode.WITH_AUDIO_MIX -> {
            assemblyPromptWithAudio.ifBlank { assemblyPromptNoAudio }
        }
    }
}

@Serializable
data class PromptPack(
    val projectTitle: String,
    val designBible: DesignBible,
    val storyboard: List<StoryboardScene>,
    val scenePrompts: List<ScenePrompt>,
    val finalAssembly: FinalAssemblyPrompt,
)

data class Project(
    val id: String,
    val title: String,
    val topic: String,
    val durationSeconds: Int,
    val aspectRatio: String,
    val visualStyle: String,
    val language: String,
    val modelUsed: String,
    val createdAtMillis: Long,
    val isSample: Boolean,
    val promptPack: PromptPack,
    val completedStepIds: Set<String>,
) {
    val totalStepCount: Int
        get() = 1 + promptPack.scenePrompts.size + 1

    val completedCount: Int
        get() = completedStepIds.size.coerceAtMost(totalStepCount)

    val fullVoiceoverScript: String
        get() = promptPack.storyboard.joinToString("\n\n") { scene ->
            "[${scene.startTime} - ${scene.endTime}] Scene ${scene.sceneNumber}: ${scene.title}\n${scene.voiceoverLine}"
        }
}

object PromptStepIds {
    const val DESIGN_BIBLE = "design_bible"
    const val FINAL_ASSEMBLY = "final_assembly"

    fun scene(sceneNumber: Int): String = "scene_$sceneNumber"
}

sealed interface RefineTarget {
    data object DesignBibleTarget : RefineTarget
    data class SceneTarget(val sceneNumber: Int) : RefineTarget
    data class FinalAssemblyTarget(val mode: FinalAssemblyMode) : RefineTarget
}
