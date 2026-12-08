package com.motionprompt.byok.data.remote

import com.motionprompt.byok.domain.director.PromptDirectorEngine
import com.motionprompt.byok.domain.director.toDirectorParams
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

    fun buildSystemInstruction(): String = PromptDirectorEngine.buildSystemInstruction()

    fun buildGenerationUserPrompt(request: CreateProjectRequest): String =
        PromptDirectorEngine.buildCreativeBrief(request.toDirectorParams())

    fun buildEnhanceIdeaSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putStringProp(
                "enhanced_topic",
                "Tight 2-3 sentence production-ready video concept with a clear 3-second visual hook and concrete visual metaphor.",
            )
        }
        putJsonArray("required") {
            add("enhanced_topic")
        }
    }

    fun buildStyleBibleSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putStringProp("theme_name", "Cohesive visual theme name derived from the topic and style.")
            putStringArrayProp("color_palette", "5 to 6 valid 6-digit hex color codes (e.g. #0B1026).")
            putStringProp("lighting", "Consistent key, fill, rim lighting, and atmospheric rules.")
            putStringProp("camera_rules", "Consistent lens feel, framing axis, and camera movement rules.")
            putStringArrayProp("visual_anchors", "2 to 4 recurring visual objects, textures, or motifs that lock continuity across every scene.")
        }
        putJsonArray("required") {
            add("theme_name")
            add("color_palette")
            add("lighting")
            add("camera_rules")
            add("visual_anchors")
        }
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
            putStringProp("narrative_role", "One of: hook, setup, metaphor, escalation, payoff.")
            putStringProp("voiceoverLine", "Spoken voiceover line for this 6-8s scene.")
            putStringProp("visualBeat", "Summary of the key on-screen visual beat.")
            putStringProp("camera_movement", "Concrete camera trajectory and lens movement.")
            putStringProp("transition_cue", "Seamless visual transition cue into the next scene.")
            putStringProp("audio_sfx_cue", "Subtle sound design / SFX cue supporting the visual beat.")
            putStringProp("avoid_cue", "Specific visual pitfalls or clichés to avoid in this scene.")
        }
        putJsonArray("required") {
            add("sceneNumber")
            add("startTime")
            add("endTime")
            add("title")
            add("narrative_role")
            add("voiceoverLine")
            add("visualBeat")
            add("camera_movement")
            add("transition_cue")
            add("audio_sfx_cue")
            add("avoid_cue")
        }
    }

    fun buildScenePromptSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putIntegerProp("sceneNumber", "1-based scene index matching storyboard.")
            putStringProp("title", "Scene title.")
            putStringProp("timeRange", "Timestamp range like 0:00 - 0:07.")
            putStringProp("narrative_role", "One of: hook, setup, metaphor, escalation, payoff.")
            putStringProp("transitionIn", "Seamless transition from previous scene or opening.")
            putStringProp("transition_cue", "Seamless outgoing visual transition cue.")
            putStringProp("camera_movement", "Concrete camera trajectory, speed, and framing motion.")
            putStringProp("placement", "Exact canvas placement keeping bottom 22% caption zone clear.")
            putStringArrayProp("motionBeats", "3 to 5 second-by-second motion beats (e.g. 0.0s-3.0s: ...).")
            putStringArrayProp("negativeConstraints", "2 to 4 explicit negative constraints to avoid artifacts.")
            putStringProp("audio_sfx_cue", "Targeted sound effect or ambient audio cue.")
            putStringProp("avoid_cue", "Concise negative/avoid directive for the visual generator.")
            putStringProp("captionSync", "Exact caption highlight timing synced to voiceover beats.")
            putStringProp("fullAnimationPrompt", "Complete copy-ready visual/animation prompt combining subject, motion beats, camera movement, lighting, and negative constraints.")
        }
        putJsonArray("required") {
            add("sceneNumber")
            add("title")
            add("timeRange")
            add("narrative_role")
            add("transitionIn")
            add("transition_cue")
            add("camera_movement")
            add("placement")
            add("motionBeats")
            add("negativeConstraints")
            add("audio_sfx_cue")
            add("avoid_cue")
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
            put("style_bible", buildStyleBibleSchema())
            put("designBible", buildDesignBibleSchema())
            putJsonObject("storyboard") {
                put("type", "ARRAY")
                put("description", "Ordered 6-8s storyboard scenes covering the full duration.")
                put("items", buildStoryboardSceneSchema())
            }
            putJsonObject("scenePrompts") {
                put("type", "ARRAY")
                put("description", "One detailed copyable visual/animation prompt per storyboard scene.")
                put("items", buildScenePromptSchema())
            }
            put("finalAssembly", buildFinalAssemblySchema())
        }
        putJsonArray("required") {
            add("projectTitle")
            add("style_bible")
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
