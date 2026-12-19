package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HomeAuditChecklistStep
import com.example.data.LocalVulnerableHttpServer
import com.example.data.RealNetworkAuditEngine
import com.example.data.RouterRiskRating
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
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.RealAuditLabState

@Composable
fun RouterGatewayAuditSection(
    state: RealAuditLabState,
    onGatewayIpChange: (String) -> Unit,
    onRunGatewayAudit: () -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(borderColor = CyberCyan.copy(alpha = 0.6f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Router, contentDescription = "Auditor de router", tint = CyberCyan, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Auditor Automático de Mi Router / Gateway",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Detecta la puerta de enlace de tu Wi-Fi y verifica en vivo si tiene abiertos puertos inseguros (21 FTP, 22 SSH, 23 Telnet, 80 HTTP, 8080 Admin).",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = state.detectedGatewayIp,
                onValueChange = onGatewayIpChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("router_gateway_ip_input"),
                singleLine = true,
                label = { Text("IP Puerta de Enlace (ej. 192.168.1.254 o 192.168.1.1)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                )
            )
            if (state.routerAuditError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = state.routerAuditError, style = MaterialTheme.typography.bodySmall, color = CyberRed)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onRunGatewayAudit,
                enabled = !state.isRouterAuditing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("router_gateway_audit_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                if (state.isRouterAuditing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberBackground)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auditando puertos del módem...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.Security, contentDescription = "Auditar router", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auditar Mi Puerta de Enlace", fontWeight = FontWeight.Bold)
                }
            }
        }

        state.routerAuditResult?.let { audit ->
            val riskColor = when (audit.riskRating) {
                RouterRiskRating.CRITICAL -> CyberRed
                RouterRiskRating.HIGH -> CyberAmber
                RouterRiskRating.MEDIUM -> CyberCyan
                RouterRiskRating.LOW -> CyberGreen
            }
            val riskContainer = when (audit.riskRating) {
                RouterRiskRating.CRITICAL -> CyberRedContainer
                RouterRiskRating.HIGH -> CyberAmberContainer
                RouterRiskRating.MEDIUM -> CyberCyanContainer
                RouterRiskRating.LOW -> CyberGreenContainer
            }

            CyberCard(borderColor = riskColor.copy(alpha = 0.75f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Evaluación · ${audit.gatewayIp}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    StatusBadge(
                        text = audit.riskRating.label,
                        accentColor = riskColor,
                        containerColor = riskContainer
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = audit.riskSummary, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    audit.scannedPorts.forEach { port ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (port.isOpen) CyberSurfaceElevated else CyberSurface,
                            border = BorderStroke(1.dp, if (port.isOpen) riskColor.copy(alpha = 0.55f) else CyberBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Puerto ${port.port} (${port.serviceName})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberTextPrimary
                                )
                                Text(
                                    text = if (port.isOpen) "ABIERTO (${port.latencyMs}ms)" else "Cerrado",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (port.isOpen) riskColor else CyberGreen
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                audit.recommendations.forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(audit.adminPanelUrl))
                            context.startActivity(intent)
                        } catch (_: Exception) {
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("router_open_admin_panel_button"),
                    border = BorderStroke(1.dp, CyberCyan)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Abrir panel del router",
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir Panel Local (${audit.adminPanelUrl})", color = CyberCyan)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalVulnerableServerSection(
    state: RealAuditLabState,
    onStartServer: () -> Unit,
    onStopServer: () -> Unit,
    onSendLogin: (user: String, pass: String) -> Unit,
    onSendSearch: (query: String) -> Unit,
    onSendAdmin: (user: String, pass: String) -> Unit,
    onRunControlledDictionary: () -> Unit,
    onSendFuzzerRoute: (routePath: String) -> Unit = {},
    onAskMentor: (String) -> Unit = {}
) {
    val challenges = remember { LocalVulnerableHttpServer.getChallenges() }
    var sqliUser by remember { mutableStateOf("admin' OR '1'='1") }
    var sqliPass by remember { mutableStateOf("1234") }
    var xssQuery by remember { mutableStateOf("<script>alert('XSS')</script>") }
    var adminUser by remember { mutableStateOf("admin") }
    var adminPass by remember { mutableStateOf("") }
    var fuzzPath by remember { mutableStateOf("/robots.txt") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(
            borderColor = if (state.isLocalServerRunning) CyberGreen else CyberCyan.copy(alpha = 0.6f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = "Servidor local vulnerable",
                        tint = if (state.isLocalServerRunning) CyberGreen else CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Blanco Web Local (127.0.0.1:${state.localServerPort})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "${state.solvedLocalServerIds.size}/4 retos superados · ServerSocket nativo",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }
                StatusBadge(
                    text = if (state.isLocalServerRunning) "ACTIVO" else "APAGADO",
                    accentColor = if (state.isLocalServerRunning) CyberGreen else CyberAmber,
                    containerColor = if (state.isLocalServerRunning) CyberGreenContainer else CyberAmberContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enciende un servidor HTTP real en loopback (solo accesible dentro de tu teléfono) para practicar 3 auditorías reales y estudiar cómo parchar el servidor.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            if (state.localServerError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = state.localServerError, style = MaterialTheme.typography.bodySmall, color = CyberRed)
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (state.isLocalServerRunning) {
                OutlinedButton(
                    onClick = onStopServer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("local_server_stop_button"),
                    border = BorderStroke(1.dp, CyberRed)
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = "Apagar servidor", tint = CyberRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Detener Blanco Local", color = CyberRed)
                }
            } else {
                Button(
                    onClick = onStartServer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("local_server_start_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberGreen,
                        contentColor = CyberBackground
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Encender Blanco Local", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Encender Blanco Local (127.0.0.1:8085)", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (state.isLocalServerRunning) {
            // Mini-Browser Response Viewer
            state.localServerLastResponse?.let { resp ->
                CyberCard(borderColor = if (resp.flagFound != null) CyberGreen else CyberCyan.copy(alpha = 0.6f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mini-Navegador · HTTP ${resp.statusCode}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CyberCyan
                        )
                        if (resp.flagFound != null) {
                            StatusBadge(
                                text = "Reto Superado ✓",
                                accentColor = CyberGreen,
                                containerColor = CyberGreenContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = resp.path,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                    if (resp.detectedAlert != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberGreenContainer,
                            border = BorderStroke(1.dp, CyberGreen)
                        ) {
                            Text(
                                text = "${resp.detectedAlert}\n${resp.flagFound.orEmpty()}",
                                modifier = Modifier.padding(8.dp),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TerminalCodeBox(
                        title = "Respuesta HTTP del Servidor Local",
                        code = resp.rawHtml
                            .replace("<html><body>", "")
                            .replace("</body></html>", "")
                            .replace(Regex("<[^>]+>"), "")
                            .trim()
                    )
                    if (resp.patchedCodeComparison != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TerminalCodeBox(
                            title = "Cómo Parchar el Código del Servidor",
                            code = resp.patchedCodeComparison
                        )
                    }
                }
            }

            // Challenge 1: SQLi Login
            val sqliSolved = LocalVulnerableHttpServer.CHALLENGE_SQLI in state.solvedLocalServerIds
            CyberCard(borderColor = if (sqliSolved) CyberGreen else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reto 1 · Login SQLi (/login)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    if (sqliSolved) StatusBadge("Resuelto ✓", CyberGreen, CyberGreenContainer)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = challenges[0].objective, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = sqliUser,
                    onValueChange = { sqliUser = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_sqli_user_input"),
                    singleLine = true,
                    label = { Text("Usuario (ej. admin' OR '1'='1)") }
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = sqliPass,
                    onValueChange = { sqliPass = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Contraseña") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onSendLogin(sqliUser, sqliPass) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("local_sqli_send_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
                ) {
                    Text("Enviar POST /login", fontWeight = FontWeight.Bold)
                }
            }

            // Challenge 2: Reflected XSS
            val xssSolved = LocalVulnerableHttpServer.CHALLENGE_XSS in state.solvedLocalServerIds
            CyberCard(borderColor = if (xssSolved) CyberGreen else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reto 2 · Buscador XSS (/search)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    if (xssSolved) StatusBadge("Resuelto ✓", CyberGreen, CyberGreenContainer)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = challenges[1].objective, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = xssQuery,
                    onValueChange = { xssQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_xss_query_input"),
                    singleLine = true,
                    label = { Text("Consulta q (ej. <script>alert('XSS')</script>)") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onSendSearch(xssQuery) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("local_xss_send_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
                ) {
                    Text("Enviar GET /search", fontWeight = FontWeight.Bold)
                }
            }

            // Challenge 3: Weak Admin Password & Controlled Dictionary Audit
            val adminSolved = LocalVulnerableHttpServer.CHALLENGE_ADMIN in state.solvedLocalServerIds
            CyberCard(borderColor = if (adminSolved) CyberGreen else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reto 3 · Panel Admin Clave Débil (/admin)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    if (adminSolved) StatusBadge("Resuelto ✓", CyberGreen, CyberGreenContainer)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = challenges[2].objective, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = adminUser,
                        onValueChange = { adminUser = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Usuario") }
                    )
                    OutlinedTextField(
                        value = adminPass,
                        onValueChange = { adminPass = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("local_admin_pass_input"),
                        singleLine = true,
                        label = { Text("Clave") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSendAdmin(adminUser, adminPass) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("local_admin_manual_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Probar Clave",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = onRunControlledDictionary,
                        enabled = !state.isBruteAuditing,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("local_admin_dict_audit_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberAmber, contentColor = CyberBackground)
                    ) {
                        Text(
                            text = if (state.isBruteAuditing) "Auditando..." else "Auditoría Diccionario",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Challenge 4: Route Fuzzer (/robots.txt, /.env, /admin)
            val fuzzSolved = LocalVulnerableHttpServer.CHALLENGE_FUZZER in state.solvedLocalServerIds
            CyberCard(borderColor = if (fuzzSolved) CyberGreen else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reto 4 · Fuzzer de Rutas (/robots.txt, /.env)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    if (fuzzSolved) StatusBadge("Resuelto ✓", CyberGreen, CyberGreenContainer)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = challenges[3].objective, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("/robots.txt", "/.env", "/admin", "/backup_db.sql").forEach { route ->
                        FilterChip(
                            selected = fuzzPath == route,
                            onClick = { fuzzPath = route },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                            label = { Text(route, fontFamily = JetBrainsMonoFontFamily) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = fuzzPath,
                    onValueChange = { fuzzPath = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_fuzz_path_input"),
                    singleLine = true,
                    label = { Text("Ruta a enumerar (ej. /robots.txt o /.env)") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val clean = if (fuzzPath.startsWith("/")) fuzzPath.trim() else "/${fuzzPath.trim()}"
                            onSendFuzzerRoute(clean)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("local_fuzz_send_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
                    ) {
                        Text(
                            text = "Sondear Ruta",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onAskMentor("Estoy probando el Blanco Web Local 127.0.0.1:8085 (SQLi, XSS, admin débil y fuzzer de rutas /.env). Explícame paso a paso cómo auditarlo y parcharlo de forma segura.")
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("local_server_mentor_help_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Ayuda del Mentor",
                            tint = CyberAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mentor",
                            color = CyberAmber,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (state.localServerLogs.isNotEmpty()) {
                TerminalCodeBox(
                    title = "Log HTTP en Vivo (127.0.0.1:${state.localServerPort})",
                    code = state.localServerLogs.takeLast(8).joinToString("\n")
                )
            }
        }
    }
}

@Composable
fun HomeAuditChecklistSection(
    checkedIds: Set<String>,
    onToggleStep: (String) -> Unit,
    onJumpToTab: (Int) -> Unit,
    onOpenRouterLab: () -> Unit
) {
    val steps: List<HomeAuditChecklistStep> = remember { RealNetworkAuditEngine.getHomeAuditChecklist() }
    val doneCount = steps.count { it.id in checkedIds }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(borderColor = if (doneCount == steps.size) CyberGreen else CyberCyan.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auditoría Doméstica en 5 Pasos",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
                StatusBadge(
                    text = "$doneCount/${steps.size} fases",
                    accentColor = if (doneCount == steps.size) CyberGreen else CyberCyan,
                    containerColor = if (doneCount == steps.size) CyberGreenContainer else CyberCyanContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Completa estas 5 fases usando las herramientas reales integradas. Tu avance se guarda automáticamente y otorga +100 XP al finalizar.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (doneCount.toFloat() / steps.size.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyberGreen,
                trackColor = CyberSurfaceElevated
            )
        }

        steps.forEach { step ->
            val checked = step.id in checkedIds
            CyberCard(borderColor = if (checked) CyberGreen.copy(alpha = 0.7f) else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleStep(step.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_audit_check_${step.id}"),
                        colors = CheckboxDefaults.colors(
                            checkedColor = CyberGreen,
                            uncheckedColor = CyberTextSecondary,
                            checkmarkColor = CyberBackground
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (checked) CyberGreen else CyberTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (step.targetToolTab < 0) onOpenRouterLab() else onJumpToTab(step.targetToolTab)
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_audit_launch_${step.id}"),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                        ) {
                            Text(step.actionLabel, color = CyberCyan)
                        }
                    }
                }
            }
        }
    }
}
