package com.motionprompt.byok.domain.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
data class StyleBible(
    @SerialName("theme_name") val themeName: String = "",
    @SerialName("color_palette") val colorPalette: List<String> = emptyList(),
    @SerialName("lighting") val lighting: String = "",
    @SerialName("camera_rules") val cameraRules: String = "",
    @SerialName("visual_anchors") val visualAnchors: List<String> = emptyList(),
)

enum class EnhanceMode(
    val label: String,
    val directive: String,
) {
    CINEMATIC(
        label = "Cinematic",
        directive = "Upgrade lens framing, lighting contrast, atmosphere, and physical camera motion.",
    ),
    STORYTELLING(
        label = "Storytelling",
        directive = "Sharpen the 3-second visual hook, narrative pacing, escalation tension, and payoff.",
    ),
    CONTINUITY(
        label = "Continuity",
        directive = "Lock visual continuity tightly to style_bible palette, visual_anchors, and seamless transitions.",
    ),
    TARGET_AI(
        label = "Target AI",
        directive = "Optimize phrasing, motion terminology, and negative constraints specifically for the selected Target AI.",
    ),
}

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class DesignBible(
    val summary: String = "",
    val colorPaletteHex: List<String> = emptyList(),
    val backgroundRules: String = "",
    val easingRules: String = "",
    val captionSafeZoneRule: String = "",
    val typographyAndStyleNotes: String = "",
    @JsonNames("museAiPrompt")
    val animationPrompt: String = "",
)

@Serializable
data class StoryboardScene(
    val sceneNumber: Int = 1,
    val startTime: String = "",
    val endTime: String = "",
    val title: String = "",
    val voiceoverLine: String = "",
    val visualBeat: String = "",
    @SerialName("narrative_role") val narrativeRole: String = "",
    @SerialName("camera_movement") val cameraMovement: String = "",
    @SerialName("transition_cue") val transitionCue: String = "",
    @SerialName("audio_sfx_cue") val audioSfxCue: String = "",
    @SerialName("avoid_cue") val avoidCue: String = "",
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ScenePrompt(
    val sceneNumber: Int = 1,
    val title: String = "",
    val timeRange: String = "",
    val transitionIn: String = "",
    val placement: String = "",
    val motionBeats: List<String> = emptyList(),
    val negativeConstraints: List<String> = emptyList(),
    val captionSync: String = "",
    @JsonNames("fullMuseAiPrompt")
    val fullAnimationPrompt: String = "",
    @SerialName("narrative_role") val narrativeRole: String = "",
    @SerialName("camera_movement") val cameraMovement: String = "",
    @SerialName("transition_cue") val transitionCue: String = "",
    @SerialName("audio_sfx_cue") val audioSfxCue: String = "",
    @SerialName("avoid_cue") val avoidCue: String = "",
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
    val title: String = "",
    val stitchingNotes: String = "",
    val audioAndCaptionSyncNotes: String = "",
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
    val projectTitle: String = "",
    @SerialName("style_bible")
    val styleBible: StyleBible? = null,
    val designBible: DesignBible = DesignBible(),
    val storyboard: List<StoryboardScene> = emptyList(),
    val scenePrompts: List<ScenePrompt> = emptyList(),
    val finalAssembly: FinalAssemblyPrompt = FinalAssemblyPrompt(),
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
