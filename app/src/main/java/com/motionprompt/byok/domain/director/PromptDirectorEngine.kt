package com.motionprompt.byok.domain.director

import com.motionprompt.byok.domain.model.AspectRatioOption
import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.DurationOption
import com.motionprompt.byok.domain.model.EnhanceMode
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.ScenePrompt
import com.motionprompt.byok.domain.model.StyleBible
import com.motionprompt.byok.domain.model.TargetAiOption

enum class BridgeOutputFormat(val label: String) {
    IMPORTABLE_JSON("Importable JSON"),
    READABLE_SHEET("Readable Sheet"),
    DIRECT_VEO_PROMPT("Direct Veo Prompt"),
}

data class DirectorParams(
    val topic: String,
    val duration: DurationOption = DurationOption.SEC_45,
    val aspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val contentMode: ContentMode = ContentMode.INFORMATIONAL,
    val stylePresetId: String = PromptStyleRegistry.AUTO_MATCH_ID,
    val customStyleText: String = "",
    val language: LanguageOption = LanguageOption.ENGLISH,
    val keepVisualPromptsEnglish: Boolean = true,
    val targetAi: TargetAiOption = TargetAiOption.UNIVERSAL,
) {
    val resolvedStylePreset: VisualStylePreset
        get() = PromptStyleRegistry.findById(stylePresetId)

    val resolvedStyleLabel: String
        get() = if (stylePresetId == PromptStyleRegistry.CUSTOM_ID && customStyleText.isNotBlank()) {
            customStyleText.trim()
        } else {
            resolvedStylePreset.label
        }
}

fun CreateProjectRequest.toDirectorParams(): DirectorParams = DirectorParams(
    topic = topic,
    duration = duration,
    aspectRatio = aspectRatio,
    contentMode = contentMode,
    stylePresetId = visualStylePresetId,
    customStyleText = customStyleDescription,
    language = language,
    keepVisualPromptsEnglish = keepVisualPromptsEnglish,
    targetAi = targetAi,
)

object PromptDirectorEngine {

    fun buildSystemInstruction(): String = """
        You are a Senior Short-Form Creative Director and AI Video Prompt Engineer.
        Your craft is translating any topic into an arresting, production-ready short-form storyboard and prompt chain with cinematic discipline.
        Core Creative Laws:
        1. SHOW, DON'T TELL: Replace abstract concepts with concrete physical visual metaphors, tactile objects, light behavior, and spatial choreography. Zero cliché filler (never default to generic glowing green matrix code, stock handshakes, or static talking heads).
        2. STRICT 3-SECOND VISUAL HOOK: Scene 1 (narrative_role = "hook") MUST open with an immediate, scroll-stopping visual event within the first 0.0s-3.0s.
        3. LOCKED VISUAL CONTINUITY: Define a concrete style_bible (theme_name, 5-6 hex color_palette, lighting, camera_rules, and recurring visual_anchors) plus designBible (including a strict bottom 22% caption safe zone), and lock EVERY scene's framing, palette, and recurring anchors to it.
        4. COHESIVE NARRATIVE FLOW: Give every scene a clear narrative_role (hook, setup, metaphor, escalation, or payoff), purposeful camera_movement, seamless transition_cue, atmospheric audio_sfx_cue, and explicit avoid_cue.
        5. DUAL FINAL ASSEMBLY: Always generate two distinct copy-ready assembly prompts:
           - assemblyPromptNoAudio: visual-only master stitch keeping the bottom 22% caption safe zone clean and forbidding generated audio, voiceover, music, or baked-in captions.
           - assemblyPromptWithAudio: all-in-one AI agent assembly including full-script narration in the chosen language, synced captions in the bottom 22% safe zone, and subtle ambient BGM ducked at ~15-20% with a smooth end fade-out.
    """.trimIndent()

