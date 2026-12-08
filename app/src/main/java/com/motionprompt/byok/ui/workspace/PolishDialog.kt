package com.motionprompt.byok.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motionprompt.byok.domain.model.EnhanceMode
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.presentation.workspace.PolishDialogState
import com.motionprompt.byok.presentation.workspace.PolishTarget
import com.motionprompt.byok.ui.components.RateLimitBanner
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PolishDialog(
    state: PolishDialogState,
    onModeSelect: (EnhanceMode) -> Unit,
    onTweakChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
    onOpenUsage: (() -> Unit)? = null,
) {
    val heading = when (val target = state.target) {
        is PolishTarget.Scene -> "Polish Scene ${target.sceneNumber}"
        PolishTarget.FullChain -> "Polish Full Chain"
    }
    val subtitle = when (val target = state.target) {
        is PolishTarget.Scene -> "${target.title} · ${GeminiModel.GEMINI_4_HYDROGEN.apiId} (MEDIUM)"
        PolishTarget.FullChain -> "Critique & rewrite entire storyboard · ${GeminiModel.GEMINI_4_HYDROGEN.apiId}"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoFixHigh,
                contentDescription = null,
                tint = AccentCyan,
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    EnhanceMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.selectedMode == mode,
                            onClick = { onModeSelect(mode) },
                            enabled = !state.isPolishing,
                            label = {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                        )
                    }
                }

                Text(
                    text = state.selectedMode.directive,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                OutlinedTextField(
                    value = state.tweak,
                    onValueChange = onTweakChange,
                    enabled = !state.isPolishing,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Optional 1-line tweak") },
                    placeholder = { Text("e.g. Darker contrast, slower dolly-in") },
                )

                if (state.rateLimitError != null) {
                    RateLimitBanner(
                        state = state.rateLimitError,
                        onRetry = { if (!state.isPolishing) onSubmit() },
                        onOpenUsage = onOpenUsage,
                    )
                } else if (state.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ErrorRoseContainer,
                        border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = ErrorRose,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRose,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSubmit,
                enabled = !state.isPolishing,
            ) {
                if (state.isPolishing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = state.statusMessage ?: "Polishing...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text("Polish")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !state.isPolishing,
            ) {
                Text("Cancel")
            }
        },
    )
}
