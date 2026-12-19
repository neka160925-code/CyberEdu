package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemoryWeakPointItem
import com.example.data.PedagogyEngine
import com.example.data.StudyStreakSummary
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
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpacedRepetitionScreen(
    savedWeakPoints: List<MemoryWeakPointItem>,
    streakSummary: StudyStreakSummary,
    sessionsCompleted: Int,
    onCardOutcome: (MemoryWeakPointItem, Boolean) -> Unit,
    onSessionFinished: (reviewedCount: Int, rememberedCount: Int) -> Unit,
    onBack: () -> Unit
) {
    var sessionSeed by remember { mutableIntStateOf(0) }
    val deck = remember(sessionSeed) {
        PedagogyEngine.buildTwoMinuteReviewDeck(savedWeakPoints, maxCards = 6)
    }
    var currentIndex by remember(sessionSeed) { mutableIntStateOf(0) }
    var isAnswerRevealed by remember(sessionSeed) { mutableStateOf(false) }
    var rememberedCount by remember(sessionSeed) { mutableIntStateOf(0) }
    var reviewedCount by remember(sessionSeed) { mutableIntStateOf(0) }
    var secondsLeft by remember(sessionSeed) { mutableIntStateOf(120) }
    var sessionDone by remember(sessionSeed) { mutableStateOf(false) }
    var rewardSubmitted by remember(sessionSeed) { mutableStateOf(false) }

    LaunchedEffect(sessionSeed, sessionDone) {
        if (sessionDone) return@LaunchedEffect
        while (secondsLeft > 0 && !sessionDone) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft <= 0 && !sessionDone) {
            sessionDone = true
        }
    }

    LaunchedEffect(sessionDone) {
        if (sessionDone && !rewardSubmitted) {
            rewardSubmitted = true
            onSessionFinished(reviewedCount, rememberedCount)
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
                            text = "🔁 Repaso Diario (2 min)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "Entrenamiento de memoria espaciada",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("spaced_repetition_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = CyberTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBackground
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header status strip: Timer + Card progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val mins = secondsLeft / 60
                    val secs = secondsLeft % 60
                    val timeLabel = String.format("%d:%02d", mins, secs)
                    val timerColor = if (secondsLeft <= 20) CyberRed else CyberCyan
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (secondsLeft <= 20) CyberRedContainer else CyberCyanContainer,
                        border = BorderStroke(1.dp, timerColor.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Tiempo restante",
                                tint = timerColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = timerColor
                            )
                        }
                    }

                    Text(
                        text = if (sessionDone) {
                            "Ronda completada"
                        } else {
                            "Tarjeta ${(currentIndex + 1).coerceAtMost(deck.size)} de ${deck.size}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberTextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        if (deck.isEmpty()) 1f
                        else if (sessionDone) 1f
                        else (currentIndex.toFloat() / deck.size.toFloat()).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = CyberGreen,
                    trackColor = CyberSurfaceElevated
                )

                if (sessionDone || deck.isEmpty()) {
                    // Completion summary card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberSurface),
                        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Entrenamiento completado",
                                tint = CyberGreen,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "¡Memoria entrenada!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "Recordaste $rememberedCount de $reviewedCount tarjetas en esta sesión. Los temas difíciles volverán pronto y los dominados se espaciarán automáticamente.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberTextSecondary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = CyberGreenContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (reviewedCount > 0) "+40 XP" else "0 XP",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberGreen
                                        )
                                        Text(
                                            text = "Recompensa",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberTextSecondary
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = CyberAmberContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = CyberAmber,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${streakSummary.currentStreakDays.coerceAtLeast(1)} d",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberAmber
                                            )
                                        }
                                        Text(
                                            text = "Racha activa",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberTextSecondary
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Sesiones de 2 min completadas: ${sessionsCompleted + if (reviewedCount > 0) 1 else 0}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberTextSecondary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { sessionSeed += 1 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("spaced_repetition_new_round_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCyan,
                                    contentColor = CyberBackground
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Replay,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Hacer otra ronda de 2 min", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("spaced_repetition_done_home_button"),
                                border = BorderStroke(1.dp, CyberBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Volver a Inicio", color = CyberTextPrimary)
                            }
                        }
                    }
                } else {
                    val card = deck[currentIndex]

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberSurface),
                        border = BorderStroke(
                            1.dp,
                            if (card.isUserMistake) CyberAmber.copy(alpha = 0.65f)
                            else CyberCyan.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (card.isUserMistake) CyberAmberContainer else CyberCyanContainer
                                ) {
                                    Text(
                                        text = if (card.isUserMistake) {
                                            "Error previo (${card.mistakeCount}x) · ${card.category}"
                                        } else {
                                            "Refuerzo clave · ${card.category}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (card.isUserMistake) CyberAmber else CyberCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                // 3 mastery dots
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    repeat(3) { dot ->
                                        val filled = dot < card.masteryStreak
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (filled) CyberGreen else CyberBorder
                                                )
                                        )
                                    }
                                }
                            }

                            Text(
                                text = card.topic,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CyberSurfaceElevated,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = card.promptQuestion,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = CyberTextPrimary,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }

                            AnimatedVisibility(visible = isAnswerRevealed) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CyberGreenContainer.copy(alpha = 0.65f),
                                        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "RESPUESTA CLAVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberGreen,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = card.expectedAnswer,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.SemiBold,
                                                color = CyberTextPrimary
                                            )
                                        }
                                    }

                                    Text(
                                        text = card.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            if (!isAnswerRevealed) {
                                Button(
                                    onClick = { isAnswerRevealed = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("flashcard_reveal_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberCyan,
                                        contentColor = CyberBackground
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Mostrar Respuesta", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            onCardOutcome(card, false)
                                            reviewedCount += 1
                                            isAnswerRevealed = false
                                            if (currentIndex + 1 >= deck.size) {
                                                sessionDone = true
                                            } else {
                                                currentIndex += 1
                                            }
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("flashcard_repeat_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = CyberAmberContainer.copy(alpha = 0.45f),
                                            contentColor = CyberAmber
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = "Repasar pronto",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            onCardOutcome(card, true)
                                            reviewedCount += 1
                                            rememberedCount += 1
                                            isAnswerRevealed = false
                                            if (currentIndex + 1 >= deck.size) {
                                                sessionDone = true
                                            } else {
                                                currentIndex += 1
                                            }
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("flashcard_remembered_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyberGreen,
                                            contentColor = CyberBackground
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = "Lo recordé ✓",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Info footer explaining automatic capture
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💡 Cada vez que cometes un error en Terminal Linux, Python, Active Directory/MITRE o pides pista al Tutor IA, ese tema se guarda aquí automáticamente hasta que lo aciertes 3 veces.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