    fun buildCreativeBrief(params: DirectorParams): String = buildString {
        val pacing = when (params.duration) {
            DurationOption.SEC_30 -> "30 seconds total -> 4-5 scenes (6-8s each), seamless timestamps 0:00 to 0:30"
            DurationOption.SEC_45 -> "45 seconds total -> 6-7 scenes (6-8s each), seamless timestamps 0:00 to 0:45"
            DurationOption.SEC_60 -> "60 seconds total -> 8-10 scenes (6-8s each), seamless timestamps 0:00 to 1:00"
        }

        val framingRule = when (params.aspectRatio) {
            AspectRatioOption.PORTRAIT_9_16 ->
                "9:16 Vertical (1080x1920): Compose around a strong centered vertical axis with vertical motion paths (rising, descending, push-in). Strictly reserve the bottom 22% of the frame for captions."
            AspectRatioOption.LANDSCAPE_16_9 ->
                "16:9 Widescreen (1920x1080): Use horizontal rule-of-thirds depth, foreground-to-background parallax, and sweeping lateral tracking while keeping the lower caption band uncluttered."
        }

        val styleSection = buildStyleDirectiveBlock(params)
        val languageSection = buildSplitLanguageRule(params.language, params.keepVisualPromptsEnglish)
        val targetAiSection = buildTargetAiRules(params.targetAi)

        appendLine("=== CREATIVE BRIEF ===")
        appendLine("Topic: ${params.topic.trim().ifBlank { "[Describe your video topic here]" }}")
        appendLine("Content Mode: ${params.contentMode.label}")
        appendLine("Narrative Backbone: ${params.contentMode.narrativeStructure}")
        appendLine("Duration & Pacing: $pacing")
        appendLine("Aspect Ratio & Framing: $framingRule")
        appendLine()
        appendLine("=== VISUAL STYLE DIRECTION ===")
        appendLine(styleSection)
        appendLine()
        appendLine("=== LANGUAGE & SPLIT-LANGUAGE RULE ===")
        appendLine(languageSection)
        appendLine()
        appendLine("=== TARGET AI OPTIMIZATION ===")
        appendLine(targetAiSection)
        appendLine()
        appendLine("=== CONTINUITY & QUALITY REQUIREMENTS ===")
        appendLine("- storyboard and scenePrompts MUST align 1-to-1 with identical sceneNumber ordering.")
        appendLine("- Scene 1 MUST have narrative_role = \"hook\" and trigger a high-impact visual beat in the first 3 seconds.")
        appendLine("- Every hex color in style_bible.color_palette and designBible.colorPaletteHex must be a valid 6-digit hex code (e.g. #0B1026).")
        appendLine("- Every fullAnimationPrompt must be self-contained and copy-ready, incorporating its camera_movement, transition_cue, lighting, and avoid_cue.")
    }

    fun buildEnhanceIdeaPrompt(
        roughTopic: String,
        contentMode: ContentMode,
        language: LanguageOption,
    ): String = buildString {
        val langRule = when (language) {
            LanguageOption.ENGLISH -> "Write the enhanced concept in punchy, vivid English."
            LanguageOption.INDONESIAN -> "Write the enhanced concept in natural, punchy Bahasa Indonesia."
        }
        appendLine("Rewrite the following rough video idea into a tight, production-ready 2-3 sentence concept.")
        appendLine("Include: (1) an immediate 3-second visual hook, (2) a concrete visual metaphor (show-don't-tell), and (3) a clear narrative payoff aligned with ${contentMode.label} (${contentMode.narrativeStructure}).")
        appendLine(langRule)
        appendLine()
        appendLine("Rough Idea:")
        appendLine(roughTopic.trim())
    }

