package com.motionprompt.byok.domain.director

import com.motionprompt.byok.domain.model.DesignBible
import com.motionprompt.byok.domain.model.FinalAssemblyPrompt
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.ScenePrompt
import com.motionprompt.byok.domain.model.StoryboardScene
import com.motionprompt.byok.domain.model.StyleBible
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

sealed interface ImportParseResult {
    data class Success(val promptPack: PromptPack) : ImportParseResult
    data class Failure(val errorMessage: String) : ImportParseResult
}

@Serializable
private data class AlternateStoryboardEnvelope(
    val projectTitle: String = "",
    val title: String = "",
    @SerialName("style_bible")
    val styleBible: StyleBible? = null,
    val scenes: List<AlternateSceneItem> = emptyList(),
)

@Serializable
private data class AlternateSceneItem(
    val sceneNumber: Int = 0,
    val startTime: String = "",
    val endTime: String = "",
    val timeRange: String = "",
    val title: String = "",
    @SerialName("narrative_role")
    val narrativeRole: String = "",
    val voiceoverLine: String = "",
    val narration: String = "",
    val visualBeat: String = "",
    @SerialName("visual_prompt")
    val visualPrompt: String = "",
    val fullAnimationPrompt: String = "",
    @SerialName("camera_movement")
    val cameraMovement: String = "",
    @SerialName("transition_cue")
    val transitionCue: String = "",
    @SerialName("audio_sfx_cue")
    val audioSfxCue: String = "",
    @SerialName("avoid_cue")
    val avoidCue: String = "",
)

object StoryboardJsonImporter {

    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val fencedJsonRegex = Regex(
        pattern = "```(?:json)?\\s*([\\s\\S]*?)\\s*```",
        options = setOf(RegexOption.IGNORE_CASE),
    )

    private val trailingCommaRegex = Regex(",\\s*([}\\]])")

    fun looksLikeStoryboardJson(text: String?): Boolean {
        if (text.isNullOrBlank()) return false
        val hasBrace = text.contains("{")
        val lower = text.lowercase()
        val hasScenesKey = lower.contains("scenes") ||
            lower.contains("sceneprompts") ||
            lower.contains("storyboard")
        return hasBrace && hasScenesKey
    }

    fun buildFixItPrompt(errorMessage: String): String =
        "Your previous JSON had a syntax/schema error ($errorMessage). Return ONLY the fixed, valid JSON inside a single fenced json code block with all required fields and no trailing commas."

    fun parse(rawInput: String): ImportParseResult {
        val cleaned = extractAndCleanJson(rawInput)
            ?: return ImportParseResult.Failure("No JSON object found. Paste output containing a valid {...} block.")

        val primaryResult = runCatching {
            lenientJson.decodeFromString<PromptPack>(cleaned)
        }

        val pack = primaryResult.getOrNull()?.let { normalizePromptPack(it) }
        if (pack != null && (pack.scenePrompts.isNotEmpty() || pack.storyboard.isNotEmpty())) {
            return ImportParseResult.Success(pack)
        }

        // Fallback: handle simplified { "title", "style_bible", "scenes": [...] } format cleanly
        val fallbackResult = runCatching {
            lenientJson.decodeFromString<AlternateStoryboardEnvelope>(cleaned)
        }
        val alt = fallbackResult.getOrNull()
        if (alt != null && alt.scenes.isNotEmpty()) {
            return ImportParseResult.Success(convertAlternateToPromptPack(alt))
        }

        val errorDetail = primaryResult.exceptionOrNull()?.message
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            ?.take(220)
            ?: "Parsed JSON contains no scenes (storyboard / scenePrompts / scenes is empty)."

        return ImportParseResult.Failure(errorDetail)
    }

    internal fun extractAndCleanJson(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        val fencedMatch = fencedJsonRegex.find(trimmed)
        val extracted = if (fencedMatch != null) {
            fencedMatch.groupValues[1].trim()
        } else {
            val firstBrace = trimmed.indexOf('{')
            val lastBrace = trimmed.lastIndexOf('}')
            if (firstBrace < 0 || lastBrace <= firstBrace) return null
            trimmed.substring(firstBrace, lastBrace + 1).trim()
        }

        return trailingCommaRegex.replace(extracted, "$1")
    }

