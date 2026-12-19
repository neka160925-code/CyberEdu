package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CyberAdvancedModules
import com.example.data.PhishingSignal
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalCodeBox
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberAmberContainer
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberGreenContainer
import com.example.ui.theme.CyberRed
import com.example.ui.theme.CyberRedContainer
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFontFamily

// =========================================================================
// 1. SIMULADOR INTERACTIVO: ¿REAL O PHISHING?
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PhishingSimulatorScreen(
    onBack: () -> Unit,
    onCompleted: () -> Unit
) {
    val cases = remember { CyberAdvancedModules.getPhishingCases() }
    val answers = remember { mutableStateMapOf<String, Boolean>() }
    val inspectedUrls = remember { mutableStateMapOf<String, Boolean>() }
    val selectedSignalsMap = remember { mutableStateMapOf<String, Set<PhishingSignal>>() }
    val correctCount = cases.count { c -> answers[c.id] == c.isPhishing }
    val allAnswered = answers.size == cases.size

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Módulo 5 · Ingeniería Social", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        Text("Simulador: Detección de Phishing", style = MaterialTheme.typography.titleMedium)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("phishing_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberSurface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    CyberCard(borderColor = CyberCyan.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phishing, contentDescription = null, tint = CyberCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Inspecciona remitente, URL y señales", style = MaterialTheme.typography.titleMedium)
                            }
                            StatusBadge(
                                text = "$correctCount/${cases.size} aciertos",
                                accentColor = if (correctCount == cases.size) CyberGreen else CyberCyan,
                                containerColor = if (correctCount == cases.size) CyberGreenContainer else CyberCyanContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "1) Revisa el texto visible y despliega la URL real de destino para detectar redirecciones. 2) Marca las señales de alerta que encuentres. 3) Decide si es Real o Phishing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(cases, key = { it.id }) { item ->
                    val chosen = answers[item.id]
                    val isRight = chosen != null && chosen == item.isPhishing
                    val isUrlInspected = inspectedUrls[item.id] == true || chosen != null
                    val selectedSignals = selectedSignalsMap[item.id] ?: emptySet()
                    val hasRedirectMismatch = item.visibleLinkText != item.urlPreview &&
                        !item.urlPreview.startsWith("Sin enlace", ignoreCase = true)
                    val border = when {
                        chosen == null -> CyberBorder
                        isRight -> CyberGreen.copy(alpha = 0.65f)
                        else -> CyberRed.copy(alpha = 0.65f)
                    }

                    CyberCard(borderColor = border) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(item.channel, CyberCyan, CyberCyanContainer)
                            if (chosen != null) {
                                StatusBadge(
                                    text = if (isRight) "Veredicto Correcto" else "Revisa pistas",
                                    accentColor = if (isRight) CyberGreen else CyberRed,
                                    containerColor = if (isRight) CyberGreenContainer else CyberRedContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "De: ${item.sender}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberAmber
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.subject, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(item.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Enlace visible vs Destino real (simula pasar cursor / mantener pulsado)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberBackground,
                            border = BorderStroke(1.dp, CyberBorder)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Link, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Enlace visible: ${item.visibleLinkText}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = { inspectedUrls[item.id] = !(inspectedUrls[item.id] ?: false) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("phishing_inspect_url_${item.id}"),
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isUrlInspected) "Destino real desplegado" else "Inspeccionar destino real (URL / Redirección)",
                                        color = CyberCyan
                                    )
                                }
                                if (isUrlInspected) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (hasRedirectMismatch) CyberAmberContainer.copy(alpha = 0.4f) else CyberSurfaceElevated,
                                        border = BorderStroke(1.dp, if (hasRedirectMismatch) CyberAmber else CyberBorder)
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                            Text(
                                                text = "Destino real: ${item.urlPreview}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (hasRedirectMismatch) CyberAmber else CyberGreen
                                            )
                                            if (hasRedirectMismatch) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "Ojo: El texto visible no coincide con la URL real de destino.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyberAmber
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Selector interactivo de señales de alerta
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Marca las señales de alerta que detectes:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PhishingSignal.entries.forEach { signal ->
                                val isSelected = signal in selectedSignals
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val next = if (isSelected) selectedSignals - signal else selectedSignals + signal
                                        selectedSignalsMap[item.id] = next
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("phishing_signal_${item.id}_${signal.name.lowercase()}"),
                                    label = { Text(signal.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = CyberSurfaceElevated,
                                        selectedContainerColor = CyberAmberContainer,
                                        selectedLabelColor = CyberAmber,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    answers[item.id] = false
                                    if (answers.size == cases.size) onCompleted()
                                },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("phishing_real_${item.id}"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                border = BorderStroke(1.dp, if (chosen == false) CyberGreen else CyberBorder)
                            ) {
                                Icon(Icons.Default.MarkEmailRead, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Es Real",
                                    color = CyberGreen,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Button(
                                onClick = {
                                    answers[item.id] = true
                                    if (answers.size == cases.size) onCompleted()
                                },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("phishing_fake_${item.id}"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (chosen == true) CyberRed else CyberRedContainer,
                                    contentColor = if (chosen == true) CyberBackground else CyberRed
                                ),
                                border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Es Phishing",
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (chosen != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val matchedSignals = selectedSignals.intersect(item.expectedSignals)
                            val signalSummary = if (item.expectedSignals.isEmpty()) {
                                if (selectedSignals.isEmpty()) {
                                    "Señales: Perfecto, no marcaste falsas alarmas en un mensaje legítimo."
                                } else {
                                    "Señales: Este mensaje era legítimo (no tenía señales reales de phishing)."
                                }
                            } else {
                                "Señales clave detectadas: ${matchedSignals.size}/${item.expectedSignals.size} (${item.expectedSignals.joinToString(" · ") { it.label }})"
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isRight) CyberGreenContainer.copy(alpha = 0.35f) else CyberAmberContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, if (isRight) CyberGreen.copy(alpha = 0.6f) else CyberAmber.copy(alpha = 0.6f))
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text(
                                        text = item.explanation,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = if (isRight) CyberGreen else CyberAmber
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = signalSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    item.redFlags.forEach { flag ->
                                        Text("• $flag", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                if (allAnswered) {
                    item {
                        Button(
                            onClick = {
                                onCompleted()
                                onBack()
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("phishing_finish_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = CyberBackground)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Completar Simulador (+75 XP)")
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 2. LABORATORIO INTERACTIVO WEB (SQLi Y XSS DEFENSIVO)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebSecuritySimScreen(
    onBack: () -> Unit,
    onCompleted: () -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = SQLi, 1 = XSS
    var isSecureCode by remember { mutableStateOf(false) }

    var sqlUserInput by remember { mutableStateOf("admin' OR '1'='1") }
    var sqlPassInput by remember { mutableStateOf("cualquiera") }
    var sqlTestedVulnerable by remember { mutableStateOf(false) }
    var sqlTestedSecure by remember { mutableStateOf(false) }

    var xssSearchInput by remember { mutableStateOf("<script>alert('Cookie robada')</script>") }
    var xssTestedVulnerable by remember { mutableStateOf(false) }
    var xssTestedSecure by remember { mutableStateOf(false) }

    val escapedUser = sqlUserInput.replace("'", "''")
    val vulnerableQuery = "SELECT id, user, role FROM usuarios\nWHERE user = '$sqlUserInput'\n  AND pass = '$sqlPassInput';"
    val safeQuery = "SELECT id, user, role FROM usuarios\nWHERE user = ? AND pass = ?;\n-- Parámetros enlazados seguros: [\"$sqlUserInput\", \"***\"]"
    val sqliBypassed = !isSecureCode && (
        sqlUserInput.contains("' OR '1'='1", ignoreCase = true) ||
            sqlUserInput.contains("' OR 1=1", ignoreCase = true) ||
            sqlUserInput.contains("UNION SELECT", ignoreCase = true) ||
            sqlUserInput.contains("'--", ignoreCase = true)
        )

    val sanitizedXss = xssSearchInput
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
    val xssTriggered = !isSecureCode && (
        xssSearchInput.contains("<script", ignoreCase = true) ||
            xssSearchInput.contains("onerror=", ignoreCase = true) ||
            xssSearchInput.contains("onload=", ignoreCase = true)
        )

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Laboratorio Interactivo Web · Sandbox Seguro", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        Text("SQLi y XSS Defensivo", style = MaterialTheme.typography.titleMedium)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("websec_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberSurface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = mode == 0,
                            onClick = { mode = 0 },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("websec_tab_sqli")
                        ) { Text("Login · SQL Injection") }
                        SegmentedButton(
                            selected = mode == 1,
                            onClick = { mode = 1 },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("websec_tab_xss")
                        ) { Text("Buscador · XSS") }
                    }
                }

                // Comparador Modo Vulnerable vs Modo Protegido
                item {
                    CyberCard(
                        borderColor = if (isSecureCode) CyberGreen.copy(alpha = 0.65f) else CyberRed.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Modo de Ejecución del Servidor",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StatusBadge(
                                text = if (isSecureCode) "MODO PROTEGIDO" else "MODO VULNERABLE",
                                accentColor = if (isSecureCode) CyberGreen else CyberRed,
                                containerColor = if (isSecureCode) CyberGreenContainer else CyberRedContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = !isSecureCode,
                                onClick = { isSecureCode = false },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.testTag("websec_mode_vulnerable"),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = CyberRedContainer,
                                    activeContentColor = CyberRed
                                )
                            ) { Text("Vulnerable") }
                            SegmentedButton(
                                selected = isSecureCode,
                                onClick = {
                                    isSecureCode = true
                                    if (mode == 0) sqlTestedSecure = true else xssTestedSecure = true
                                },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.testTag("websec_mode_protected"),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = CyberGreenContainer,
                                    activeContentColor = CyberGreen
                                )
                            ) { Text("Protegido") }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isSecureCode) {
                                "Activado: Consultas parametrizadas (?) + Escapado HTML + Cabecera CSP. Prueba los mismos payloads para ver cómo quedan neutralizados."
                            } else {
                                "Activado: Concatenación directa sin validar. Prueba un payload clásico y luego cambia a 'Protegido' para comparar."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (mode == 0) {
                    item {
                        CyberCard {
                            // Mock browser URL bar
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberBackground,
                                border = BorderStroke(1.dp, CyberBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "🔒 https://portal.casalab.sandbox/login",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Payloads clásicos de prueba (1 toque):", style = MaterialTheme.typography.labelMedium, color = CyberAmber)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "ana",
                                    "admin' OR '1'='1",
                                    "admin'--",
                                    "' UNION SELECT user,pass --"
                                ).forEach { payload ->
                                    FilterChip(
                                        selected = sqlUserInput == payload,
                                        onClick = { sqlUserInput = payload },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                        label = { Text(payload, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(containerColor = CyberSurfaceElevated, labelColor = CyberCyan)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = sqlUserInput,
                                onValueChange = { sqlUserInput = it },
                                label = { Text("Campo Usuario") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("sqli_user_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = sqlPassInput,
                                onValueChange = { sqlPassInput = it },
                                label = { Text("Campo Contraseña") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (isSecureCode) sqlTestedSecure = true else sqlTestedVulnerable = true
                                    if (sqlTestedVulnerable && sqlTestedSecure) onCompleted()
                                },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("sqli_test_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSecureCode) CyberGreen else CyberCyan,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simular Petición POST /login")
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            TerminalCodeBox(
                                title = if (isSecureCode) "Consulta SQL Protegida (Parametrizada)" else "Consulta SQL Vulnerable (Concatenada)",
                                code = if (isSecureCode) safeQuery else vulnerableQuery
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            // Visual Simulated Database Output
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (sqliBypassed) CyberRedContainer else CyberGreenContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, if (sqliBypassed) CyberRed else CyberGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = when {
                                            sqliBypassed -> "IMPACTO: INYECCIÓN SQL EXITOSA (BYPASS DE LOGIN)"
                                            isSecureCode -> "DEFENSA EXITOSA: ATAQUE SQLi NEUTRALIZADO"
                                            else -> "Respuesta normal de Base de Datos"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (sqliBypassed) CyberRed else CyberGreen
                                    )
                                    Text(
                                        text = when {
                                            sqliBypassed -> "Filas filtradas sin contraseña:\n• id=1 | user=admin | role=SUPERADMIN\n• id=2 | user=carlos | role=SOC_ANALYST\nCambia arriba a 'Protegido' para ver cómo se detiene."
                                            isSecureCode -> "El motor buscó el texto literal \"$escapedUser\" como dato y NO como instrucción SQL. Filas devueltas: 0 · Acceso denegado."
                                            else -> "Usuario '$sqlUserInput' evaluado normalmente. Prueba el chip \"admin' OR '1'='1\"."
                                        },
                                        fontFamily = if (sqliBypassed) JetBrainsMonoFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }

                    // Comparativa directa de código Vulnerable vs Protegido
                    item {
                        CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                            Text("Comparativa de Código: Vulnerable vs Protegido", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            TerminalCodeBox(
                                title = "❌ VULNERABLE (Concatenación directa)",
                                code = "sql = f\"SELECT * FROM usuarios WHERE user = '{usuario}' AND pass = '{clave}'\"\ncursor.execute(sql)"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TerminalCodeBox(
                                title = "✅ PROTEGIDO (Consultas Parametrizadas)",
                                code = "cursor.execute(\n    \"SELECT * FROM usuarios WHERE user = ? AND pass = ?\",\n    (usuario, hash_clave)\n)"
                            )
                        }
                    }
                } else {
                    item {
                        CyberCard {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberBackground,
                                border = BorderStroke(1.dp, CyberBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "🔒 https://portal.casalab.sandbox/buscar?q=...",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Payloads XSS de prueba (1 toque):", style = MaterialTheme.typography.labelMedium, color = CyberAmber)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "router wifi",
                                    "<script>alert('Cookie robada')</script>",
                                    "<img src=x onerror=alert('XSS')>"
                                ).forEach { payload ->
                                    FilterChip(
                                        selected = xssSearchInput == payload,
                                        onClick = { xssSearchInput = payload },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                        label = { Text(payload.take(26), fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(containerColor = CyberSurfaceElevated, labelColor = CyberCyan)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = xssSearchInput,
                                onValueChange = { xssSearchInput = it },
                                label = { Text("Término de búsqueda o comentario") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("xss_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (isSecureCode) xssTestedSecure = true else xssTestedVulnerable = true
                                    onCompleted()
                                },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("xss_test_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSecureCode) CyberGreen else CyberCyan,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Text("Renderizar en Navegador Simulado")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            TerminalCodeBox(
                                title = "HTML Enviado al Navegador",
                                code = if (isSecureCode) {
                                    "<p>Resultados para: $sanitizedXss</p>\n<!-- Content-Security-Policy: script-src 'self' -->"
                                } else {
                                    "<p>Resultados para: $xssSearchInput</p>\n<!-- SIN ESCAPADO: el navegador ejecuta etiquetas <script> / onerror -->"
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (xssTriggered) CyberRedContainer else CyberGreenContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, if (xssTriggered) CyberRed else CyberGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (xssTriggered) {
                                            "[VENTANA JS EJECUTADA · XSS REFLEJADO]"
                                        } else {
                                            "[NAVEGADOR PROTEGIDO · ESCAPADO HTML + CSP]"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (xssTriggered) CyberRed else CyberGreen
                                    )
                                    Text(
                                        text = if (xssTriggered) {
                                            "El script no autorizado corrió dentro de la sesión del usuario. Podría robar cookies sin HttpOnly o redirigir al usuario a un sitio falso. Cambia a 'Protegido' arriba."
                                        } else {
                                            "Salida segura visible: \"Resultados para: $xssSearchInput\". Los caracteres < y > fueron convertidos a entidades (&lt; &gt;) y ningún script se ejecutó."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }

                    item {
                        CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                            Text("Comparativa de Código: XSS Vulnerable vs Protegido", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            TerminalCodeBox(
                                title = "❌ VULNERABLE (innerHTML sin sanitizar)",
                                code = "resultado.innerHTML = \"Resultados para: \" + query;"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TerminalCodeBox(
                                title = "✅ PROTEGIDO (textContent + html.escape + CSP)",
                                code = "# Backend Python:\nseguro = html.escape(query)\n# Frontend JS:\nresultado.textContent = \"Resultados para: \" + query"
                            )
                        }
                    }
                }

                if ((sqlTestedVulnerable && sqlTestedSecure) || (xssTestedVulnerable || xssTestedSecure)) {
                    item {
                        Button(
                            onClick = {
                                onCompleted()
                                onBack()
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("websec_finish_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = CyberBackground)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Finalizar Lab Web (+75 XP)")
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 3. SIMULADOR INTERACTIVO: METADATOS EXIF Y ESTEGANOGRAFÍA
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MetadataSimScreen(
    onBack: () -> Unit,
    onCompleted: () -> Unit
) {
    val sampleFiles = remember { CyberAdvancedModules.getSamplePhotos() }
    var selectedFileId by remember { mutableStateOf(sampleFiles.first().id) }
    val cleanedIds = remember { mutableStateMapOf<String, Boolean>() }
    val inspectedIds = remember { mutableStateMapOf<String, Boolean>() }
    var customHiddenText by remember { mutableStateOf("Hola_Mundo_Etico") }
    var encodedBinaryPreview by remember { mutableStateOf<String?>(null) }

    val selectedFile = sampleFiles.first { it.id == selectedFileId }
    val isInspected = inspectedIds[selectedFile.id] == true
    val isCleaned = cleanedIds[selectedFile.id] == true

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Módulo 7 · Privacidad Forense", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        Text("Inspector EXIF y Esteganografía", style = MaterialTheme.typography.titleMedium)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("metadata_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberSurface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                        Text("Selecciona un archivo de prueba", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        sampleFiles.forEach { file ->
                            val selected = file.id == selectedFileId
                            val cleaned = cleanedIds[file.id] == true
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedFileId = file.id }
                                    .testTag("metadata_file_${file.id}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) CyberCyanContainer else CyberSurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) CyberCyan else CyberBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = file.filename,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) CyberCyan else MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(file.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusBadge(
                                        text = if (cleaned) "Limpia" else "Con datos",
                                        accentColor = if (cleaned) CyberGreen else CyberAmber,
                                        containerColor = if (cleaned) CyberGreenContainer else CyberAmberContainer
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    CyberCard {
                        Text("Análisis de ${selectedFile.filename}", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    inspectedIds[selectedFile.id] = true
                                    if (cleanedIds.values.any { it }) onCompleted()
                                },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("inspect_exif_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
                            ) {
                                Icon(Icons.Default.ImageSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Inspeccionar",
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Button(
                                onClick = {
                                    cleanedIds[selectedFile.id] = true
                                    onCompleted()
                                },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("clean_exif_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = CyberBackground)
                            ) {
                                Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Limpiar EXIF",
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (isInspected || isCleaned) {
                            Spacer(modifier = Modifier.height(12.dp))
                            val exifText = if (isCleaned) {
                                """
                                [Estado] METADATOS ELIMINADOS (Archivo sanitizado)
                                Cámara:      [Eliminado]
                                Fecha/Hora:  [Eliminado]
                                GPS:         [Eliminado - Sin ubicación]
                                Software:    [Eliminado]
                                Canal LSB:   [Normalizado / Limpio]
                                """.trimIndent()
                            } else {
                                """
                                Cámara:      ${selectedFile.camera}
                                Fecha/Hora:  ${selectedFile.timestamp}
                                GPS:         ${selectedFile.gpsLocation}
                                Software:    ${selectedFile.software}
                                Canal LSB:   ${selectedFile.hiddenStegoMessage ?: "Sin mensaje oculto detectado"}
                                """.trimIndent()
                            }
                            TerminalCodeBox(title = "visor_metadatos_exif", code = exifText)

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isCleaned) {
                                    "Archivo seguro para compartir públicamente sin exponer tu ubicación ni tu dispositivo."
                                } else {
                                    selectedFile.riskSummary
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCleaned) CyberGreen else CyberAmber
                            )
                        }
                    }
                }

                item {
                    CyberCard(borderColor = CyberGreen.copy(alpha = 0.4f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = CyberGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Taller LSB: Cómo se oculta un texto en píxeles", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Cada letra se convierte a binario (8 bits) y cada bit reemplaza el último bit de un píxel de color.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customHiddenText,
                            onValueChange = { customHiddenText = it.take(24) },
                            label = { Text("Mensaje corto a codificar (máx. 24 caracteres)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("stego_message_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val bits = customHiddenText.take(6).map { ch ->
                                    ch.code.toString(2).padStart(8, '0')
                                }.joinToString(" ")
                                encodedBinaryPreview = "Bits ocultados en píxeles LSB (primeros 6 caracteres):\n$bits\n\nEjemplo píxel: RGB(120, 200, 64) -> último bit alterado según texto."
                                onCompleted()
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("encode_stego_button"),
                            border = BorderStroke(1.dp, CyberGreen)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simular Codificación LSB", color = CyberGreen)
                        }
                        if (encodedBinaryPreview != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TerminalCodeBox(title = "buffer_pixeles_lsb", code = encodedBinaryPreview!!)
                        }
                    }
                }
            }
        }
    }
}