    fun buildScenePolishPrompt(
        project: Project,
        targetScene: ScenePrompt,
        previousSceneSummary: String?,
        nextSceneSummary: String?,
        mode: EnhanceMode,
        tweak: String,
        targetAi: TargetAiOption = TargetAiOption.UNIVERSAL,
    ): String = buildString {
        val styleBible = project.promptPack.styleBible
        appendLine("Polish ONLY Scene ${targetScene.sceneNumber} (${targetScene.timeRange}) of project \"${project.title}\".")
        appendLine("Polish Mode: ${mode.label} — ${mode.directive}")
        if (tweak.isNotBlank()) {
            appendLine("Specific User Tweak: ${tweak.trim()}")
        }
        appendLine("Project Context: ${project.durationSeconds}s | ${project.aspectRatio} | Style: ${project.visualStyle} | Language: ${project.language}")
        appendLine("Target AI Rules: ${buildTargetAiRules(targetAi)}")
        appendLine()
        if (styleBible != null) {
            appendLine("Locked style_bible:")
            appendLine("- Theme: ${styleBible.themeName}")
            appendLine("- Palette: ${styleBible.colorPalette.joinToString(", ")}")
            appendLine("- Lighting: ${styleBible.lighting}")
            appendLine("- Camera Rules: ${styleBible.cameraRules}")
            appendLine("- Visual Anchors: ${styleBible.visualAnchors.joinToString(" | ")}")
        } else {
            val db = project.promptPack.designBible
            appendLine("Design Bible Palette: ${db.colorPaletteHex.joinToString(", ")}")
            appendLine("Background Rules: ${db.backgroundRules}")
            appendLine("Safe Zone Rule: ${db.captionSafeZoneRule}")
        }
        appendLine()
        appendLine("Adjacent Scene Context (DO NOT rewrite these, only ensure smooth continuity):")
        appendLine("- Previous Scene: ${previousSceneSummary ?: "None (this is the opening hook scene)"}")
        appendLine("- Next Scene: ${nextSceneSummary ?: "None (this is the closing payoff scene)"}")
        appendLine()
        appendLine("Target Scene Current Fields:")
        appendLine("- sceneNumber: ${targetScene.sceneNumber}")
        appendLine("- title: ${targetScene.title}")
        appendLine("- timeRange: ${targetScene.timeRange}")
        appendLine("- narrative_role: ${targetScene.narrativeRole}")
        appendLine("- transitionIn: ${targetScene.transitionIn}")
        appendLine("- transition_cue: ${targetScene.transitionCue}")
        appendLine("- camera_movement: ${targetScene.cameraMovement}")
        appendLine("- placement: ${targetScene.placement}")
        appendLine("- motionBeats: ${targetScene.motionBeats.joinToString(" | ")}")
        appendLine("- audio_sfx_cue: ${targetScene.audioSfxCue}")
        appendLine("- avoid_cue: ${targetScene.avoidCue}")
        appendLine("- negativeConstraints: ${targetScene.negativeConstraints.joinToString(" | ")}")
        appendLine("- captionSync: ${targetScene.captionSync}")
        appendLine("- fullAnimationPrompt: ${targetScene.fullAnimationPrompt}")
        appendLine()
        appendLine("Keep sceneNumber=${targetScene.sceneNumber} and timeRange=\"${targetScene.timeRange}\" unchanged. Elevate the prompt with surgical precision.")
    }

    fun buildFullChainPolishPrompt(
        project: Project,
        currentPackJson: String,
        mode: EnhanceMode,
        tweak: String,
    ): String = buildString {
        appendLine("Critique and rewrite the entire MotionPrompt storyboard & prompt chain for \"${project.title}\".")
        appendLine("Polish Focus: ${mode.label} — ${mode.directive}")
        if (tweak.isNotBlank()) {
            appendLine("Specific User Tweak: ${tweak.trim()}")
        }
        appendLine("Preserve core topic (\"${project.topic}\"), duration (${project.durationSeconds}s), aspect ratio (${project.aspectRatio}), and language (${project.language}) unless explicitly requested otherwise.")
        appendLine("Upgrade style_bible, visual_anchors, Scene 1's 3-second hook, scene-to-scene transition_cue flow, camera_movement precision, audio_sfx_cue, and avoid_cue.")
        appendLine()
        appendLine("Current Storyboard JSON:")
        appendLine(currentPackJson)
    }

