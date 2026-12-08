package com.motionprompt.byok.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.StoryboardScene
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.AccentCyanContainer
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.BorderSubtle
import com.motionprompt.byok.ui.theme.ObsidianBackground
import com.motionprompt.byok.ui.theme.SuccessEmerald
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.TextMuted
import com.motionprompt.byok.ui.theme.TextPrimary
import com.motionprompt.byok.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun StoryboardScriptTab(
    project: Project,
    onCopyScript: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val storyboard = project.promptPack.storyboard
    val fullScript = project.fullVoiceoverScript

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "full_script_card") {
            FullVoiceoverScriptCard(
                script = fullScript,
                durationSeconds = project.durationSeconds,
                language = project.language,
                onCopyScript = { onCopyScript(fullScript) },
            )
        }

        item(key = "timeline_header") {
            Text(
                text = "Scene Timeline (${storyboard.size} beats · 6-8s each)",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        itemsIndexed(
            items = storyboard,
            key = { _, scene -> "timeline_${scene.sceneNumber}" },
        ) { index, scene ->
            TimelineSceneRow(
                scene = scene,
                isLast = index == storyboard.lastIndex,
            )
        }
    }
}

@Composable
private fun FullVoiceoverScriptCard(
    script: String,
    durationSeconds: Int,
    language: String,
    onCopyScript: () -> Unit,
) {
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1_800)
            copied = false
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Full Voiceover Script",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${durationSeconds}s · $language · Ready for TTS or recording",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianBackground,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = script,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(12.dp),
                )
            }

            Button(
                onClick = {
                    copied = true
                    onCopyScript()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = if (copied) {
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
                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(if (copied) "Script Copied!" else "Copy Script")
            }
        }
    }
}

@Composable
private fun TimelineSceneRow(
    scene: StoryboardScene,
    isLast: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxHeight(),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AccentViolet),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${scene.sceneNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(BorderSubtle),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 4.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AccentCyanContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "${scene.startTime} - ${scene.endTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyan,
                            )
                        }
                    }
                    Text(
                        text = scene.title,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }

                if (scene.narrativeRole.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AccentCyanContainer,
                    ) {
                        Text(
                            text = scene.narrativeRole.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentCyan,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "VOICEOVER",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Text(
                        text = "\"${scene.voiceoverLine}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "VISUAL BEAT",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Text(
                        text = scene.visualBeat,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}