    private fun normalizePromptPack(raw: PromptPack): PromptPack {
        val normalizedStoryboard = if (raw.storyboard.isNotEmpty()) {
            raw.storyboard.mapIndexed { idx, s ->
                val num = if (s.sceneNumber > 0) s.sceneNumber else idx + 1
                s.copy(
                    sceneNumber = num,
                    title = s.title.ifBlank { "Scene $num" },
                )
            }
        } else {
            raw.scenePrompts.mapIndexed { idx, sp ->
                val num = if (sp.sceneNumber > 0) sp.sceneNumber else idx + 1
                val parts = sp.timeRange.split("-").map { it.trim() }
                StoryboardScene(
                    sceneNumber = num,
                    startTime = parts.getOrNull(0).orEmpty().ifBlank { "0:00" },
                    endTime = parts.getOrNull(1).orEmpty().ifBlank { "0:07" },
                    title = sp.title.ifBlank { "Scene $num" },
                    voiceoverLine = sp.captionSync.ifBlank { sp.title },
                    visualBeat = sp.fullAnimationPrompt.take(180),
                    narrativeRole = sp.narrativeRole,
                    cameraMovement = sp.cameraMovement,
                    transitionCue = sp.transitionCue,
                    audioSfxCue = sp.audioSfxCue,
                    avoidCue = sp.avoidCue,
                )
            }
        }

        val normalizedScenePrompts = if (raw.scenePrompts.isNotEmpty()) {
            raw.scenePrompts.mapIndexed { idx, sp ->
                val num = if (sp.sceneNumber > 0) sp.sceneNumber else idx + 1
                val sbMatch = normalizedStoryboard.firstOrNull { it.sceneNumber == num }
                sp.copy(
                    sceneNumber = num,
                    title = sp.title.ifBlank { sbMatch?.title ?: "Scene $num" },
                    timeRange = sp.timeRange.ifBlank {
                        sbMatch?.let { "${it.startTime} - ${it.endTime}" }.orEmpty()
                    },
                    narrativeRole = sp.narrativeRole.ifBlank { sbMatch?.narrativeRole.orEmpty() },
                    cameraMovement = sp.cameraMovement.ifBlank { sbMatch?.cameraMovement.orEmpty() },
                    transitionCue = sp.transitionCue.ifBlank { sbMatch?.transitionCue.orEmpty() },
                    audioSfxCue = sp.audioSfxCue.ifBlank { sbMatch?.audioSfxCue.orEmpty() },
                    avoidCue = sp.avoidCue.ifBlank { sbMatch?.avoidCue.orEmpty() },
                )
            }
        } else {
            normalizedStoryboard.map { sb ->
                ScenePrompt(
                    sceneNumber = sb.sceneNumber,
                    title = sb.title,
                    timeRange = "${sb.startTime} - ${sb.endTime}",
                    transitionIn = sb.transitionCue.ifBlank { "Smooth visual transition" },
                    placement = "Keep primary subject centered above bottom 22% caption safe zone.",
                    motionBeats = listOf(sb.visualBeat.ifBlank { sb.title }),
                    negativeConstraints = listOfNotNull(sb.avoidCue.takeIf { it.isNotBlank() }),
                    captionSync = sb.voiceoverLine,
                    fullAnimationPrompt = sb.visualBeat.ifBlank { sb.title },
                    narrativeRole = sb.narrativeRole,
                    cameraMovement = sb.cameraMovement,
                    transitionCue = sb.transitionCue,
                    audioSfxCue = sb.audioSfxCue,
                    avoidCue = sb.avoidCue,
                )
            }
        }

        val styleBible = raw.styleBible
        val designBible = if (raw.designBible.summary.isBlank() && styleBible != null) {
            DesignBible(
                summary = styleBible.themeName,
                colorPaletteHex = styleBible.colorPalette,
                backgroundRules = styleBible.lighting,
                easingRules = styleBible.cameraRules,
                captionSafeZoneRule = "Keep bottom 22% clear for captions.",
                typographyAndStyleNotes = styleBible.visualAnchors.joinToString(" · "),
                animationPrompt = buildString {
                    appendLine("Theme: ${styleBible.themeName}")
                    if (styleBible.colorPalette.isNotEmpty()) {
                        appendLine("Palette: ${styleBible.colorPalette.joinToString(", ")}")
                    }
                    if (styleBible.lighting.isNotBlank()) appendLine("Lighting: ${styleBible.lighting}")
                    if (styleBible.cameraRules.isNotBlank()) appendLine("Camera: ${styleBible.cameraRules}")
                    if (styleBible.visualAnchors.isNotEmpty()) {
                        appendLine("Visual Anchors: ${styleBible.visualAnchors.joinToString(", ")}")
                    }
                }.trim(),
            )
        } else {
            raw.designBible
        }

        val finalAssembly = if (raw.finalAssembly.title.isBlank()) {
            FinalAssemblyPrompt(
                title = "Master Sequence Assembly",
                stitchingNotes = "Stitch scenes 1-${normalizedScenePrompts.size} seamlessly following style_bible continuity.",
                audioAndCaptionSyncNotes = "Sync narration voiceover with captions in the bottom 22% safe zone.",
                assemblyPromptNoAudio = "Combine scenes 1-${normalizedScenePrompts.size} seamlessly without audio or baked-in captions.",
                assemblyPromptWithAudio = "Combine scenes 1-${normalizedScenePrompts.size} with narration voiceover, synced bottom captions, and subtle ambient BGM.",
            )
        } else {
            raw.finalAssembly
        }

        return raw.copy(
            projectTitle = raw.projectTitle.ifBlank { styleBible?.themeName ?: "Imported Storyboard" },
            designBible = designBible,
            storyboard = normalizedStoryboard,
            scenePrompts = normalizedScenePrompts,
            finalAssembly = finalAssembly,
        )
    }