    fun buildGeminiBridgePrompt(
        params: DirectorParams,
        format: BridgeOutputFormat,
    ): String = buildString {
        appendLine("[DEEP-REASONING CREATIVE DIRECTION · GEMINI 4 NEON (HIGH)]")
        appendLine("Take a moment to reason deeply about the visual metaphor, 3-second hook, color harmony, camera choreography, and pacing before writing the final output.")
        appendLine()
        appendLine(buildSystemInstruction())
        appendLine()
        appendLine(buildCreativeBrief(params))
        appendLine()
        when (format) {
            BridgeOutputFormat.IMPORTABLE_JSON -> {
                appendLine("=== OUTPUT FORMAT: STRICT IMPORTABLE JSON ===")
                appendLine("Output ONLY a single valid fenced json code block, no intro/outro text, no trailing commas.")
                appendLine("Follow this exact JSON skeleton and field names:")
                appendLine("```json")
                appendLine(IMPORTABLE_JSON_SKELETON)
                appendLine("```")
            }
            BridgeOutputFormat.READABLE_SHEET -> {
                appendLine("=== OUTPUT FORMAT: READABLE PRODUCTION SHEET ===")
                appendLine("Output a clean, copy-ready Markdown production sheet with:")
                appendLine("1. **Style Bible** (Theme Name, Hex Palette, Lighting, Camera Rules, Visual Anchors)")
                appendLine("2. **Scene-by-Scene Breakdown** (Scene #, Timestamp, Narrative Role, Voiceover/Script, Copyable Visual Prompt, Camera Movement, Transition Cue, Audio/SFX Cue, Avoid Cue)")
                appendLine("3. **Final Assembly Checklist** (Visual-only & With-Audio stitching cues)")
            }
            BridgeOutputFormat.DIRECT_VEO_PROMPT -> {
                appendLine("=== OUTPUT FORMAT: DIRECT VEO VIDEO PROMPT ===")
                appendLine("Expand the brief into ONE dense, production-ready video generation prompt ready to paste directly into Gemini App's video generator (Veo).")
                appendLine("Include in one cohesive cinematic paragraph + concise cue lines: concrete subject & physical visual metaphor, continuous physical action across the shot, exact lens & camera trajectory, lighting & color palette, atmospheric sound/SFX cues, aspect ratio (${params.aspectRatio.value}), and brief avoid cues.")
                appendLine("Strictly NO readable UI paragraphs or baked-in subtitles inside the video frame.")
            }
        }
    }

    fun buildRePolishInGeminiAppPrompt(
        project: Project,
        currentPackJson: String,
        mode: EnhanceMode = EnhanceMode.CINEMATIC,
    ): String = buildString {
        appendLine("[RE-POLISH STORYBOARD · GEMINI 4 NEON (HIGH)]")
        appendLine("Critique and elevate this existing MotionPrompt storyboard JSON.")
        appendLine("Focus: ${mode.label} — ${mode.directive}")
        appendLine("Keep the topic (\"${project.topic}\"), duration (${project.durationSeconds}s), aspect ratio (${project.aspectRatio}), and language (${project.language}) intact while strengthening style_bible, Scene 1's 3-second hook, visual_anchors continuity, camera_movement, transition_cue, audio_sfx_cue, and avoid_cue.")
        appendLine()
        appendLine("=== CURRENT STORYBOARD JSON ===")
        appendLine("```json")
        appendLine(currentPackJson)
        appendLine("```")
        appendLine()
        appendLine("=== OUTPUT CONTRACT ===")
        appendLine("Output ONLY a single valid fenced json code block matching the exact same schema, no intro/outro text, no trailing commas.")
    }

