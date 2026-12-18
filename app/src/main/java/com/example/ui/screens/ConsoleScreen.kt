package com.example.ui.screens

import android.annotation.SuppressLint
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ai.SocraticChallengeContext
import com.example.data.BeginnerAcademyRepository
import com.example.data.CommandAnatomyEngine
import com.example.data.FriendlyCommandDiagnostic
import com.example.data.GuidedStepItem
import com.example.data.MemoryWeakPointItem
import com.example.data.TermuxBridge
import com.example.model.ActiveCtfMission
import com.example.model.ActiveLessonLab
import com.example.model.PracticeTarget
import com.example.ui.components.SaveWriteupButton
import com.example.ui.components.SocraticTutorButton
import com.example.model.PythonTemplate
import com.example.model.SavedPythonScript
import com.example.ui.components.CommandAnatomyBreakdown
import com.example.ui.components.FriendlyCommandHelpCard
import com.example.ui.components.PythonAiGeneratorCard
import com.example.ui.components.PythonSavedScriptsCard
import com.example.ui.components.PythonTemplateSelectorCard
import com.example.ui.components.RunInTermuxButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.rememberTermuxCommandLauncher
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberAmberContainer
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberGreenContainer
import com.example.ui.theme.CyberRed
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.ConsoleMode
import com.example.viewmodel.CyberLabUiState

private data class KeyboardShortcutItem(
    val label: String,
    val insertText: String,
    val cursorOffsetInside: Int? = null,
    val isCommandAccent: Boolean = false
)

private val PythonShortcuts = listOf(
    KeyboardShortcutItem("TAB", "    "),
    KeyboardShortcutItem("()", "()", cursorOffsetInside = 1),
    KeyboardShortcutItem("[]", "[]", cursorOffsetInside = 1),
    KeyboardShortcutItem("{}", "{}", cursorOffsetInside = 1),
    KeyboardShortcutItem(":", ":"),
    KeyboardShortcutItem("=", " = "),
    KeyboardShortcutItem("print()", "print()", cursorOffsetInside = 6, isCommandAccent = true),
    KeyboardShortcutItem("/", "/"),
    KeyboardShortcutItem("-", "-"),
    KeyboardShortcutItem("nmap", "nmap 192.168.1.0/24", isCommandAccent = true),
    KeyboardShortcutItem("ping", "ping 192.168.1.254", isCommandAccent = true)
)

private val TerminalShortcuts = listOf(
    KeyboardShortcutItem("TAB", "    "),
    KeyboardShortcutItem("nmap", "nmap 192.168.1.0/24", isCommandAccent = true),
    KeyboardShortcutItem("ping", "ping 192.168.1.254", isCommandAccent = true),
    KeyboardShortcutItem("/", "/"),
    KeyboardShortcutItem("-", "-"),
    KeyboardShortcutItem("=", "="),
    KeyboardShortcutItem(":", ":"),
    KeyboardShortcutItem("()", "()", cursorOffsetInside = 1),
    KeyboardShortcutItem("[]", "[]", cursorOffsetInside = 1),
    KeyboardShortcutItem("{}", "{}", cursorOffsetInside = 1),
    KeyboardShortcutItem("print()", "print()", cursorOffsetInside = 6)
)

private fun insertAtSelection(
    current: TextFieldValue,
    shortcut: KeyboardShortcutItem
): TextFieldValue {
    val start = current.selection.min.coerceIn(0, current.text.length)
    val end = current.selection.max.coerceIn(0, current.text.length)
    val newText = buildString {
        append(current.text.substring(0, start))
        append(shortcut.insertText)
        append(current.text.substring(end))
    }
    val cursorPos = if (shortcut.cursorOffsetInside != null) {
        start + shortcut.cursorOffsetInside
    } else {
        start + shortcut.insertText.length
    }
    return TextFieldValue(
        text = newText,
        selection = TextRange(cursorPos.coerceIn(0, newText.length))
    )
}

