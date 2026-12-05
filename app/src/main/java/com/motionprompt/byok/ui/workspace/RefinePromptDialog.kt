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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.presentation.workspace.RefineDialogState
import com.motionprompt.byok.ui.components.RateLimitBanner
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.TextSecondary

private val QuickRefinePresets = listOf(
    "More dynamic spring motion",
    "Smoother transition-in",
    "Tighter caption sync",
    "Stronger visual contrast",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RefinePromptDialog(
    state: RefineDialogState,
    onInstructionChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
    onOpenUsage: (() -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = AccentCyan,
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Quick Refine",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "${state.cardTitle} · ${GeminiModel.REFINEMENT.apiId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan,
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QuickRefinePresets.forEach { preset ->
                        AssistChip(
                            onClick = { onInstructionChange(preset) },
                            enabled = !state.isRefining,
                            label = {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                        )
                    }
                }

                OutlinedTextField(
                    value = state.instruction,
                    onValueChange = onInstructionChange,
                    enabled = !state.isRefining,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    label = { Text("What should change?") },
                    placeholder = { Text("e.g. Make the camera zoom slower and add subtle star trails") },
                )

                if (state.rateLimitError != null) {
                    RateLimitBanner(
                        state = state.rateLimitError,
                        onRetry = {
                            if (state.instruction.isNotBlank() && !state.isRefining) {
                                onSubmit()
                            }
                        },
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
                } else {
                    Text(
                        text = "Uses gemini-3.5-flash-lite with strict JSON schema so only this card updates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSubmit,
                enabled = state.instruction.isNotBlank() && !state.isRefining,
            ) {
                if (state.isRefining) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = state.statusMessage ?: "Refining...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text("Refine")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !state.isRefining,
            ) {
                Text("Cancel")
            }
        },
    )
}