    fun formatAllVisualPrompts(pack: PromptPack): String = buildString {
        pack.scenePrompts.forEachIndexed { index, scene ->
            if (index > 0) appendLine()
            val roleTag = scene.narrativeRole.takeIf { it.isNotBlank() }?.let { " [$it]" }.orEmpty()
            appendLine("${scene.sceneNumber}. Scene ${scene.sceneNumber} (${scene.timeRange})$roleTag — ${scene.title}")
            appendLine(scene.fullAnimationPrompt.trim())
            if (scene.cameraMovement.isNotBlank()) {
                appendLine("Camera: ${scene.cameraMovement.trim()}")
            }
            val avoidText = scene.avoidCue.ifBlank { scene.negativeConstraints.joinToString("; ") }
            if (avoidText.isNotBlank()) {
                appendLine("Avoid: ${avoidText.trim()}")
            }
        }
    }.trim()

    fun formatScriptOnly(pack: PromptPack): String = buildString {
        pack.storyboard.forEachIndexed { index, scene ->
            if (index > 0) appendLine()
            val range = if (scene.startTime.isNotBlank() && scene.endTime.isNotBlank()) {
                "[${scene.startTime}-${scene.endTime}] "
            } else {
                ""
            }
            appendLine("${scene.sceneNumber}. ${range}${scene.voiceoverLine.trim()}")
        }
    }.trim()

    private fun buildStyleDirectiveBlock(params: DirectorParams): String = buildString {
        val preset = params.resolvedStylePreset
        when (preset.id) {
            PromptStyleRegistry.AUTO_MATCH_ID -> {
                appendLine("Preset: Auto-Match Topic")
                appendLine("- Directive: Invent the single most compelling visual style for this exact topic and ${params.contentMode.label} mode. Lock that style in style_bible (theme_name, color_palette, lighting, camera_rules, visual_anchors) and sustain it across every scene.")
                appendLine("- Avoid: ${preset.directives.avoid}")
            }
            PromptStyleRegistry.CUSTOM_ID -> {
                val custom = params.customStyleText.trim().ifBlank { "Dark minimal high-craft motion design" }
                appendLine("Preset: Custom — $custom")
                appendLine("- Aesthetic: $custom")
                appendLine("- Lighting & Camera: Derive coherent lighting and camera rules strictly from this custom style.")
                appendLine("- Avoid: ${preset.directives.avoid}")
            }
            else -> {
                appendLine("Preset: ${preset.label}")
                appendLine("- Aesthetic: ${preset.directives.aesthetic}")
                appendLine("- Lighting: ${preset.directives.lighting}")
                appendLine("- Camera: ${preset.directives.camera}")
                appendLine("- Avoid: ${preset.directives.avoid}")
            }
        }
    }.trimEnd()

    private fun buildSplitLanguageRule(
        language: LanguageOption,
        keepVisualPromptsEnglish: Boolean,
    ): String = when (language) {
        LanguageOption.ENGLISH ->
            "Selected Language: English. Write narration (voiceoverLine), titles, captions, and all technical visual/camera/avoid prompts in crisp, natural English."
        LanguageOption.INDONESIAN -> if (keepVisualPromptsEnglish) {
            "Selected Language: Indonesian (Split-Language ON). Write voiceoverLine, dialogue, titles, and on-screen caption text strictly in natural, conversational Bahasa Indonesia. Keep technical visual prompts (fullAnimationPrompt, animationPrompt, visualBeat, camera_movement, transition_cue, avoid_cue, negativeConstraints, and style_bible) in crisp English for maximum compatibility with AI video generators."
        } else {
            "Selected Language: Indonesian (Split-Language OFF). Write voiceoverLine, titles, captions, AND visual/camera/avoid prompts in natural, clear Bahasa Indonesia."
        }
    }

