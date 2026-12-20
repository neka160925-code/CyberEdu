package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WebOwaspBrowserState
import com.example.data.WebOwaspPortalEngine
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
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

/**
 * Interactive simulated mini-browser paired with the terminal for Module 10
 * (🌐 Auditoría Web y OWASP Lab — http://portal-auditoria.lab).
 * Lets the student edit URL paths/query params, inspect live HTTP status + headers + body,
 * view real-time server logs, and send the inspected URL straight to curl in the terminal.
 */
@Composable
fun WebPortalMiniBrowserCard(
    browserState: WebOwaspBrowserState,
    activeLessonId: String?,
    compactByKeyboard: Boolean,
    onNavigateUrl: (String) -> Unit,
    onSendCurlToTerminal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var urlInput by remember { mutableStateOf(browserState.currentUrl) }
    var isExpanded by rememberSaveable(activeLessonId) { mutableStateOf(true) }
    var selectedTab by rememberSaveable(activeLessonId) { mutableIntStateOf(0) } // 0 = HTTP, 1 = Logs

    LaunchedEffect(browserState.currentUrl) {
        urlInput = browserState.currentUrl
    }

    val response = browserState.lastResponse
    val presets = remember(activeLessonId) {
        WebOwaspPortalEngine.getQuickPresetsForLesson(activeLessonId)
    }

    val statusColor = when {
        response.statusCode in 200..299 && !response.isRiskDetected -> CyberGreen
        response.statusCode == 403 -> CyberGreen
        response.statusCode >= 500 || response.isRiskDetected -> CyberRed
        else -> CyberAmber
    }
    val statusContainer = when (statusColor) {
        CyberGreen -> CyberGreenContainer
        CyberRed -> CyberRedContainer
        else -> CyberAmberContainer
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("web_owasp_mini_browser_card"),
        shape = RoundedCornerShape(14.dp),
        color = CyberSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (response.isRiskDetected) CyberAmber.copy(alpha = 0.65f) else CyberCyan.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Top interactive URL bar (always visible, compact 48dp height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (response.isRiskDetected) Icons.Default.Warning else Icons.Default.Lock,
                    contentDescription = if (response.isRiskDetected) "Riesgo web detectado" else "Respuesta protegida",
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(CyberBackground)
                        .border(1.dp, CyberBorder, RoundedCornerShape(9.dp))
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = CyberTextPrimary,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp
                        ),
                        cursorBrush = SolidColor(CyberCyan),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = { onNavigateUrl(urlInput) }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("web_portal_url_input")
                    )
                }

                IconButton(
                    onClick = { onNavigateUrl(urlInput) },
                    modifier = Modifier.testTag("web_portal_go_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Cargar URL simulada",
                        tint = CyberGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.testTag("web_portal_toggle_expand_button")
                ) {
                    Icon(
                        imageVector = if (isExpanded && !compactByKeyboard) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Contraer navegador simulado" else "Expandir navegador simulado",
                        tint = CyberCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Expandable interactive body (auto-collapses while terminal keyboard is open so terminal stays visible)
            AnimatedVisibility(visible = isExpanded && !compactByKeyboard) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Quick editable path/parameter presets
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presets.forEach { preset ->
                            val isSelected = browserState.currentUrl.equals(preset.url, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { onNavigateUrl(preset.url) }
                                    .testTag("web_portal_preset_${preset.label}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    modifier = Modifier.height(28.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) CyberCyanContainer else CyberSurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) CyberCyan else CyberBorder
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = preset.label,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) CyberCyan else CyberTextSecondary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // HTTP status + Vista HTTP / Logs Servidor switcher + Send curl action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBadge(
                            text = "${response.statusCode} ${response.statusText}",
                            accentColor = statusColor,
                            containerColor = statusContainer
                        )

                        MiniBrowserTabChip(
                            label = "HTTP",
                            icon = Icons.Default.Language,
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            testTag = "web_portal_tab_http"
                        )

                        MiniBrowserTabChip(
                            label = "Logs (${browserState.serverLogs.size})",
                            icon = Icons.Default.ReceiptLong,
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            testTag = "web_portal_tab_logs"
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        TextButton(
                            onClick = { onSendCurlToTerminal(response.suggestedCurlCommand) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("web_portal_send_curl_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = CyberGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "curl",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberGreen,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Content viewport (capped height so Terminal below ALWAYS keeps generous space)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 78.dp, max = 128.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF0A1118),
                        border = BorderStroke(1.dp, CyberBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (selectedTab == 0) {
                                Text(
                                    text = response.pageTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyberTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = response.bodyPreview,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    ),
                                    color = CyberCyan
                                )
                                Text(
                                    text = "Cabeceras: " + response.headers.joinToString(" · ") { "${it.first}: ${it.second}" },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp
                                    ),
                                    color = CyberTextSecondary
                                )
                                Text(
                                    text = response.securityNote,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = statusColor
                                )
                            } else {
                                Text(
                                    text = "Registros en tiempo real · portal-auditoria.lab",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberCyan
                                )
                                browserState.serverLogs.takeLast(12).reversed().forEach { logLine ->
                                    val logColor = when {
                                        logLine.contains("ALERTA", ignoreCase = true) || logLine.contains("500") -> CyberRed
                                        logLine.contains("403") || logLine.contains("CONFIG") || logLine.contains("OK") -> CyberGreen
                                        else -> CyberTextSecondary
                                    }
                                    Text(
                                        text = logLine,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            lineHeight = 14.sp
                                        ),
                                        color = logColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniBrowserTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.height(28.dp),
            shape = RoundedCornerShape(8.dp),
            color = if (selected) CyberCyanContainer else CyberSurfaceElevated,
            border = BorderStroke(1.dp, if (selected) CyberCyan else CyberBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) CyberCyan else CyberTextSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) CyberCyan else CyberTextSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
