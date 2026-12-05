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
        promptDescriptor = "Ultra-clean dark obsidian minimal tech motion design with sharp vector grids, subtle glassmorphism, electric cyan accents, and crisp ease-out motion",
    ),
    CUSTOM(
        label = "Custom",
        promptDescriptor = "",
    ),
}

enum class LanguageOption(val label: String, val promptInstruction: String) {
    ENGLISH("English", "Write all voiceover lines, captions, and titles in natural, punchy English."),
    INDONESIAN("Indonesian", "Write all voiceover lines, captions, and display copy in natural, conversational Indonesian (Bahasa Indonesia), while keeping technical visual and motion direction in clear English."),
}

enum class TargetAiOption(val label: String, val promptInstruction: String) {
    UNIVERSAL(
        label = "Universal (Any AI)",
        promptInstruction = "Write clean, tool-agnostic visual and motion direction that works in any AI video, motion design, or animation tool. Describe natural timing, camera moves, lighting, explicit hex colors, layout safe zones, and plain-language easing (like \"smooth spring entrance\", \"gentle ease-out glide\", or \"soft settle\"). Do NOT include framework-specific code syntax or tool names like Remotion, spring({ fps: 30... }), cubic-bezier(...), <Sequence>, or Muse AI.",
    ),
    AI_VIDEO(
        label = "AI Video (Veo / Runway / Kling)",
        promptInstruction = "Tailor the prompts for generative AI video tools such as Veo, Runway, or Kling. Focus on cinematic framing, natural camera movement (slow push-in, smooth pan, orbital drift, parallax), lighting atmosphere, subject consistency, tactile materials, natural pacing, and clear negative constraints. Avoid code syntax or programming jargon.",
    ),
    CODE_ANIMATION(
        label = "Code Animation (Remotion / Three.js)",
        promptInstruction = "Tailor the prompts for code-driven animation frameworks such as Remotion or Three.js. Include structured scene timing, layer hierarchy, explicit easing or spring physics parameters, coordinate layout rules, and persistent background composition setup.",
    ),
}

data class CreateProjectRequest(
    val topic: String,
    val duration: DurationOption,
    val aspectRatio: AspectRatioOption,
    val visualStyle: VisualStyleOption,
    val customStyleDescription: String,
    val language: LanguageOption,
    val targetAi: TargetAiOption = TargetAiOption.UNIVERSAL,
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
