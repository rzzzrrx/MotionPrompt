package com.motionprompt.byok.ui.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.QuotaHealthLevel
import com.motionprompt.byok.domain.usage.UsageTimeUtils
import com.motionprompt.byok.presentation.home.HomeUiAction
import com.motionprompt.byok.presentation.home.HomeUiEvent
import com.motionprompt.byok.presentation.home.HomeViewModel
import com.motionprompt.byok.ui.components.ApiKeySettingsSheet
import com.motionprompt.byok.ui.components.ApiKeyStatusPill
import com.motionprompt.byok.ui.components.CompactDailyQuotaHeaderCard
import com.motionprompt.byok.ui.components.CreateProjectSheet
import com.motionprompt.byok.ui.components.ProjectUsageFooterPill
import com.motionprompt.byok.ui.components.UsageQuotaSheet
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.AccentCyanContainer
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.BorderSubtle
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ObsidianBackground
import com.motionprompt.byok.ui.theme.SuccessEmerald
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.SurfaceElevated
import com.motionprompt.byok.ui.theme.TextMuted
import com.motionprompt.byok.ui.theme.TextSecondary
import com.motionprompt.byok.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenProject: (String) -> Unit,
    onOpenGeminiBridge: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showKeySheet by remember { mutableStateOf(false) }
    var showUsageSheet by remember { mutableStateOf(false) }
    var pendingDeleteProject by remember { mutableStateOf<Project?>(null) }
    var liveResetInfo by remember { mutableStateOf(UsageTimeUtils.computeQuotaResetInfo()) }

    LaunchedEffect(Unit) {
        while (true) {
            liveResetInfo = UsageTimeUtils.computeQuotaResetInfo()
            delay(30_000L)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is HomeUiEvent.NavigateToWorkspace -> onOpenProject(event.projectId)
                is HomeUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        containerColor = ObsidianBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBackground,
                ),
                title = {
                    Column {
                        Text(
                            text = "MotionPrompt",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "BYOK · Universal Motion Prompts",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showUsageSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = "Usage & Quota",
                            tint = when {
                                uiState.dailyQuotaStatus.isAtOrNearLimit -> ErrorRose
                                uiState.dailyQuotaStatus.healthLevel == QuotaHealthLevel.WARNING ||
                                    uiState.dailyAlertMessage != null -> WarningAmber
                                else -> TextSecondary
                            },
                        )
                    }
                    ApiKeyStatusPill(
                        hasApiKey = uiState.hasApiKey,
                        onClick = { showKeySheet = true },
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.onAction(HomeUiAction.OpenCreateSheet) },
                containerColor = AccentViolet,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                text = { Text("New Project") },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            CompactDailyQuotaHeaderCard(
                quotaStatus = uiState.dailyQuotaStatus,
                resetInfo = liveResetInfo,
                freeTierOnly = uiState.freeTierOnly,
                hasAlert = uiState.dailyAlertMessage != null,
                onClick = { showUsageSheet = true },
                onSwitchToFlashLite = { viewModel.onAction(HomeUiAction.SwitchToFlashLite) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )

            OutlinedButton(
                onClick = onOpenGeminiBridge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = AccentCyan,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Gemini Bridge · Offline Prompt Enchanter & JSON Import",
                    color = AccentCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    uiState.projects.isEmpty() -> {
                        EmptyProjectsState(
                            onCreateClick = { viewModel.onAction(HomeUiAction.OpenCreateSheet) },
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 96.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item(key = "section_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Saved Projects (${uiState.projects.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextSecondary,
                                    )
                                    Text(
                                        text = uiState.selectedModel.apiId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                    )
                                }
                            }

                            items(
                                items = uiState.projects,
                                key = { it.id },
                            ) { project ->
                                ProjectCard(
                                    project = project,
                                    usage = uiState.projectUsageById[project.id],
                                    showUsdCost = !uiState.freeTierOnly,
                                    onClick = { onOpenProject(project.id) },
                                    onDeleteClick = { pendingDeleteProject = project },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.createForm.isSheetOpen) {
        CreateProjectSheet(
            form = uiState.createForm,
            hasApiKey = uiState.hasApiKey,
            selectedModel = uiState.selectedModel,
            dailyAlertMessage = uiState.dailyAlertMessage,
            onAction = viewModel::onAction,
            onOpenKeySettings = { showKeySheet = true },
            onOpenUsage = { showUsageSheet = true },
        )
    }

    if (showKeySheet) {
        ApiKeySettingsSheet(
            onDismiss = { showKeySheet = false },
            onOpenUsage = {
                showKeySheet = false
                showUsageSheet = true
            },
        )
    }

    if (showUsageSheet) {
        UsageQuotaSheet(
            onDismiss = { showUsageSheet = false },
        )
    }

    pendingDeleteProject?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProject = null },
            containerColor = SurfaceCard,
            title = { Text("Delete Project?") },
            text = {
                Text(
                    text = "Remove \"${target.title}\" and all its prompts from local storage?",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onAction(HomeUiAction.DeleteProject(target.id))
                        pendingDeleteProject = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRose),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProject = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectCard(
    project: Project,
    usage: ProjectUsageSummary?,
    showUsdCost: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val progress = if (project.totalStepCount > 0) {
        project.completedCount.toFloat() / project.totalStepCount.toFloat()
    } else {
        0f
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (project.isSample) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AccentCyanContainer,
                        ) {
                            Text(
                                text = "SAMPLE PROJECT",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete project",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MetaChip("${project.durationSeconds}s")
                MetaChip(project.aspectRatio)
                MetaChip(project.visualStyle)
                MetaChip(project.language)
                MetaChip("${project.promptPack.scenePrompts.size} scenes")
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Prompt chain progress",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Text(
                        text = "${project.completedCount}/${project.totalStepCount} done",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (project.completedCount == project.totalStepCount) {
                            SuccessEmerald
                        } else {
                            TextSecondary
                        },
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (progress >= 1f) SuccessEmerald else AccentViolet,
                    trackColor = SurfaceElevated,
                )
            }

            if (!project.isSample && usage != null && usage.totalTokens > 0L) {
                ProjectUsageFooterPill(
                    usage = usage,
                    showUsdCost = showUsdCost,
                )
            }
        }
    }
}

@Composable
private fun MetaChip(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceElevated,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun EmptyProjectsState(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Movie,
            contentDescription = null,
            tint = AccentViolet,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = "No projects yet",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "Create your first AI animation prompt chain from any video idea.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        TextButton(onClick = onCreateClick) {
            Text("+ New Project")
        }
    }
}
