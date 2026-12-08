package com.motionprompt.byok.ui.bridge

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motionprompt.byok.domain.director.BridgeOutputFormat
import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.director.PromptStyleRegistry
import com.motionprompt.byok.domain.director.StoryboardJsonImporter
import com.motionprompt.byok.domain.model.AspectRatioOption
import com.motionprompt.byok.domain.model.DurationOption
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.TargetAiOption
import com.motionprompt.byok.presentation.bridge.GeminiBridgeTab
import com.motionprompt.byok.presentation.bridge.GeminiBridgeUiAction
import com.motionprompt.byok.presentation.bridge.GeminiBridgeUiEvent
import com.motionprompt.byok.presentation.bridge.GeminiBridgeUiState
import com.motionprompt.byok.presentation.bridge.GeminiBridgeViewModel
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.AccentCyanContainer
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.BorderSubtle
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.ObsidianBackground
import com.motionprompt.byok.ui.theme.PromptCodeTextStyle
import com.motionprompt.byok.ui.theme.SurfaceLow
import com.motionprompt.byok.ui.theme.TextMuted
import com.motionprompt.byok.ui.theme.TextPrimary
import com.motionprompt.byok.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiBridgeScreen(
    onNavigateBack: () -> Unit,
    onOpenProject: (String) -> Unit,
    viewModel: GeminiBridgeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val clipText = GeminiAppLauncher.readClipboardText(context)
        viewModel.onAction(GeminiBridgeUiAction.ClipboardChecked(clipText))
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is GeminiBridgeUiEvent.NavigateToWorkspace -> onOpenProject(event.projectId)
                is GeminiBridgeUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        containerColor = ObsidianBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLow),
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "Gemini Bridge",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "0 API calls · Offline Enchanter & JSON Importer",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    },
                )

                val selectedIndex = GeminiBridgeTab.entries.indexOf(uiState.selectedTab)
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
                    GeminiBridgeTab.entries.forEach { tab ->
                        Tab(
                            selected = uiState.selectedTab == tab,
                            onClick = { viewModel.onAction(GeminiBridgeUiAction.SelectTab(tab)) },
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
        when (uiState.selectedTab) {
            GeminiBridgeTab.ENCHANT -> {
                EnchantTabContent(
                    state = uiState,
                    onAction = viewModel::onAction,
                    onCopyAndOpenGemini = {
                        GeminiAppLauncher.copyAndOpenGeminiApp(context, uiState.compiledPrompt)
                    },
                    onCopyOnly = {
                        GeminiAppLauncher.copyToClipboard(context, "MotionPrompt", uiState.compiledPrompt)
                        scope.launch {
                            snackbarHostState.showSnackbar("Master prompt copied")
                        }
                    },
                    onShare = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "MotionPrompt Master Prompt")
                            putExtra(Intent.EXTRA_TEXT, uiState.compiledPrompt)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Master Prompt"))
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }

            GeminiBridgeTab.IMPORT_JSON -> {
                ImportJsonTabContent(
                    state = uiState,
                    onAction = viewModel::onAction,
                    onPasteClipboard = {
                        val clip = GeminiAppLauncher.readClipboardText(context)
                        viewModel.onAction(GeminiBridgeUiAction.PasteManualClipboard(clip))
                    },
                    onCopyFixItPrompt = { errorMsg ->
                        val fixPrompt = StoryboardJsonImporter.buildFixItPrompt(errorMsg)
                        GeminiAppLauncher.copyToClipboard(context, "Fix-It Prompt", fixPrompt)
                        scope.launch {
                            snackbarHostState.showSnackbar("Copied Fix-It Prompt! Paste it back into Gemini.")
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EnchantTabContent(
    state: GeminiBridgeUiState,
    onAction: (GeminiBridgeUiAction) -> Unit,
    onCopyAndOpenGemini: () -> Unit,
    onCopyOnly: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val orderedStyles = remember(state.recommendation.recommendedStyleIds) {
        PromptStyleRegistry.orderedForUi(state.recommendation.recommendedStyleIds)
    }
    val recommendedSet = remember(state.recommendation.recommendedStyleIds) {
        state.recommendation.recommendedStyleIds.toSet()
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (state.isRePolishMode) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AccentCyanContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Re-Polish Prompt Ready: ${state.rePolishProjectTitle.orEmpty()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentCyan,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onAction(GeminiBridgeUiAction.ResetCompiledPrompt) }) {
                        Text("New Prompt", color = AccentCyan)
                    }
                }
            }
        }

        OutlinedTextField(
            value = state.topic,
            onValueChange = { onAction(GeminiBridgeUiAction.TopicChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4,
            label = { Text("Simple Video Topic") },
            placeholder = { Text("e.g. How public Wi-Fi phishing attacks steal passwords") },
        )

        BridgeSection(title = "Duration") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DurationOption.entries.forEach { option ->
                    FilterChip(
                        selected = state.duration == option,
                        onClick = { onAction(GeminiBridgeUiAction.DurationSelected(option)) },
                        label = { Text(option.label) },
                    )
                }
            }
        }

        BridgeSection(title = "Aspect Ratio") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AspectRatioOption.entries.forEach { option ->
                    FilterChip(
                        selected = state.aspectRatio == option,
                        onClick = { onAction(GeminiBridgeUiAction.AspectRatioSelected(option)) },
                        label = { Text(option.label) },
                    )
                }
            }
        }

        BridgeSection(title = "Content Mode") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ContentMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.contentMode == mode,
                        onClick = { onAction(GeminiBridgeUiAction.ContentModeSelected(mode)) },
                        label = { Text(mode.label) },
                    )
                }
            }
        }

        BridgeSection(title = "Visual Style") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                orderedStyles.forEach { preset ->
                    val isMatch = preset.id in recommendedSet
                    val label = if (isMatch) "* ${preset.label} · Match" else preset.label
                    FilterChip(
                        selected = state.visualStylePresetId == preset.id,
                        onClick = { onAction(GeminiBridgeUiAction.VisualStyleSelected(preset.id)) },
                        label = { Text(label) },
                    )
                }
            }
            if (state.visualStylePresetId == PromptStyleRegistry.CUSTOM_ID) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = state.customStyleText,
                    onValueChange = { onAction(GeminiBridgeUiAction.CustomStyleChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Custom Visual Style") },
                )
            }
        }

        BridgeSection(title = "Language") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LanguageOption.entries.forEach { option ->
                    FilterChip(
                        selected = state.language == option,
                        onClick = { onAction(GeminiBridgeUiAction.LanguageSelected(option)) },
                        label = { Text(option.label) },
                    )
                }
            }
            if (state.language == LanguageOption.INDONESIAN) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "English Visual Prompts",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Switch(
                        checked = state.keepVisualPromptsEnglish,
                        onCheckedChange = {
                            onAction(GeminiBridgeUiAction.KeepVisualPromptsEnglishChanged(it))
                        },
                    )
                }
            }
        }

        BridgeSection(title = "Target AI") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TargetAiOption.entries.forEach { option ->
                    FilterChip(
                        selected = state.targetAi == option,
                        onClick = { onAction(GeminiBridgeUiAction.TargetAiSelected(option)) },
                        label = { Text(option.label) },
                    )
                }
            }
        }

        BridgeSection(title = "Output Format") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BridgeOutputFormat.entries.forEach { format ->
                    FilterChip(
                        selected = state.outputFormat == format,
                        onClick = { onAction(GeminiBridgeUiAction.OutputFormatSelected(format)) },
                        label = { Text(format.label) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Compiled Master Prompt (${state.compiledPrompt.length} chars)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                )
                TextButton(onClick = { onAction(GeminiBridgeUiAction.ResetCompiledPrompt) }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Rebuild")
                }
            }
            OutlinedTextField(
                value = state.compiledPrompt,
                onValueChange = { onAction(GeminiBridgeUiAction.CompiledPromptEdited(it)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 6,
                maxLines = 12,
                textStyle = PromptCodeTextStyle,
            )
        }

        Button(
            onClick = onCopyAndOpenGemini,
            enabled = state.compiledPrompt.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Copy & Open Gemini")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onCopyOnly,
                enabled = state.compiledPrompt.isNotBlank(),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Copy Only")
            }

            OutlinedButton(
                onClick = onShare,
                enabled = state.compiledPrompt.isNotBlank(),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Share")
            }
        }
    }
}