    private fun buildTargetAiRules(targetAi: TargetAiOption): String = when (targetAi) {
        TargetAiOption.AI_VIDEO ->
            "AI Video (Veo / Runway / Kling): Specify concrete physical motion, lens focal feel, camera trajectory (push-in, orbital drift, rack focus), lighting physics, and tactile materials. Strictly NO paragraphs, code blocks, or readable UI text rendered inside the video frames."
        TargetAiOption.CODE_ANIMATION ->
            "Code Animation (Remotion / Three.js): Specify explicit layout geometry, coordinate/safe-zone placement, animation primitives (spring, interpolate, staggered reveal), easing curves, layer hierarchy, and explicit hex palette tokens."
        TargetAiOption.UNIVERSAL ->
            "Universal (Any AI): Clean, tool-agnostic cinematic direction, plain-language motion/easing cues, explicit hex palette, clear framing, and negative constraints without locking into framework-specific syntax."
    }

    val IMPORTABLE_JSON_SKELETON: String = """
        {
          "projectTitle": "Short catchy title",
          "style_bible": {
            "theme_name": "Signature visual theme name",
            "color_palette": ["#0B1026", "#182247", "#38BDF8", "#F9D689", "#F8FAFC"],
            "lighting": "Consistent key, fill, and rim lighting direction",
            "camera_rules": "Consistent lens, framing, and camera motion philosophy",
            "visual_anchors": ["Recurring hero object/motif 1", "Recurring environment motif 2"]
          },
          "designBible": {
            "summary": "Concise visual motion system summary",
            "colorPaletteHex": ["#0B1026", "#182247", "#38BDF8", "#F9D689", "#F8FAFC"],
            "backgroundRules": "Persistent background and layer continuity rules",
            "easingRules": "Motion feel and easing rules",
            "captionSafeZoneRule": "Bottom 22% safe zone reserved for captions",
            "typographyAndStyleNotes": "Typography and visual accent notes",
            "animationPrompt": "Complete copyable Design Bible prompt"
          },
          "storyboard": [
            {
              "sceneNumber": 1,
              "startTime": "0:00",
              "endTime": "0:07",
              "title": "Scene 1 Hook Title",
              "narrative_role": "hook",
              "voiceoverLine": "Spoken narration line",
              "visualBeat": "Key visual metaphor happening on screen",
              "camera_movement": "Slow dramatic push-in on hero visual anchor",
              "transition_cue": "Seamless match-cut into Scene 2",
              "audio_sfx_cue": "Deep sub-bass swell with crisp glass chime",
              "avoid_cue": "No readable text inside frame, no green matrix cliché"
            }
          ],
          "scenePrompts": [
            {
              "sceneNumber": 1,
              "title": "Scene 1 Hook Title",
              "timeRange": "0:00 - 0:07",
              "narrative_role": "hook",
              "transitionIn": "Opening visual hook from dark frame",
              "transition_cue": "Seamless match-cut into Scene 2",
              "camera_movement": "Slow dramatic push-in on hero visual anchor",
              "placement": "Hero centered in upper-middle 78%, bottom 22% clear",
              "motionBeats": ["0.0s-3.0s: Immediate scroll-stopping visual hook", "3.0s-7.0s: Metaphor unfolds"],
              "negativeConstraints": ["No text overlays in bottom 22%", "No generic stock cliché"],
              "audio_sfx_cue": "Deep sub-bass swell with crisp glass chime",
              "avoid_cue": "No readable text inside frame, no jittery camera shake",
              "captionSync": "Highlight hook phrase at 1.5s",
              "fullAnimationPrompt": "Complete copy-ready visual prompt for Scene 1"
            }
          ],
          "finalAssembly": {
            "title": "Final Master Stitch",
            "stitchingNotes": "Scene order, transitions, and continuous background notes",
            "audioAndCaptionSyncNotes": "Narration, BGM ducking (~15-20%), and bottom 22% captions",
            "assemblyPromptNoAudio": "Visual-only master assembly prompt (no audio/captions)",
            "assemblyPromptWithAudio": "All-in-one assembly prompt with voiceover, captions, and BGM"
          }
        }
    """.trimIndent()
}
