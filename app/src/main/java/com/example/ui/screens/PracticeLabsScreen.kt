package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommandAnatomyEngine
import com.example.model.DynamicCtfDifficulty
import com.example.model.DynamicCtfTopic
import com.example.model.WifiEncryption
import com.example.ui.components.CyberCard
import com.example.ui.components.DynamicAiCtfLauncherCard
import com.example.ui.components.FreeExplorationToggleBar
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

@OptIn(ExperimentalLayoutApi::class)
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
    onToggleFreeExploration: (Boolean) -> Unit,
    onOpenApkAnalysisLab: () -> Unit = {},
    onGenerateDynamicCtf: (DynamicCtfTopic, DynamicCtfDifficulty) -> Unit = { _, _ -> },
    onResetDynamicCtfState: () -> Unit = {},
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
            FlowRow(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier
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
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier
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
                onToggleFreeExploration = onToggleFreeExploration,
                onOpenApkAnalysisLab = onOpenApkAnalysisLab,
                onGenerateDynamicCtf = onGenerateDynamicCtf,
                onResetDynamicCtfState = onResetDynamicCtfState,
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
    onToggleFreeExploration: (Boolean) -> Unit,
    onOpenApkAnalysisLab: () -> Unit,
    onGenerateDynamicCtf: (DynamicCtfTopic, DynamicCtfDifficulty) -> Unit,
    onResetDynamicCtfState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val solvedCases = uiState.forensicCases.count { it.isSolved }
    val totalCases = uiState.forensicCases.size
    val pentestTotal = uiState.pentestMachines.size + uiState.pentestCryptoAudits.size
    val levels = CommandAnatomyEngine.computeProgressiveLevels(
        freeExplorationMode = uiState.freeExplorationMode,
        levelZeroCompleted = uiState.levelZeroCompleted,
        completedLessonsCount = uiState.completedLessonsCount,
        pentestSolvedCount = uiState.pentestSolvedIds.size,
        solvedCtfCount = uiState.solvedCtfIds.size,
        level1Progress = uiState.level1Progress,
        level2Progress = uiState.level2Progress,
        level3Progress = uiState.level3Progress,
        level4Progress = uiState.level4Progress
    )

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Laboratorios Interactivos y Práctica",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "Organizados del Nivel 1 al 4 para avanzar sin confusiones, con vista libre opcional.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberTextSecondary
                        )
                    }
                    FreeExplorationToggleBar(
                        enabled = uiState.freeExplorationMode,
                        onToggle = onToggleFreeExploration,
                        testTag = "labs_free_exploration_switch"
                    )
                }
            }

            // RETO CTF DINÁMICO GENERADO CON IA (GEMINI)
            item {
                DynamicAiCtfLauncherCard(
                    dynamicCtfState = uiState.dynamicCtfState,
                    onGenerate = onGenerateDynamicCtf,
                    onResetState = onResetDynamicCtfState
                )
            }

            // NIVEL 1: Primeros Pasos y Consola
            item {
                ProgressiveLabSectionGroup(
                    title = "Nivel 1 · Primeros Pasos y Consola",
                    badgeText = "3 laboratorios",
                    accentColor = CyberCyan,
                    isUnlocked = levels[0].isUnlocked,
                    unlockHint = levels[0].unlockHint,
                    lockedPreview = "Consola Linux/Python, Módem Virtual y Anti-Phishing",
                    onUnlockFree = { onToggleFreeExploration(true) }
                ) {
                    PracticeLabFullWidthCard(
                        title = "Consola Terminal Linux y Python (Skulpt)",
                        description = "Ejecuta comandos guiados con anatomía visual y scripts Python sin conexión.",
                        statusLabel = "Modo guiado + ayuda automática",
                        icon = Icons.Default.Terminal,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        testTag = "lab_card_console",
                        onClick = onOpenPythonConsole
                    )
                    PracticeLabFullWidthCard(
                        title = "Módem Virtual (192.168.1.254)",
                        description = "Audita y endurece un router doméstico simulado paso a paso con misiones éticas.",
                        statusLabel = "Puntaje de seguridad: ${uiState.routerLab.securityScore}%",
                        icon = Icons.Default.Router,
                        accent = CyberCyan,
                        accentContainer = CyberCyanContainer,
                        testTag = "lab_card_virtual_router",
                        onClick = onOpenRouterSubTab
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

            // NIVEL 2: Redes, Auditoría Real y Seguridad Web
            item {
                ProgressiveLabSectionGroup(
                    title = "Nivel 2 · Pentesting Web y Auditoría Real",
                    badgeText = "5 laboratorios",
                    accentColor = CyberGreen,
                    isUnlocked = levels[1].isUnlocked,
                    unlockHint = levels[1].unlockHint,
                    lockedPreview = "Laboratorio Real (Wi-Fi/8085), Sandbox Pentest, Mini-Wireshark, SQLi/XSS y CyberChef",
                    onUnlockFree = { onToggleFreeExploration(true) }
                ) {
                    PracticeLabFullWidthCard(
                        title = "Laboratorio Real (Mi Wi-Fi y Blanco 8085)",
                        description = "Escanea tu red local, usa la Navaja Suiza de Campo y practica contra 127.0.0.1:8085.",
                        statusLabel = "${uiState.realAuditLab.solvedLocalServerIds.size}/4 retos · Checklist ${uiState.homeAuditChecklistIds.size}/5",
                        icon = Icons.Default.Radar,
                        accent = CyberCyan,
                        accentContainer = CyberCyanContainer,
                        testTag = "lab_card_real_audit",
                        onClick = onOpenRealAuditLab
                    )
                    PracticeLabFullWidthCard(
                        title = "Hacking Ético Sandbox (Máquinas CTF)",
                        description = "Audita objetivos simulados con comandos desglosados y ficha de remediación.",
                        statusLabel = "${uiState.pentestSolvedIds.size}/$pentestTotal banderas · ${uiState.pentestRemediatedIds.size}/$pentestTotal fichas",
                        icon = Icons.Default.GppGood,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        testTag = "lab_card_pentest_sandbox",
                        onClick = onOpenPentestSandbox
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
                        title = "CyberChef de Bolsillo (Cripto, Hash y JWT)",
                        description = "Convierte Base64 y Hex, calcula hashes SHA-256 y audita tokens JWT en vivo.",
                        statusLabel = "Laboratorio visual interactivo",
                        icon = Icons.Default.Fingerprint,
                        accent = CyberAmber,
                        accentContainer = CyberAmberContainer,
                        testTag = "lab_card_crypto",
                        onClick = onOpenCryptoLab
                    )
                }
            }

            // NIVEL 3: Python Red Team, CTF y Forense
            item {
                ProgressiveLabSectionGroup(
                    title = "Nivel 3 · Python Red Team, CTF y Forense",
                    badgeText = "4 módulos",
                    accentColor = CyberAmber,
                    isUnlocked = levels[2].isUnlocked,
                    unlockHint = levels[2].unlockHint,
                    lockedPreview = "Taller Python Red Team, Arena CTF, Forense EXIF y Casos Forenses Android",
                    onUnlockFree = { onToggleFreeExploration(true) }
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

            // NIVEL 4: Seguridad Móvil OWASP y Operaciones Red Team
            item {
                ProgressiveLabSectionGroup(
                    title = "Nivel 4 · Seguridad Móvil y Operaciones Red Team",
                    badgeText = "2 laboratorios",
                    accentColor = CyberRed,
                    isUnlocked = levels[3].isUnlocked,
                    unlockHint = levels[3].unlockHint,
                    lockedPreview = "Laboratorio de Análisis de APK (OWASP Mobile) y Operaciones Red Team (AD · C2 · MITRE)",
                    onUnlockFree = { onToggleFreeExploration(true) }
                ) {
                    PracticeLabFullWidthCard(
                        title = "Laboratorio de Análisis de APK (OWASP Mobile)",
                        description = "Inspecciona AndroidManifest.xml y código sospechoso para encontrar permisos abusivos y contraseñas sin cifrar.",
                        statusLabel = if ("sim:apk_audit" in uiState.awardedXpKeys) "Auditoría completada ✓" else "3 retos con parches seguros",
                        icon = Icons.Default.GppGood,
                        accent = CyberAmber,
                        accentContainer = CyberAmberContainer,
                        testTag = "lab_card_apk_analysis",
                        onClick = onOpenApkAnalysisLab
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
                }
            }
        }
    }
}

@Composable
private fun ProgressiveLabSectionGroup(
    title: String,
    badgeText: String,
    accentColor: Color,
    isUnlocked: Boolean,
    unlockHint: String,
    lockedPreview: String,
    onUnlockFree: () -> Unit,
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
                color = if (isUnlocked) CyberTextPrimary else CyberTextSecondary,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            StatusBadge(
                text = if (isUnlocked) badgeText else "Bloqueado",
                accentColor = if (isUnlocked) accentColor else CyberAmber,
                containerColor = if (isUnlocked) CyberSurfaceElevated else CyberAmberContainer
            )
        }
        if (isUnlocked) {
            content()
        } else {
            CyberCard(borderColor = CyberBorder, containerColor = CyberSurfaceElevated.copy(alpha = 0.65f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Sección bloqueada progresivamente",
                        tint = CyberAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = unlockHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Incluye: $lockedPreview.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onUnlockFree,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                ) {
                    Text("Activar vista libre para entrar ahora", color = CyberCyan)
                }
            }
        }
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
