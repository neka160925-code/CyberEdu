package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppUpdateCheckState
import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.CyberBadge
import com.example.model.ModuleCategory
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
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.viewmodel.CyberLabUiState

@Composable
fun CourseScreen(
    uiState: CyberLabUiState,
    onOpenLesson: (String) -> Unit,
    onOpenRouterLab: () -> Unit,
    onOpenPythonConsole: () -> Unit,
    onOpenCtfArena: () -> Unit,
    onOpenCryptoLab: () -> Unit,
    onOpenPhishingSim: () -> Unit,
    onOpenWebSecSim: () -> Unit,
    onOpenMetadataSim: () -> Unit,
    onOpenForensicCases: () -> Unit,
    onOpenFinalExam: () -> Unit,
    onOpenLevelZero: () -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenPacketInspector: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenPentestSandbox: () -> Unit,
    onOpenRealAuditLab: () -> Unit,
    onOpenPythonWorkshop: () -> Unit,
    onOpenRedTeamOps: () -> Unit,
    onSelectRoadmapLevel: (Int) -> Unit,
    onOpenProfileSettings: () -> Unit,
    onDismissUpdateBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nextLesson = uiState.modules.flatMap { mod ->
        mod.lessons.filterIndexed { idx, lesson ->
            val unlocked = idx == 0 || mod.lessons[idx - 1].id in uiState.completedLessonIds || lesson.id in uiState.completedLessonIds
            unlocked && lesson.id !in uiState.completedLessonIds
        }
    }.firstOrNull() ?: uiState.modules.first().lessons.first()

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val updateAvailable = uiState.updateCheckState as? AppUpdateCheckState.UpdateAvailable
            if (updateAvailable != null && !uiState.updateBannerDismissed) {
                item {
                    CyberCard(
                        borderColor = CyberGreen,
                        containerColor = CyberGreenContainer.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = "Actualización disponible",
                                tint = CyberGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Nueva versión ${updateAvailable.release.tagName} en GitHub",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberGreen
                                )
                                Text(
                                    text = "Toca para revisar y descargar desde Perfil y Ajustes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextPrimary
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenProfileSettings,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("banner_open_update_button"),
                                border = BorderStroke(1.dp, CyberGreen)
                            ) {
                                Text("Ver", color = CyberGreen)
                            }
                            IconButton(
                                onClick = onDismissUpdateBanner,
                                modifier = Modifier.testTag("banner_dismiss_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar aviso de actualización",
                                    tint = CyberTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                HeroProgressBanner(
                    uiState = uiState,
                    nextLessonTitle = nextLesson.title,
                    onContinueClick = { onOpenLesson(nextLesson.id) },
                    onLabClick = onOpenRouterLab,
                    onOpenProfileSettings = onOpenProfileSettings
                )
            }

            item {
                RoadmapFourLevelsSection(
                    uiState = uiState,
                    onSelectRoadmapLevel = onSelectRoadmapLevel,
                    onOpenLevelZero = onOpenLevelZero,
                    onOpenGlossary = onOpenGlossary,
                    onOpenPythonConsole = onOpenPythonConsole,
                    onOpenRealAuditLab = onOpenRealAuditLab,
                    onOpenWebSecSim = onOpenWebSecSim,
                    onOpenCryptoLab = onOpenCryptoLab,
                    onOpenMetadataSim = onOpenMetadataSim,
                    onOpenPythonWorkshop = onOpenPythonWorkshop,
                    onOpenCtfArena = onOpenCtfArena,
                    onOpenForensicCases = onOpenForensicCases,
                    onOpenRedTeamOps = onOpenRedTeamOps,
                    onOpenPentestSandbox = onOpenPentestSandbox,
                    onOpenDailyChallenge = onOpenDailyChallenge,
                    onOpenFinalExam = onOpenFinalExam
                )
            }

            item {
                BeginnerLevelZeroAndGlossaryRow(
                    levelZeroCompleted = uiState.levelZeroCompleted,
                    onOpenLevelZero = onOpenLevelZero,
                    onOpenGlossary = onOpenGlossary
                )
            }

            item {
                BadgesAndXpCard(
                    uiState = uiState
                )
            }

            item {
                SimulatorsQuickLaunchRow(
                    solvedCtfCount = uiState.solvedCtfIds.size,
                    totalCtfCount = uiState.ctfChallenges.size,
                    inspectedPacketsCount = uiState.inspectedPacketIds.size,
                    totalPacketsCount = uiState.capturedPackets.size,
                    onOpenPacketInspector = onOpenPacketInspector,
                    onOpenCtfArena = onOpenCtfArena,
                    onOpenCryptoLab = onOpenCryptoLab,
                    onOpenPhishingSim = onOpenPhishingSim,
                    onOpenWebSecSim = onOpenWebSecSim,
                    onOpenMetadataSim = onOpenMetadataSim
                )
            }

            item {
                ForensicAndExamSection(
                    uiState = uiState,
                    onOpenRealAuditLab = onOpenRealAuditLab,
                    onOpenDailyChallenge = onOpenDailyChallenge,
                    onOpenPentestSandbox = onOpenPentestSandbox,
                    onOpenCtfArena = onOpenCtfArena,
                    onOpenForensicCases = onOpenForensicCases,
                    onOpenFinalExam = onOpenFinalExam
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Plan de Estudios (${uiState.modules.size} Módulos)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    StatusBadge(
                        text = "${uiState.completedLessonsCount}/${uiState.totalLessonsCount} lecciones",
                        accentColor = CyberCyan,
                        containerColor = CyberCyanContainer
                    )
                }
            }

            items(uiState.modules, key = { it.id }) { module ->
                val simAction: Pair<String, () -> Unit>? = when (module.category) {
                    ModuleCategory.PHISHING -> "Abrir Simulador ¿Real o Phishing?" to onOpenPhishingSim
                    ModuleCategory.WEB_SECURITY -> "Abrir Lab SQLi y XSS" to onOpenWebSecSim
                    ModuleCategory.FORENSICS -> "Abrir Inspector EXIF y Estego" to onOpenMetadataSim
                    else -> null
                }
                ModuleAccordionCard(
                    module = module,
                    completedLessonIds = uiState.completedLessonIds,
                    validatedLabLessonIds = uiState.validatedLabLessonIds,
                    passedQuizLessonIds = uiState.passedQuizLessonIds,
                    initiallyExpanded = module.lessons.any { it.id == nextLesson.id },
                    simulatorButton = simAction,
                    onLessonClick = onOpenLesson
                )
            }
        }
    }
}

@Composable
private fun HeroProgressBanner(
    uiState: CyberLabUiState,
    nextLessonTitle: String,
    onContinueClick: () -> Unit,
    onLabClick: () -> Unit,
    onOpenProfileSettings: () -> Unit
) {
    val rank = uiState.rankInfo
    Surface(
        shape = MaterialTheme.shapes.large,
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cyberlab_hero),
                    contentDescription = stringResource(id = R.string.cd_hero_banner),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    CyberBackground.copy(alpha = 0.85f),
                                    CyberSurface
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    IconButton(
                        onClick = onOpenProfileSettings,
                        modifier = Modifier.testTag("profile_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Perfil y Ajustes",
                            tint = if (uiState.updateCheckState is AppUpdateCheckState.UpdateAvailable) CyberGreen else CyberCyan
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(
                            text = "Nivel ${rank.level} · ${rank.title}",
                            accentColor = CyberGreen,
                            containerColor = CyberGreenContainer
                        )
                        StatusBadge(
                            text = "${rank.currentXp} XP",
                            accentColor = CyberAmber,
                            containerColor = CyberAmberContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CyberLab AI",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Ciberseguridad, Python y Hacking Ético desde Cero",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progreso a Nivel ${rank.level + 1}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${rank.currentXp} / ${rank.nextLevelXp} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGreen
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { rank.levelProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = CyberGreen,
                    trackColor = CyberBorder
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onContinueClick,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("continue_lesson_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberGreen,
                            contentColor = CyberBackground
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Continuar", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onLabClick,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("open_lab_shortcut_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyanContainer,
                            contentColor = CyberCyan
                        ),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Router, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lab Módem", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Siguiente lección: $nextLessonTitle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BadgesAndXpCard(uiState: CyberLabUiState) {
    val unlockedCount = uiState.badges.count { it.unlocked }
    CyberCard(borderColor = CyberAmber.copy(alpha = 0.35f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Medallas de Logro", style = MaterialTheme.typography.titleMedium)
            }
            StatusBadge(
                text = "$unlockedCount/${uiState.badges.size}",
                accentColor = CyberAmber,
                containerColor = CyberAmberContainer
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            uiState.badges.forEach { badge ->
                BadgeChipCard(badge = badge)
            }
        }
    }
}

@Composable
private fun BadgeChipCard(badge: CyberBadge) {
    val accent = if (badge.unlocked) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (badge.unlocked) CyberGreen.copy(alpha = 0.6f) else CyberBorder
    val bg = if (badge.unlocked) CyberGreenContainer.copy(alpha = 0.55f) else CyberSurfaceElevated

    Surface(
        modifier = Modifier
            .width(156.dp)
            .testTag("badge_${badge.id}"),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (badge.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                    contentDescription = if (badge.unlocked) "Medalla desbloqueada" else "Medalla bloqueada",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (badge.unlocked) CyberGreen else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BeginnerLevelZeroAndGlossaryRow(
    levelZeroCompleted: Boolean,
    onOpenLevelZero: () -> Unit,
    onOpenGlossary: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenLevelZero)
                .testTag("open_level_zero_card"),
            borderColor = if (levelZeroCompleted) CyberGreen.copy(alpha = 0.65f) else CyberCyan.copy(alpha = 0.75f),
            containerColor = if (levelZeroCompleted) CyberGreenContainer.copy(alpha = 0.35f) else CyberCyanContainer.copy(alpha = 0.35f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (levelZeroCompleted) CyberGreenContainer else CyberCyanContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Nivel 0 con analogías",
                        tint = if (levelZeroCompleted) CyberGreen else CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (levelZeroCompleted) "Nivel 0 · Fundamentos Completado ✓" else "Empieza Aquí · Nivel 0 con Analogías",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "IP, Puerto, DNS, Firewall, VPN, Cifrado y Hash sin tecnicismos + 3 preguntas",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (levelZeroCompleted) CyberGreen else CyberCyan
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Nivel 0",
                    tint = if (levelZeroCompleted) CyberGreen else CyberCyan
                )
            }
        }

        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenGlossary)
                .testTag("open_glossary_card"),
            borderColor = CyberBorder
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = "Glosario rápido",
                        tint = CyberAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Glosario Rápido (30 Términos)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Diccionario tocable con ejemplos reales y consejos de defensa",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Glosario",
                    tint = CyberAmber
                )
            }
        }
    }
}