    private fun convertAlternateToPromptPack(alt: AlternateStoryboardEnvelope): PromptPack {
        val sbList = alt.scenes.mapIndexed { idx, item ->
            val num = if (item.sceneNumber > 0) item.sceneNumber else idx + 1
            val start = item.startTime.ifBlank { "0:${(idx * 7).toString().padStart(2, '0')}" }
            val end = item.endTime.ifBlank { "0:${((idx + 1) * 7).toString().padStart(2, '0')}" }
            StoryboardScene(
                sceneNumber = num,
                startTime = start,
                endTime = end,
                title = item.title.ifBlank { "Scene $num" },
                voiceoverLine = item.voiceoverLine.ifBlank { item.narration },
                visualBeat = item.visualBeat.ifBlank { item.visualPrompt.ifBlank { item.fullAnimationPrompt } },
                narrativeRole = item.narrativeRole,
                cameraMovement = item.cameraMovement,
                transitionCue = item.transitionCue,
                audioSfxCue = item.audioSfxCue,
                avoidCue = item.avoidCue,
            )
        }
        val spList = alt.scenes.mapIndexed { idx, item ->
            val num = if (item.sceneNumber > 0) item.sceneNumber else idx + 1
            val sb = sbList[idx]
            val promptText = item.fullAnimationPrompt.ifBlank { item.visualPrompt.ifBlank { item.visualBeat } }
            ScenePrompt(
                sceneNumber = num,
                title = sb.title,
                timeRange = item.timeRange.ifBlank { "${sb.startTime} - ${sb.endTime}" },
                transitionIn = item.transitionCue.ifBlank { "Continuous transition" },
                placement = "Centered focal composition above bottom 22% safe zone",
                motionBeats = listOfNotNull(promptText.takeIf { it.isNotBlank() }),
                negativeConstraints = listOfNotNull(item.avoidCue.takeIf { it.isNotBlank() }),
                captionSync = sb.voiceoverLine,
                fullAnimationPrompt = promptText,
                narrativeRole = item.narrativeRole,
                cameraMovement = item.cameraMovement,
                transitionCue = item.transitionCue,
                audioSfxCue = item.audioSfxCue,
                avoidCue = item.avoidCue,
            )
        }
        return normalizePromptPack(
            PromptPack(
                projectTitle = alt.projectTitle.ifBlank { alt.title.ifBlank { "Imported Storyboard" } },
                styleBible = alt.styleBible,
                storyboard = sbList,
                scenePrompts = spList,
            )
        )
    }
}
