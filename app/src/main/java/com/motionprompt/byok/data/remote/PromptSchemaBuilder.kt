package com.motionprompt.byok.data.remote

import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.ScenePrompt
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

object PromptSchemaBuilder {

    const val SYSTEM_INSTRUCTION = """
        You are MotionPrompt Director, an elite visual and motion-design director who creates clear, structured animation prompt chains usable with any AI video, motion-graphics, or animation tool.
        Every output you generate must be production-ready, concrete, visually cohesive, and strictly aligned with the requested JSON schema.
        Unless the user explicitly requests Code Animation output, write clean, universal visual & motion direction using natural timing, camera moves, explicit hex colors, layout safe zones, and plain-language easing descriptions (such as "smooth spring entrance", "gentle ease-out glide", or "soft settle") — with NO framework-specific code syntax like Remotion spring({ fps: 30... }), cubic-bezier(...), <Sequence>, or tool-specific jargon.
        Always enforce:
        1. Phase A Design Bible with explicit hex colors, continuous background rules, plain-language motion/easing direction, and a strict bottom 22% caption safe zone.
        2. Storyboard scenes of 6-8 seconds each with exact timestamps (M:SS), voiceover lines, and clear visual beats.
        3. One copyable Animation Scene Prompt per scene containing transition-in, explicit canvas placement, second-by-second motion beats, negative constraints, and caption sync.
        4. A Final Assembly section containing TWO distinct copy-ready prompts:
           - assemblyPromptNoAudio: Visual-only master assembly combining all scenes with exact transitions and timing, preserving a completely clean bottom 22% safe zone for external captions, and explicitly instructing the target AI NOT to generate audio, voiceover, music, or baked-in text captions.
           - assemblyPromptWithAudio: All-in-one AI agent assembly combining all scenes AND instructing the AI agent to generate the narration voiceover from the full script in the project's chosen language, sync word-highlighted captions cleanly inside the bottom 22% safe zone, and mix subtle ambient background music ducked underneath the narration (~15-20% volume) with a smooth end fade-out.
    """

    fun buildGenerationUserPrompt(request: CreateProjectRequest): String = buildString {
        appendLine("Generate a complete MotionPrompt chain for the following video brief:")
        appendLine("- Video Topic: ${request.topic.trim()}")
        appendLine("- Target Duration: ${request.duration.seconds} seconds (${request.duration.sceneRangeHint})")
        appendLine("- Aspect Ratio & Canvas: ${request.aspectRatio.value} (${request.aspectRatio.resolutionHint})")
        appendLine("- Visual Style: ${request.resolvedStyleLabel}")
        appendLine("- Style Direction: ${request.resolvedStylePrompt}")
        appendLine("- Language Rule: ${request.language.promptInstruction}")
        appendLine("- Target AI: ${request.targetAi.label}")
        appendLine("- Target AI Direction: ${request.targetAi.promptInstruction}")
        appendLine()
        appendLine("Requirements:")
        appendLine("1. Ensure storyboard timestamps sum seamlessly from 0:00 to 0:${request.duration.seconds} with 6-8s per scene.")
        appendLine("2. The number of scenePrompts MUST match the number of storyboard scenes (1-to-1).")
        appendLine("3. Every hex color in colorPaletteHex must be a valid 6-digit hex code like #0B1026.")
        appendLine("4. Every animationPrompt, fullAnimationPrompt, assemblyPromptNoAudio, and assemblyPromptWithAudio must be self-contained, copy-ready, and strictly follow the Target AI Direction above.")
        appendLine("5. In finalAssembly.assemblyPromptNoAudio: combine all scenes with exact transitions and timing, preserve a completely clean bottom 22% safe zone for external captions, and explicitly instruct the target AI NOT to generate audio, voiceover, music, or baked-in text captions.")
        appendLine("6. In finalAssembly.assemblyPromptWithAudio: combine all scenes AND instruct the AI agent to generate the narration voiceover from the full script in ${request.language.label}, sync word-highlighted captions cleanly inside the bottom 22% safe zone, and mix subtle ambient background music ducked underneath the narration (~15-20% volume) with a smooth end fade-out.")
    }