@Composable
private fun ImportJsonTabContent(
    state: GeminiBridgeUiState,
    onAction: (GeminiBridgeUiAction) -> Unit,
    onPasteClipboard: () -> Unit,
    onCopyFixItPrompt: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Paste the JSON response copied from Gemini App to save it directly into your local project history (works 100% offline).",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )

        if (state.detectedClipboardJson != null) {
            Button(
                onClick = { onAction(GeminiBridgeUiAction.PasteDetectedJson) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyanContainer,
                    contentColor = AccentCyan,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Paste Detected JSON")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Storyboard JSON (${state.importJsonText.length} chars)",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
            )
            TextButton(onClick = onPasteClipboard) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text("Paste Clipboard")
            }
        }

        OutlinedTextField(
            value = state.importJsonText,
            onValueChange = { onAction(GeminiBridgeUiAction.ImportJsonChanged(it)) },
            enabled = !state.isImporting,
            modifier = Modifier.fillMaxWidth(),
            minLines = 10,
            maxLines = 18,
            textStyle = PromptCodeTextStyle,
            placeholder = {
                Text(
                    text = "Paste ```json { ... } ``` or raw JSON output from Gemini App...",
                    color = TextMuted,
                )
            },
        )

        if (state.importError != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ErrorRoseContainer,
                border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ErrorRose,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "JSON Parse Error",
                            style = MaterialTheme.typography.labelLarge,
                            color = ErrorRose,
                        )
                    }
                    Text(
                        text = state.importError,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRose,
                    )
                    OutlinedButton(
                        onClick = { onCopyFixItPrompt(state.importError) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRose),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Copy Fix-It Prompt")
                    }
                }
            }
        }

        Button(
            onClick = { onAction(GeminiBridgeUiAction.ParseAndSaveJson) },
            enabled = state.importJsonText.isNotBlank() && !state.isImporting,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            if (state.isImporting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Parsing & Saving...")
            } else {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Parse & Save Storyboard")
            }
        }
    }
}

@Composable
private fun BridgeSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
        )
        content()
    }
}
