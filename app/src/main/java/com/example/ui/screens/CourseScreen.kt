package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppUpdateCheckState
import com.example.data.CommandAnatomyEngine
import com.example.data.NextRecommendedStep
import com.example.data.ProgressiveLevelInfo
import com.example.data.RecommendedDestination
import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.CyberBadge
import com.example.model.ModuleCategory
import com.example.ui.components.CyberCard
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
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.viewmodel.CyberLabUiState
import kotlin.math.roundToInt

@Composable
fun CourseScreen(
    uiState: CyberLabUiState,
    onOpenLesson: (String) -> Unit,
    onOpenPhishingSim: () -> Unit,
    onOpenWebSecSim: () -> Unit,
    onOpenMetadataSim: () -> Unit,
    onOpenFinalExam: () -> Unit,
    onOpenLevelZero: () -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenPentestSandbox: () -> Unit,
    onOpenRealAuditLab: () -> Unit,
    onOpenPythonWorkshop: () -> Unit,
    onOpenCtfArena: () -> Unit,
    onOpenRedTeamOps: () -> Unit,
    onOpenApkAnalysisLab: () -> Unit,
    onToggleFreeExploration: (Boolean) -> Unit,
    onOpenProfileSettings: () -> Unit,
    onDismissUpdateBanner: () -> Unit,
    onOpenSpacedRepetition: () -> Unit = {},
    onOpenRedTeamLogbook: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAllBadgesModal by rememberSaveable { mutableStateOf(false) }

    val nextLesson = uiState.modules.flatMap { mod ->
        mod.lessons.filterIndexed { idx, lesson ->
            val unlocked = idx == 0 ||
                mod.lessons[idx - 1].id in uiState.completedLessonIds ||
                lesson.id in uiState.completedLessonIds
            unlocked && lesson.id !in uiState.completedLessonIds
        }
    }.firstOrNull() ?: uiState.modules.first().lessons.first()

    val pentestTotal = uiState.pentestMachines.size + uiState.pentestCryptoAudits.size
    val pentestSolved = uiState.pentestSolvedIds.size
    val completedModulesCount = uiState.modules.count { mod ->
        mod.lessons.all { it.id in uiState.completedLessonIds }
    }

    val nextStep = CommandAnatomyEngine.computeNextRecommendedStep(
        modules = uiState.modules,
        completedLessonIds = uiState.completedLessonIds,
        levelZeroCompleted = uiState.levelZeroCompleted,
        pentestSolvedCount = pentestSolved,
        realServerSolvedCount = uiState.realAuditLab.solvedLocalServerIds.size,
        homeAuditChecklistCount = uiState.homeAuditChecklistIds.size,
        redTeamPythonLabsCount = uiState.redTeamPythonLabIds.size,
        hasEarnedDiploma = uiState.hasEarnedDiploma
    )

    val progressiveLevels = CommandAnatomyEngine.computeProgressiveLevels(
        freeExplorationMode = uiState.freeExplorationMode,
        levelZeroCompleted = uiState.levelZeroCompleted,
        completedLessonsCount = uiState.completedLessonsCount,
        pentestSolvedCount = pentestSolved,
        solvedCtfCount = uiState.solvedCtfIds.size,
        level1Progress = uiState.level1Progress,
        level2Progress = uiState.level2Progress,
        level3Progress = uiState.level3Progress,
        level4Progress = uiState.level4Progress
    )

    fun launchRecommendedStep(step: NextRecommendedStep) {
        when (step.destination) {
            RecommendedDestination.LEVEL_ZERO -> onOpenLevelZero()
            RecommendedDestination.LESSON -> onOpenLesson(step.lessonId ?: nextLesson.id)
            RecommendedDestination.PENTEST_SANDBOX -> onOpenPentestSandbox()
            RecommendedDestination.REAL_AUDIT_LAB -> onOpenRealAuditLab()
            RecommendedDestination.PYTHON_WORKSHOP -> onOpenPythonWorkshop()
            RecommendedDestination.CTF_ARENA -> onOpenCtfArena()
            RecommendedDestination.RED_TEAM_OPS -> onOpenRedTeamOps()
            RecommendedDestination.FINAL_EXAM -> onOpenFinalExam()
        }
    }

    if (showAllBadgesModal) {
        AllBadgesModalDialog(
            badges = uiState.badges,
            onDismiss = { showAllBadgesModal = false }
        )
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
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Optional GitHub release update banner
            val updateAvailable = uiState.updateCheckState as? AppUpdateCheckState.UpdateAvailable
            if (updateAvailable != null && !uiState.updateBannerDismissed) {
                item(key = "update_banner") {
                    UpdateNotificationBanner(
                        tagName = updateAvailable.release.tagName,
                        onOpenSettings = onOpenProfileSettings,
                        onDismiss = onDismissUpdateBanner
                    )
                }
            }

            // 1. Hero Card: "▶️ Continuar Mi Camino" + Progress Header
            item(key = "learning_path_header") {
                LearningPathProgressHeader(
                    uiState = uiState,
                    nextStep = nextStep,
                    onContinueClick = { launchRecommendedStep(nextStep) },
                    onOpenProfileSettings = onOpenProfileSettings
                )
            }

            // 1b. Daily 2-min Spaced Repetition + Red Team Write-up Logbook Hub
            item(key = "pedagogy_daily_tools") {
                DailyPedagogyHubSection(
                    uiState = uiState,
                    onOpenSpacedRepetition = onOpenSpacedRepetition,
                    onOpenRedTeamLogbook = onOpenRedTeamLogbook
                )
            }

            // 2. Discreet Progressive / Free Exploration Toggle
            item(key = "free_exploration_toggle") {
                FreeExplorationToggleBar(
                    enabled = uiState.freeExplorationMode,
                    onToggle = onToggleFreeExploration,
                    testTag = "course_free_exploration_switch"
                )
            }

            // 3. Sequential 4-Level Progressive Path (Niveles 1 a 4)
            item(key = "guided_steps_section") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Ruta Progresiva en 4 Niveles",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )

                    // NIVEL 1: Fundamentos desde Cero (Siempre desbloqueado)
                    val level1 = progressiveLevels[0]
                    ProgressiveLevelSection(
                        levelInfo = level1,
                        accent = CyberCyan,
                        accentContainer = CyberCyanContainer,
                        onEnableFreeMode = { onToggleFreeExploration(true) }
                    ) {
                        TimelineStepRow(
                            stepNumber = 1,
                            isCompleted = uiState.levelZeroCompleted,
                            isActive = !uiState.levelZeroCompleted,
                            showBottomConnector = true
                        ) {
                            GuidedStepCard(
                                stepTag = "PASO 1 · FUNDAMENTOS",
                                title = "Empieza Aquí · Nivel 0 con Analogías",
                                description = "Bases de redes y seguridad con ejemplos cotidianos.",
                                statusText = if (uiState.levelZeroCompleted) "Completado ✓" else "Recomendado iniciar aquí",
                                icon = Icons.Default.Lightbulb,
                                accent = if (uiState.levelZeroCompleted) CyberGreen else CyberCyan,
                                accentContainer = if (uiState.levelZeroCompleted) CyberGreenContainer else CyberCyanContainer,
                                testTag = "open_level_zero_card",
                                onClick = onOpenLevelZero
                            )
                        }

                        uiState.modules.filter { it.number in 1..2 }.forEach { module ->
                            ModuleAccordionCard(
                                module = module,
                                completedLessonIds = uiState.completedLessonIds,
                                validatedLabLessonIds = uiState.validatedLabLessonIds,
                                passedQuizLessonIds = uiState.passedQuizLessonIds,
                                initiallyExpanded = module.lessons.any { it.id == nextLesson.id },
                                simulatorButton = null,
                                onLessonClick = onOpenLesson
                            )
                        }
                    }

                    // NIVEL 2: Pentesting Web y Auditoría Real
                    val level2 = progressiveLevels[1]
                    ProgressiveLevelSection(
                        levelInfo = level2,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        onEnableFreeMode = { onToggleFreeExploration(true) }
                    ) {
                        val step2Done = pentestTotal > 0 && pentestSolved >= pentestTotal
                        TimelineStepRow(
                            stepNumber = 2,
                            isCompleted = step2Done,
                            isActive = uiState.levelZeroCompleted && !step2Done,
                            showBottomConnector = false
                        ) {
                            GuidedStepCard(
                                stepTag = "PASO 2 · METODOLOGÍA ÉTICA",
                                title = "Hacking Ético y Pentesting",
                                description = "Fases de auditoría en entornos seguros.",
                                statusText = "$pentestSolved/$pentestTotal objetivos completados",
                                icon = Icons.Default.GppGood,
                                accent = CyberGreen,
                                accentContainer = CyberGreenContainer,
                                testTag = "open_pentest_sandbox_card",
                                onClick = onOpenPentestSandbox
                            )
                        }

                        GuidedStepCard(
                            stepTag = "PRÁCTICA REAL · WI-FI Y BLANCO 8085",
                            title = "Laboratorio Real y Auditor de Router",
                            description = "Audita tu puerta de enlace Wi-Fi y practica contra 127.0.0.1:8085.",
                            statusText = "${uiState.realAuditLab.solvedLocalServerIds.size}/4 retos · Checklist ${uiState.homeAuditChecklistIds.size}/5",
                            icon = Icons.Default.Lan,
                            accent = CyberCyan,
                            accentContainer = CyberCyanContainer,
                            testTag = "course_open_real_audit_card",
                            onClick = onOpenRealAuditLab
                        )

                        uiState.modules.filter { it.number in 3..6 || it.number == 10 }.forEach { module ->
                            val simAction: Pair<String, () -> Unit>? = when (module.category) {
                                ModuleCategory.PHISHING -> "Ir al Simulador Phishing" to onOpenPhishingSim
                                ModuleCategory.WEB_SECURITY,
                                ModuleCategory.WEB_OWASP_AUDIT -> "Ir al Lab SQLi y XSS" to onOpenWebSecSim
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

                    // NIVEL 3: Python Red Team y Forense
                    val level3 = progressiveLevels[2]
                    ProgressiveLevelSection(
                        levelInfo = level3,
                        accent = CyberAmber,
                        accentContainer = CyberAmberContainer,
                        onEnableFreeMode = { onToggleFreeExploration(true) }
                    ) {
                        GuidedStepCard(
                            stepTag = "TALLER PYTHON · SKULPT OFFLINE",
                            title = "Taller Python Red Team",
                            description = "Programa scripts éticos de análisis, hashes y escaneo sin internet.",
                            statusText = "${uiState.redTeamPythonLabIds.size}/4 talleres completados",
                            icon = Icons.Default.Code,
                            accent = CyberGreen,
                            accentContainer = CyberGreenContainer,
                            testTag = "course_open_python_workshop_card",
                            onClick = onOpenPythonWorkshop
                        )

                        GuidedStepCard(
                            stepTag = "ARENA CTF · CAPTURA LA BANDERA",
                            title = "Misiones CTF con Pistas Guiadas",
                            description = "Resuelve retos paso a paso y captura banderas FLAG{...}.",
                            statusText = "${uiState.solvedCtfIds.size}/${uiState.ctfChallenges.size} banderas capturadas",
                            icon = Icons.Default.Terminal,
                            accent = CyberAmber,
                            accentContainer = CyberAmberContainer,
                            testTag = "course_open_ctf_arena_card",
                            onClick = onOpenCtfArena
                        )

                        uiState.modules.filter { it.number in 7..8 }.forEach { module ->
                            val simAction: Pair<String, () -> Unit>? = when (module.category) {
                                ModuleCategory.FORENSICS -> "Ir al Inspector EXIF" to onOpenMetadataSim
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

                    // NIVEL 4: Seguridad Móvil OWASP, Operaciones Red Team y Certificación
                    val level4 = progressiveLevels[3]
                    ProgressiveLevelSection(
                        levelInfo = level4,
                        accent = CyberGreen,
                        accentContainer = CyberGreenContainer,
                        onEnableFreeMode = { onToggleFreeExploration(true) }
                    ) {
                        uiState.modules.filter { it.number == 9 }.forEach { module ->
                            ModuleAccordionCard(
                                module = module,
                                completedLessonIds = uiState.completedLessonIds,
                                validatedLabLessonIds = uiState.validatedLabLessonIds,
                                passedQuizLessonIds = uiState.passedQuizLessonIds,
                                initiallyExpanded = module.lessons.any { it.id == nextLesson.id },
                                simulatorButton = "Ir al Lab de Análisis de APK" to onOpenApkAnalysisLab,
                                onLessonClick = onOpenLesson
                            )
                        }

                        GuidedStepCard(
                            stepTag = "LAB MÓVIL · OWASP MOBILE",
                            title = "Laboratorio Simulado de Análisis de APK",
                            description = "Inspecciona AndroidManifest.xml y código vulnerable para detectar fugas.",
                            statusText = if ("sim:apk_audit" in uiState.awardedXpKeys) "Completado ✓ (+60 XP)" else "3 retos con parches seguros",
                            icon = Icons.Default.Shield,
                            accent = CyberAmber,
                            accentContainer = CyberAmberContainer,
                            testTag = "course_open_apk_lab_card",
                            onClick = onOpenApkAnalysisLab
                        )

                        GuidedStepCard(
                            stepTag = "OPERADOR RED TEAM · AVANZADO",
                            title = "Operaciones Red Team (AD · C2 · MITRE)",
                            description = "Rutas Active Directory, sigilo C2 y matriz MITRE ATT&CK.",
                            statusText = "AD ${uiState.adSolvedStepIds.size}/4 · MITRE ${uiState.mitreCompletedIds.size}/7",
                            icon = Icons.Default.Security,
                            accent = CyberCyan,
                            accentContainer = CyberCyanContainer,
                            testTag = "course_open_red_team_ops_card",
                            onClick = onOpenRedTeamOps
                        )

                        val examAccent = if (uiState.hasEarnedDiploma || uiState.allModulesCompleted) CyberGreen else CyberAmber
                        val examContainer = if (uiState.hasEarnedDiploma || uiState.allModulesCompleted) CyberGreenContainer else CyberAmberContainer
                        val examSubtitle = when {
                            uiState.hasEarnedDiploma -> "Diploma emitido · Folio ${uiState.certificateFolio} (${uiState.certificateScore}%)"
                            uiState.allModulesCompleted -> "¡Desbloqueado! Aprueba con ≥80% para generar tu diploma"
                            else -> "$completedModulesCount/${uiState.modules.size} módulos completados para certificar"
                        }
                        GuidedStepCard(
                            stepTag = "CERTIFICACIÓN · DIPLOMA DIGITAL",
                            title = "Examen Final y Diploma Digital",
                            description = "Evalúa lo aprendido y obtén tu diploma digital.",
                            statusText = examSubtitle,
                            icon = if (uiState.hasEarnedDiploma) Icons.Default.Verified
                            else if (uiState.allModulesCompleted) Icons.Default.School
                            else Icons.Default.Lock,
                            accent = examAccent,
                            accentContainer = examContainer,
                            testTag = "open_final_exam_card",
                            onClick = onOpenFinalExam
                        )
                    }
                }
            }

            // 4. Medallas de Logro (Sin textos cortados + Modal "Ver todas")
            item(key = "badges_section") {
                BadgesProgressSection(
                    badges = uiState.badges,
                    onViewAllClick = { showAllBadgesModal = true }
                )
            }

            // 5. Sección de Repaso (Glosario Rápido y Reto Diario SOC compactos al final)
            item(key = "review_section") {
                ReviewToolsSection(
                    analystTierTitle = uiState.analystRankProgress.currentTier.title,
                    dailyStreakCount = uiState.dailyStreakCount,
                    dailyBestScore = uiState.dailyBestScore,
                    onOpenGlossary = onOpenGlossary,
                    onOpenDailyChallenge = onOpenDailyChallenge
                )
            }
        }
    }
}

@Composable
private fun UpdateNotificationBanner(
    tagName: String,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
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
                    text = "Nueva versión $tagName disponible",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberGreen
                )
                Text(
                    text = "Revisa y actualiza desde Perfil y Ajustes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextPrimary,
                    maxLines = 2
                )
            }
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("banner_open_update_button"),
                border = BorderStroke(1.dp, CyberGreen)
            ) {
                Text("Ver", color = CyberGreen)
            }
            IconButton(
                onClick = onDismiss,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LearningPathProgressHeader(
    uiState: CyberLabUiState,
    nextStep: NextRecommendedStep,
    onContinueClick: () -> Unit,
    onOpenProfileSettings: () -> Unit
) {
    val rank = uiState.rankInfo
    val totalSteps = uiState.totalLessonsCount + 1 // +1 for Nivel 0
    val completedSteps = uiState.completedLessonsCount + if (uiState.levelZeroCompleted) 1 else 0
    val overallProgress = if (totalSteps == 0) 0f else (completedSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
    val percentText = "${(overallProgress * 100f).roundToInt()}%"
    val courseLevelLabel = when {
        completedSteps == 0 -> "Nivel 0 · Principiante"
        overallProgress < 0.25f -> "Nivel 1 · Principiante"
        overallProgress < 0.50f -> "Nivel 2 · Explorador de Red"
        overallProgress < 0.75f -> "Nivel 3 · Programador Ético"
        overallProgress < 0.95f -> "Nivel 4 · Defensor Digital"
        else -> "Nivel 5 · Auditor Ético"
    }

    CyberCard(
        borderColor = CyberGreen.copy(alpha = 0.55f),
        containerColor = CyberSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "▶ Continuar Mi Camino",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary,
                modifier = Modifier.weight(1f)
            )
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

        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusBadge(
                text = courseLevelLabel,
                accentColor = CyberGreen,
                containerColor = CyberGreenContainer
            )
            StatusBadge(
                text = "${rank.currentXp} XP",
                accentColor = CyberAmber,
                containerColor = CyberAmberContainer
            )
            val streak = uiState.studyStreakSummary
            StatusBadge(
                text = if (streak.currentStreakDays > 0) {
                    "🔥 Racha: ${streak.currentStreakDays} ${if (streak.currentStreakDays == 1) "día" else "días"}"
                } else {
                    "🔥 Racha: 0 días"
                },
                accentColor = CyberAmber,
                containerColor = CyberAmberContainer
            )
            StatusBadge(
                text = "$completedSteps/$totalSteps ($percentText)",
                accentColor = CyberCyan,
                containerColor = CyberCyanContainer
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Highlighted exact next step card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceElevated,
            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = nextStep.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberCyan
                )
                Text(
                    text = nextStep.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
                Text(
                    text = nextStep.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onContinueClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("continue_lesson_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberGreen,
                        contentColor = CyberBackground
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = nextStep.ctaLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { overallProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = CyberGreen,
            trackColor = CyberBorder
        )
    }
}

@Composable
private fun DailyPedagogyHubSection(
    uiState: CyberLabUiState,
    onOpenSpacedRepetition: () -> Unit,
    onOpenRedTeamLogbook: () -> Unit
) {
    val dueCount = uiState.dueMemoryItemsCount
    val reviewSubtitle = when {
        dueCount > 0 -> "$dueCount ${if (dueCount == 1) "tema por reforzar" else "temas por reforzar"} hoy"
        uiState.memoryWeakPoints.isNotEmpty() -> "Al día · Repasa 6 tarjetas clave"
        else -> "6 tarjetas interactivas listas"
    }
    val writeupsCount = uiState.redTeamWriteups.size
    val logbookSubtitle = when (writeupsCount) {
        0 -> "Anota tus hallazgos con tus palabras"
        1 -> "1 write-up guardado en DataStore"
        else -> "$writeupsCount write-ups guardados"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            onClick = onOpenSpacedRepetition,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("open_spaced_repetition_button"),
            shape = RoundedCornerShape(14.dp),
            color = CyberSurface,
            border = BorderStroke(
                1.dp,
                if (dueCount > 0) CyberAmber.copy(alpha = 0.7f) else CyberCyan.copy(alpha = 0.55f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "🔁 Repaso Diario (2 min)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (dueCount > 0) CyberAmber else CyberCyan
                    )
                    Text(
                        text = reviewSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Repaso Diario de 2 minutos",
                    tint = if (dueCount > 0) CyberAmber else CyberCyan
                )
            }
        }

        Surface(
            onClick = onOpenRedTeamLogbook,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("open_red_team_logbook_button"),
            shape = RoundedCornerShape(14.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "📓 Mi Bitácora Red Team",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberGreen
                    )
                    Text(
                        text = logbookSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Mi Bitácora Red Team",
                    tint = CyberGreen
                )
            }
        }
    }
}

@Composable
private fun ProgressiveLevelSection(
    levelInfo: ProgressiveLevelInfo,
    accent: Color,
    accentContainer: Color,
    onEnableFreeMode: () -> Unit,
    content: @Composable () -> Unit
) {
    val pct = (levelInfo.progress * 100f).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Level section header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = if (levelInfo.isUnlocked) CyberSurface else CyberSurfaceElevated.copy(alpha = 0.65f),
            border = BorderStroke(
                1.dp,
                if (levelInfo.isUnlocked) accent.copy(alpha = 0.55f) else CyberBorder
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "${levelInfo.shortTitle} · $pct%",
                        accentColor = if (levelInfo.isUnlocked) accent else CyberTextSecondary,
                        containerColor = if (levelInfo.isUnlocked) accentContainer else CyberSurface
                    )
                    if (!levelInfo.isUnlocked) {
                        StatusBadge(
                            text = "Progresivo",
                            accentColor = CyberAmber,
                            containerColor = CyberAmberContainer
                        )
                    }
                }
                Text(
                    text = levelInfo.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (levelInfo.isUnlocked) CyberTextPrimary else CyberTextSecondary
                )
                Text(
                    text = levelInfo.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                LinearProgressIndicator(
                    progress = { levelInfo.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (levelInfo.isUnlocked) accent else CyberBorder,
                    trackColor = CyberBorder.copy(alpha = 0.6f)
                )

                if (!levelInfo.isUnlocked) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Nivel bloqueado progresivamente",
                            tint = CyberAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = levelInfo.unlockHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedButton(
                        onClick = onEnableFreeMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("unlock_level_${levelInfo.level}_free_button"),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                    ) {
                        Text("Desbloquear vista libre ahora", color = CyberCyan)
                    }
                }
            }
        }

        if (levelInfo.isUnlocked) {
            content()
        }
    }
}