    fun buildDesignBibleSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putStringProp("summary", "Concise summary of the visual motion system.")
            putStringArrayProp("colorPaletteHex", "5 to 6 valid hex color codes (e.g. #0B1026).")
            putStringProp("backgroundRules", "Persistent background, lighting, and layer continuity rules.")
            putStringProp("easingRules", "Motion feel and easing direction (plain-language descriptions like smooth spring entrance or gentle ease-out glide unless code animation is requested).")
            putStringProp("captionSafeZoneRule", "Explicit bottom 22% caption safe zone layout rule.")
            putStringProp("typographyAndStyleNotes", "Font style, contrast halo, and visual badge styling notes.")
            putStringProp("animationPrompt", "Complete copyable Phase A Design Bible animation prompt.")
        }
        putJsonArray("required") {
            add("summary")
            add("colorPaletteHex")
            add("backgroundRules")
            add("easingRules")
            add("captionSafeZoneRule")
            add("typographyAndStyleNotes")
            add("animationPrompt")
        }
    }

    fun buildStoryboardSceneSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putIntegerProp("sceneNumber", "1-based scene index.")
            putStringProp("startTime", "Start timestamp in M:SS format, e.g. 0:00.")
            putStringProp("endTime", "End timestamp in M:SS format, e.g. 0:07.")
            putStringProp("title", "Short evocative scene title.")
            putStringProp("voiceoverLine", "Spoken voiceover line for this 6-8s scene.")
            putStringProp("visualBeat", "Summary of the key on-screen visual beat.")
        }
        putJsonArray("required") {
            add("sceneNumber")
            add("startTime")
            add("endTime")
            add("title")
            add("voiceoverLine")
            add("visualBeat")
        }
    }

    fun buildScenePromptSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putIntegerProp("sceneNumber", "1-based scene index matching storyboard.")
            putStringProp("title", "Scene title.")
            putStringProp("timeRange", "Timestamp range like 0:00 - 0:07.")
            putStringProp("transitionIn", "Seamless transition from previous scene or opening.")
            putStringProp("placement", "Exact canvas placement coordinates keeping bottom 22% caption zone clear.")
            putStringArrayProp("motionBeats", "3 to 5 second-by-second motion beats (e.g. 0.0s-2.0s: ...).")
            putStringArrayProp("negativeConstraints", "2 to 4 explicit negative constraints to avoid artifacts.")
            putStringProp("captionSync", "Exact caption highlight timing synced to voiceover beats.")
            putStringProp("fullAnimationPrompt", "Complete copy-ready animation prompt combining transition, framing, motion beats, negative constraints, and caption sync.")
        }
        putJsonArray("required") {
            add("sceneNumber")
            add("title")
            add("timeRange")
            add("transitionIn")
            add("placement")
            add("motionBeats")
            add("negativeConstraints")
            add("captionSync")
            add("fullAnimationPrompt")
        }
    }

    fun buildFinalAssemblySchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putStringProp("title", "Final assembly step title.")
            putStringProp("stitchingNotes", "Sequence stitching and continuous background layer instructions.")
            putStringProp("audioAndCaptionSyncNotes", "Voiceover, ambient BGM ducking (~15-20% volume), smooth end fade-out, and bottom 22% caption sync notes.")
            putStringProp(
                "assemblyPromptNoAudio",
                "Complete copy-ready visual-only Final Assembly prompt combining all scenes with exact transitions and timing, keeping the bottom 22% caption safe zone completely clean, and explicitly instructing the target AI NOT to generate audio, voiceover, music, or baked-in text captions.",
            )
            putStringProp(
                "assemblyPromptWithAudio",
                "Complete copy-ready all-in-one AI agent Final Assembly prompt combining all scenes, instructing the AI agent to generate narration voiceover from the full script in the project language, sync word-highlighted captions inside the bottom 22% safe zone, and mix subtle ambient background music ducked underneath the narration (~15-20% volume) with a smooth end fade-out.",
            )
        }
        putJsonArray("required") {
            add("title")
            add("stitchingNotes")
            add("audioAndCaptionSyncNotes")
            add("assemblyPromptNoAudio")
            add("assemblyPromptWithAudio")
        }
    }

    fun buildRefineFinalAssemblySchema(mode: FinalAssemblyMode): JsonObject = buildJsonObject {
        val targetField = when (mode) {
            FinalAssemblyMode.NO_AUDIO_MIX -> "assemblyPromptNoAudio"
            FinalAssemblyMode.WITH_AUDIO_MIX -> "assemblyPromptWithAudio"
        }
        val targetDescription = when (mode) {
            FinalAssemblyMode.NO_AUDIO_MIX -> {
                "Refined visual-only Final Assembly prompt preserving a clean bottom 22% safe zone and explicitly forbidding generated audio, voiceover, music, or baked-in captions."
            }
            FinalAssemblyMode.WITH_AUDIO_MIX -> {
                "Refined all-in-one AI agent Final Assembly prompt including full-script narration voiceover in the project language, word-highlighted bottom 22% captions, and subtle ambient BGM ducked at ~15-20% volume with a smooth end fade-out."
            }
        }
        put("type", "OBJECT")
        putJsonObject("properties") {
            putStringProp("title", "Final assembly step title.")
            putStringProp("stitchingNotes", "Sequence stitching and continuous background layer instructions.")
            putStringProp("audioAndCaptionSyncNotes", "Voiceover, ambient BGM ducking (~15-20% volume), smooth end fade-out, and bottom 22% caption sync notes.")
            putStringProp(targetField, targetDescription)
        }
        putJsonArray("required") {
            add("title")
            add("stitchingNotes")
            add("audioAndCaptionSyncNotes")
            add(targetField)
        }
    }

    fun buildPromptPackSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putStringProp("projectTitle", "Short catchy project title including duration and style.")
            put("designBible", buildDesignBibleSchema())
            putJsonObject("storyboard") {
                put("type", "ARRAY")
                put("description", "Ordered 6-8s storyboard scenes covering the full duration.")
                put("items", buildStoryboardSceneSchema())
            }
            putJsonObject("scenePrompts") {
                put("type", "ARRAY")
                put("description", "One detailed copyable animation prompt per storyboard scene.")
                put("items", buildScenePromptSchema())
            }
            put("finalAssembly", buildFinalAssemblySchema())
        }
        putJsonArray("required") {
            add("projectTitle")
            add("designBible")
            add("storyboard")
            add("scenePrompts")
            add("finalAssembly")
        }
    }

    fun buildRefineDesignBiblePrompt(project: Project, instruction: String): String = buildString {
        val bible = project.promptPack.designBible
        appendLine("Refine the Phase A Design Bible for project \"${project.title}\" (${project.durationSeconds}s, ${project.aspectRatio}, ${project.visualStyle}, ${project.language}).")
        appendLine("User refinement request: $instruction")
        appendLine()
        appendLine("Current Design Bible:")
        appendLine("- Summary: ${bible.summary}")
        appendLine("- Palette: ${bible.colorPaletteHex.joinToString(", ")}")
        appendLine("- Background: ${bible.backgroundRules}")
        appendLine("- Motion & Easing: ${bible.easingRules}")
        appendLine("- Safe Zone: ${bible.captionSafeZoneRule}")
        appendLine("- Typography: ${bible.typographyAndStyleNotes}")
        appendLine("- Prompt: ${bible.animationPrompt}")
        appendLine()
        appendLine("Return the updated Design Bible strictly matching the JSON schema while keeping the bottom 22% caption safe zone intact and preserving the existing prompt style unless asked otherwise.")
    }

    fun buildRefineScenePrompt(project: Project, scene: ScenePrompt, instruction: String): String = buildString {
        appendLine("Refine Scene ${scene.sceneNumber} (${scene.timeRange}) for project \"${project.title}\" (${project.aspectRatio}, ${project.visualStyle}, ${project.language}).")
        appendLine("Design Bible Palette: ${project.promptPack.designBible.colorPaletteHex.joinToString(", ")}")
        appendLine("Safe Zone Rule: ${project.promptPack.designBible.captionSafeZoneRule}")
        appendLine("User refinement request: $instruction")
        appendLine()
        appendLine("Current Scene ${scene.sceneNumber}:")
        appendLine("- Title: ${scene.title}")
        appendLine("- Transition In: ${scene.transitionIn}")
        appendLine("- Placement: ${scene.placement}")
        appendLine("- Motion Beats: ${scene.motionBeats.joinToString(" | ")}")
        appendLine("- Negative Constraints: ${scene.negativeConstraints.joinToString(" | ")}")
        appendLine("- Caption Sync: ${scene.captionSync}")
        appendLine("- Full Prompt: ${scene.fullAnimationPrompt}")
        appendLine()
        appendLine("Keep sceneNumber=${scene.sceneNumber} and timeRange=\"${scene.timeRange}\". Preserve the existing prompt style unless asked otherwise. Return the refined ScenePrompt strictly matching the JSON schema.")
    }

    fun buildRefineFinalAssemblyPrompt(
        project: Project,
        mode: FinalAssemblyMode,
        instruction: String,
    ): String = buildString {
        val assembly = project.promptPack.finalAssembly
        val activePrompt = assembly.promptFor(mode)
        appendLine("Refine the Final Assembly Prompt (${mode.label}) for project \"${project.title}\" (${project.durationSeconds}s, ${project.aspectRatio}, ${project.visualStyle}, ${project.language}).")
        appendLine("Total Scenes: ${project.promptPack.scenePrompts.size}")
        appendLine("Selected Mode: ${mode.label}")
        appendLine("User refinement request: $instruction")
        appendLine()
        appendLine("Current Final Assembly (${mode.label}):")
        appendLine("- Title: ${assembly.title}")
        appendLine("- Stitching: ${assembly.stitchingNotes}")
        appendLine("- Audio & Caption Sync: ${assembly.audioAndCaptionSyncNotes}")
        appendLine("- Current ${mode.label} Prompt: $activePrompt")
        appendLine()
        when (mode) {
            FinalAssemblyMode.NO_AUDIO_MIX -> {
                appendLine("Keep this prompt strictly visual-only: preserve a completely clean bottom 22% caption safe zone and explicitly instruct the target AI NOT to generate audio, voiceover, music, or baked-in text captions.")
            }
            FinalAssemblyMode.WITH_AUDIO_MIX -> {
                appendLine("Keep this prompt all-in-one: include full-script narration voiceover in ${project.language}, word-highlighted captions synced cleanly inside the bottom 22% safe zone, and subtle ambient background music ducked underneath the narration (~15-20% volume) with a smooth end fade-out.")
            }
        }
        appendLine("Return the refined JSON strictly matching the schema.")
    }

    private fun kotlinx.serialization.json.JsonObjectBuilder.putStringProp(
        name: String,
        description: String,
    ) {
        putJsonObject(name) {
            put("type", "STRING")
            put("description", description)
        }
    }

    private fun kotlinx.serialization.json.JsonObjectBuilder.putIntegerProp(
        name: String,
        description: String,
    ) {
        putJsonObject(name) {
            put("type", "INTEGER")
            put("description", description)
        }
    }

    private fun kotlinx.serialization.json.JsonObjectBuilder.putStringArrayProp(
        name: String,
        description: String,
    ) {
        putJsonObject(name) {
            put("type", "ARRAY")
            put("description", description)
            putJsonObject("items") {
                put("type", "STRING")
            }
        }
    }
}