private fun autocompleteTerminalTab(current: TextFieldValue): TextFieldValue {
    val raw = current.text
    val trimmed = raw.trimStart().lowercase()
    val suggestion = when {
        trimmed.isEmpty() -> "nmap 192.168.1.0/24"
        "nmap".startsWith(trimmed) -> "nmap 192.168.1.0/24"
        "ping".startsWith(trimmed) -> "ping 192.168.1.254"
        "ifconfig".startsWith(trimmed) -> "ifconfig"
        "arp".startsWith(trimmed) -> "arp -a"
        "curl".startsWith(trimmed) -> "curl 192.168.1.254"
        "nslookup".startsWith(trimmed) -> "nslookup casita.local"
        else -> null
    }
    return if (suggestion != null) {
        TextFieldValue(text = suggestion, selection = TextRange(suggestion.length))
    } else {
        insertAtSelection(current, KeyboardShortcutItem("TAB", "  "))
    }
}

private class SkulptBridge(
    private val onOutputCallback: (String) -> Unit,
    private val onErrorCallback: (String) -> Unit,
    private val onFinishedCallback: () -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onOutput(text: String) {
        mainHandler.post { onOutputCallback(text) }
    }

    @JavascriptInterface
    fun onError(error: String) {
        mainHandler.post { onErrorCallback(error) }
    }

    @JavascriptInterface
    fun onFinished() {
        mainHandler.post { onFinishedCallback() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ConsoleScreen(
    uiState: CyberLabUiState,
    onSelectMode: (ConsoleMode) -> Unit,
    onExecuteTerminal: (String) -> Unit,
    onConsumePendingTerminalCommand: () -> Unit,
    onUpdatePythonCode: (String) -> Unit,
    onSelectTemplate: (PythonTemplate) -> Unit,
    onPythonRunStarted: () -> Unit,
    onPythonOutput: (String) -> Unit,
    onPythonError: (String) -> Unit,
    onPythonFinished: () -> Unit,
    onAskMentorReviewPython: () -> Unit,
    onTryCheatSheetInConsole: (PracticeTarget, String) -> Unit,
    onBackToActiveLesson: (String) -> Unit,
    onDismissActiveLessonLab: () -> Unit,
    onBackToCtfArena: () -> Unit = {},
    onDismissActiveCtf: () -> Unit = {},
    onAskMentorHelp: (String) -> Unit = {},
    onUpdatePythonAiPrompt: (String) -> Unit = {},
    onGeneratePythonWithAi: (String?) -> Unit = {},
    onSaveCurrentPythonScript: (String) -> Unit = {},
    onLoadSavedPythonScript: (SavedPythonScript) -> Unit = {},
    onDeleteSavedPythonScript: (String) -> Unit = {},
    onOpenProfileSettings: () -> Unit = {},
    onLogWeakPoint: (MemoryWeakPointItem) -> Unit = {},
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var skulptReady by remember { mutableStateOf(false) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    val launchInTermux = rememberTermuxCommandLauncher()

    val latestOnOutput by rememberUpdatedState(onPythonOutput)
    val latestOnError by rememberUpdatedState(onPythonError)
    val latestOnFinished by rememberUpdatedState(onPythonFinished)

    fun destroyWebViewSafely(wv: WebView?) {
        if (wv == null) return
        try {
            wv.stopLoading()
            wv.removeJavascriptInterface("AndroidPythonBridge")
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.loadUrl("about:blank")
            wv.destroy()
        } catch (e: Exception) {
            Log.w("ConsoleScreen", "Error cleaning up Skulpt WebView", e)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        // Offline Skulpt WebView engine (mounted only when Python mode is active)
        if (uiState.consoleMode == ConsoleMode.PYTHON) {
            key(webViewGeneration) {
                AndroidView(
                    modifier = Modifier
                        .size(1.dp)
                        .alpha(0f),
                    factory = { ctx ->
                        skulptReady = false
                        WebView(ctx).apply {
                            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                            settings.javaScriptEnabled = true
                            settings.allowFileAccess = true
                            @Suppress("DEPRECATION")
                            settings.allowFileAccessFromFileURLs = true
                            settings.domStorageEnabled = true
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                            }
                            addJavascriptInterface(
                                SkulptBridge(
                                    onOutputCallback = { latestOnOutput(it) },
                                    onErrorCallback = { latestOnError(it) },
                                    onFinishedCallback = { latestOnFinished() }
                                ),
                                "AndroidPythonBridge"
                            )
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    skulptReady = true
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    Log.w(
                                        "ConsoleScreen",
                                        "Skulpt WebView renderer terminated (didCrash=${detail?.didCrash()}), recreating cleanly."
                                    )
                                    skulptReady = false
                                    if (webViewRef === view) {
                                        webViewRef = null
                                    }
                                    destroyWebViewSafely(view)
                                    webViewGeneration++
                                    return true
                                }
                            }
                            loadUrl("file:///android_asset/python_runner.html")
                            webViewRef = this
                        }
                    },
                    onRelease = { wv ->
                        skulptReady = false
                        if (webViewRef === wv) {
                            webViewRef = null
                        }
                        destroyWebViewSafely(wv)
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    selected = uiState.consoleMode == ConsoleMode.TERMINAL,
                    onClick = { onSelectMode(ConsoleMode.TERMINAL) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("console_tab_terminal"),
                    icon = { Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = CyberGreenContainer,
                        activeContentColor = CyberGreen,
                        inactiveContainerColor = CyberSurface,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text("Terminal", maxLines = 1)
                }
                SegmentedButton(
                    selected = uiState.consoleMode == ConsoleMode.PYTHON,
                    onClick = { onSelectMode(ConsoleMode.PYTHON) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("console_tab_python"),
                    icon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = CyberCyanContainer,
                        activeContentColor = CyberCyan,
                        inactiveContainerColor = CyberSurface,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text("Python", maxLines = 1)
                }
                SegmentedButton(
                    selected = uiState.consoleMode == ConsoleMode.GUIDE,
                    onClick = { onSelectMode(ConsoleMode.GUIDE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("console_tab_guide"),
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = CyberAmberContainer,
                        activeContentColor = CyberAmber,
                        inactiveContainerColor = CyberSurface,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text("Guía", maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val activeLab = uiState.activeLessonLab
            if (activeLab != null && uiState.consoleMode != ConsoleMode.GUIDE) {
                ActiveLessonLabBanner(
                    activeLab = activeLab,
                    onBackToLesson = { onBackToActiveLesson(activeLab.lessonId) },
                    onRunInTermux = launchInTermux,
                    onDismiss = onDismissActiveLessonLab
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            val activeCtf = uiState.activeCtfMission
            if (activeCtf != null && uiState.consoleMode == ConsoleMode.PYTHON) {
                ActiveCtfBanner(
                    mission = activeCtf,
                    onBackToArena = onBackToCtfArena,
                    onDismiss = onDismissActiveCtf
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            when (uiState.consoleMode) {
                ConsoleMode.TERMINAL -> SimulatedTerminalPane(
                    uiState = uiState,
                    onExecuteCommand = onExecuteTerminal,
                    onConsumePendingCommand = onConsumePendingTerminalCommand,
                    onAskMentorHelp = onAskMentorHelp,
                    onRunInTermux = launchInTermux,
                    onOpenProfileSettings = onOpenProfileSettings,
                    onLogWeakPoint = onLogWeakPoint,
                    onSaveWriteup = onSaveWriteup,
                    modifier = Modifier.weight(1f)
                )
                ConsoleMode.PYTHON -> PythonRunnerPane(
                    uiState = uiState,
                    skulptReady = skulptReady,
                    onUpdateCode = onUpdatePythonCode,
                    onSelectTemplate = onSelectTemplate,
                    onRunCode = {
                        val wv = webViewRef
                        if (wv != null && skulptReady) {
                            try {
                                onPythonRunStarted()
                                val encoded = Base64.encodeToString(
                                    uiState.pythonCode.toByteArray(Charsets.UTF_8),
                                    Base64.NO_WRAP
                                )
                                wv.evaluateJavascript("window.runPythonCode('$encoded');", null)
                            } catch (e: Exception) {
                                Log.e("ConsoleScreen", "Error evaluating Python in Skulpt WebView", e)
                                skulptReady = false
                                webViewGeneration++
                                onPythonError("El motor Python se reinició para recuperarse. Pulsa 'Ejecutar Python' nuevamente.")
                            }
                        } else {
                            onPythonError("El motor Skulpt aún está inicializando. Intenta en un segundo.")
                        }
                    },
                    onRunInTermux = launchInTermux,
                    onAskMentorReview = onAskMentorReviewPython,
                    onAskMentorHelp = onAskMentorHelp,
                    onUpdateAiPrompt = onUpdatePythonAiPrompt,
                    onGenerateWithAi = onGeneratePythonWithAi,
                    onSaveCurrentScript = onSaveCurrentPythonScript,
                    onLoadSavedScript = onLoadSavedPythonScript,
                    onDeleteSavedScript = onDeleteSavedPythonScript,
                    onOpenProfileSettings = onOpenProfileSettings,
                    onLogWeakPoint = onLogWeakPoint,
                    onSaveWriteup = onSaveWriteup,
                    modifier = Modifier.weight(1f)
                )
                ConsoleMode.GUIDE -> CheatSheetScreen(
                    items = uiState.cheatSheetItems,
                    onTryInConsole = onTryCheatSheetInConsole,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun KeyboardAccessoryBar(
    shortcuts: List<KeyboardShortcutItem>,
    onShortcutTap: (KeyboardShortcutItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E151D))
            .border(1.dp, CyberBorder, RoundedCornerShape(10.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        shortcuts.forEach { item ->
            val accent = if (item.isCommandAccent) CyberCyan else CyberGreen
            val container = if (item.isCommandAccent) CyberCyanContainer else CyberSurfaceElevated
            Surface(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onShortcutTap(item) }
                    .testTag("shortcut_key_${item.label}"),
                shape = RoundedCornerShape(8.dp),
                color = container,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveLessonLabBanner(
    activeLab: ActiveLessonLab,
    onBackToLesson: () -> Unit,
    onRunInTermux: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = if (activeLab.isValidated) CyberGreen else CyberCyan
    val container = if (activeLab.isValidated) CyberGreenContainer.copy(alpha = 0.55f) else CyberCyanContainer.copy(alpha = 0.45f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_lesson_lab_banner"),
        shape = RoundedCornerShape(14.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (activeLab.isValidated) Icons.Default.CheckCircle else Icons.Default.Terminal,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (activeLab.isValidated) "PRÁCTICA VALIDADA · +50 XP" else "MISIÓN DE CLASE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar objetivo de clase",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = activeLab.lessonTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (activeLab.isValidated) activeLab.validationRule.successMessage else "Objetivo: ${activeLab.objective}",
                style = MaterialTheme.typography.bodySmall,
                color = if (activeLab.isValidated) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!activeLab.isValidated &&
                activeLab.targetTab == PracticeTarget.TERMINAL &&
                activeLab.expectedCommand.isNotBlank()
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                CommandAnatomyBreakdown(
                    command = activeLab.expectedCommand,
                    headerLabel = "Anatomía del comando de esta misión"
                )
                Spacer(modifier = Modifier.height(6.dp))
                RunInTermuxButton(
                    command = activeLab.expectedCommand,
                    onRunInTermux = onRunInTermux,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "active_lab_run_in_termux_button"
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBackToLesson,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("back_to_active_lesson_button"),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (activeLab.isValidated) "Volver a la Clase y Hacer Evaluación" else "Volver a la Clase",
                    color = accent,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun ActiveCtfBanner(
    mission: ActiveCtfMission,
    onBackToArena: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = if (mission.isSolved) CyberGreen else CyberAmber
    val container = if (mission.isSolved) CyberGreenContainer.copy(alpha = 0.55f) else CyberAmberContainer.copy(alpha = 0.35f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_ctf_banner"),
        shape = RoundedCornerShape(14.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (mission.isSolved) Icons.Default.CheckCircle else Icons.Default.Flag,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (mission.isSolved) "¡BANDERA CAPTURADA!" else "RETO CTF · ${mission.categoryLabel.uppercase()}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar reto CTF activo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = mission.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (mission.isSolved) {
                    "Validada automáticamente: ${mission.expectedFlag}"
                } else {
                    "Ejecuta tu script Python para imprimir la bandera FLAG{...}; se validará y guardará automáticamente."
                },
                fontFamily = if (mission.isSolved) JetBrainsMonoFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = if (mission.isSolved) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBackToArena,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("back_to_ctf_arena_button"),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (mission.ctfId.startsWith("pc_")) {
                        if (mission.isSolved) "Volver a Sandbox Pentest (Llenar Ficha Ética)" else "Volver a Sandbox Pentest"
                    } else {
                        if (mission.isSolved) "Volver a Arena CTF (Siguiente Reto)" else "Volver a Arena CTF"
                    },
                    color = accent,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun SimulatedTerminalPane(
    uiState: CyberLabUiState,
    onExecuteCommand: (String) -> Unit,
    onConsumePendingCommand: () -> Unit,
    onAskMentorHelp: (String) -> Unit,
    onRunInTermux: (String) -> Unit,
    onOpenProfileSettings: () -> Unit,
    onLogWeakPoint: (MemoryWeakPointItem) -> Unit,
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var commandFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val listState = rememberLazyListState()
    val guidedSteps = remember { BeginnerAcademyRepository.getTerminalGuidedSteps() }
    var consecutiveFailures by remember { mutableIntStateOf(0) }
    var lastProcessedEntryId by remember { mutableStateOf(uiState.terminalHistory.lastOrNull()?.id ?: -1L) }
    var autoHelpDiagnostic by remember { mutableStateOf<FriendlyCommandDiagnostic?>(null) }

    val quickCommands = remember {
        listOf(
            "nmap 192.168.1.0/24",
            "ifconfig",
            "arp -a",
            "ping 192.168.1.254",
            "ss -tuln",
            "curl 192.168.1.254",
            "grep FAIL auth.log",
            "help",
            "clear"
        )
    }

    LaunchedEffect(uiState.pendingTerminalCommand) {
        if (uiState.pendingTerminalCommand.isNotBlank()) {
            val cmd = uiState.pendingTerminalCommand
            commandFieldValue = TextFieldValue(cmd, TextRange(cmd.length))
            onConsumePendingCommand()
        }
    }

    LaunchedEffect(uiState.terminalHistory.size, uiState.terminalHistory.lastOrNull()?.id) {
        if (uiState.terminalHistory.isNotEmpty()) {
            listState.animateScrollToItem(uiState.terminalHistory.lastIndex)
            val latest = uiState.terminalHistory.last()
            if (latest.id != lastProcessedEntryId) {
                lastProcessedEntryId = latest.id
                val activeTerminalLab = uiState.activeLessonLab?.takeIf {
                    it.targetTab == PracticeTarget.TERMINAL && !it.isValidated
                }
                val failedActiveLab = activeTerminalLab != null && latest.command.lowercase() != "help"
                if (latest.isError || failedActiveLab) {
                    consecutiveFailures += 1
                    if (consecutiveFailures >= 2) {
                        autoHelpDiagnostic = CommandAnatomyEngine.diagnoseFailedCommand(
                            enteredCommand = latest.command,
                            expectedCommand = activeTerminalLab?.expectedCommand?.takeIf { it.isNotBlank() },
                            terminalOutput = latest.output
                        )
                    }
                } else {
                    consecutiveFailures = 0
                    autoHelpDiagnostic = null
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Entorno Simulado · CasaLab_WiFi",
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan
            )
            StatusBadge(
                text = "192.168.1.10",
                accentColor = CyberGreen,
                containerColor = CyberGreenContainer
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        ConsoleGuidedModePanel(
            title = "Modo Guiado Terminal (Principiantes)",
            steps = guidedSteps,
            insertButtonLabel = "Insertar comando",
            tagPrefix = "terminal_guided",
            showCommandAnatomy = true,
            onInsertSample = { sample ->
                commandFieldValue = TextFieldValue(sample, TextRange(sample.length))
            },
            onRunInTermux = onRunInTermux,
            onAskMentor = {
                onAskMentorHelp(
                    "Soy principiante usando la Terminal Linux simulada de CyberLab. Explícame de forma sencilla qué hacen los comandos ifconfig, nmap y grep en una red doméstica autorizada."
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickCommands.forEach { cmd ->
                FilterChip(
                    selected = false,
                    onClick = { onExecuteCommand(cmd) },
                    label = {
                        Text(
                            text = cmd,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier.testTag("quick_cmd_${cmd.substringBefore(' ')}"),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CyberSurface,
                        labelColor = CyberGreen
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = CyberBorder
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF060A0E),
            border = BorderStroke(1.dp, CyberBorder)
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.terminalHistory, key = { it.id }) { entry ->
                    Column {
                        Text(
                            text = "estudiante@cyberlab:~$ ${entry.command}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                        if (entry.output.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.output,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 17.sp),
                                color = if (entry.isError) CyberRed else CyberGreen
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Automatic frustration-free helper after 2 consecutive command failures
        AnimatedVisibility(visible = autoHelpDiagnostic != null) {
            autoHelpDiagnostic?.let { diag ->
                Column {
                    FriendlyCommandHelpCard(
                        diagnostic = diag,
                        testTagPrefix = "terminal_auto_help",
                        onAutocomplete = { suggested ->
                            commandFieldValue = TextFieldValue(suggested, TextRange(suggested.length))
                            consecutiveFailures = 0
                            autoHelpDiagnostic = null
                        },
                        onDismiss = {
                            consecutiveFailures = 0
                            autoHelpDiagnostic = null
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Keyboard Accessory Bar above Terminal input
        KeyboardAccessoryBar(
            shortcuts = TerminalShortcuts,
            onShortcutTap = { item ->
                commandFieldValue = if (item.label == "TAB") {
                    autocompleteTerminalTab(commandFieldValue)
                } else {
                    insertAtSelection(commandFieldValue, item)
                }
            }
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CyberSurface)
                .border(1.dp, CyberGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.titleMedium,
                color = CyberGreen
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (commandFieldValue.text.isEmpty()) {
                    Text(
                        text = "Escribe un comando (ej. nmap 192.168.1.0/24)",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = commandFieldValue,
                    onValueChange = { commandFieldValue = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 14.sp,
                        color = CyberTextPrimary
                    ),
                    cursorBrush = SolidColor(CyberGreen),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (commandFieldValue.text.isNotBlank()) {
                                onExecuteCommand(commandFieldValue.text)
                                commandFieldValue = TextFieldValue("")
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("terminal_command_input")
                )
            }
            IconButton(
                onClick = {
                    if (commandFieldValue.text.isNotBlank()) {
                        onExecuteCommand(commandFieldValue.text)
                        commandFieldValue = TextFieldValue("")
                    }
                },
                modifier = Modifier.testTag("terminal_execute_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Ejecutar comando",
                    tint = CyberGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val termuxReadyCommand = commandFieldValue.text.trim().ifBlank {
            uiState.activeLessonLab?.expectedCommand?.takeIf { it.isNotBlank() }
                ?: uiState.terminalHistory.lastOrNull()?.command
                    ?.takeIf { it.isNotBlank() && it.lowercase() !in setOf("help", "clear") }
                ?: "nmap 192.168.1.0/24"
        }
        RunInTermuxButton(
            command = termuxReadyCommand,
            onRunInTermux = onRunInTermux,
            modifier = Modifier.fillMaxWidth(),
            label = "▶ Ejecutar en Termux Real (${termuxReadyCommand.take(26)})",
            testTag = "terminal_run_in_termux_button"
        )

        Spacer(modifier = Modifier.height(6.dp))

        val activeLabTitle = uiState.activeLessonLab?.lessonTitle ?: "Práctica Terminal Linux"
        val activeLabGoal = uiState.activeLessonLab?.objective
            ?: "Auditar la red CasaLab_WiFi 192.168.1.0/24 con comandos éticos de Linux."
        val lastCmdAttempt = commandFieldValue.text.trim().ifBlank {
            uiState.terminalHistory.lastOrNull()?.command.orEmpty()
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SocraticTutorButton(
                context = SocraticChallengeContext(
                    challengeId = uiState.activeLessonLab?.lessonId ?: "linux_terminal_general",
                    domain = "Linux",
                    title = activeLabTitle,
                    goal = activeLabGoal,
                    userAttempt = lastCmdAttempt
                ),
                apiKey = uiState.userGeminiApiKey,
                onOpenSettings = onOpenProfileSettings,
                onWeakPointLogged = onLogWeakPoint,
                modifier = Modifier.weight(1f),
                label = "🧠 Pista IA",
                testTag = "terminal_socratic_hint_button"
            )
            SaveWriteupButton(
                labTitle = activeLabTitle,
                category = "Linux",
                onSaveWriteup = onSaveWriteup,
                modifier = Modifier.weight(1f),
                label = "📓 Bitácora",
                testTag = "terminal_save_writeup_button"
            )
        }
    }
}

@Composable
private fun PythonRunnerPane(
    uiState: CyberLabUiState,
    skulptReady: Boolean,
    onUpdateCode: (String) -> Unit,
    onSelectTemplate: (PythonTemplate) -> Unit,
    onRunCode: () -> Unit,
    onRunInTermux: (String) -> Unit,
    onAskMentorReview: () -> Unit,
    onAskMentorHelp: (String) -> Unit,
    onUpdateAiPrompt: (String) -> Unit,
    onGenerateWithAi: (String?) -> Unit,
    onSaveCurrentScript: (String) -> Unit,
    onLoadSavedScript: (SavedPythonScript) -> Unit,
    onDeleteSavedScript: (String) -> Unit,
    onOpenProfileSettings: () -> Unit,
    onLogWeakPoint: (MemoryWeakPointItem) -> Unit,
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var codeFieldValue by remember { mutableStateOf(TextFieldValue(uiState.pythonCode)) }
    val guidedSteps = remember { BeginnerAcademyRepository.getPythonGuidedSteps() }

    LaunchedEffect(uiState.pythonCode) {
        if (codeFieldValue.text != uiState.pythonCode) {
            codeFieldValue = TextFieldValue(
                text = uiState.pythonCode,
                selection = TextRange(uiState.pythonCode.length)
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Motor Local Offline (Skulpt)",
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan
            )
            StatusBadge(
                text = if (skulptReady) "Listo sin internet" else "Cargando motor...",
                accentColor = if (skulptReady) CyberGreen else CyberCyan,
                containerColor = if (skulptReady) CyberGreenContainer else CyberCyanContainer
            )
        }

        ConsoleGuidedModePanel(
            title = "Modo Guiado Python (Principiantes)",
            steps = guidedSteps,
            insertButtonLabel = "Cargar ejemplo",
            tagPrefix = "python_guided",
            onInsertSample = { sample ->
                codeFieldValue = TextFieldValue(sample, TextRange(sample.length))
                onUpdateCode(sample)
            },
            onAskMentor = {
                onAskMentorHelp(
                    "Estoy empezando desde cero en la consola Python (Skulpt) de CyberLab. Explícame paso a paso y en lenguaje sencillo cómo funcionan las variables, bucles for y hashlib para ciberseguridad defensiva."
                )
            }
        )

        val selectedTemplate = remember(uiState.pythonCode, uiState.pythonTemplates) {
            uiState.pythonTemplates.find { it.code.trim() == uiState.pythonCode.trim() }
        }

        PythonTemplateSelectorCard(
            templates = uiState.pythonTemplates,
            selectedTemplate = selectedTemplate,
            onSelectTemplate = onSelectTemplate
        )

        PythonAiGeneratorCard(
            prompt = uiState.pythonAiPrompt,
            isGenerating = uiState.isGeneratingPythonScript,
            statusMessage = uiState.pythonAiStatusMessage,
            isError = uiState.pythonAiIsError,
            hasApiKey = uiState.userGeminiApiKey.isNotBlank(),
            onPromptChange = onUpdateAiPrompt,
            onGenerate = onGenerateWithAi,
            onOpenSettings = onOpenProfileSettings
        )

        // Keyboard Accessory Bar right above Python Code Editor
        KeyboardAccessoryBar(
            shortcuts = PythonShortcuts,
            onShortcutTap = { item ->
                val updated = insertAtSelection(codeFieldValue, item)
                codeFieldValue = updated
                onUpdateCode(updated.text)
            }
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp, max = 300.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF060A0E),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "# ${uiState.activePythonScriptTitle} (Skulpt offline · Termux python3)",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    BasicTextField(
                        value = codeFieldValue,
                        onValueChange = { updated ->
                            codeFieldValue = updated
                            onUpdateCode(updated.text)
                        },
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = CyberTextPrimary
                        ),
                        cursorBrush = SolidColor(CyberGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("python_code_editor")
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onRunCode,
                enabled = skulptReady && !uiState.isPythonRunning,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("run_python_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                if (uiState.isPythonRunning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CyberBackground
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(id = R.string.cd_run_python),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ejecutar Skulpt")
            }

            OutlinedButton(
                onClick = onAskMentorReview,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("review_python_mentor_button"),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Revisar con IA", color = CyberCyan)
            }
        }

        RunInTermuxButton(
            command = TermuxBridge.buildPythonTermuxCommand(uiState.pythonCode),
            onRunInTermux = onRunInTermux,
            modifier = Modifier.fillMaxWidth(),
            label = "▶ Ejecutar en Termux Real (python3)",
            testTag = "python_run_in_termux_button"
        )

        val pyTitle = uiState.activeCtfMission?.title
            ?: uiState.activeLessonLab?.lessonTitle
            ?: uiState.activePythonScriptTitle
        val pyGoal = uiState.activeLessonLab?.objective
            ?: uiState.activeCtfMission?.let { "Resolver el reto CTF Python '${it.title}' sin errores." }
            ?: "Escribir y depurar el script defensivo '${uiState.activePythonScriptTitle}' en Python 3."
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SocraticTutorButton(
                context = SocraticChallengeContext(
                    challengeId = uiState.activeCtfMission?.ctfId
                        ?: uiState.activeLessonLab?.lessonId
                        ?: "python_${uiState.activePythonScriptTitle}",
                    domain = "Python",
                    title = pyTitle,
                    goal = pyGoal,
                    userAttempt = uiState.pythonCode.take(260)
                ),
                apiKey = uiState.userGeminiApiKey,
                onOpenSettings = onOpenProfileSettings,
                onWeakPointLogged = onLogWeakPoint,
                modifier = Modifier.weight(1f),
                label = "🧠 Pista IA",
                testTag = "python_socratic_hint_button"
            )
            SaveWriteupButton(
                labTitle = pyTitle,
                category = "Python",
                onSaveWriteup = onSaveWriteup,
                modifier = Modifier.weight(1f),
                label = "📓 Bitácora",
                testTag = "python_save_writeup_button"
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            shape = RoundedCornerShape(14.dp),
            color = CyberSurfaceElevated,
            border = BorderStroke(
                1.dp,
                if (uiState.pythonHasError) CyberRed.copy(alpha = 0.7f) else CyberBorder
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (uiState.pythonHasError) "Salida (Error detectado)" else "Salida de Consola Python (Skulpt)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uiState.pythonHasError) CyberRed else CyberCyan
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = uiState.pythonOutput,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 18.sp),
                    color = if (uiState.pythonHasError) CyberRed else CyberGreen,
                    modifier = Modifier.testTag("python_output_text")
                )
            }
        }

        PythonSavedScriptsCard(
            activeTitle = uiState.activePythonScriptTitle,
            savedScripts = uiState.savedPythonScripts,
            onSaveCurrentScript = onSaveCurrentScript,
            onLoadScript = onLoadSavedScript,
            onDeleteScript = onDeleteSavedScript
        )
    }
}

@Composable
private fun ConsoleGuidedModePanel(
    title: String,
    steps: List<GuidedStepItem>,
    insertButtonLabel: String,
    tagPrefix: String,
    showCommandAnatomy: Boolean = false,
    onInsertSample: (String) -> Unit,
    onRunInTermux: ((String) -> Unit)? = null,
    onAskMentor: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CyberCyanContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Modo guiado principiantes",
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberCyan
                    )
                }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${tagPrefix}_toggle"),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
                ) {
                    Text(if (expanded) "Ocultar" else "Ver guía", color = CyberCyan)
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    steps.forEach { step ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurface,
                            border = BorderStroke(1.dp, CyberBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Paso ${step.stepNumber}: ${step.title}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyberTextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                if (showCommandAnatomy) {
                                    CommandAnatomyBreakdown(
                                        command = step.commandOrCode,
                                        headerLabel = "Anatomía del comando",
                                        insertButtonLabel = insertButtonLabel,
                                        insertTestTag = "${tagPrefix}_insert_${step.stepNumber}",
                                        onInsertCommand = { cmd ->
                                            onInsertSample(cmd)
                                            expanded = false
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Cómo leer la salida: ${step.howToReadOutput}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberCyan
                                    )
                                    if (onRunInTermux != null) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        RunInTermuxButton(
                                            command = step.commandOrCode,
                                            onRunInTermux = onRunInTermux,
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "${tagPrefix}_termux_${step.stepNumber}"
                                        )
                                    }
                                } else {
                                    Text(
                                        text = step.commandOrCode,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGreen
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Qué significa: ${step.anatomyExplanation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Cómo leer la salida: ${step.howToReadOutput}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberCyan
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            onInsertSample(step.commandOrCode)
                                            expanded = false
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("${tagPrefix}_insert_${step.stepNumber}")
                                    ) {
                                        Text(insertButtonLabel, color = CyberGreen)
                                    }
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onAskMentor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("${tagPrefix}_mentor_help")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Pedir ayuda al Mentor",
                            tint = CyberAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Atascado? Pedir explicación sencilla al Mentor", color = CyberAmber)
                    }
                }
            }
        }
    }
}
