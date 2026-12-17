package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.WifiEncryption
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
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.viewmodel.CyberLabUiState

@Composable
fun PracticeLabsScreen(
    uiState: CyberLabUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onOpenRealAuditLab: () -> Unit,
    onOpenPacketInspector: () -> Unit,
    onOpenWebSecSim: () -> Unit,
    onOpenPythonConsole: () -> Unit,
    onOpenCryptoLab: () -> Unit,
    onOpenPhishingSim: () -> Unit,
    onOpenPythonWorkshop: () -> Unit,
    onOpenCtfArena: () -> Unit,
    onOpenRedTeamOps: () -> Unit,
    onOpenPentestSandbox: () -> Unit,
    onOpenMetadataSim: () -> Unit,
    onOpenForensicCases: () -> Unit,
    onScanNetwork: () -> Unit,
    onLoginAdmin: (String, String) -> Boolean,
    onLogoutAdmin: () -> Unit,
    onUpdateAdminPassword: (String) -> String?,
    onSelectEncryption: (WifiEncryption) -> Unit,
    onToggleWps: (Boolean) -> Unit,
    onToggleFirewall: (Boolean) -> Unit,
    onToggleRemoteWan: (Boolean) -> Unit,
    onToggleGuestIsolation: (Boolean) -> Unit,
    onToggleBlockDevice: (String, Boolean) -> Unit,
    onInspectInTerminal: (String) -> Unit,
    onAskMentorHint: (String) -> Unit,
    onResetLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Clean sub-tab switcher separating Practice Labs Hub and Virtual Router Lab
        Surface(
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedSubTab == 0,
                    onClick = { onSelectSubTab(0) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Laboratorios",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("lab_subtab_practice"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGreenContainer,
                        selectedLabelColor = CyberGreen,
                        selectedLeadingIconColor = CyberGreen,
                        containerColor = CyberSurfaceElevated,
                        labelColor = CyberTextSecondary,
                        iconColor = CyberTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedSubTab == 0,
                        borderColor = CyberBorder,
                        selectedBorderColor = CyberGreen
                    )
                )

                FilterChip(
                    selected = selectedSubTab == 1,
                    onClick = { onSelectSubTab(1) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Router,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Módem Virtual",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("lab_subtab_router"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyanContainer,
                        selectedLabelColor = CyberCyan,
                        selectedLeadingIconColor = CyberCyan,
                        containerColor = CyberSurfaceElevated,
                        labelColor = CyberTextSecondary,
                        iconColor = CyberTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedSubTab == 1,
                        borderColor = CyberBorder,
                        selectedBorderColor = CyberCyan
                    )
                )
            }
        }

        if (selectedSubTab == 1) {
            RouterLabScreen(
                labState = uiState.routerLab,
                onScanNetwork = onScanNetwork,
                onLoginAdmin = onLoginAdmin,
                onLogoutAdmin = onLogoutAdmin,
                onUpdateAdminPassword = onUpdateAdminPassword,
                onSelectEncryption = onSelectEncryption,
                onToggleWps = onToggleWps,
                onToggleFirewall = onToggleFirewall,
                onToggleRemoteWan = onToggleRemoteWan,
                onToggleGuestIsolation = onToggleGuestIsolation,
                onToggleBlockDevice = onToggleBlockDevice,
                onInspectInTerminal = onInspectInTerminal,
                onAskMentorHint = onAskMentorHint,
                onResetLab = onResetLab,
                modifier = Modifier.weight(1f)
            )
        } else {
            PracticeLabsCatalogList(
                uiState = uiState,
                onOpenRouterSubTab = { onSelectSubTab(1) },
                onOpenRealAuditLab = onOpenRealAuditLab,
                onOpenPacketInspector = onOpenPacketInspector,
                onOpenWebSecSim = onOpenWebSecSim,
                onOpenPythonConsole = onOpenPythonConsole,
                onOpenCryptoLab = onOpenCryptoLab,
                onOpenPhishingSim = onOpenPhishingSim,
                onOpenPythonWorkshop = onOpenPythonWorkshop,
                onOpenCtfArena = onOpenCtfArena,
                onOpenRedTeamOps = onOpenRedTeamOps,
                onOpenPentestSandbox = onOpenPentestSandbox,
                onOpenMetadataSim = onOpenMetadataSim,
                onOpenForensicCases = onOpenForensicCases,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PracticeLabsCatalogList(
    uiState: CyberLabUiState,
    onOpenRouterSubTab: () -> Unit,
    onOpenRealAuditLab: () -> Unit,
    onOpenPacketInspector: () -> Unit,
    onOpenWebSecSim: () -> Unit,
    onOpenPythonConsole: () -> Unit,
    onOpenCryptoLab: () -> Unit,
    onOpenPhishingSim: () -> Unit,
    onOpenPythonWorkshop: () -> Unit,
    onOpenCtfArena: () -> Unit,
    onOpenRedTeamOps: () -> Unit,
    onOpenPentestSandbox: () -> Unit,
    onOpenMetadataSim: () -> Unit,
    onOpenForensicCases: () -> Unit,
    modifier: Modifier = Modifier
) {
    val solvedCases = uiState.forensicCases.count { it.isSolved }
    val totalCases = uiState.forensicCases.size
    val pentestTotal = uiState.pentestMachines.size + uiState.pentestCryptoAudits.size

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
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Laboratorios Interactivos y Práctica",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "Aplica la teoría en simuladores guiados, consolas offline y auditorías seguras.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextSecondary,
                        maxLines = 2
                    )
                }
            }

            // Sección 1: Redes y Auditoría Real (1 columna de ancho completo)
            item {
                LabSectionGroup(
                    title = "Redes y Auditoría Real",
                    badgeText = "3 laboratorios",
                    accentColor = CyberCyan
                ) {
                    PracticeLabFullWidthCard(
                        title = "Laboratorio Real (Mi Wi-Fi y Blanco 8085)",
                        description = "Escanea tu red local, audita SSL/DNS y practica contra el servidor 127.0.0.1:8085.",
                        statusLabel = "${uiState.realAuditLab.solvedLocalServerIds.size}/4 retos · Checklist ${uiState.homeAuditChecklistIds.size}/5",
                        icon = Icons.Default.Radar,
                        accent = CyberCyan,
                        accentContainer = CyberCyanContainer,
                        testTag = "lab_card_real_audit",
                        onClick = onOpenRealAuditLab
                    )
                    PracticeLabFullWidthCard(
                        title = "Mini-Wireshark (Inspector de Tráfico)",
                        description = "Analiza paquetes de red capturados y detecta datos sin cifrar con feedback inmediato.",
                        statusLabel = "${uiState.inspectedPacketIds.size}/${uiState.capturedPackets.size} paquetes auditados",
                        icon = Icons.Default.NetworkCheck,
                        accent = CyberCyan,
                        accentContainer = CyberCyanContainer,
                        testTag = "lab_card_packet_inspector",
                        onClick = onOpenPacketInspector
                    )
                    PracticeLabFullWidthCard(
                        title = "Módem Virtual (192.168.1.254)",
                        description = "Audita y endurece un router doméstico simulado paso a paso con misiones éticas.",
                        statusLabel = "Puntaje de seguridad: ${uiState.routerLab.securityScore}%",
                        icon = Icons.Default.Router,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        testTag = "lab_card_virtual_router",
                        onClick = onOpenRouterSubTab
                    )
                }
            }

            // Sección 2: Seguridad Web, Cripto y Consola (1 columna de ancho completo)
            item {
                LabSectionGroup(
                    title = "Seguridad Web, Cripto y Consola",
                    badgeText = "4 herramientas",
                    accentColor = CyberGreen
                ) {
                    PracticeLabFullWidthCard(
                        title = "Lab SQLi y XSS Defensivo",
                        description = "Compara formularios vulnerables contra código seguro con consultas parametrizadas.",
                        statusLabel = "Modo Vulnerable vs Protegido",
                        icon = Icons.Default.BugReport,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        testTag = "lab_card_websec",
                        onClick = onOpenWebSecSim
                    )
                    PracticeLabFullWidthCard(
                        title = "Consola Terminal Linux y Python (Skulpt)",
                        description = "Ejecuta comandos guiados y scripts Python sin conexión directo en tu dispositivo.",
                        statusLabel = "Modo guiado + plantillas rápidas",
                        icon = Icons.Default.Terminal,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        testTag = "lab_card_console",
                        onClick = onOpenPythonConsole
                    )
                    PracticeLabFullWidthCard(
                        title = "CyberChef de Bolsillo (Cripto, Hash y JWT)",
                        description = "Convierte Base64 y Hex, calcula hashes SHA-256 y audita tokens JWT en vivo.",
                        statusLabel = "Laboratorio visual interactivo",
                        icon = Icons.Default.Fingerprint,
                        accent = CyberAmber,
                        accentContainer = CyberAmberContainer,
                        testTag = "lab_card_crypto",
                        onClick = onOpenCryptoLab
                    )
                    PracticeLabFullWidthCard(
                        title = "Simulador Anti-Phishing",
                        description = "Examina correos y enlaces simulados para detectar engaños y dominios falsos.",
                        statusLabel = "6 casos con señales de alerta",
                        icon = Icons.Default.Phishing,
                        accent = CyberCyan,
                        accentContainer = CyberCyanContainer,
                        testTag = "lab_card_phishing",
                        onClick = onOpenPhishingSim
                    )
                }
            }

            // Sección 3: Retos CTF, Red Team y Forense (1 columna de ancho completo)
            item {
                LabSectionGroup(
                    title = "Retos CTF, Red Team y Forense",
                    badgeText = "6 módulos",
                    accentColor = CyberAmber
                ) {
                    PracticeLabFullWidthCard(
                        title = "Taller Python Red Team (Skulpt)",
                        description = "Programa enumeradores, transformadores XOR, auditores de hashes y parsers de logs.",
                        statusLabel = "${uiState.redTeamPythonLabIds.size}/4 laboratorios completados",
                        icon = Icons.Default.Code,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        testTag = "lab_card_python_workshop",
                        onClick = onOpenPythonWorkshop
                    )
                    PracticeLabFullWidthCard(
                        title = "Arena CTF (Banderas FLAG{...})",
                        description = "Resuelve misiones por niveles con pistas progresivas y validación automática.",
                        statusLabel = "${uiState.solvedCtfIds.size}/${uiState.ctfChallenges.size} banderas capturadas",
                        icon = Icons.Default.Flag,
                        accent = CyberAmber,
                        accentContainer = CyberAmberContainer,
                        testTag = "lab_card_ctf_arena",
                        onClick = onOpenCtfArena
                    )
                    PracticeLabFullWidthCard(
                        title = "Operaciones Red Team (AD · C2 · MITRE)",
                        description = "Simula rutas Active Directory, beacons con jitter, WAF y matriz MITRE ATT&CK.",
                        statusLabel = "AD ${uiState.adSolvedStepIds.size}/4 · MITRE ${uiState.mitreCompletedIds.size}/7 · Ruido ${uiState.socNoiseLevel}%",
                        icon = Icons.Default.AccountTree,
                        accent = CyberRed,
                        accentContainer = CyberSurfaceElevated,
                        testTag = "lab_card_red_team_ops",
                        onClick = onOpenRedTeamOps
                    )
                    PracticeLabFullWidthCard(
                        title = "Hacking Ético Sandbox (Máquinas CTF)",
                        description = "Audita objetivos simulados con comandos de enumeración y ficha de remediación.",
                        statusLabel = "${uiState.pentestSolvedIds.size}/$pentestTotal banderas · ${uiState.pentestRemediatedIds.size}/$pentestTotal fichas",
                        icon = Icons.Default.GppGood,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        testTag = "lab_card_pentest_sandbox",
                        onClick = onOpenPentestSandbox
                    )
                    PracticeLabFullWidthCard(
                        title = "Forense EXIF y Esteganografía",
                        description = "Inspecciona metadatos ocultos en imágenes y aprende a proteger tu privacidad.",
                        statusLabel = "Análisis visual de metadatos",
                        icon = Icons.Default.ImageSearch,
                        accent = CyberAmber,
                        accentContainer = CyberAmberContainer,
                        testTag = "lab_card_metadata",
                        onClick = onOpenMetadataSim
                    )
                    PracticeLabFullWidthCard(
                        title = "Casos Forenses y Checklist Android",
                        description = "Resuelve incidentes guiados y verifica controles de seguridad en tu dispositivo.",
                        statusLabel = "$solvedCases/$totalCases casos · ${uiState.checkedAndroidChecklistIds.size}/${uiState.androidChecklistItems.size} checklist",
                        icon = Icons.Default.Policy,
                        accent = CyberCyan,
                        accentContainer = CyberCyanContainer,
                        testTag = "lab_card_forensic_cases",
                        onClick = onOpenForensicCases
                    )
                }
            }
        }
    }
}

@Composable
private fun LabSectionGroup(
    title: String,
    badgeText: String,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
            StatusBadge(
                text = badgeText,
                accentColor = accentColor,
                containerColor = CyberSurfaceElevated
            )
        }
        content()
    }
}

@Composable
private fun PracticeLabFullWidthCard(
    title: String,
    description: String,
    statusLabel: String,
    icon: ImageVector,
    accent: Color,
    accentContainer: Color,
    testTag: String,
    onClick: () -> Unit
) {
    CyberCard(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        borderColor = accent.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CyberTextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = accent
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Abrir $title",
                tint = accent
            )
        }
    }
}