@Composable
private fun TimelineStepRow(
    stepNumber: Int,
    isCompleted: Boolean,
    isActive: Boolean,
    showBottomConnector: Boolean,
    content: @Composable () -> Unit
) {
    val circleColor = when {
        isCompleted -> CyberGreen
        isActive -> CyberCyan
        else -> CyberBorder
    }
    val circleBg = when {
        isCompleted -> CyberGreenContainer
        isActive -> CyberCyanContainer
        else -> CyberSurfaceElevated
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 12.dp, end = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(circleBg)
                    .border(1.5.dp, circleColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Paso $stepNumber completado",
                        tint = CyberGreen,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = "$stepNumber",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isActive) CyberCyan else CyberTextSecondary
                    )
                }
            }
            if (showBottomConnector) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .width(2.dp)
                        .height(52.dp)
                        .background(if (isCompleted) CyberGreen.copy(alpha = 0.5f) else CyberBorder)
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
private fun GuidedStepCard(
    stepTag: String,
    title: String,
    description: String,
    statusText: String,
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
        borderColor = accent.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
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
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = stepTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CyberTextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Abrir $title",
                tint = accent
            )
        }
    }
}

@Composable
private fun BadgesProgressSection(
    badges: List<CyberBadge>,
    onViewAllClick: () -> Unit
) {
    val unlockedCount = badges.count { it.unlocked }
    CyberCard(borderColor = CyberAmber.copy(alpha = 0.4f)) {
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
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = CyberAmber,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Medallas de Logro",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
            TextButton(
                onClick = onViewAllClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("view_all_badges_button")
            ) {
                Text(
                    text = "Ver todas $unlockedCount/${badges.size}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = CyberAmber
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            badges.forEach { badge ->
                BadgeChipCard(
                    badge = badge,
                    modifier = Modifier.widthIn(min = 216.dp, max = 236.dp)
                )
            }
        }
    }
}

@Composable
private fun BadgeChipCard(
    badge: CyberBadge,
    modifier: Modifier = Modifier
) {
    val accent = if (badge.unlocked) CyberGreen else CyberTextSecondary
    val border = if (badge.unlocked) CyberGreen.copy(alpha = 0.6f) else CyberBorder
    val bg = if (badge.unlocked) CyberGreenContainer.copy(alpha = 0.45f) else CyberSurfaceElevated

    Surface(
        modifier = modifier.testTag("badge_${badge.id}"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = if (badge.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                    contentDescription = if (badge.unlocked) "Medalla desbloqueada" else "Medalla bloqueada",
                    tint = accent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (badge.unlocked) CyberGreen else CyberTextPrimary
                )
            }
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
        }
    }
}

