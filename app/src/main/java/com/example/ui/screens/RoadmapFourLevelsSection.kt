package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberAmberContainer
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
import kotlin.math.roundToInt

private data class RoadmapActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun RoadmapFourLevelsSection(
    uiState: CyberLabUiState,
    onSelectRoadmapLevel: (Int) -> Unit,
    onOpenLevelZero: () -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenPythonConsole: () -> Unit,
    onOpenRealAuditLab: () -> Unit,
    onOpenWebSecSim: () -> Unit,
    onOpenCryptoLab: () -> Unit,
    onOpenMetadataSim: () -> Unit,
    onOpenPythonWorkshop: () -> Unit,
    onOpenCtfArena: () -> Unit,
    onOpenForensicCases: () -> Unit,
    onOpenRedTeamOps: () -> Unit,
    onOpenPentestSandbox: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenFinalExam: () -> Unit
) {
    val selectedLevel = uiState.selectedRoadmapLevel.coerceIn(1, 4)
    val overallPct = (uiState.overallAcademyProgress * 100f).roundToInt()

    val levelMeta = listOf(
        Triple(1, "Nivel 1 · Fundamentos", uiState.level1Progress),
        Triple(2, "Nivel 2 · Web y Red", uiState.level2Progress),
        Triple(3, "Nivel 3 · Python RT", uiState.level3Progress),
        Triple(4, "Nivel 4 · Red Team", uiState.level4Progress)
    )

    CyberCard(
        borderColor = CyberCyan.copy(alpha = 0.55f),
        modifier = Modifier.testTag("roadmap_four_levels_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Ruta de aprendizaje Red Team",
                    tint = CyberCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Ruta: De Cero a Operador Red Team",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "Avance integral en 4 niveles · 100% entorno controlado",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }
            StatusBadge(
                text = "$overallPct% Global",
                accentColor = CyberGreen,
                containerColor = CyberGreenContainer
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { uiState.overallAcademyProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = CyberGreen,
            trackColor = CyberBorder
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            levelMeta.forEach { (levelNum, shortLabel, progress) ->
                val pct = (progress * 100f).roundToInt()
                val isSelected = selectedLevel == levelNum
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectRoadmapLevel(levelNum) },
                    label = {
                        Text(
                            text = "$shortLabel · $pct%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("roadmap_level_tab_$levelNum"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGreenContainer,
                        selectedLabelColor = CyberGreen,
                        containerColor = CyberSurfaceElevated,
                        labelColor = CyberTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = CyberBorder,
                        selectedBorderColor = CyberGreen
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val (levelTitle, levelDescription, levelProgress, levelAccent, actions) = when (selectedLevel) {
            1 -> LevelDescriptor(
                title = "Nivel 1 · Fundamentos desde Cero",
                description = "Aprende IP, Puertos, DNS, Firewall, VPN, Cifrado y Hash con analogías cotidianas, glosario de 30 términos y guía paso a paso.",
                progress = uiState.level1Progress,
                accent = CyberCyan,
                actions = listOf(
                    RoadmapActionItem(
                        title = if (uiState.levelZeroCompleted) "Nivel 0 · Analogías (Completado)" else "Nivel 0 · Analogías Cotidianas",
                        subtitle = "7 tarjetas visuales + 3 mini-preguntas de inicio",
                        icon = Icons.Default.Lightbulb,
                        accent = if (uiState.levelZeroCompleted) CyberGreen else CyberCyan,
                        testTag = "roadmap_n1_level_zero",
                        onClick = onOpenLevelZero
                    ),
                    RoadmapActionItem(
                        title = "Glosario Rápido (30 Términos)",
                        subtitle = "Ejemplos reales y consejos de defensa sin tecnicismos",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        accent = CyberAmber,
                        testTag = "roadmap_n1_glossary",
                        onClick = onOpenGlossary
                    ),
                    RoadmapActionItem(
                        title = "Consola Terminal y Python Guiada",
                        subtitle = "Botones para insertar comandos y scripts paso a paso",
                        icon = Icons.Default.Terminal,
                        accent = CyberGreen,
                        testTag = "roadmap_n1_console",
                        onClick = onOpenPythonConsole
                    )
                )
            )

            2 -> LevelDescriptor(
                title = "Nivel 2 · Pentesting Web y Auditoría Real",
                description = "Practica contra el Servidor Local 127.0.0.1:8085 (SQLi, XSS y Fuzzer /robots.txt · /.env), audita tu Wi-Fi/Router y usa CyberChef + JWT.",
                progress = uiState.level2Progress,
                accent = CyberGreen,
                actions = listOf(
                    RoadmapActionItem(
                        title = "Blanco Local 127.0.0.1:8085 + Wi-Fi/SSL",
                        subtitle = "${uiState.realAuditLab.solvedLocalServerIds.size}/4 retos (incluye Fuzzer /.env) · Checklist ${uiState.homeAuditChecklistIds.size}/5",
                        icon = Icons.Default.Radar,
                        accent = CyberCyan,
                        testTag = "roadmap_n2_real_audit",
                        onClick = onOpenRealAuditLab
                    ),
                    RoadmapActionItem(
                        title = "Laboratorio Web (SQLi y XSS Defensivo)",
                        subtitle = "Compara Modo Vulnerable vs Consultas Parametrizadas",
                        icon = Icons.Default.BugReport,
                        accent = CyberGreen,
                        testTag = "roadmap_n2_websec",
                        onClick = onOpenWebSecSim
                    ),
                    RoadmapActionItem(
                        title = "CyberChef de Bolsillo + Inspector JWT",
                        subtitle = "Base64, Hex, SHA-256, César y auditoría de tokens JWT",
                        icon = Icons.Default.Fingerprint,
                        accent = CyberAmber,
                        testTag = "roadmap_n2_cyberchef",
                        onClick = onOpenCryptoLab
                    ),
                    RoadmapActionItem(
                        title = "Forense EXIF y Esteganografía",
                        subtitle = "Inspección de metadatos ocultos en imágenes",
                        icon = Icons.Default.ImageSearch,
                        accent = CyberCyan,
                        testTag = "roadmap_n2_metadata",
                        onClick = onOpenMetadataSim
                    )
                )
            )

            3 -> LevelDescriptor(
                title = "Nivel 3 · Taller de Python para Red Team",
                description = "Programa tus propias utilidades en Skulpt (offline): enumerador de subdominios, transformador XOR, auditor de hashes y parser de credenciales.",
                progress = uiState.level3Progress,
                accent = CyberAmber,
                actions = listOf(
                    RoadmapActionItem(
                        title = "Taller Python Red Team (4 Labs Skulpt)",
                        subtitle = "${uiState.redTeamPythonLabIds.size}/4 laboratorios completados con auto-validación",
                        icon = Icons.Default.Code,
                        accent = CyberGreen,
                        testTag = "roadmap_n3_python_workshop",
                        onClick = onOpenPythonWorkshop
                    ),
                    RoadmapActionItem(
                        title = "Arena CTF Python (Banderas FLAG{...})",
                        subtitle = "${uiState.solvedCtfIds.size}/${uiState.ctfChallenges.size} retos resueltos con pistas progresivas",
                        icon = Icons.Default.Flag,
                        accent = CyberAmber,
                        testTag = "roadmap_n3_ctf_arena",
                        onClick = onOpenCtfArena
                    ),
                    RoadmapActionItem(
                        title = "Casos Forenses y Checklist Android",
                        subtitle = "${uiState.forensicCases.count { it.isSolved }}/${uiState.forensicCases.size} casos · ${uiState.checkedAndroidChecklistIds.size}/${uiState.androidChecklistItems.size} controles",
                        icon = Icons.Default.Policy,
                        accent = CyberCyan,
                        testTag = "roadmap_n3_forensic",
                        onClick = onOpenForensicCases
                    )
                )
            )

            else -> LevelDescriptor(
                title = "Nivel 4 · Operaciones Red Team Avanzadas",
                description = "Simula rutas en Active Directory (BloodHound/Kerberoasting), Beacons C2 con Jitter, persistencia Linux, evasión WAF y Matriz MITRE ATT&CK.",
                progress = uiState.level4Progress,
                accent = CyberRed,
                actions = listOf(
                    RoadmapActionItem(
                        title = "Operaciones Red Team (AD · C2 · MITRE)",
                        subtitle = "AD ${uiState.adSolvedStepIds.size}/4 · C2/WAF ${uiState.c2CompletedIds.size}/3 · MITRE ${uiState.mitreCompletedIds.size}/7 · Ruido SOC ${uiState.socNoiseLevel}%",
                        icon = Icons.Default.AccountTree,
                        accent = CyberGreen,
                        testTag = "roadmap_n4_red_team_ops",
                        onClick = onOpenRedTeamOps
                    ),
                    RoadmapActionItem(
                        title = "Pentesting Sandbox (Máquinas y Reporte)",
                        subtitle = "${uiState.pentestSolvedIds.size}/${uiState.pentestMachines.size + uiState.pentestCryptoAudits.size} objetivos con ficha ética",
                        icon = Icons.Default.GppGood,
                        accent = CyberCyan,
                        testTag = "roadmap_n4_pentest_sandbox",
                        onClick = onOpenPentestSandbox
                    ),
                    RoadmapActionItem(
                        title = "Reto Diario SOC y Rangos",
                        subtitle = "Rango ${uiState.analystRankProgress.currentTier.title} · Racha ${uiState.dailyStreakCount}d",
                        icon = Icons.Default.Bolt,
                        accent = CyberAmber,
                        testTag = "roadmap_n4_daily_soc",
                        onClick = onOpenDailyChallenge
                    ),
                    RoadmapActionItem(
                        title = "Examen Final y Diploma Digital",
                        subtitle = if (uiState.hasEarnedDiploma) "Diploma emitido · Folio ${uiState.certificateFolio}" else "Aprueba con ≥80% para generar diploma PNG",
                        icon = Icons.Default.School,
                        accent = CyberGreen,
                        testTag = "roadmap_n4_final_exam",
                        onClick = onOpenFinalExam
                    )
                )
            )
        }

        val currentPct = (levelProgress * 100f).roundToInt()
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceElevated,
            border = BorderStroke(1.dp, levelAccent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = levelTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = levelAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = "$currentPct%",
                        accentColor = levelAccent,
                        containerColor = CyberSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = levelDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { levelProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = levelAccent,
                    trackColor = CyberBorder
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    actions.forEach { action ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = action.onClick)
                                .testTag(action.testTag),
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurface,
                            border = BorderStroke(1.dp, CyberBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(action.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = action.icon,
                                        contentDescription = action.title,
                                        tint = action.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = action.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = action.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = action.accent
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = action.accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class LevelDescriptor(
    val title: String,
    val description: String,
    val progress: Float,
    val accent: Color,
    val actions: List<RoadmapActionItem>
)