@Composable
private fun SimulatorsQuickLaunchRow(
    solvedCtfCount: Int,
    totalCtfCount: Int,
    inspectedPacketsCount: Int,
    totalPacketsCount: Int,
    onOpenPacketInspector: () -> Unit,
    onOpenCtfArena: () -> Unit,
    onOpenCryptoLab: () -> Unit,
    onOpenPhishingSim: () -> Unit,
    onOpenWebSecSim: () -> Unit,
    onOpenMetadataSim: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Laboratorios Interactivos y Práctica",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SimulatorShortcutPill(
                title = "Mini-Wireshark",
                subtitle = "$inspectedPacketsCount/$totalPacketsCount paquetes",
                icon = Icons.Default.NetworkCheck,
                accent = CyberCyan,
                testTag = "quick_open_packet_inspector",
                onClick = onOpenPacketInspector
            )
            SimulatorShortcutPill(
                title = "Lab SQLi y XSS",
                subtitle = "Vulnerable vs Protegido",
                icon = Icons.Default.BugReport,
                accent = CyberGreen,
                testTag = "quick_sim_websec",
                onClick = onOpenWebSecSim
            )
            SimulatorShortcutPill(
                title = "Arena CTF",
                subtitle = "$solvedCtfCount/$totalCtfCount FLAG{...}",
                icon = Icons.Default.Flag,
                accent = CyberGreen,
                testTag = "quick_open_ctf_arena",
                onClick = onOpenCtfArena
            )
            SimulatorShortcutPill(
                title = "Lab Cripto/Hash",
                subtitle = "B64 · Hex · SHA · César",
                icon = Icons.Default.Fingerprint,
                accent = CyberAmber,
                testTag = "quick_open_crypto_lab",
                onClick = onOpenCryptoLab
            )
            SimulatorShortcutPill(
                title = "Detector Phishing",
                subtitle = "6 casos · URLs y alertas",
                icon = Icons.Default.Phishing,
                accent = CyberCyan,
                testTag = "quick_sim_phishing",
                onClick = onOpenPhishingSim
            )
            SimulatorShortcutPill(
                title = "EXIF y Estego",
                subtitle = "Módulo 7 · +75 XP",
                icon = Icons.Default.ImageSearch,
                accent = CyberAmber,
                testTag = "quick_sim_metadata",
                onClick = onOpenMetadataSim
            )
        }
    }
}

