package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnalystRankProgress
import com.example.data.DailyChallengeRepository
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalCodeBox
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
import com.example.viewmodel.CyberLabUiState
import kotlinx.coroutines.delay

private enum class DailyPhase {
    LOBBY,
    PLAYING,
    SUMMARY
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DailyChallengeScreen(
    uiState: CyberLabUiState,
    onBack: () -> Unit,
    onFinishRound: (correctCount: Int, speedBonusXp: Int) -> Unit,
    onAskMentor: (String) -> Unit
) {
    var phase by remember { mutableStateOf(DailyPhase.LOBBY) }
    var roundOffset by remember { mutableIntStateOf(uiState.dailyRoundsCompleted) }
    val questions = remember(roundOffset) {
        DailyChallengeRepository.getDailyQuestions(roundOffset = roundOffset)
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var remainingSeconds by remember { mutableIntStateOf(DailyChallengeRepository.SECONDS_PER_QUESTION) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var timedOut by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var speedBonusXp by remember { mutableIntStateOf(0) }

    val answered = selectedOption != null || timedOut

    LaunchedEffect(phase, currentIndex, answered) {
        if (phase == DailyPhase.PLAYING && !answered) {
            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds -= 1
            }
            if (selectedOption == null) {
                timedOut = true
            }
        }
    }

    fun startNewRound(nextOffset: Int) {
        roundOffset = nextOffset
        currentIndex = 0
        remainingSeconds = DailyChallengeRepository.SECONDS_PER_QUESTION
        selectedOption = null
        timedOut = false
        correctCount = 0
        speedBonusXp = 0
        phase = DailyPhase.PLAYING
    }

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Reto Diario SOC (5 Preguntas)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "Rango: ${uiState.analystRankProgress.currentTier.title} · ${uiState.xpPoints} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("daily_challenge_back")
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
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (phase) {
                    DailyPhase.LOBBY -> {
                        item {
                            AnalystRankLadderCard(progress = uiState.analystRankProgress)
                        }
                        item {
                            CyberCard(
                                borderColor = if (uiState.isDailyCompletedToday) CyberGreen.copy(alpha = 0.6f) else CyberCyan.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = "Reto diario cronometrado",
                                            tint = CyberAmber,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Entrenamiento Rápido SOC",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = CyberTextPrimary
                                        )
                                    }
                                    StatusBadge(
                                        text = if (uiState.isDailyCompletedToday) "Hoy listo" else "30s / pregunta",
                                        accentColor = if (uiState.isDailyCompletedToday) CyberGreen else CyberAmber,
                                        containerColor = if (uiState.isDailyCompletedToday) CyberGreenContainer else CyberAmberContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Resuelve 5 escenarios reales de análisis de logs, comandos Linux/red y defensa práctica contra reloj. Responder rápido otorga XP extra para ascender de Novato a Especialista.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CyberTextSecondary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DailyMetricPill(
                                        modifier = Modifier.weight(1f),
                                        label = "Racha",
                                        value = "${uiState.dailyStreakCount} días",
                                        accent = CyberAmber
                                    )
                                    DailyMetricPill(
                                        modifier = Modifier.weight(1f),
                                        label = "Mejor",
                                        value = "${uiState.dailyBestScore}/5",
                                        accent = CyberGreen
                                    )
                                    DailyMetricPill(
                                        modifier = Modifier.weight(1f),
                                        label = "Rondas",
                                        value = "${uiState.dailyRoundsCompleted}",
                                        accent = CyberCyan
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { startNewRound(uiState.dailyRoundsCompleted) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("start_daily_challenge_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberGreen,
                                        contentColor = CyberBackground
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Iniciar reto diario",
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (uiState.isDailyCompletedToday) "Jugar Ronda Extra de Práctica" else "Iniciar Reto Diario (5 Preguntas)",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    DailyPhase.PLAYING -> {
                        val q = questions[currentIndex]
                        val timerFraction = remainingSeconds.toFloat() / DailyChallengeRepository.SECONDS_PER_QUESTION.toFloat()
                        val timerColor = when {
                            remainingSeconds <= 8 -> CyberRed
                            remainingSeconds <= 15 -> CyberAmber
                            else -> CyberCyan
                        }

                        item {
                            CyberCard(borderColor = timerColor.copy(alpha = 0.65f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        text = "Pregunta ${currentIndex + 1}/${questions.size} · ${q.topic.label}",
                                        accentColor = CyberCyan,
                                        containerColor = CyberCyanContainer
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Timer,
                                            contentDescription = "Tiempo restante",
                                            tint = timerColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${remainingSeconds}s",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = timerColor
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { timerFraction.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = timerColor,
                                    trackColor = CyberSurfaceElevated
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = q.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyberTextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                TerminalCodeBox(
                                    title = "Evidencia SOC",
                                    code = q.codeSnippet
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = q.question,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = CyberTextPrimary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    q.options.forEachIndexed { idx, optionText ->
                                        val isCorrectOption = idx == q.correctIndex
                                        val isSelected = selectedOption == idx
                                        val borderColor = when {
                                            !answered -> CyberBorder
                                            isCorrectOption -> CyberGreen
                                            isSelected && !isCorrectOption -> CyberRed
                                            else -> CyberBorder.copy(alpha = 0.5f)
                                        }
                                        val bgColor = when {
                                            !answered -> CyberSurfaceElevated
                                            isCorrectOption -> CyberGreenContainer
                                            isSelected && !isCorrectOption -> CyberRedContainer
                                            else -> CyberSurface
                                        }

                                        Surface(
                                            onClick = {
                                                if (!answered) {
                                                    selectedOption = idx
                                                    if (idx == q.correctIndex) {
                                                        correctCount += 1
                                                        speedBonusXp += (remainingSeconds / 3).coerceAtLeast(1)
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("daily_option_$idx"),
                                            shape = RoundedCornerShape(12.dp),
                                            color = bgColor,
                                            border = BorderStroke(1.2.dp, borderColor)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${'A' + idx})",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (answered && isCorrectOption) CyberGreen else CyberCyan
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = optionText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = CyberTextPrimary
                                                )
                                            }
                                        }
                                    }
                                }

                                if (answered) {
                                    val isRight = selectedOption == q.correctIndex
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isRight) CyberGreenContainer else CyberRedContainer,
                                        border = BorderStroke(1.dp, if (isRight) CyberGreen else CyberRed)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (isRight) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                                    contentDescription = "Resultado",
                                                    tint = if (isRight) CyberGreen else CyberRed,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = when {
                                                        isRight -> "¡Respuesta correcta! (+${(remainingSeconds / 3).coerceAtLeast(1)} XP velocidad)"
                                                        timedOut -> "Se agotó el tiempo (30s)"
                                                        else -> "Respuesta incorrecta — revisa la explicación:"
                                                    },
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (isRight) CyberGreen else CyberRed
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = q.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CyberTextPrimary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                onAskMentor(
                                                    "Estoy practicando el Reto Diario SOC sobre '${q.title}'. Explícame de forma sencilla para principiantes y con enfoque defensivo por qué la respuesta correcta es '${q.options[q.correctIndex]}'."
                                                )
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("daily_ask_mentor_button"),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "Duda al Mentor",
                                                fontSize = 13.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                if (currentIndex + 1 < questions.size) {
                                                    currentIndex += 1
                                                    remainingSeconds = DailyChallengeRepository.SECONDS_PER_QUESTION
                                                    selectedOption = null
                                                    timedOut = false
                                                } else {
                                                    onFinishRound(correctCount, speedBonusXp)
                                                    phase = DailyPhase.SUMMARY
                                                }
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("daily_next_button"),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CyberGreen,
                                                contentColor = CyberBackground
                                            )
                                        ) {
                                            Text(
                                                text = if (currentIndex + 1 < questions.size) "Siguiente" else "Ver Resultados",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    DailyPhase.SUMMARY -> {
                        item {
                            val passed = correctCount >= 4
                            CyberCard(
                                borderColor = if (passed) CyberGreen else CyberAmber,
                                containerColor = if (passed) CyberGreenContainer.copy(alpha = 0.4f) else CyberSurface
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = "Resultados del reto diario",
                                        tint = if (passed) CyberGreen else CyberAmber,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (passed) "¡Excelente turno en el SOC!" else "Ronda completada",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = CyberTextPrimary
                                        )
                                        Text(
                                            text = "Resultado: $correctCount / ${questions.size} aciertos · Bono velocidad: +$speedBonusXp XP",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CyberCyan
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { phase = DailyPhase.LOBBY },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("daily_back_lobby_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "Ver Rangos",
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Button(
                                        onClick = { startNewRound(roundOffset + 1) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("daily_replay_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyberGreen,
                                            contentColor = CyberBackground
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = "Nueva ronda",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Otra Ronda",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            AnalystRankLadderCard(progress = uiState.analystRankProgress)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyMetricPill(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CyberSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CyberTextSecondary
            )
        }
    }
}

@Composable
private fun AnalystRankLadderCard(progress: AnalystRankProgress) {
    CyberCard(borderColor = CyberCyan.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = "Rango de analista",
                    tint = CyberGreen,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Escalafón de Analista SOC",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = "Actual: ${progress.currentTier.title} (${progress.currentXp} XP)",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGreen
                    )
                }
            }
            StatusBadge(
                text = "Nivel ${progress.currentTier.level}/5",
                accentColor = CyberCyan,
                containerColor = CyberCyanContainer
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress.progressToNext },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = CyberGreen,
            trackColor = CyberSurfaceElevated
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${progress.currentTier.tagline} · Meta siguiente rango: ${progress.currentTier.nextXp} XP",
            style = MaterialTheme.typography.labelSmall,
            color = CyberTextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            progress.allTiers.forEach { tier ->
                val reached = progress.currentXp >= tier.minXp
                val isCurrent = tier.level == progress.currentTier.level
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCurrent) CyberGreenContainer else CyberSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        when {
                            isCurrent -> CyberGreen
                            reached -> CyberCyan.copy(alpha = 0.45f)
                            else -> CyberBorder
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${tier.level}. ${tier.title}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (reached) CyberTextPrimary else CyberTextSecondary
                        )
                        Text(
                            text = "${tier.minXp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) CyberGreen else CyberTextSecondary
                        )
                    }
                }
            }
        }
    }
}
