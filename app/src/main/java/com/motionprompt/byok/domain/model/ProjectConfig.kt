package com.motionprompt.byok.domain.model

import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.director.PromptStyleRegistry

enum class DurationOption(val seconds: Int, val label: String, val sceneRangeHint: String) {
    SEC_30(30, "30s", "4-5 scenes (6-8s each)"),
    SEC_45(45, "45s", "6-7 scenes (6-8s each)"),
    SEC_60(60, "60s", "8-10 scenes (6-8s each)"),
}

enum class AspectRatioOption(val value: String, val label: String, val resolutionHint: String) {
    PORTRAIT_9_16("9:16", "9:16 Vertical", "1080x1920"),
    LANDSCAPE_16_9("16:9", "16:9 Widescreen", "1920x1080"),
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
        promptInstruction = "Tailor the prompts for generative AI video tools such as Veo, Runway, or Kling. Focus on cinematic framing, natural camera movement (slow push-in, smooth pan, orbital drift, parallax), lighting atmosphere, subject consistency, tactile materials, natural pacing, and clear negative constraints. Strictly NO paragraphs or readable UI text inside frames.",
    ),
    CODE_ANIMATION(
        label = "Code Animation (Remotion / Three.js)",
        promptInstruction = "Tailor the prompts for code-driven animation frameworks such as Remotion or Three.js. Include structured scene timing, layout geometry, animation primitives, easing curves, hex palette tokens, and persistent background composition setup.",
    ),
}

data class CreateProjectRequest(
    val topic: String,
    val duration: DurationOption,
    val aspectRatio: AspectRatioOption,
    val contentMode: ContentMode = ContentMode.INFORMATIONAL,
    val visualStylePresetId: String = PromptStyleRegistry.AUTO_MATCH_ID,
    val customStyleDescription: String = "",
    val language: LanguageOption = LanguageOption.ENGLISH,
    val keepVisualPromptsEnglish: Boolean = true,
    val targetAi: TargetAiOption = TargetAiOption.UNIVERSAL,
) {
    val resolvedStyleLabel: String
        get() = if (visualStylePresetId == PromptStyleRegistry.CUSTOM_ID && customStyleDescription.isNotBlank()) {
            customStyleDescription.trim()
        } else {
            PromptStyleRegistry.findById(visualStylePresetId).label
        }
}
