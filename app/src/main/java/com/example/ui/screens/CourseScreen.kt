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
    onOpenProfileSettings: () -> Unit,
    onDismissUpdateBanner: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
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

            // 1. Simple Progress Header ("Tu ruta de aprendizaje")
            item(key = "learning_path_header") {
                LearningPathProgressHeader(
                    uiState = uiState,
                    nextLessonTitle = nextLesson.title,
                    onContinueClick = {
                        if (!uiState.levelZeroCompleted && uiState.completedLessonsCount == 0) {
                            onOpenLevelZero()
                        } else {
                            onOpenLesson(nextLesson.id)
                        }
                    },
                    onOpenProfileSettings = onOpenProfileSettings
                )
            }

            // 2. Sequential Guided Steps Timeline (Paso 1 -> Paso 2 -> Módulos -> Examen Final)
            item(key = "guided_steps_section") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ruta de Aprendizaje Paso a Paso",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                    }

                    // Paso 1: Nivel 0 con Analogías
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

                    // Paso 2: Hacking Ético y Pentesting
                    val step2Done = pentestTotal > 0 && pentestSolved >= pentestTotal
                    TimelineStepRow(
                        stepNumber = 2,
                        isCompleted = step2Done,
                        isActive = uiState.levelZeroCompleted && !step2Done,
                        showBottomConnector = true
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

                    // Paso 3: Encabezado de Módulos Teóricos Progresivos
                    TimelineStepRow(
                        stepNumber = 3,
                        isCompleted = uiState.allModulesCompleted,
                        isActive = uiState.levelZeroCompleted && !uiState.allModulesCompleted,
                        showBottomConnector = false
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PASO 3 · MÓDULOS PROGRESIVOS",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CyberCyan
                                    )
                                    Text(
                                        text = "Plan de Estudios (${uiState.modules.size} Módulos)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTextPrimary
                                    )
                                }
                                StatusBadge(
                                    text = "${uiState.completedLessonsCount}/${uiState.totalLessonsCount}",
                                    accentColor = CyberCyan,
                                    containerColor = CyberCyanContainer
                                )
                            }

                            uiState.modules.forEach { module ->
                                val simAction: Pair<String, () -> Unit>? = when (module.category) {
                                    ModuleCategory.PHISHING -> "Ir al Simulador Phishing" to onOpenPhishingSim
                                    ModuleCategory.WEB_SECURITY -> "Ir al Lab SQLi y XSS" to onOpenWebSecSim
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
                    }

                    // Paso 4: Examen Final y Diploma Digital
                    val examAccent = if (uiState.hasEarnedDiploma || uiState.allModulesCompleted) CyberGreen else CyberAmber
                    val examContainer = if (uiState.hasEarnedDiploma || uiState.allModulesCompleted) CyberGreenContainer else CyberAmberContainer
                    TimelineStepRow(
                        stepNumber = 4,
                        isCompleted = uiState.hasEarnedDiploma,
                        isActive = uiState.allModulesCompleted && !uiState.hasEarnedDiploma,
                        showBottomConnector = false
                    ) {
                        val examSubtitle = when {
                            uiState.hasEarnedDiploma -> "Diploma emitido · Folio ${uiState.certificateFolio} (${uiState.certificateScore}%)"
                            uiState.allModulesCompleted -> "¡Desbloqueado! Aprueba con ≥80% para generar tu diploma"
                            else -> "$completedModulesCount/${uiState.modules.size} módulos completados para desbloquear"
                        }
                        GuidedStepCard(
                            stepTag = "PASO 4 · CERTIFICACIÓN",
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

            // 3. Medallas de Logro (Sin textos cortados + Modal "Ver todas")
            item(key = "badges_section") {
                BadgesProgressSection(
                    badges = uiState.badges,
                    onViewAllClick = { showAllBadgesModal = true }
                )
            }

            // 4. Sección de Repaso (Glosario Rápido y Reto Diario SOC compactos al final)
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
    nextLessonTitle: String,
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
        borderColor = CyberGreen.copy(alpha = 0.45f),
        containerColor = CyberSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tu ruta de aprendizaje",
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
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Progreso del curso ($completedSteps/$totalSteps completados)",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            Text(
                text = percentText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = CyberGreen
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { overallProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = CyberGreen,
            trackColor = CyberBorder
        )

        Spacer(modifier = Modifier.height(16.dp))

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
                text = if (!uiState.levelZeroCompleted && uiState.completedLessonsCount == 0) {
                    "Empezar Paso 1 · Nivel 0"
                } else {
                    "Continuar lección"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (!uiState.levelZeroCompleted && uiState.completedLessonsCount == 0) {
                "Comienza con analogías simples antes de pasar a los módulos."
            } else {
                "Siguiente clase: $nextLessonTitle"
            },
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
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
}
