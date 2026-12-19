package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdTacticalOption
import com.example.data.MitreTacticMission
import com.example.data.RedTeamOpsRepository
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
import com.example.ai.SocraticChallengeContext
import com.example.data.MemoryWeakPointItem
import com.example.ui.components.SaveWriteupButton
import com.example.ui.components.SocraticTutorButton
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RedTeamOpsScreen(
    adSolvedStepIds: Set<String>,
    c2CompletedIds: Set<String>,
    mitreCompletedIds: Set<String>,
    socNoiseLevel: Int,
    onApplyAdChoice: (String, AdTacticalOption) -> Unit,
    onMarkC2Completed: (String, String) -> Unit,
    onApplyMitreChoice: (MitreTacticMission, Boolean) -> Unit,
    onResetSocNoise: () -> Unit,
    onBack: () -> Unit,
    onAskMentor: (String) -> Unit,
    userGeminiApiKey: String = "",
    onOpenProfileSettings: () -> Unit = {},
    onLogWeakPoint: (MemoryWeakPointItem) -> Unit = {},
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit = { _, _, _, _ -> }
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0=AD, 1=C2/Linux/WAF, 2=MITRE&Reporte
    val isSocLockedOut = socNoiseLevel >= RedTeamOpsRepository.MAX_SOC_NOISE
    val mitreMissions = remember { RedTeamOpsRepository.getMitreTacticMissions() }

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Nivel 4 · Operaciones Red Team",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "Active Directory, C2/Persistencia y MITRE ATT&CK (Sandbox)",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberAmber
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("red_team_ops_back")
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
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "soc_stealth_meter") {
                    SocStealthMeterCard(
                        noiseLevel = socNoiseLevel,
                        isLockedOut = isSocLockedOut,
                        onResetNoise = onResetSocNoise
                    )
                }

                item(key = "red_team_pedagogy_bar") {
                    val activeTabDomainTitle = when (selectedTab) {
                        0 -> "Active Directory (Sigilo y Enumeración)"
                        1 -> "C2, Persistencia Linux y WAF"
                        else -> "Matriz MITRE ATT&CK"
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SocraticTutorButton(
                            context = SocraticChallengeContext(
                                challengeId = "redteam_tab_$selectedTab",
                                domain = "Red Team",
                                title = activeTabDomainTitle,
                                goal = "Elegir técnicas discretas (bajo ruido SOC) y comprender su control Blue Team asociado.",
                                userAttempt = "Ruido SOC actual: $socNoiseLevel%"
                            ),
                            apiKey = userGeminiApiKey,
                            onOpenSettings = onOpenProfileSettings,
                            onWeakPointLogged = onLogWeakPoint,
                            label = "🧠 Pista del Tutor IA",
                            testTag = "red_team_socratic_hint_button"
                        )
                        SaveWriteupButton(
                            labTitle = "Operación Red Team · $activeTabDomainTitle",
                            category = "Red Team",
                            onSaveWriteup = onSaveWriteup,
                            label = "📓 Bitácora",
                            testTag = "red_team_save_writeup_button"
                        )
                    }
                }

                item(key = "red_team_tabs") {
                    val tabs = listOf("Active Directory", "C2, Linux y WAF", "MITRE y Reporte")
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
                                    .testTag("red_team_tab_$idx"),
                                label = {
                                    Text(
                                        text = label,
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
                    0 -> item(key = "ad_section") {
                        ActiveDirectorySimulatorSection(
                            solvedStepIds = adSolvedStepIds,
                            isSocLockedOut = isSocLockedOut,
                            onApplyTacticalChoice = onApplyAdChoice,
                            onAskMentor = onAskMentor
                        )
                    }

                    1 -> item(key = "c2_waf_section") {
                        C2PersistenceAndWafSection(
                            completedIds = c2CompletedIds,
                            onMarkCompleted = onMarkC2Completed,
                            onAskMentor = onAskMentor
                        )
                    }

                    2 -> {
                        item(key = "mitre_header") {
                            MitreMatrixOverviewCard(
                                missions = mitreMissions,
                                completedIds = mitreCompletedIds
                            )
                        }
                        items(mitreMissions, key = { it.id }) { mission ->
                            MitreMissionCard(
                                mission = mission,
                                isCompleted = mission.id in mitreCompletedIds,
                                isSocLockedOut = isSocLockedOut,
                                userGeminiApiKey = userGeminiApiKey,
                                onOpenProfileSettings = onOpenProfileSettings,
                                onLogWeakPoint = onLogWeakPoint,
                                onChoose = { isStealthy -> onApplyMitreChoice(mission, isStealthy) },
                                onAskMentor = onAskMentor
                            )
                        }
                        item(key = "final_report_card") {
                            FinalRedTeamReportCard(
                                adCount = adSolvedStepIds.size,
                                c2Count = c2CompletedIds.size,
                                mitreMissions = mitreMissions,
                                mitreCompletedIds = mitreCompletedIds,
                                socNoiseLevel = socNoiseLevel,
                                onSaveWriteup = onSaveWriteup
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SocStealthMeterCard(
    noiseLevel: Int,
    isLockedOut: Boolean,
    onResetNoise: () -> Unit
) {
    val meterColor = when {
        noiseLevel >= 85 -> CyberRed
        noiseLevel >= 50 -> CyberAmber
        else -> CyberGreen
    }
    val statusText = when {
        isLockedOut -> "BLOQUEADO POR SOC (100%)"
        noiseLevel >= 70 -> "ALERTA ALTA SOC ($noiseLevel%)"
        noiseLevel >= 35 -> "RUIDO MODERADO ($noiseLevel%)"
        else -> "SIGILO ÓPTIMO ($noiseLevel%)"
    }

    CyberCard(
        borderColor = meterColor.copy(alpha = 0.75f),
        containerColor = if (isLockedOut) CyberRedContainer.copy(alpha = 0.55f) else CyberSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isLockedOut) Icons.Filled.Warning else Icons.Filled.Visibility,
                    contentDescription = "Medidor de Sigilo SOC",
                    tint = meterColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Medidor de Sigilo y Detección SOC",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
            StatusBadge(
                text = statusText,
                accentColor = meterColor,
                containerColor = CyberSurfaceElevated
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (noiseLevel / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(5.dp))
                .testTag("soc_noise_meter_bar"),
            color = meterColor,
            trackColor = CyberSurfaceElevated
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isLockedOut) {
                "Tu operación alcanzó 100% de ruido y el Blue Team bloqueó la sesión simulada. Reinicia el medidor para continuar con técnicas discretas."
            } else {
                "Las acciones agresivas elevan el ruido en el SIEM/EDR. Si alcanzas 100%, el SOC bloqueará la operación."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (isLockedOut) CyberRed else CyberTextSecondary
        )
        if (noiseLevel > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onResetNoise,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_soc_noise_button"),
                border = BorderStroke(1.dp, if (isLockedOut) CyberRed else CyberCyan.copy(alpha = 0.6f))
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Reiniciar sigilo SOC", tint = if (isLockedOut) CyberRed else CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isLockedOut) "Reiniciar Operación Tras Bloqueo SOC" else "Calibrar / Reiniciar Medidor a 0%",
                    color = if (isLockedOut) CyberRed else CyberCyan
                )
            }
        }
    }
}

@Composable
private fun MitreMatrixOverviewCard(
    missions: List<MitreTacticMission>,
    completedIds: Set<String>
) {
    CyberCard(borderColor = CyberCyan.copy(alpha = 0.6f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Matriz MITRE ATT&CK (7 Tácticas)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
            StatusBadge(
                text = "${completedIds.size}/${missions.size}",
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
            missions.forEach { m ->
                val done = m.id in completedIds
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (done) CyberGreenContainer.copy(alpha = 0.5f) else CyberSurfaceElevated,
                    border = BorderStroke(1.dp, if (done) CyberGreen else CyberBorder)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = m.tacticId,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (done) CyberGreen else CyberCyan
                        )
                        Text(
                            text = m.tacticName,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MitreMissionCard(
    mission: MitreTacticMission,
    isCompleted: Boolean,
    isSocLockedOut: Boolean,
    userGeminiApiKey: String,
    onOpenProfileSettings: () -> Unit,
    onLogWeakPoint: (MemoryWeakPointItem) -> Unit,
    onChoose: (isStealthy: Boolean) -> Unit,
    onAskMentor: (String) -> Unit
) {
    var localFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    CyberCard(borderColor = if (isCompleted) CyberGreen else CyberBorder) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(
                text = "${mission.tacticId} · ${mission.tacticName}",
                accentColor = CyberCyan,
                containerColor = CyberCyanContainer
            )
            if (isCompleted) StatusBadge("Completada ✓", CyberGreen, CyberGreenContainer)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = mission.techniqueSummary,
            style = MaterialTheme.typography.labelSmall,
            color = CyberAmber
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mission.scenarioPrompt,
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                if (!isSocLockedOut) {
                    localFeedback = true to "Técnica discreta aplicada (+${mission.stealthyNoiseDelta}% ruido SOC). ${mission.remediationControl}"
                    onChoose(true)
                }
            },
            enabled = !isSocLockedOut,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("mitre_stealth_${mission.id}"),
            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.65f))
        ) {
            Text(mission.stealthyChoice, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = {
                if (!isSocLockedOut) {
                    localFeedback = false to "Acción ruidosa (+${mission.noisyNoiseDelta}% ruido SOC). El Blue Team detectó el patrón anómalo."
                    onChoose(false)
                }
            },
            enabled = !isSocLockedOut,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("mitre_noisy_${mission.id}"),
            border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.5f))
        ) {
            Text(mission.noisyChoice, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
        }

        localFeedback?.let { (stealthOk, msg) ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (stealthOk) CyberGreen else CyberRed
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SocraticTutorButton(
                context = SocraticChallengeContext(
                    challengeId = "mitre_${mission.id}",
                    domain = "Red Team",
                    title = "${mission.tacticId} · ${mission.tacticName}",
                    goal = mission.scenarioPrompt,
                    fallbackHints = listOf(
                        "Nivel 1 (Concepto): En '${mission.tacticName}', pregúntate qué acción genera menos registros sospechosos en el SIEM/EDR.",
                        "Nivel 2 (Estructura): Compara el ruido de ambas opciones; evita técnicas masivas o cambios bruscos de configuración.",
                        "Nivel 3 (Paso a paso): Selecciona la opción de bajo perfil y revisa el control defensivo Blue Team: ${mission.remediationControl}"
                    )
                ),
                apiKey = userGeminiApiKey,
                onOpenSettings = onOpenProfileSettings,
                onWeakPointLogged = onLogWeakPoint,
                label = "🧠 Pista IA",
                testTag = "mitre_socratic_${mission.id}"
            )
            OutlinedButton(
                onClick = {
                    onAskMentor("Explícame la táctica MITRE ATT&CK ${mission.tacticId} (${mission.tacticName}) y cómo un equipo Blue Team la detecta y mitiga.")
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mitre_mentor_${mission.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Mentor Ético", tint = CyberAmber, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mentor",
                    color = CyberAmber,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FinalRedTeamReportCard(
    adCount: Int,
    c2Count: Int,
    mitreMissions: List<MitreTacticMission>,
    mitreCompletedIds: Set<String>,
    socNoiseLevel: Int,
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit
) {
    val allMitreDone = mitreCompletedIds.size >= mitreMissions.size
    CyberCard(borderColor = if (allMitreDone && adCount >= 4) CyberGreen else CyberAmber.copy(alpha = 0.65f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Assessment, contentDescription = "Reporte Final Red Team", tint = CyberGreen, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Reporte Final de Operación y Remediación",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "• Ruta Active Directory: $adCount/4 fases validadas\n• Simulador C2 / Linux / WAF: $c2Count/3 módulos completados\n• Matriz MITRE ATT&CK: ${mitreCompletedIds.size}/${mitreMissions.size} tácticas completadas\n• Ruido SOC final: $socNoiseLevel%",
            style = MaterialTheme.typography.bodySmall,
            color = CyberCyan
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Plan Priorizado de Remediación (Blue Team):",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = CyberGreen
        )
        Spacer(modifier = Modifier.height(4.dp))
        mitreMissions.forEach { m ->
            if (m.id in mitreCompletedIds) {
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.GppGood, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${m.tacticId} (${m.tacticName}): ${m.remediationControl}", style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
                }
            }
        }
        if (mitreCompletedIds.isEmpty()) {
            Text(
                text = "Completa al menos una táctica MITRE ATT&CK para generar el desglose de controles defensivos en tu reporte.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        SaveWriteupButton(
            labTitle = "Reporte Final Red Team (AD $adCount/4 · MITRE ${mitreCompletedIds.size}/${mitreMissions.size})",
            category = "Red Team",
            onSaveWriteup = onSaveWriteup,
            modifier = Modifier.fillMaxWidth(),
            label = "📓 Guardar Write-up en Mi Bitácora",
            testTag = "red_team_report_save_writeup_button"
        )
    }
}