@Composable
private fun ForensicAndExamSection(
    uiState: CyberLabUiState,
    onOpenRealAuditLab: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenPentestSandbox: () -> Unit,
    onOpenCtfArena: () -> Unit,
    onOpenForensicCases: () -> Unit,
    onOpenFinalExam: () -> Unit
) {
    val solvedCases = uiState.forensicCases.count { it.isSolved }
    val totalCases = uiState.forensicCases.size
    val solvedCtf = uiState.solvedCtfIds.size
    val totalCtf = uiState.ctfChallenges.size
    val checkedAndroid = uiState.checkedAndroidChecklistIds.size
    val totalAndroid = uiState.androidChecklistItems.size
    val completedModulesCount = uiState.modules.count { mod ->
        mod.lessons.all { it.id in uiState.completedLessonIds }
    }
    val pentestTotal = uiState.pentestMachines.size + uiState.pentestCryptoAudits.size
    val pentestSolved = uiState.pentestSolvedIds.size
    val pentestReports = uiState.pentestRemediatedIds.size
    val analystTier = uiState.analystRankProgress.currentTier

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenRealAuditLab)
                .testTag("open_real_audit_lab_card"),
            borderColor = CyberCyan.copy(alpha = 0.7f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberCyanContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Laboratorio Real (Mi Red, Blanco 8085 y SSL)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Wi-Fi LAN · Router · Puertos · Servidor 127.0.0.1 · Web/SSL · DNS · Checklist ${uiState.homeAuditChecklistIds.size}/5",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Laboratorio Real de Auditoría",
                    tint = CyberCyan
                )
            }
        }
        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenDailyChallenge)
                .testTag("open_daily_challenge_card"),
            borderColor = CyberAmber.copy(alpha = 0.6f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberAmberContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = CyberAmber,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reto Diario SOC (5 Preguntas · 30s)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Rango: ${analystTier.title} · Racha ${uiState.dailyStreakCount}d · Mejor ${uiState.dailyBestScore}/5",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberAmber
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Reto Diario",
                    tint = CyberAmber
                )
            }
        }

        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenPentestSandbox)
                .testTag("open_pentest_sandbox_card"),
            borderColor = CyberGreen.copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GppGood,
                        contentDescription = null,
                        tint = CyberGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hacking Ético y Pentesting (Sandbox)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "$pentestSolved/$pentestTotal banderas · $pentestReports/$pentestTotal fichas éticas · 3 máquinas + 3 cripto",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberGreen
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Hacking Ético Sandbox",
                    tint = CyberGreen
                )
            }
        }

        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenCtfArena)
                .testTag("open_ctf_arena_card"),
            borderColor = CyberGreen.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = null,
                        tint = CyberGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Retos Prácticos CTF (FLAG{...})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "$solvedCtf/$totalCtf banderas capturadas · Integrado con Consola Python",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberGreen
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Arena CTF",
                    tint = CyberGreen
                )
            }
        }

        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenForensicCases)
                .testTag("open_forensic_cases_card"),
            borderColor = CyberCyan.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberCyanContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Policy,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Casos Prácticos Forenses y Android",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "$solvedCases/$totalCases casos resueltos · $checkedAndroid/$totalAndroid checklist Android",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Casos Prácticos",
                    tint = CyberCyan
                )
            }
        }

        val examAccent = if (uiState.hasEarnedDiploma || uiState.allModulesCompleted) CyberGreen else CyberAmber
        val examContainer = if (uiState.hasEarnedDiploma || uiState.allModulesCompleted) CyberGreenContainer else CyberAmberContainer
        CyberCard(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenFinalExam)
                .testTag("open_final_exam_card"),
            borderColor = examAccent.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(examContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (uiState.hasEarnedDiploma) Icons.Default.Verified
                        else if (uiState.allModulesCompleted) Icons.Default.School
                        else Icons.Default.Lock,
                        contentDescription = null,
                        tint = examAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Examen Final y Diploma Digital",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val subtitle = when {
                        uiState.hasEarnedDiploma -> "Diploma Listo · Folio ${uiState.certificateFolio} (${uiState.certificateScore}%)"
                        uiState.allModulesCompleted -> "¡Desbloqueado! Aprueba con ≥80% para generar tu Diploma PNG"
                        else -> "$completedModulesCount/${uiState.modules.size} módulos completados para desbloquear"
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = examAccent
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Examen Final",
                    tint = examAccent
                )
            }
        }
    }
}

