package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPasteGo
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CommandAnatomyEngine
import com.example.model.ActiveLessonLab
import com.example.model.PracticeTarget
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
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveLessonLabMissionBar(
    activeLab: ActiveLessonLab,
    onBackToLesson: () -> Unit,
    onRevealNextHint: () -> Unit,
    onInsertCommand: (String) -> Unit,
    onRunInTermux: (String) -> Unit,
    onDismiss: () -> Unit,
    isKeyboardOpen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hasPhases = activeLab.phases.isNotEmpty()
    val currentPhase = activeLab.currentPhase
    val accent = if (activeLab.isValidated) CyberGreen else CyberCyan
    val container = if (activeLab.isValidated) {
        CyberGreenContainer.copy(alpha = 0.6f)
    } else {
        CyberCyanContainer.copy(alpha = 0.45f)
    }

    var showChecklistDialog by remember(activeLab.lessonId, activeLab.isValidated) { mutableStateOf(false) }
    var hintStripExpanded by remember(activeLab.lessonId, activeLab.currentPhaseIndex, activeLab.revealedHintLevel) {
        mutableStateOf(activeLab.revealedHintLevel > 0)
    }
    var phaseGuideExpanded by rememberSaveable(activeLab.lessonId, activeLab.currentPhaseIndex) {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Compact single-row mission bar so the terminal output always retains maximum vertical space
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { showChecklistDialog = true }
                .testTag("active_lesson_lab_banner"),
            shape = RoundedCornerShape(12.dp),
            color = container,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.75f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (activeLab.isValidated) Icons.Default.CheckCircle else Icons.Default.Terminal,
                    contentDescription = if (activeLab.isValidated) "Práctica validada" else "Misión por pasos",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))

                if (hasPhases && !activeLab.isValidated && currentPhase != null) {
                    // Compact live step badge: Paso 1/3 -> 2/3 -> 3/3
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CyberBackground.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "Paso ${currentPhase.phaseNumber}/${activeLab.totalPhases}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CyberCyan,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = currentPhase.title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CyberTextPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    // 2-tier progressive hint trigger directly on the compact bar
                    val hintLabel = when (activeLab.revealedHintLevel) {
                        0 -> "Pista 1/2"
                        1 -> "Pista 2/2"
                        else -> "Pasos"
                    }
                    TextButton(
                        onClick = {
                            if (activeLab.revealedHintLevel < 2) {
                                onRevealNextHint()
                                hintStripExpanded = true
                            } else {
                                showChecklistDialog = true
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("lab_progressive_hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Revelar pista escalonada",
                            tint = CyberAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = hintLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CyberAmber,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                } else {
                    Text(
                        text = if (activeLab.isValidated) {
                            "PRÁCTICA VALIDADA · +${activeLab.bonusXpReward} XP"
                        } else {
                            "MISIÓN · ${activeLab.lessonTitle}"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = if (activeLab.isValidated) onBackToLesson else ({ showChecklistDialog = true }),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("back_to_active_lesson_button")
                    ) {
                        Text(
                            text = if (activeLab.isValidated) {
                                if (activeLab.isDynamicAiCtf) "Laboratorios" else "Ir a clase"
                            } else {
                                "Ver reto"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_active_lesson_lab_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar objetivo de clase",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Ultra-compact live phase strip showing step dots (1 -> 2 -> 3) and revealed hint / feedback
        if (hasPhases && !activeLab.isValidated && currentPhase != null) {
            val activeHintText = when (activeLab.revealedHintLevel) {
                1 -> "Pista 1/2: ${currentPhase.hintLevel1}"
                2 -> "Pista 2/2: ${currentPhase.hintLevel2}"
                else -> null
            }
            val bannerMessage = if (hintStripExpanded && activeHintText != null) {
                activeHintText
            } else {
                activeLab.lastPhaseFeedback
            }

            AnimatedVisibility(visible = bannerMessage != null) {
                bannerMessage?.let { msg ->
                    val isHint = hintStripExpanded && activeHintText != null
                    val stripAccent = if (isHint) CyberAmber else CyberGreen
                    val stripBg = if (isHint) CyberAmberContainer.copy(alpha = 0.45f) else CyberGreenContainer.copy(alpha = 0.35f)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showChecklistDialog = true }
                            .testTag("lab_live_hint_strip"),
                        shape = RoundedCornerShape(10.dp),
                        color = stripBg,
                        border = BorderStroke(1.dp, stripAccent.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp
                                ),
                                color = CyberTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ver lista",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = stripAccent,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Collapsible Phase Explanatory Guide: "📖 Cómo resolver este paso"
        val guideCommand = currentPhase?.referenceCommand?.takeIf { it.isNotBlank() }
            ?: activeLab.expectedCommand.takeIf { it.isNotBlank() }
        if (!activeLab.isValidated &&
            activeLab.targetTab == PracticeTarget.TERMINAL &&
            guideCommand != null &&
            !isKeyboardOpen
        ) {
            val stepLabel = if (hasPhases && currentPhase != null) {
                "Paso ${currentPhase.phaseNumber}/${activeLab.totalPhases}"
            } else {
                "Práctica"
            }
            val plainObjective = currentPhase?.objective ?: activeLab.objective
            val toolToken = remember(guideCommand) {
                CommandAnatomyEngine.parseCommandAnatomy(guideCommand).firstOrNull()
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phase_how_to_solve_card"),
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (phaseGuideExpanded) CyberGreen.copy(alpha = 0.65f) else CyberBorder
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { phaseGuideExpanded = !phaseGuideExpanded }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("phase_how_to_solve_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Cómo resolver este paso",
                                tint = CyberGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "📖 Cómo resolver este paso ($stepLabel)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = CyberGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (phaseGuideExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (phaseGuideExpanded) "Ocultar guía del paso" else "Mostrar guía del paso",
                            tint = CyberGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(visible = phaseGuideExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Plain-language explanation of action & tool
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = CyberSurfaceElevated,
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "¿Qué debes hacer ahora?",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CyberCyan
                                    )
                                    Text(
                                        text = plainObjective,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        ),
                                        color = CyberTextPrimary
                                    )
                                    if (toolToken != null) {
                                        Text(
                                            text = "Herramienta: ${toolToken.token} — ${toolToken.explanation}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp
                                            ),
                                            color = CyberAmber
                                        )
                                    }
                                }
                            }

                            // Example command anatomy breakdown
                            CommandAnatomyBreakdown(
                                command = guideCommand,
                                headerLabel = "Anatomía del comando ejemplo ($stepLabel)"
                            )

                            // One-tap button to place example command into the console input
                            Button(
                                onClick = {
                                    onInsertCommand(guideCommand)
                                    phaseGuideExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGreen,
                                    contentColor = Color(0xFF062112)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("phase_guide_insert_cmd_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPasteGo,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "📋 Poner comando en consola",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChecklistDialog) {
        ActiveLessonLabChecklistDialog(
            activeLab = activeLab,
            onDismiss = { showChecklistDialog = false },
            onRevealNextHint = {
                onRevealNextHint()
                hintStripExpanded = true
            },
            onInsertCommand = { cmd ->
                showChecklistDialog = false
                onInsertCommand(cmd)
            },
            onRunInTermux = { cmd ->
                showChecklistDialog = false
                onRunInTermux(cmd)
            },
            onBackToLesson = {
                showChecklistDialog = false
                onBackToLesson()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveLessonLabChecklistDialog(
    activeLab: ActiveLessonLab,
    onDismiss: () -> Unit,
    onRevealNextHint: () -> Unit,
    onInsertCommand: (String) -> Unit,
    onRunInTermux: (String) -> Unit,
    onBackToLesson: () -> Unit
) {
    val accent = if (activeLab.isValidated) CyberGreen else CyberCyan
    val hasPhases = activeLab.phases.isNotEmpty()
    val currentPhase = activeLab.currentPhase

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(18.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (activeLab.isValidated) Icons.Default.CheckCircle else Icons.Default.Terminal,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (activeLab.isValidated) {
                                "PRÁCTICA VALIDADA · +${activeLab.bonusXpReward} XP"
                            } else if (hasPhases) {
                                "CHECKLIST EN VIVO (${activeLab.completedPhasesCount}/${activeLab.totalPhases})"
                            } else {
                                "MISIÓN DE CLASE"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar detalle de misión",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = activeLab.lessonTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )

                Text(
                    text = if (activeLab.isValidated) activeLab.validationRule.successMessage else activeLab.objective,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (activeLab.isValidated) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (activeLab.isValidated && activeLab.completionFlag.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberGreenContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = "Bandera completada",
                                tint = CyberGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = activeLab.completionFlag,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberGreen
                            )
                        }
                    }
                }

                if (hasPhases) {
                    // Visual progress chain: Paso 1/3 -> 2/3 -> 3/3
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeLab.phases.forEachIndexed { idx, phase ->
                            val isDone = phase.id in activeLab.completedPhaseIds
                            val isActive = !activeLab.isValidated && idx == activeLab.currentPhaseIndex
                            val chipAccent = when {
                                isDone -> CyberGreen
                                isActive -> CyberCyan
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when {
                                    isDone -> CyberGreenContainer.copy(alpha = 0.45f)
                                    isActive -> CyberCyanContainer.copy(alpha = 0.45f)
                                    else -> CyberSurfaceElevated
                                },
                                border = BorderStroke(1.dp, chipAccent.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "${if (isDone) "✓ " else ""}${phase.phaseNumber}/${activeLab.totalPhases} ${phase.role.shortLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = chipAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Detailed vertical checklist
                    activeLab.phases.forEachIndexed { idx, phase ->
                        val isDone = phase.id in activeLab.completedPhaseIds
                        val isActive = !activeLab.isValidated && idx == activeLab.currentPhaseIndex
                        val cardBorder = when {
                            isDone -> CyberGreen.copy(alpha = 0.6f)
                            isActive -> CyberCyan.copy(alpha = 0.85f)
                            else -> CyberBorder
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isActive) CyberSurfaceElevated else CyberBackground.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isDone -> CyberGreenContainer
                                                    isActive -> CyberCyanContainer
                                                    else -> CyberSurface
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when {
                                            isDone -> Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = "Paso completado",
                                                tint = CyberGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            isActive -> Text(
                                                text = "${phase.phaseNumber}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = CyberCyan
                                            )
                                            else -> Icon(
                                                Icons.Default.Lock,
                                                contentDescription = "Paso bloqueado",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Paso ${phase.phaseNumber}/${activeLab.totalPhases} · ${phase.role.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDone) CyberGreen else if (isActive) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (isDone || isActive) phase.title else "Se desbloquea al completar el paso anterior",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isDone || isActive) CyberTextPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (isDone) {
                                    Text(
                                        text = "Hallazgo: ${phase.clueRevealed}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberGreen
                                    )
                                } else if (isActive) {
                                    Text(
                                        text = phase.objective,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    // Progressive 2-Tier Hints inside active phase
                                    if (activeLab.revealedHintLevel >= 1) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = CyberAmberContainer.copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Pista 1/2 (Enfoque): ${phase.hintLevel1}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CyberTextPrimary,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                    if (activeLab.revealedHintLevel >= 2) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = CyberCyanContainer.copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Pista 2/2 (Sintaxis): ${phase.hintLevel2}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CyberTextPrimary,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                        CommandAnatomyBreakdown(
                                            command = phase.referenceCommand,
                                            headerLabel = "Anatomía del comando (Paso ${phase.phaseNumber})"
                                        )
                                    }

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (activeLab.revealedHintLevel < 2) {
                                            OutlinedButton(
                                                onClick = onRevealNextHint,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("dialog_reveal_hint_button"),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                                border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.75f))
                                            ) {
                                                Icon(
                                                    Icons.Default.Lightbulb,
                                                    contentDescription = null,
                                                    tint = CyberAmber,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (activeLab.revealedHintLevel == 0) "Revelar Pista 1/2" else "Revelar Pista 2/2",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                                                    color = CyberAmber,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                        if (activeLab.revealedHintLevel >= 2) {
                                            Button(
                                                onClick = { onInsertCommand(phase.referenceCommand) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("dialog_insert_phase_cmd_button"),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = CyberCyan,
                                                    contentColor = CyberBackground
                                                )
                                            ) {
                                                Icon(
                                                    Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Cargar en Consola",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (!activeLab.isValidated &&
                    activeLab.targetTab == PracticeTarget.TERMINAL &&
                    activeLab.expectedCommand.isNotBlank()
                ) {
                    CommandAnatomyBreakdown(
                        command = activeLab.expectedCommand,
                        headerLabel = "Anatomía del comando de esta misión"
                    )
                    RunInTermuxButton(
                        command = activeLab.expectedCommand,
                        onRunInTermux = onRunInTermux,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "active_lab_run_in_termux_button"
                    )
                }

                if (hasPhases && currentPhase != null && activeLab.revealedHintLevel >= 2 && !activeLab.isValidated) {
                    RunInTermuxButton(
                        command = currentPhase.referenceCommand,
                        onRunInTermux = onRunInTermux,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "active_lab_run_in_termux_button"
                    )
                }

                OutlinedButton(
                    onClick = onBackToLesson,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (activeLab.isDynamicAiCtf) {
                            "Volver a Laboratorios (Generar Otro Reto)"
                        } else if (activeLab.isValidated) {
                            "Volver a la Clase y Hacer Evaluación"
                        } else {
                            "Volver a la Clase"
                        },
                        color = accent,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