@Composable
private fun AllBadgesModalDialog(
    badges: List<CyberBadge>,
    onDismiss: () -> Unit
) {
    val unlockedCount = badges.count { it.unlocked }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 600.dp)
                .heightIn(max = 640.dp)
                .testTag("all_badges_modal"),
            shape = RoundedCornerShape(18.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = CyberAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Todas las Medallas",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "$unlockedCount de ${badges.size} desbloqueadas",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberAmber
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_all_badges_modal")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar medallas",
                            tint = CyberTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(badges, key = { it.id }) { badge ->
                        BadgeChipCard(
                            badge = badge,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewToolsSection(
    analystTierTitle: String,
    dailyStreakCount: Int,
    dailyBestScore: Int,
    onOpenGlossary: () -> Unit,
    onOpenDailyChallenge: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Repaso",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = CyberTextPrimary
        )

        CyberCard(
            modifier = Modifier
                .fillMaxWidth()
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
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "Diccionario con ejemplos cotidianos y consejos de defensa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir Glosario",
                    tint = CyberAmber
                )
            }
        }

        CyberCard(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenDailyChallenge)
                .testTag("open_daily_challenge_card"),
            borderColor = CyberAmber.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberAmberContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Reto Diario SOC",
                        tint = CyberAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reto Diario SOC (5 Preguntas)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "Rango: $analystTierTitle · Racha ${dailyStreakCount}d · Mejor $dailyBestScore/5",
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
        borderColor = if (expanded) accent.copy(alpha = 0.55f) else CyberBorder,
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = moduleIcon(module.category),
                    contentDescription = module.category.label,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MÓDULO ${module.number}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CyberTextPrimary
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$completedInModule/${module.lessons.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allDone) CyberGreen else CyberTextSecondary
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer módulo" else "Expandir módulo",
                    tint = CyberTextSecondary
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                module.lessons.forEachIndexed { idx, lesson ->
                    val isCompleted = lesson.id in completedLessonIds
                    val isUnlocked = idx == 0 ||
                        module.lessons[idx - 1].id in completedLessonIds ||
                        isCompleted
                    LessonRowItem(
                        moduleNumber = module.number,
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
    moduleNumber: Int,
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
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                    else -> CyberTextSecondary
                },
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$moduleNumber.${lesson.order} ${lesson.title}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = if (isUnlocked) CyberTextPrimary else CyberTextSecondary
                )
                val subtitle = when {
                    isCompleted -> "${lesson.durationMinutes} min · Completada · +150 XP"
                    isUnlocked -> "${lesson.durationMinutes} min · Lab ${if (isLabValidated) "✓" else "○"} · Quiz ${if (isQuizPassed) "✓" else "○"}"
                    else -> "Completa la lección anterior para desbloquear"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCompleted) CyberGreen else CyberTextSecondary,
                    maxLines = 2
                )
            }
            if (isUnlocked) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = CyberTextSecondary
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
    ModuleCategory.MOBILE_SECURITY -> Icons.Default.Shield
    ModuleCategory.WEB_OWASP_AUDIT -> Icons.Default.Language
}
