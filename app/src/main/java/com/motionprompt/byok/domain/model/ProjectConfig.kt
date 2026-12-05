package com.motionprompt.byok.domain.model

enum class DurationOption(val seconds: Int, val label: String, val sceneRangeHint: String) {
    SEC_30(30, "30s", "4-5 scenes (6-8s each)"),
    SEC_45(45, "45s", "6-7 scenes (6-8s each)"),
    SEC_60(60, "60s", "8-9 scenes (6-8s each)"),
}

enum class AspectRatioOption(val value: String, val label: String, val resolutionHint: String) {
    PORTRAIT_9_16("9:16", "9:16 Vertical", "1080x1920"),
    LANDSCAPE_16_9("16:9", "16:9 Widescreen", "1920x1080"),
}

enum class VisualStyleOption(val label: String, val promptDescriptor: String) {
    SPACE_EXPLAINER(
        label = "Space Explainer",
        promptDescriptor = "Cozy tactile space explainer with deep twilight indigos, soft planetary rim lighting, floating star dust, and crisp motion typography",
    ),
    COZY_GAME_PROMO(
        label = "Cozy Game Promo",
        promptDescriptor = "Warm storybook cozy-game showcase with pastel glow accents, soft rounded UI badges, bouncy spring physics, and inviting diorama staging",
    ),
    MINIMAL_TECH(
        label = "Minimal Tech",
        promptDescriptor = "Ultra-clean dark obsidian minimal tech motion design with sharp vector grids, subtle glassmorphism, electric cyan accents, and precision cubic-bezier easing",
    ),
    CUSTOM(
        label = "Custom",
        promptDescriptor = "",
    ),
}

enum class LanguageOption(val label: String, val promptInstruction: String) {
    ENGLISH("English", "Write all voiceover lines, captions, and titles in natural, punchy English."),
    INDONESIAN("Indonesian", "Write all voiceover lines, captions, and display copy in natural, conversational Indonesian (Bahasa Indonesia), while keeping technical Remotion/Muse AI motion directives in clear English."),
}

data class CreateProjectRequest(
    val topic: String,
    val duration: DurationOption,
    val aspectRatio: AspectRatioOption,
    val visualStyle: VisualStyleOption,
    val customStyleDescription: String,
    val language: LanguageOption,
) {
    val resolvedStyleLabel: String
        get() = if (visualStyle == VisualStyleOption.CUSTOM && customStyleDescription.isNotBlank()) {
            customStyleDescription.trim()
        } else {
            visualStyle.label
        }

    val resolvedStylePrompt: String
        get() = if (visualStyle == VisualStyleOption.CUSTOM && customStyleDescription.isNotBlank()) {
            customStyleDescription.trim()
        } else {
            visualStyle.promptDescriptor.ifBlank { "Dark minimal high-craft motion graphics" }
        }
}
