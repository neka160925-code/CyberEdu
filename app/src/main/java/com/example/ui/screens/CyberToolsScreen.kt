package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CyberToolsEngine
import com.example.ui.components.CyberCard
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
import com.example.ui.theme.CyberRedContainer
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.roundToInt

private enum class CyberToolTab(
    val label: String,
    val icon: ImageVector
) {
    HASH_CODEC("Hashes y Codec", Icons.Default.Fingerprint),
    PASSWORDS("Claves", Icons.Default.Key),
    URL_INSPECTOR("Inspector URL", Icons.Default.Link),
    PORTS_SUBNET("Puertos y Red", Icons.Default.Lan)
}

@Composable
fun CyberToolsScreen(
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableStateOf(CyberToolTab.HASH_CODEC) }
    var clipboardBanner by remember { mutableStateOf<String?>(null) }
    val clipboardManager = LocalClipboardManager.current

    fun copyToClipboard(label: String, value: String) {
        clipboardManager.setText(AnnotatedString(value))
        clipboardBanner = "$label copiado al portapapeles"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = CyberCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Caja CyberTools",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Utilidades criptográficas y de red en Kotlin",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusBadge(
                            text = "100% Offline",
                            accentColor = CyberGreen,
                            containerColor = CyberGreenContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CyberToolTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    activeTab = tab
                                    clipboardBanner = null
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("tool_tab_${tab.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CyberSurfaceElevated,
                                    selectedContainerColor = CyberGreenContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedLabelColor = CyberGreen,
                                    iconColor = CyberCyan,
                                    selectedLeadingIconColor = CyberGreen
                                )
                            )
                        }
                    }

                    if (clipboardBanner != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = clipboardBanner.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGreen
                        )
                    }
                }
            }

            when (activeTab) {
                CyberToolTab.HASH_CODEC -> item {
                    HashAndCodecToolSection(onCopy = ::copyToClipboard)
                }
                CyberToolTab.PASSWORDS -> item {
                    PasswordAnalyzerToolSection(onCopy = ::copyToClipboard)
                }
                CyberToolTab.URL_INSPECTOR -> item {
                    UrlInspectorToolSection()
                }
                CyberToolTab.PORTS_SUBNET -> item {
                    PortsAndSubnetToolSection()
                }
            }
        }
    }
}

