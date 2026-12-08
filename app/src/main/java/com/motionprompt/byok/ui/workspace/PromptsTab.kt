package com.motionprompt.byok.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motionprompt.byok.domain.model.DesignBible
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.FinalAssemblyPrompt
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.PromptStepIds
import com.motionprompt.byok.domain.model.RefineTarget
import com.motionprompt.byok.domain.model.ScenePrompt
import com.motionprompt.byok.domain.model.StyleBible
import com.motionprompt.byok.ui.components.ProjectUsageFooterPill
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.AccentCyanContainer
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.AccentVioletContainer
import com.motionprompt.byok.ui.theme.BorderSubtle
import com.motionprompt.byok.ui.theme.ObsidianBackground
import com.motionprompt.byok.ui.theme.PromptCodeTextStyle
import com.motionprompt.byok.ui.theme.SuccessEmerald
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.SurfaceElevated
import com.motionprompt.byok.ui.theme.TextMuted
import com.motionprompt.byok.ui.theme.TextPrimary
import com.motionprompt.byok.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PromptsTab(
    project: Project,
    projectUsage: ProjectUsageSummary? = null,
    showUsdCost: Boolean = false,
    selectedAssemblyMode: FinalAssemblyMode = FinalAssemblyMode.NO_AUDIO_MIX,
    revertableSceneNumbers: Set<Int> = emptySet(),
    onSelectAssemblyMode: (FinalAssemblyMode) -> Unit = {},
    onUsageClick: (() -> Unit)? = null,
    onCopyPrompt: (label: String, text: String) -> Unit,
    onCopyAllVisualPrompts: () -> Unit = {},
    onCopyScriptOnly: () -> Unit = {},
    onRePolishInGeminiApp: () -> Unit = {},
    onToggleDone: (stepId: String) -> Unit,
    onRefineClick: (target: RefineTarget, cardTitle: String) -> Unit,
    onPolishSceneClick: (sceneNumber: Int, title: String) -> Unit = { _, _ -> },
    onRevertSceneClick: (sceneNumber: Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val pack = project.promptPack

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "quick_utilities") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AssistChip(
                    onClick = onCopyAllVisualPrompts,
                    label = { Text("Copy All Visual Prompts") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
                AssistChip(
                    onClick = onCopyScriptOnly,
                    label = { Text("Copy Script Only") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
                AssistChip(
                    onClick = onRePolishInGeminiApp,
                    label = { Text("Re-Polish in Gemini App") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }
        }

        pack.styleBible?.let { styleBible ->
            if (
                styleBible.themeName.isNotBlank() ||
                styleBible.colorPalette.isNotEmpty() ||
                styleBible.lighting.isNotBlank() ||
                styleBible.cameraRules.isNotBlank() ||
                styleBible.visualAnchors.isNotEmpty()
            ) {
                item(key = "style_bible_collapsible") {
                    CollapsibleStyleBibleBlock(styleBible = styleBible)
                }
            }
        }

        item(key = PromptStepIds.DESIGN_BIBLE) {
            DesignBibleCard(
                designBible = pack.designBible,
                isDone = project.completedStepIds.contains(PromptStepIds.DESIGN_BIBLE),
                onCopy = { onCopyPrompt("Design Bible prompt", pack.designBible.animationPrompt) },
                onToggleDone = { onToggleDone(PromptStepIds.DESIGN_BIBLE) },
                onRefine = {
                    onRefineClick(RefineTarget.DesignBibleTarget, "Phase A · Design Bible")
                },
            )
        }

        items(
            items = pack.scenePrompts,
            key = { PromptStepIds.scene(it.sceneNumber) },
        ) { scene ->
            val stepId = PromptStepIds.scene(scene.sceneNumber)
            ScenePromptCard(
                scene = scene,
                isDone = project.completedStepIds.contains(stepId),
                canRevert = scene.sceneNumber in revertableSceneNumbers,
                onCopy = {
                    onCopyPrompt("Scene ${scene.sceneNumber} prompt", scene.fullAnimationPrompt)
                },
                onToggleDone = { onToggleDone(stepId) },
                onPolish = { onPolishSceneClick(scene.sceneNumber, scene.title) },
                onRevert = { onRevertSceneClick(scene.sceneNumber) },
            )
        }

        item(key = PromptStepIds.FINAL_ASSEMBLY) {
            FinalAssemblyCard(
                assembly = pack.finalAssembly,
                selectedMode = selectedAssemblyMode,
                onSelectMode = onSelectAssemblyMode,
                isDone = project.completedStepIds.contains(PromptStepIds.FINAL_ASSEMBLY),
                onCopy = {
                    val activePrompt = pack.finalAssembly.promptFor(selectedAssemblyMode)
                    onCopyPrompt(
                        "Final Assembly (${selectedAssemblyMode.label}) prompt",
                        activePrompt,
                    )
                },
                onToggleDone = { onToggleDone(PromptStepIds.FINAL_ASSEMBLY) },
                onRefine = {
                    onRefineClick(
                        RefineTarget.FinalAssemblyTarget(selectedAssemblyMode),
                        "Final Assembly · ${selectedAssemblyMode.label}",
                    )
                },
            )
        }

        if (!project.isSample && projectUsage != null && projectUsage.totalTokens > 0L) {
            item(key = "project_usage_footer") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ProjectUsageFooterPill(
                        usage = projectUsage,
                        showUsdCost = showUsdCost,
                        onClick = onUsageClick,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesignBibleCard(
    designBible: DesignBible,
    isDone: Boolean,
    onCopy: () -> Unit,
    onToggleDone: () -> Unit,
    onRefine: () -> Unit,
) {
    PromptCardContainer(
        badgeText = "PHASE A · DESIGN BIBLE",
        badgeColor = AccentCyan,
        badgeContainer = AccentCyanContainer,
        title = "Visual System & Safe-Zone Rules",
        isDone = isDone,
        onToggleDone = onToggleDone,
    ) {
        Text(
            text = designBible.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        if (designBible.colorPaletteHex.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                designBible.colorPaletteHex.forEach { hex ->
                    ColorHexSwatch(hex = hex)
                }
            }
        }

        DetailBlock(label = "Background Rules", value = designBible.backgroundRules)
        DetailBlock(label = "Motion & Easing", value = designBible.easingRules)
        DetailBlock(label = "Bottom 22% Caption Safe Zone", value = designBible.captionSafeZoneRule)
        DetailBlock(label = "Typography & Style", value = designBible.typographyAndStyleNotes)

        CopyablePromptBox(promptText = designBible.animationPrompt)

        PromptActionRow(
            onCopy = onCopy,
            onRefine = onRefine,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollapsibleStyleBibleBlock(
    styleBible: StyleBible,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "STYLE BIBLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentCyan,
                    )
                    Text(
                        text = styleBible.themeName.ifBlank { "Visual Continuity Rules" },
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse Style Bible" else "Expand Style Bible",
                    tint = TextSecondary,
                )
            }

            if (expanded) {
                HorizontalDivider(color = BorderSubtle.copy(alpha = 0.7f))
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (styleBible.colorPalette.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            styleBible.colorPalette.forEach { hex ->
                                ColorHexSwatch(hex = hex)
                            }
                        }
                    }
                    if (styleBible.lighting.isNotBlank()) {
                        DetailBlock(label = "Lighting", value = styleBible.lighting)
                    }
                    if (styleBible.cameraRules.isNotBlank()) {
                        DetailBlock(label = "Camera Rules", value = styleBible.cameraRules)
                    }
                    if (styleBible.visualAnchors.isNotEmpty()) {
                        DetailBlock(
                            label = "Visual Anchors",
                            value = styleBible.visualAnchors.joinToString(" · "),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScenePromptCard(
    scene: ScenePrompt,
    isDone: Boolean,
    canRevert: Boolean,
    onCopy: () -> Unit,
    onToggleDone: () -> Unit,
    onPolish: () -> Unit,
    onRevert: () -> Unit,
) {
    PromptCardContainer(
        badgeText = "SCENE ${scene.sceneNumber} · ${scene.timeRange}",
        badgeColor = AccentViolet,
        badgeContainer = AccentVioletContainer,
        title = scene.title,
        isDone = isDone,
        onToggleDone = onToggleDone,
        headerExtra = if (scene.narrativeRole.isNotBlank()) {
            {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AccentCyanContainer,
                ) {
                    Text(
                        text = scene.narrativeRole.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        } else {
            null
        },
    ) {
        if (scene.cameraMovement.isNotBlank()) {
            DetailBlock(label = "Camera Movement", value = scene.cameraMovement)
        }
        if (scene.transitionIn.isNotBlank()) {
            DetailBlock(label = "Transition In", value = scene.transitionIn)
        }
        if (scene.transitionCue.isNotBlank()) {
            DetailBlock(label = "Transition Cue", value = scene.transitionCue)
        }
        if (scene.placement.isNotBlank()) {
            DetailBlock(label = "Canvas Placement", value = scene.placement)
        }

        if (scene.motionBeats.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Second-by-Second Motion Beats",
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentCyan,
                )
                scene.motionBeats.forEach { beat ->
                    Text(
                        text = "• $beat",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        if (scene.audioSfxCue.isNotBlank()) {
            DetailBlock(label = "Audio / SFX Cue", value = scene.audioSfxCue)
        }

        if (scene.avoidCue.isNotBlank()) {
            DetailBlock(label = "Avoid Cue", value = scene.avoidCue)
        }

        if (scene.negativeConstraints.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Negative Constraints",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                )
                scene.negativeConstraints.forEach { constraint ->
                    Text(
                        text = "• $constraint",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        if (scene.captionSync.isNotBlank()) {
            DetailBlock(label = "Caption Sync", value = scene.captionSync)
        }

        CopyablePromptBox(promptText = scene.fullAnimationPrompt)

        PromptActionRow(
            onCopy = onCopy,
            onRefine = onPolish,
            secondaryLabel = "Polish",
            secondaryIcon = Icons.Rounded.AutoFixHigh,
            canRevert = canRevert,
            onRevert = onRevert,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinalAssemblyCard(
    assembly: FinalAssemblyPrompt,
    selectedMode: FinalAssemblyMode,
    onSelectMode: (FinalAssemblyMode) -> Unit,
    isDone: Boolean,
    onCopy: () -> Unit,
    onToggleDone: () -> Unit,
    onRefine: () -> Unit,
) {
    val activePrompt = assembly.promptFor(selectedMode)
    val promptHeaderLabel = when (selectedMode) {
        FinalAssemblyMode.NO_AUDIO_MIX -> "FINAL ASSEMBLY · NO AUDIO MIX"
        FinalAssemblyMode.WITH_AUDIO_MIX -> "FINAL ASSEMBLY · WITH AUDIO MIX"
    }

    PromptCardContainer(
        badgeText = "FINAL ASSEMBLY · MASTER STITCH",
        badgeColor = SuccessEmerald,
        badgeContainer = SurfaceElevated,
        title = assembly.title,
        isDone = isDone,
        onToggleDone = onToggleDone,
        headerExtra = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val modes = FinalAssemblyMode.entries
                    modes.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = selectedMode == mode,
                            onClick = { onSelectMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = modes.size,
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = AccentVioletContainer,
                                activeContentColor = TextPrimary,
                                activeBorderColor = AccentViolet,
                                inactiveContainerColor = SurfaceElevated,
                                inactiveContentColor = TextSecondary,
                                inactiveBorderColor = BorderSubtle,
                            ),
                            label = {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }
                Text(
                    text = selectedMode.helperHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        },
    ) {
        DetailBlock(label = "Sequence Stitching", value = assembly.stitchingNotes)
        if (selectedMode == FinalAssemblyMode.WITH_AUDIO_MIX) {
            DetailBlock(label = "Audio & Caption Sync", value = assembly.audioAndCaptionSyncNotes)
        }

        CopyablePromptBox(
            promptText = activePrompt,
            headerLabel = promptHeaderLabel,
        )

        PromptActionRow(
            onCopy = onCopy,
            onRefine = onRefine,
            resetKey = selectedMode,
        )
    }
}

@Composable
private fun PromptCardContainer(
    badgeText: String,
    badgeColor: Color,
    badgeContainer: Color,
    title: String,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    headerExtra: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val borderColor = if (isDone) SuccessEmerald.copy(alpha = 0.55f) else BorderSubtle

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeContainer,
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isDone) "Done" else "Mark done",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDone) SuccessEmerald else TextMuted,
                    )
                    Checkbox(
                        checked = isDone,
                        onCheckedChange = { onToggleDone() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = SuccessEmerald,
                            checkmarkColor = ObsidianBackground,
                        ),
                    )
                }
            }

            if (headerExtra != null) {
                headerExtra()
            }

            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.7f))

            content()
        }
    }
}

@Composable
private fun ColorHexSwatch(hex: String) {
    val parsedColor = remember(hex) {
        runCatching {
            val normalized = if (hex.startsWith("#")) hex else "#$hex"
            Color(android.graphics.Color.parseColor(normalized))
        }.getOrNull()
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (parsedColor != null) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(parsedColor),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = hex,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun DetailBlock(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun CopyablePromptBox(
    promptText: String,
    headerLabel: String = "ANIMATION PROMPT",
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianBackground,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = headerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = AccentViolet,
            )
            Text(
                text = promptText.trim(),
                style = PromptCodeTextStyle,
            )
        }
    }
}

@Composable
private fun PromptActionRow(
    onCopy: () -> Unit,
    onRefine: () -> Unit,
    secondaryLabel: String = "Refine",
    secondaryIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.AutoAwesome,
    canRevert: Boolean = false,
    onRevert: (() -> Unit)? = null,
    resetKey: Any? = null,
) {
    var copiedRecently by remember(resetKey) { mutableStateOf(false) }

    LaunchedEffect(copiedRecently) {
        if (copiedRecently) {
            delay(1_800)
            copiedRecently = false
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = {
                copiedRecently = true
                onCopy()
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = if (copiedRecently) {
                ButtonDefaults.buttonColors(
                    containerColor = SuccessEmerald,
                    contentColor = ObsidianBackground,
                )
            } else {
                ButtonDefaults.buttonColors(
                    containerColor = AccentViolet,
                    contentColor = Color.White,
                )
            },
        ) {
            Icon(
                imageVector = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(if (copiedRecently) "Copied!" else "Copy Prompt")
        }

        OutlinedButton(
            onClick = onRefine,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderSubtle),
        ) {
            Icon(
                imageVector = secondaryIcon,
                contentDescription = null,
                tint = AccentCyan,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(secondaryLabel)
        }

        if (canRevert && onRevert != null) {
            OutlinedButton(
                onClick = onRevert,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Undo,
                    contentDescription = "Revert",
                    tint = AccentCyan,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
