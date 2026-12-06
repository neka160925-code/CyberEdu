package com.example.ui.screens

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.model.ActiveLessonLab
import com.example.model.PracticeTarget
import com.example.model.PythonTemplate
import com.example.ui.components.StatusBadge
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
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var skulptReady by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        // Offline Skulpt WebView engine (100% local in assets, zero network calls)
        AndroidView(
            modifier = Modifier
                .size(1.dp)
                .alpha(0f),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.allowFileAccess = true
                    @Suppress("DEPRECATION")
                    settings.allowFileAccessFromFileURLs = true
                    settings.domStorageEnabled = true
                    addJavascriptInterface(
                        SkulptBridge(
                            onOutputCallback = onPythonOutput,
                            onErrorCallback = onPythonError,
                            onFinishedCallback = onPythonFinished
                        ),
                        "AndroidPythonBridge"
                    )
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            skulptReady = true
                        }
                    }
                    loadUrl("file:///android_asset/python_runner.html")
                    webViewRef = this
                }
            }
        )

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
                    onDismiss = onDismissActiveLessonLab
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            when (uiState.consoleMode) {
                ConsoleMode.TERMINAL -> SimulatedTerminalPane(
                    uiState = uiState,
                    onExecuteCommand = onExecuteTerminal,
                    onConsumePendingCommand = onConsumePendingTerminalCommand,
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
                            onPythonRunStarted()
                            val encoded = Base64.encodeToString(
                                uiState.pythonCode.toByteArray(Charsets.UTF_8),
                                Base64.NO_WRAP
                            )
                            wv.evaluateJavascript("window.runPythonCode('$encoded');", null)
                        } else {
                            onPythonError("El motor Skulpt aún está inicializando. Intenta en un segundo.")
                        }
                    },
                    onAskMentorReview = onAskMentorReviewPython,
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
private fun SimulatedTerminalPane(
    uiState: CyberLabUiState,
    onExecuteCommand: (String) -> Unit,
    onConsumePendingCommand: () -> Unit,
    modifier: Modifier = Modifier
) {
    var commandFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val listState = rememberLazyListState()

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

    LaunchedEffect(uiState.terminalHistory.size) {
        if (uiState.terminalHistory.isNotEmpty()) {
            listState.animateScrollToItem(uiState.terminalHistory.lastIndex)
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
    }
}

@Composable
private fun PythonRunnerPane(
    uiState: CyberLabUiState,
    skulptReady: Boolean,
    onUpdateCode: (String) -> Unit,
    onSelectTemplate: (PythonTemplate) -> Unit,
    onRunCode: () -> Unit,
    onAskMentorReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var codeFieldValue by remember { mutableStateOf(TextFieldValue(uiState.pythonCode)) }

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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.pythonTemplates.forEach { tpl ->
                FilterChip(
                    selected = uiState.pythonCode.trim() == tpl.code.trim(),
                    onClick = { onSelectTemplate(tpl) },
                    label = { Text(tpl.title, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("python_tpl_${tpl.id}"),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CyberSurface,
                        selectedContainerColor = CyberCyanContainer,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedLabelColor = CyberCyan
                    )
                )
            }
        }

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
                    text = "# script_etico.py (Python 3 local · soporta hashlib.sha256)",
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
                Text("Ejecutar Python")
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
                    text = if (uiState.pythonHasError) "Salida (Error detectado)" else "Salida de Consola Python",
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
    }
}