@Composable
private fun HashAndCodecToolSection(
    onCopy: (String, String) -> Unit
) {
    var rawText by rememberSaveable { mutableStateOf("CyberLab AI 2026") }
    var encodedInput by rememberSaveable { mutableStateOf("Q3liZXJMYWIgQUk=") }
    var decodedOutput by rememberSaveable { mutableStateOf<String?>(null) }
    var decodeError by rememberSaveable { mutableStateOf<String?>(null) }

    val hashResult = remember(rawText) { CyberToolsEngine.computeHashesAndEncodings(rawText) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(borderColor = CyberGreen.copy(alpha = 0.4f)) {
            Text(
                text = "Calculador de Hashes y Codificador",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Calcula resúmenes MD5, SHA-1, SHA-256, Base64 y Hexadecimal al instante sin conexión.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                label = { Text("Texto de entrada") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_hash_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                )
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("abc", "CyberLab", "admin123").forEach { sample ->
                    FilterChip(
                        selected = rawText == sample,
                        onClick = { rawText = sample },
                        label = { Text(sample, fontFamily = JetBrainsMonoFontFamily) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            CopyableOutputRow("SHA-256 (Recomendado)", hashResult.sha256, CyberGreen) {
                onCopy("SHA-256", hashResult.sha256)
            }
            CopyableOutputRow("SHA-1 (Legado)", hashResult.sha1, CyberAmber) {
                onCopy("SHA-1", hashResult.sha1)
            }
            CopyableOutputRow("MD5 (Solo integridad básica)", hashResult.md5, CyberAmber) {
                onCopy("MD5", hashResult.md5)
            }
            CopyableOutputRow("Base64", hashResult.base64Encoded, CyberCyan) {
                onCopy("Base64", hashResult.base64Encoded)
            }
            CopyableOutputRow("Hexadecimal", hashResult.hexEncoded, CyberCyan) {
                onCopy("Hex", hashResult.hexEncoded)
            }
        }

        CyberCard(borderColor = CyberCyan.copy(alpha = 0.4f)) {
            Text(
                text = "Decodificador Base64 y Hex",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = encodedInput,
                onValueChange = {
                    encodedInput = it
                    decodeError = null
                },
                label = { Text("Cadena Base64 o Hexadecimal") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_decode_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        CyberToolsEngine.decodeBase64(encodedInput)
                            .onSuccess {
                                decodedOutput = it
                                decodeError = null
                            }
                            .onFailure {
                                decodeError = "Base64 inválido: verifica los caracteres '=' o longitud."
                            }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("tools_decode_base64_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyanContainer,
                        contentColor = CyberCyan
                    )
                ) {
                    Text("Decodificar Base64")
                }
                OutlinedButton(
                    onClick = {
                        CyberToolsEngine.decodeHex(encodedInput)
                            .onSuccess {
                                decodedOutput = it
                                decodeError = null
                            }
                            .onFailure {
                                decodeError = it.message ?: "Hexadecimal inválido (usa 0-9 y A-F pares)."
                            }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("tools_decode_hex_btn"),
                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.55f))
                ) {
                    Text("Decodificar Hex", color = CyberGreen)
                }
            }

            if (decodeError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = decodeError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberRed
                )
            }
            if (decodedOutput != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyberBackground,
                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Resultado: $decodedOutput",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberGreen,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CopyableOutputRow(
    label: String,
    value: String,
    accent: Color,
    onCopy: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        color = CyberBackground,
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copiar $label",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PasswordAnalyzerToolSection(
    onCopy: (String, String) -> Unit
) {
    var password by rememberSaveable { mutableStateOf("CasaLab#2026Segura") }
    var lengthFloat by rememberSaveable { mutableFloatStateOf(16f) }
    var includeUpper by rememberSaveable { mutableStateOf(true) }
    var includeDigits by rememberSaveable { mutableStateOf(true) }
    var includeSymbols by rememberSaveable { mutableStateOf(true) }

    val analysis = remember(password) { CyberToolsEngine.analyzePassword(password) }
    val strengthColor = when {
        analysis.entropyBits < 35 -> CyberRed
        analysis.entropyBits < 52 -> CyberAmber
        else -> CyberGreen
    }
    val progress = (analysis.entropyBits / 90.0).toFloat().coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(borderColor = strengthColor.copy(alpha = 0.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Analizador de Contraseñas", style = MaterialTheme.typography.titleMedium)
                StatusBadge(
                    text = analysis.strengthLabel,
                    accentColor = strengthColor,
                    containerColor = if (strengthColor == CyberGreen) CyberGreenContainer else if (strengthColor == CyberAmber) CyberAmberContainer else CyberRedContainer
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Prueba o pega una contraseña (local)") },
                trailingIcon = {
                    IconButton(onClick = { onCopy("Contraseña", password) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar contraseña", tint = CyberCyan)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_password_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = strengthColor,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = strengthColor,
                trackColor = CyberBorder
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Entropía: ${analysis.entropyBits.roundToInt()} bits",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
                Text(
                    text = "Resistencia: ${analysis.estimatedCrackTime}",
                    style = MaterialTheme.typography.labelMedium,
                    color = strengthColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            analysis.checks.forEach { (label, passed) ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (passed) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (passed) CyberGreen else CyberAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (passed) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
            Text("Generador Criptográfico (SecureRandom)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Longitud: ${lengthFloat.roundToInt()} caracteres",
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan
            )
            Slider(
                value = lengthFloat,
                onValueChange = { lengthFloat = it },
                valueRange = 8f..24f,
                steps = 15,
                colors = SliderDefaults.colors(
                    thumbColor = CyberGreen,
                    activeTrackColor = CyberGreen,
                    inactiveTrackColor = CyberBorder
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = includeUpper,
                    onClick = { includeUpper = !includeUpper },
                    label = { Text("Mayúsculas (A-Z)") }
                )
                FilterChip(
                    selected = includeDigits,
                    onClick = { includeDigits = !includeDigits },
                    label = { Text("Números (0-9)") }
                )
                FilterChip(
                    selected = includeSymbols,
                    onClick = { includeSymbols = !includeSymbols },
                    label = { Text("Símbolos (!@#)") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    password = CyberToolsEngine.generateSecurePassword(
                        length = lengthFloat.roundToInt(),
                        includeUppercase = includeUpper,
                        includeDigits = includeDigits,
                        includeSymbols = includeSymbols
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("tools_generate_password_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generar Clave Segura")
            }
        }
    }
}

@Composable
private fun UrlInspectorToolSection() {
    var urlInput by rememberSaveable { mutableStateOf("http://banc0-seguro-alerta.com/verificar-clave") }
    val result = remember(urlInput) { CyberToolsEngine.inspectUrl(urlInput) }
    val accent = when {
        result.riskScore >= 50 -> CyberRed
        result.riskScore >= 20 -> CyberAmber
        else -> CyberGreen
    }
    val container = when {
        result.riskScore >= 50 -> CyberRedContainer
        result.riskScore >= 20 -> CyberAmberContainer
        else -> CyberGreenContainer
    }

    CyberCard(borderColor = accent.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Inspector de URLs Anti-Phishing", style = MaterialTheme.typography.titleMedium)
            StatusBadge(
                text = "${result.riskScore}% riesgo",
                accentColor = accent,
                containerColor = container
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Detecta suplantación de dominio (typosquatting), HTTP inseguro, acortadores e IPs directas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("URL a analizar") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tools_url_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            )
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "http://banc0-seguro-alerta.com/verificar",
                "https://bit.ly/3xPaqueteUrgente",
                "https://myaccount.google.com/security"
            ).forEach { sample ->
                FilterChip(
                    selected = urlInput == sample,
                    onClick = { urlInput = sample },
                    label = { Text(sample.substringAfter("://").take(26)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberBackground,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Veredicto: ${result.verdict}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = "Host real detectado: ${result.normalizedHost}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberCyan
                )
                result.findings.forEach { (findingText, isDanger) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDanger) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isDanger) CyberAmber else CyberGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = findingText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortsAndSubnetToolSection() {
    var cidrInput by rememberSaveable { mutableStateOf("192.168.1.0/24") }
    var portQuery by rememberSaveable { mutableStateOf("") }

    val subnetResult = remember(cidrInput) { CyberToolsEngine.calculateSubnet(cidrInput) }
    val allPorts = remember { CyberToolsEngine.getPortDictionary() }
    val filteredPorts = remember(allPorts, portQuery) {
        val q = portQuery.trim().lowercase()
        if (q.isEmpty()) allPorts
        else allPorts.filter {
            it.port.toString().contains(q) ||
                it.service.lowercase().contains(q) ||
                it.description.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(borderColor = CyberGreen.copy(alpha = 0.45f)) {
            Text("Calculadora de Subredes IPv4 (CIDR)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = cidrInput,
                onValueChange = { cidrInput = it },
                label = { Text("Red CIDR (ej. 192.168.1.0/24)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_subnet_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("192.168.1.0/24", "10.0.0.0/16", "192.168.10.0/28").forEach { preset ->
                    FilterChip(
                        selected = cidrInput == preset,
                        onClick = { cidrInput = preset },
                        label = { Text(preset, fontFamily = JetBrainsMonoFontFamily) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            subnetResult.onSuccess { sub ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberBackground,
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SubnetRow("Red CIDR:", sub.cidrNotation)
                        SubnetRow("Máscara:", sub.subnetMask)
                        SubnetRow("Rango útil:", "${sub.firstHost} - ${sub.lastHost}")
                        SubnetRow("Broadcast:", sub.broadcastAddress)
                        SubnetRow("Hosts utilizables:", "${sub.usableHosts} dispositivos")
                    }
                }
            }.onFailure { err ->
                Text(
                    text = err.message ?: "Formato CIDR inválido.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberRed
                )
            }
        }

        CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
            Text("Diccionario de Puertos TCP / UDP", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = portQuery,
                onValueChange = { portQuery = it },
                placeholder = { Text("Filtrar por puerto o servicio (22, Telnet, 443...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberCyan) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_port_search"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredPorts.forEach { entry ->
                    val riskColor = if (entry.isHighRisk) CyberAmber else CyberGreen
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberBackground,
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Puerto ${entry.port} (${entry.protocol}) · ${entry.service}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberCyan
                                )
                                StatusBadge(
                                    text = entry.riskLevel,
                                    accentColor = riskColor,
                                    containerColor = if (entry.isHighRisk) CyberAmberContainer else CyberGreenContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubnetRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall, color = CyberGreen)
    }
}
