package com.motionprompt.byok.domain.formatter

import com.motionprompt.byok.domain.model.Project
import javax.inject.Inject

class MarkdownExporter @Inject constructor() {

    fun export(project: Project): String = buildString {
        val pack = project.promptPack
        appendLine("# ${project.title}")
        appendLine()
        appendLine("- **Topic:** ${project.topic}")
        appendLine("- **Duration:** ${project.durationSeconds}s | **Aspect Ratio:** ${project.aspectRatio}")
        appendLine("- **Visual Style:** ${project.visualStyle} | **Language:** ${project.language}")
        appendLine("- **Model:** `${project.modelUsed}`")
        appendLine()
        appendLine("---")
        appendLine()
        appendLine("## Phase A · Design Bible")
        appendLine()
        appendLine(pack.designBible.summary)
        appendLine()
        appendLine("- **Color Palette:** ${pack.designBible.colorPaletteHex.joinToString(", ") { "`$it`" }}")
        appendLine("- **Background Rules:** ${pack.designBible.backgroundRules}")
        appendLine("- **Easing:** ${pack.designBible.easingRules}")
        appendLine("- **Caption Safe Zone:** ${pack.designBible.captionSafeZoneRule}")
        appendLine("- **Typography & Style:** ${pack.designBible.typographyAndStyleNotes}")
        appendLine()
        appendLine("### Copyable Design Bible Prompt (Muse AI / Remotion)")
        appendLine("```text")
        appendLine(pack.designBible.museAiPrompt.trim())
        appendLine("```")
        appendLine()
        appendLine("---")
        appendLine()
        appendLine("## Storyboard & Voiceover Script")
        appendLine()
        pack.storyboard.forEach { scene ->
            appendLine("### Scene ${scene.sceneNumber} (${scene.startTime} - ${scene.endTime}) · ${scene.title}")
            appendLine("- **Voiceover:** \"${scene.voiceoverLine}\"")
            appendLine("- **Visual Beat:** ${scene.visualBeat}")
            appendLine()
        }
        appendLine("---")
        appendLine()
        appendLine("## Scene Prompts (Muse AI / Remotion)")
        appendLine()
        pack.scenePrompts.forEach { scene ->
            appendLine("### Scene ${scene.sceneNumber} · ${scene.title} (${scene.timeRange})")
            appendLine("- **Transition In:** ${scene.transitionIn}")
            appendLine("- **Placement:** ${scene.placement}")
            appendLine("- **Caption Sync:** ${scene.captionSync}")
            appendLine("- **Motion Beats:**")
            scene.motionBeats.forEach { beat ->
                appendLine("  - $beat")
            }
            appendLine("- **Negative Constraints:**")
            scene.negativeConstraints.forEach { constraint ->
                appendLine("  - $constraint")
            }
            appendLine()
            appendLine("```text")
            appendLine(scene.fullMuseAiPrompt.trim())
            appendLine("```")
            appendLine()
        }
        appendLine("---")
        appendLine()
        appendLine("## Final Assembly Prompt")
        appendLine()
        appendLine("### ${pack.finalAssembly.title}")
        appendLine("- **Stitching:** ${pack.finalAssembly.stitchingNotes}")
        appendLine("- **Audio & Caption Sync:** ${pack.finalAssembly.audioAndCaptionSyncNotes}")
        appendLine()
        appendLine("```text")
        appendLine(pack.finalAssembly.fullAssemblyPrompt.trim())
        appendLine("```")
    }
}