@Composable
private fun SimulatorShortcutPill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
    }
}

@Composable
private fun ModuleAccordionCard(
    module: CourseModule,
    completedLessonIds: Set<String>,
    validatedLabLessonIds: Set<String>,
    passedQuizLessonIds: Set<String>,
    initiallyExpanded: Boolean,
    simulatorButton: Pair<String, () -> Unit>?,
    onLessonClick: (String) -> Unit
) {
    var expanded by rememberSaveable(module.id) { mutableStateOf(initiallyExpanded) }
    val completedInModule = module.lessons.count { it.id in completedLessonIds }
    val allDone = completedInModule == module.lessons.size
    val accent = if (allDone) CyberGreen else CyberCyan

    CyberCard(
        borderColor = if (expanded) accent.copy(alpha = 0.5f) else CyberBorder,
        containerColor = CyberSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { expanded = !expanded }
                .testTag("module_header_${module.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = moduleIcon(module.category),
                    contentDescription = module.category.label,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MÓDULO ${module.number} · ${module.category.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$completedInModule/${module.lessons.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allDone) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer módulo" else "Expandir módulo",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                module.lessons.forEachIndexed { idx, lesson ->
                    val isCompleted = lesson.id in completedLessonIds
                    val isUnlocked = idx == 0 ||
                        module.lessons[idx - 1].id in completedLessonIds ||
                        isCompleted
                    LessonRowItem(
                        lesson = lesson,
                        isCompleted = isCompleted,
                        isUnlocked = isUnlocked,
                        isLabValidated = lesson.id in validatedLabLessonIds,
                        isQuizPassed = lesson.id in passedQuizLessonIds,
                        onClick = { onLessonClick(lesson.id) }
                    )
                }
                if (simulatorButton != null) {
                    OutlinedButton(
                        onClick = simulatorButton.second,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("module_sim_btn_${module.id}"),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(simulatorButton.first, color = CyberCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonRowItem(
    lesson: CourseLesson,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isLabValidated: Boolean,
    isQuizPassed: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("lesson_item_${lesson.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (isUnlocked) CyberSurfaceElevated else CyberSurface,
        border = BorderStroke(
            1.dp,
            when {
                isCompleted -> CyberGreen.copy(alpha = 0.45f)
                isUnlocked -> CyberBorder
                else -> CyberBorder.copy(alpha = 0.45f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when {
                    isCompleted -> Icons.Default.CheckCircle
                    isUnlocked -> Icons.Default.RadioButtonUnchecked
                    else -> Icons.Default.Lock
                },
                contentDescription = when {
                    isCompleted -> "Lección completada"
                    isUnlocked -> "Lección disponible"
                    else -> "Lección bloqueada"
                },
                tint = when {
                    isCompleted -> CyberGreen
                    isUnlocked -> CyberCyan
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${lesson.order}. ${lesson.title}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                val subtitle = when {
                    isCompleted -> "${lesson.durationMinutes} min · Lab ✓ · Examen 4/5 ✓ · +150 XP"
                    isUnlocked -> "${lesson.durationMinutes} min · Lab ${if (isLabValidated) "✓" else "○"} · Examen ${if (isQuizPassed) "✓" else "○"}"
                    else -> "Bloqueada · Completa la clase anterior (Lab + 4/5)"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCompleted) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isUnlocked) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun moduleIcon(category: ModuleCategory): ImageVector = when (category) {
    ModuleCategory.NETWORKING -> Icons.Default.Lan
    ModuleCategory.PYTHON -> Icons.Default.Code
    ModuleCategory.AUDIT -> Icons.Default.Security
    ModuleCategory.DEFENSE -> Icons.Default.Shield
    ModuleCategory.PHISHING -> Icons.Default.Phishing
    ModuleCategory.WEB_SECURITY -> Icons.Default.BugReport
    ModuleCategory.FORENSICS -> Icons.Default.ImageSearch
    ModuleCategory.BLUE_TEAM -> Icons.Default.Terminal
}
