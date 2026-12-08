package com.motionprompt.byok.ui.workspace

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motionprompt.byok.domain.director.PromptDirectorEngine
import com.motionprompt.byok.presentation.workspace.PolishTarget
import com.motionprompt.byok.presentation.workspace.WorkspaceTab
import com.motionprompt.byok.presentation.workspace.WorkspaceUiAction
import com.motionprompt.byok.presentation.workspace.WorkspaceUiEvent
import com.motionprompt.byok.presentation.workspace.WorkspaceViewModel
import com.motionprompt.byok.ui.components.ApiKeySettingsSheet
import com.motionprompt.byok.ui.components.ApiKeyStatusPill
import com.motionprompt.byok.ui.components.UsageQuotaSheet
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.ObsidianBackground
import com.motionprompt.byok.ui.theme.SurfaceLow
import com.motionprompt.byok.ui.theme.TextPrimary
import com.motionprompt.byok.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceScreen(
    onNavigateBack: () -> Unit,
    onOpenGeminiBridgeForRePolish: (String) -> Unit = {},
    viewModel: WorkspaceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showKeySheet by remember { mutableStateOf(false) }
    var showUsageSheet by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is WorkspaceUiEvent.ShareMarkdownText -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, event.subject)
                        putExtra(Intent.EXTRA_TEXT, event.markdown)
                    }
                    val chooser = Intent.createChooser(sendIntent, "Export Prompt Pack (Markdown)")
                    context.startActivity(chooser)
                }

                is WorkspaceUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        containerColor = ObsidianBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceLow,
                    ),
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                    title = {
                        val project = uiState.project
                        Column {
                            Text(
                                text = project?.title ?: "Workspace",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (project != null) {
                                Text(
                                    text = "${project.durationSeconds}s · ${project.aspectRatio} · ${project.completedCount}/${project.totalStepCount} done",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    actions = {
                        if (uiState.canRevertFullChain) {
                            TextButton(
                                onClick = { viewModel.onAction(WorkspaceUiAction.RevertFullChainPolish) },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Undo,
                                    contentDescription = "Revert Full Polish",
                                    tint = AccentCyan,
                                )
                                Text("Revert", color = AccentCyan)
                            }
                        }
                        IconButton(
                            onClick = {
                                viewModel.onAction(
                                    WorkspaceUiAction.OpenPolishDialog(PolishTarget.FullChain)
                                )
                            },
                            enabled = uiState.project != null,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = "Polish Full Chain",
                                tint = AccentCyan,
                            )
                        }
                        ApiKeyStatusPill(
                            hasApiKey = uiState.hasApiKey,
                            onClick = { showKeySheet = true },
                        )
                        IconButton(
                            onClick = { viewModel.onAction(WorkspaceUiAction.ShareMarkdown) },
                            enabled = uiState.project != null,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share Markdown",
                            )
                        }
                    },
                )

                val selectedIndex = WorkspaceTab.entries.indexOf(uiState.selectedTab)
                TabRow(
                    selectedTabIndex = selectedIndex,
                    containerColor = SurfaceLow,
                    contentColor = TextPrimary,
                    indicator = { tabPositions ->
                        if (selectedIndex in tabPositions.indices) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                                color = AccentViolet,
                            )
                        }
                    },
                ) {
                    WorkspaceTab.entries.forEach { tab ->
                        Tab(
                            selected = uiState.selectedTab == tab,
                            onClick = { viewModel.onAction(WorkspaceUiAction.SelectTab(tab)) },
                            text = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            selectedContentColor = TextPrimary,
                            unselectedContentColor = TextSecondary,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val project = uiState.project
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (project == null) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                when (uiState.selectedTab) {
                    WorkspaceTab.PROMPTS -> {
                        PromptsTab(
                            project = project,
                            projectUsage = uiState.projectUsage,
                            showUsdCost = !uiState.freeTierOnly,
                            selectedAssemblyMode = uiState.selectedAssemblyMode,
                            revertableSceneNumbers = uiState.revertableSceneNumbers,
                            onSelectAssemblyMode = { mode ->
                                viewModel.onAction(WorkspaceUiAction.SelectFinalAssemblyMode(mode))
                            },
                            onUsageClick = { showUsageSheet = true },
                            onCopyPrompt = { label, text ->
                                clipboardManager.setText(AnnotatedString(text.trim()))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied $label")
                                }
                            },
                            onCopyAllVisualPrompts = {
                                val text = PromptDirectorEngine.formatAllVisualPrompts(project.promptPack)
                                clipboardManager.setText(AnnotatedString(text))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied all visual prompts")
                                }
                            },
                            onCopyScriptOnly = {
                                val text = PromptDirectorEngine.formatScriptOnly(project.promptPack)
                                clipboardManager.setText(AnnotatedString(text))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied script only")
                                }
                            },
                            onRePolishInGeminiApp = {
                                onOpenGeminiBridgeForRePolish(project.id)
                            },
                            onToggleDone = { stepId ->
                                viewModel.onAction(WorkspaceUiAction.ToggleStepDone(stepId))
                            },
                            onRefineClick = { target, cardTitle ->
                                viewModel.onAction(
                                    WorkspaceUiAction.OpenRefineDialog(
                                        target = target,
                                        cardTitle = cardTitle,
                                    )
                                )
                            },
                            onPolishSceneClick = { sceneNumber, title ->
                                viewModel.onAction(
                                    WorkspaceUiAction.OpenPolishDialog(
                                        PolishTarget.Scene(sceneNumber, title)
                                    )
                                )
                            },
                            onRevertSceneClick = { sceneNumber ->
                                viewModel.onAction(WorkspaceUiAction.RevertScenePolish(sceneNumber))
                            },
                        )
                    }

                    WorkspaceTab.STORYBOARD_SCRIPT -> {
                        StoryboardScriptTab(
                            project = project,
                            onCopyScript = { script ->
                                clipboardManager.setText(AnnotatedString(script))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied full voiceover script")
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    uiState.polishDialog?.let { dialogState ->
        PolishDialog(
            state = dialogState,
            onModeSelect = { viewModel.onAction(WorkspaceUiAction.PolishModeSelected(it)) },
            onTweakChange = { viewModel.onAction(WorkspaceUiAction.PolishTweakChanged(it)) },
            onDismiss = { viewModel.onAction(WorkspaceUiAction.DismissPolishDialog) },
            onSubmit = { viewModel.onAction(WorkspaceUiAction.SubmitPolish) },
            onOpenUsage = { showUsageSheet = true },
        )
    }

    uiState.refineDialog?.let { dialogState ->
        RefinePromptDialog(
            state = dialogState,
            onInstructionChange = {
                viewModel.onAction(WorkspaceUiAction.RefineInstructionChanged(it))
            },
            onDismiss = { viewModel.onAction(WorkspaceUiAction.DismissRefineDialog) },
            onSubmit = { viewModel.onAction(WorkspaceUiAction.SubmitRefine) },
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
}
