package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Https
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomHttpRequestSpec
import com.example.data.DnsRecordType
import com.example.data.LanHostResult
import com.example.data.PortRiskLevel
import com.example.data.RealNetworkAuditEngine
import com.example.data.TcpPortScanResult
import com.example.ui.components.CyberCard
import com.example.ui.components.RunInTermuxButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalCodeBox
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
import com.example.ui.theme.CyberRedContainer
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.components.SaveWriteupButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.RealAuditLabState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealAuditLabScreen(
    state: RealAuditLabState,
    homeAuditChecklistIds: Set<String>,
    onBack: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onStartLanScan: () -> Unit,
    onCancelLanScan: () -> Unit,
    onGatewayIpChange: (String) -> Unit,
    onRunGatewayAudit: () -> Unit,
    onSelectPortTargetIp: (String) -> Unit,
    onStartPortScan: (String?) -> Unit,
    onStartLocalServer: () -> Unit,
    onStopLocalServer: () -> Unit,
    onSendLocalLogin: (String, String) -> Unit,
    onSendLocalSearch: (String) -> Unit,
    onSendLocalAdmin: (String, String) -> Unit,
    onRunControlledDictionary: () -> Unit,
    onSendLocalFuzzRoute: (String) -> Unit = {},
    onUpdateWebUrl: (String) -> Unit,
    onRunWebAudit: (String?) -> Unit,
    onUpdateDnsDomain: (String) -> Unit,
    onRunDnsQuery: (String?) -> Unit,
    onToggleHomeAuditStep: (String) -> Unit,
    onOpenRouterLab: () -> Unit,
    onRefreshWifi: () -> Unit = {},
    onGrabBanner: (String, Int) -> Unit = { _, _ -> },
    onCalculateCidr: (String) -> Unit = {},
    onSendWol: (String, String) -> Unit = { _, _ -> },
    onSendCustomHttpRequest: (CustomHttpRequestSpec) -> Unit = {},
    onGenerateSwissPassword: (Int, Boolean) -> String = { _, _ -> "" },
    onCheckPasswordPwned: (String) -> Unit = {},
    onRunMobileAppsAudit: () -> Unit = {},
    onOpenApkAnalysisLab: () -> Unit = {},
    onAskMentor: (String) -> Unit = {},
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit = { _, _, _, _ -> }
) {
    // 0=Mi Wi-Fi, 1=Router, 2=Puertos TCP, 3=Blanco 8085, 4=Web/SSL, 5=DNS DoH, 6=Checklist 5P, 7=Navaja Suiza, 8=Apps y Permisos
    var selectedTab by remember { mutableIntStateOf(0) }
    val launchInTermux = rememberTermuxCommandLauncher()

    LaunchedEffect(Unit) {
        onRefreshNetwork()
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopLocalServer()
        }
    }

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Laboratorio Real de Auditoría",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "Wi-Fi, Router, Puertos, Blanco 127.0.0.1, Navaja Suiza y SSL",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberGreen
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("real_audit_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = CyberTextPrimary
                        )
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
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 740.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    CyberCard(
                        borderColor = CyberAmber.copy(alpha = 0.65f),
                        containerColor = CyberAmberContainer.copy(alpha = 0.35f)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.GppGood,
                                contentDescription = "Aviso ético de auditoría real",
                                tint = CyberAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Herramientas reales de diagnóstico (Socket, InetAddress, ServerSocket 127.0.0.1, HttpsURLConnection, DoH). Utilízalas exclusivamente en tu propia red Wi-Fi, tus equipos o servidores públicos/autorizados.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextPrimary
                            )
                        }
                    }
                }

                item(key = "real_audit_logbook_action") {
                    val tabName = when (selectedTab) {
                        0 -> "Auditoría Mi Wi-Fi"
                        1 -> "Auditoría de Router"
                        2 -> "Escaneo de Puertos TCP"
                        3 -> "Blanco Local 127.0.0.1:8085"
                        4 -> "Auditoría Web / SSL"
                        5 -> "Consultas DNS DoH"
                        6 -> "Checklist 5 Pasos"
                        7 -> "Navaja Suiza de Campo"
                        else -> "Auditoría de Apps y Permisos"
                    }
                    SaveWriteupButton(
                        labTitle = "Laboratorio Real · $tabName",
                        category = "Laboratorio Real",
                        onSaveWriteup = onSaveWriteup,
                        modifier = Modifier.fillMaxWidth(),
                        label = "📓 Anotar hallazgo en Mi Bitácora Red Team",
                        testTag = "real_audit_save_writeup_button"
                    )
                }

                item {
                    val tabs = listOf(
                        "Mi Wi-Fi",
                        "Router",
                        "Puertos TCP",
                        "Blanco 8085",
                        "Web / SSL",
                        "DNS DoH",
                        "Checklist 5P",
                        "🛠️ Navaja Suiza",
                        "📱 Apps y Permisos"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            FilterChip(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("real_audit_tab_$idx"),
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberGreenContainer,
                                    selectedLabelColor = CyberGreen,
                                    containerColor = CyberSurface,
                                    labelColor = CyberTextSecondary
                                )
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        item {
                            LanScannerControlCard(
                                state = state,
                                onRefreshNetwork = onRefreshNetwork,
                                onStartScan = onStartLanScan,
                                onCancelScan = onCancelLanScan,
                                onRunInTermux = launchInTermux
                            )
                        }
                        item {
                            CyberCard(borderColor = CyberCyan.copy(alpha = 0.55f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "🛠️ Navaja Suiza de Campo (Utilidades Reales)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CyberCyan
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Banner Grabbing, Inspector Wi-Fi/CIDR/WoL, Cliente HTTP y Verificador HIBP k-Anonymity.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyberTextSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { selectedTab = 7 },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("open_swiss_knife_shortcut"),
                                        border = BorderStroke(1.dp, CyberCyan)
                                    ) {
                                        Text("Abrir", color = CyberCyan)
                                    }
                                }
                            }
                        }
                        if (state.lanHosts.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Dispositivos detectados (${state.lanHosts.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberCyan
                                )
                            }
                            items(state.lanHosts, key = { it.ip }) { host ->
                                LanHostCard(
                                    host = host,
                                    onAuditPorts = {
                                        onSelectPortTargetIp(host.ip)
                                        selectedTab = 2
                                        onStartPortScan(host.ip)
                                    },
                                    onRunInTermux = launchInTermux
                                )
                            }
                        }
                    }

                    1 -> {
                        item {
                            RouterGatewayAuditSection(
                                state = state,
                                onGatewayIpChange = onGatewayIpChange,
                                onRunGatewayAudit = onRunGatewayAudit
                            )
                        }
                    }

                    2 -> {
                        item {
                            TcpPortScannerCard(
                                state = state,
                                onTargetIpChange = onSelectPortTargetIp,
                                onStartScan = { onStartPortScan(null) },
                                onRunInTermux = launchInTermux
                            )
                        }
                        if (state.portResults.isNotEmpty()) {
                            val openCount = state.portResults.count { it.isOpen }
                            item {
                                Text(
                                    text = "Resultado TCP: $openCount abiertos de ${state.portResults.size} analizados",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (openCount > 0) CyberAmber else CyberGreen
                                )
                            }
                            items(state.portResults, key = { it.port }) { portRes ->
                                TcpPortResultCard(result = portRes)
                            }
                        }
                    }

                    3 -> {
                        item {
                            LocalVulnerableServerSection(
                                state = state,
                                onStartServer = onStartLocalServer,
                                onStopServer = onStopLocalServer,
                                onSendLogin = onSendLocalLogin,
                                onSendSearch = onSendLocalSearch,
                                onSendAdmin = onSendLocalAdmin,
                                onRunControlledDictionary = onRunControlledDictionary,
                                onSendFuzzerRoute = onSendLocalFuzzRoute,
                                onAskMentor = onAskMentor
                            )
                        }
                    }

                    4 -> {
                        item {
                            WebSslAuditInputCard(
                                state = state,
                                onUrlChange = onUpdateWebUrl,
                                onRunAudit = onRunWebAudit,
                                onRunInTermux = launchInTermux
                            )
                        }
                        state.webAuditResult?.let { audit ->
                            item {
                                WebSslAuditResultsSection(audit = audit)
                            }
                        }
                    }

                    5 -> {
                        item {
                            DnsLookupCard(
                                state = state,
                                onDomainChange = onUpdateDnsDomain,
                                onRunQuery = onRunDnsQuery,
                                onRunInTermux = launchInTermux
                            )
                        }
                        state.dnsBundle?.let { bundle ->
                            item {
                                DnsResultsSection(bundle = bundle)
                            }
                        }
                    }

                    6 -> {
                        item {
                            HomeAuditChecklistSection(
                                checkedIds = homeAuditChecklistIds,
                                onToggleStep = onToggleHomeAuditStep,
                                onJumpToTab = { tabIdx -> selectedTab = tabIdx.coerceIn(0, 7) },
                                onOpenRouterLab = onOpenRouterLab
                            )
                        }
                    }

                    7 -> {
                        item {
                            FieldSwissKnifeSection(
                                state = state,
                                onRefreshWifi = onRefreshWifi,
                                onGrabBanner = onGrabBanner,
                                onCalculateCidr = onCalculateCidr,
                                onSendWol = onSendWol,
                                onSendHttpRequest = onSendCustomHttpRequest,
                                onStartLocalServer = onStartLocalServer,
                                onGeneratePassword = onGenerateSwissPassword,
                                onCheckPwned = onCheckPasswordPwned,
                                onOpenTcpScannerTab = { selectedTab = 2 }
                            )
                        }
                    }

                    8 -> {
                        item {
                            MobileAppsAuditSection(
                                isScanning = state.isScanningInstalledApps,
                                report = state.installedAppsAuditReport,
                                errorMessage = state.installedAppsAuditError,
                                onStartScan = onRunMobileAppsAudit,
                                onOpenApkAnalysisLab = onOpenApkAnalysisLab
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanScannerControlCard(
    state: RealAuditLabState,
    onRefreshNetwork: () -> Unit,
    onStartScan: () -> Unit,
    onCancelScan: () -> Unit,
    onRunInTermux: (String) -> Unit
) {
    val net = state.detectedNetwork
    CyberCard(borderColor = CyberCyan.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lan,
                    contentDescription = "Escáner LAN",
                    tint = CyberCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Escáner Real de Mi Wi-Fi (LAN)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
            IconButton(
                onClick = onRefreshNetwork,
                modifier = Modifier.testTag("lan_refresh_net_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Refrescar red local",
                    tint = CyberCyan
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (net != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberSurfaceElevated,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Tu IP local: ${net.localIp}  (${net.interfaceName})",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGreen
                    )
                    Text(
                        text = "Subred detectada: ${net.cidrDisplay} · ${if (net.isWifi) "Wi-Fi activo" else "Interfaz LAN"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }
        } else {
            Text(
                text = state.lanError ?: "Sin subred Wi-Fi IPv4 detectada.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberAmber
            )
        }

        if (state.isLanScanning) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (state.lanScannedCount / 254f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyberGreen,
                trackColor = CyberSurfaceElevated
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Escaneando en paralelo (Dispatchers.IO): ${state.lanScannedCount}/254 IPs · ${state.lanHosts.size} hallados...",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        } else if (state.lanError != null && net != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.lanError,
                style = MaterialTheme.typography.bodySmall,
                color = CyberRed
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (state.isLanScanning) {
            OutlinedButton(
                onClick = onCancelScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("lan_cancel_scan_button"),
                border = BorderStroke(1.dp, CyberRed)
            ) {
                Icon(Icons.Filled.Stop, contentDescription = "Detener escaneo", tint = CyberRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Detener Escaneo", color = CyberRed)
            }
        } else {
            Button(
                onClick = onStartScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("lan_start_scan_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                Icon(Icons.Filled.Radar, contentDescription = "Iniciar escaneo LAN", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Escanear Subred (1..254)", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val nmapSubnetCmd = "nmap -sn ${net?.cidrDisplay ?: "192.168.1.0/24"}"
        RunInTermuxButton(
            command = nmapSubnetCmd,
            onRunInTermux = onRunInTermux,
            modifier = Modifier.fillMaxWidth(),
            label = "▶ Ejecutar en Termux Real ($nmapSubnetCmd)",
            testTag = "lan_run_in_termux_button"
        )
    }
}

@Composable
private fun LanHostCard(
    host: LanHostResult,
    onAuditPorts: () -> Unit,
    onRunInTermux: (String) -> Unit
) {
    CyberCard(borderColor = if (host.isLocalDevice) CyberGreen.copy(alpha = 0.7f) else CyberBorder) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Devices,
                    contentDescription = "Dispositivo LAN",
                    tint = if (host.isLocalDevice) CyberGreen else CyberCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = host.ip,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "${host.hostName} · ${host.detectionMethod}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }
            StatusBadge(
                text = "${host.latencyMs} ms",
                accentColor = CyberGreen,
                containerColor = CyberGreenContainer
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onAuditPorts,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("lan_audit_ports_${host.ip}"),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
        ) {
            Text("Auditar Puertos TCP de ${host.ip}", color = CyberCyan)
        }
        Spacer(modifier = Modifier.height(6.dp))
        RunInTermuxButton(
            command = "nmap -sV ${host.ip}",
            onRunInTermux = onRunInTermux,
            modifier = Modifier.fillMaxWidth(),
            label = "▶ Ejecutar en Termux Real (nmap -sV ${host.ip})",
            testTag = "lan_host_termux_${host.ip}"
        )
    }
}

@Composable
private fun TcpPortScannerCard(
    state: RealAuditLabState,
    onTargetIpChange: (String) -> Unit,
    onStartScan: () -> Unit,
    onRunInTermux: (String) -> Unit
) {
    CyberCard(borderColor = CyberGreen.copy(alpha = 0.55f)) {
        Text(
            text = "Escáner Real de Puertos TCP (Socket 300ms)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CyberTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Audita los 16 puertos más comunes (21, 22, 23, 25, 53, 80, 110, 135, 139, 143, 443, 445, 3306, 3389, 5432, 8080) sobre un equipo de tu red.",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        if (state.lanHosts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.lanHosts.forEach { host ->
                    FilterChip(
                        selected = state.selectedPortTargetIp == host.ip,
                        onClick = { onTargetIpChange(host.ip) },
                        label = { Text(host.ip, fontFamily = JetBrainsMonoFontFamily) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyanContainer,
                            selectedLabelColor = CyberCyan
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = state.selectedPortTargetIp,
            onValueChange = onTargetIpChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tcp_port_ip_input"),
            singleLine = true,
            label = { Text("IP local objetivo (ej. 192.168.1.1)") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberGreen,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            )
        )
        if (state.portError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = state.portError, style = MaterialTheme.typography.labelSmall, color = CyberRed)
        }
        if (state.isPortScanning) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = {
                    (state.portsScannedCount.toFloat() / RealNetworkAuditEngine.commonTcpPorts.size.toFloat()).coerceIn(0f, 1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyberCyan,
                trackColor = CyberSurfaceElevated
            )
            Text(
                text = "Sondeando sockets TCP: ${state.portsScannedCount}/${RealNetworkAuditEngine.commonTcpPorts.size}...",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onStartScan,
            enabled = !state.isPortScanning,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("tcp_port_scan_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberGreen,
                contentColor = CyberBackground
            )
        ) {
            Icon(Icons.Filled.Search, contentDescription = "Escanear puertos TCP", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Escanear 16 Puertos TCP", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        val targetIp = state.selectedPortTargetIp.ifBlank {
            state.detectedGatewayIp.ifBlank { "192.168.1.1" }
        }
        RunInTermuxButton(
            command = "nmap -sV $targetIp",
            onRunInTermux = onRunInTermux,
            modifier = Modifier.fillMaxWidth(),
            label = "▶ Ejecutar en Termux Real (nmap -sV $targetIp)",
            testTag = "tcp_port_termux_button"
        )
    }
}

@Composable
private fun TcpPortResultCard(result: TcpPortScanResult) {
    val accent = when {
        !result.isOpen -> CyberTextSecondary
        result.riskLevel == PortRiskLevel.HIGH -> CyberRed
        result.riskLevel == PortRiskLevel.MEDIUM -> CyberAmber
        else -> CyberGreen
    }
    val container = when {
        !result.isOpen -> CyberSurfaceElevated
        result.riskLevel == PortRiskLevel.HIGH -> CyberRedContainer
        result.riskLevel == PortRiskLevel.MEDIUM -> CyberAmberContainer
        else -> CyberGreenContainer
    }
    CyberCard(borderColor = if (result.isOpen) accent.copy(alpha = 0.7f) else CyberBorder.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TCP/${result.port} · ${result.serviceName}",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (result.isOpen) CyberTextPrimary else CyberTextSecondary
            )
            StatusBadge(
                text = if (result.isOpen) "ABIERTO (${result.latencyMs}ms)" else "Cerrado",
                accentColor = accent,
                containerColor = container
            )
        }
        if (result.isOpen) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${result.riskLevel.label} · Cómo protegerlo: ${result.defenseAdvice}",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextPrimary
            )
            if (!result.banner.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                TerminalCodeBox(
                    title = "Banner Capturado (TCP/${result.port})",
                    code = result.banner
                )
            }
        }
    }
}

@Composable
private fun WebSslAuditInputCard(
    state: RealAuditLabState,
    onUrlChange: (String) -> Unit,
    onRunAudit: (String?) -> Unit,
    onRunInTermux: (String) -> Unit
) {
    val samples = listOf("https://cloudflare.com", "https://github.com", "https://wikipedia.org")
    CyberCard(borderColor = CyberCyan.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Https, contentDescription = "Auditor SSL y Web", tint = CyberCyan, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Auditor Real Web y Certificados SSL/TLS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Inspecciona en vivo el certificado SSL/TLS (HttpsURLConnection) y audita las 5 cabeceras clave de seguridad HTTP (0–100%).",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            samples.forEach { sample ->
                FilterChip(
                    selected = state.webAuditUrl == sample,
                    onClick = { onUrlChange(sample) },
                    label = { Text(sample.removePrefix("https://")) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = state.webAuditUrl,
            onValueChange = onUrlChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("web_ssl_url_input"),
            singleLine = true,
            label = { Text("URL HTTPS (ej. https://cloudflare.com)") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            )
        )
        if (state.webAuditError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = state.webAuditError, style = MaterialTheme.typography.bodySmall, color = CyberRed)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onRunAudit(null) },
            enabled = !state.isWebAuditing,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("web_ssl_run_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberCyan,
                contentColor = CyberBackground
            )
        ) {
            if (state.isWebAuditing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberBackground)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Inspeccionando servidor...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Filled.Security, contentDescription = "Auditar URL", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Auditar SSL y Cabeceras", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val curlUrl = state.webAuditUrl.trim().ifBlank { "https://cloudflare.com" }
        RunInTermuxButton(
            command = "curl -I $curlUrl",
            onRunInTermux = onRunInTermux,
            modifier = Modifier.fillMaxWidth(),
            label = "▶ Ejecutar en Termux Real (curl -I)",
            testTag = "web_ssl_termux_button"
        )
    }
}

@Composable
private fun WebSslAuditResultsSection(audit: com.example.data.WebSecurityAuditResult) {
    val scoreColor = when {
        audit.scorePercent >= 80 -> CyberGreen
        audit.scorePercent >= 55 -> CyberAmber
        else -> CyberRed
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(borderColor = scoreColor.copy(alpha = 0.7f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Puntuación de Seguridad Web",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "${audit.normalizedUrl} · HTTP ${audit.httpStatusCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
                StatusBadge(
                    text = "${audit.scorePercent}/100",
                    accentColor = scoreColor,
                    containerColor = CyberSurfaceElevated
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (audit.scorePercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = scoreColor,
                trackColor = CyberSurfaceElevated
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = audit.summaryAdvice, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
        }

        audit.certificate?.let { cert ->
            CyberCard(borderColor = if (cert.isExpired) CyberRed else CyberGreen.copy(alpha = 0.65f)) {
                Text(
                    text = "Certificado SSL/TLS en Vivo",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (cert.isExpired) CyberRed else CyberGreen
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Sujeto: ${cert.subject}", style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
                Text("Emisor (CA): ${cert.issuer}", style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
                Text(
                    text = "Vigencia: ${cert.validFrom} → ${cert.validUntil} (${if (cert.isExpired) "VENCIDO" else "${cert.daysRemaining} días restantes"})",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (cert.isExpired) CyberRed else CyberCyan
                )
                Text("Suite TLS: ${cert.cipherSuite}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
            }
        }

        audit.headers.forEach { header ->
            CyberCard(borderColor = if (header.present) CyberGreen.copy(alpha = 0.55f) else CyberAmber.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (header.present) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = if (header.present) "Cabecera presente" else "Cabecera faltante",
                            tint = if (header.present) CyberGreen else CyberAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = header.headerName,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                    }
                    Text(
                        text = "${header.earnedPoints}/${header.maxPoints} pts",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (header.present) CyberGreen else CyberAmber
                    )
                }
                if (!header.rawValue.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = header.rawValue,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = header.recommendation,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
            }
        }
    }
}

@Composable
private fun DnsLookupCard(
    state: RealAuditLabState,
    onDomainChange: (String) -> Unit,
    onRunQuery: (String?) -> Unit,
    onRunInTermux: (String) -> Unit
) {
    val samples = listOf("cloudflare.com", "github.com", "google.com")
    CyberCard(borderColor = CyberCyan.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Dns, contentDescription = "Consultor DNS DoH", tint = CyberCyan, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Consultor Real DNS-over-HTTPS (1.1.1.1)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Consulta en tiempo real registros A, AAAA, MX, TXT y NS mediante Cloudflare DoH (application/dns-json) con explicación educativa.",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            samples.forEach { d ->
                FilterChip(
                    selected = state.dnsQueryDomain == d,
                    onClick = { onDomainChange(d) },
                    label = { Text(d) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = state.dnsQueryDomain,
            onValueChange = onDomainChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dns_domain_input"),
            singleLine = true,
            label = { Text("Dominio (ej. cloudflare.com)") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            )
        )
        if (state.dnsError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = state.dnsError, style = MaterialTheme.typography.bodySmall, color = CyberRed)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onRunQuery(null) },
            enabled = !state.isDnsQuerying,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("dns_query_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberGreen,
                contentColor = CyberBackground
            )
        ) {
            if (state.isDnsQuerying) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberBackground)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Consultando 1.1.1.1...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Filled.Dns, contentDescription = "Consultar registros DNS", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Consultar Registros A/AAAA/MX/TXT/NS", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val targetDomain = state.dnsQueryDomain.trim().ifBlank { "cloudflare.com" }
        RunInTermuxButton(
            command = "whois $targetDomain",
            onRunInTermux = onRunInTermux,
            modifier = Modifier.fillMaxWidth(),
            label = "▶ Ejecutar en Termux Real (whois $targetDomain)",
            testTag = "dns_whois_termux_button"
        )
    }
}

@Composable
private fun DnsResultsSection(bundle: com.example.data.DnsLookupBundle) {
    var selectedType by remember { mutableStateOf<DnsRecordType?>(null) }
    val typesToShow = if (selectedType == null) DnsRecordType.entries else listOf(selectedType!!)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedType == null,
                onClick = { selectedType = null },
                label = { Text("Todos") }
            )
            DnsRecordType.entries.forEach { t ->
                FilterChip(
                    selected = selectedType == t,
                    onClick = { selectedType = t },
                    label = { Text("${t.code} (${bundle.recordsByType[t]?.size ?: 0})") }
                )
            }
        }

        Text(
            text = "Resultados DoH para ${bundle.domain} · ${bundle.queriedAt}",
            style = MaterialTheme.typography.labelSmall,
            color = CyberCyan
        )

        typesToShow.forEach { type ->
            val items = bundle.recordsByType[type].orEmpty()
            CyberCard(borderColor = if (items.isNotEmpty()) CyberGreen.copy(alpha = 0.55f) else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "Registro ${type.code}",
                        accentColor = CyberCyan,
                        containerColor = CyberCyanContainer
                    )
                    Text(
                        text = "${items.size} encontrados",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (items.isNotEmpty()) CyberGreen else CyberTextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = type.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (items.isEmpty()) {
                    Text(
                        text = "Sin registros ${type.code} publicados para este dominio.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items.forEach { rec ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberSurfaceElevated,
                                border = BorderStroke(1.dp, CyberBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = rec.data,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGreen
                                    )
                                    Text(
                                        text = "TTL: ${rec.ttlSeconds}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary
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
