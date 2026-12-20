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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CourseLesson
import com.example.model.PracticeTarget
import com.example.ui.components.BestPracticesBlockCard
import com.example.ui.components.CyberCard
import com.example.ui.components.LessonCommandAnatomyBlock
import com.example.ui.components.SimpleWordsBlockCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TouchableMiniGlossaryCard
import com.example.ui.components.VisualFlowThreeCardsBlock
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
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: CourseLesson,
    moduleTitle: String,
    isCompleted: Boolean,
    isLabValidated: Boolean,
    isQuizPassed: Boolean,
    hasNextLesson: Boolean,
    onBack: () -> Unit,
    onLaunchClassLab: (CourseLesson) -> Unit,
    onLaunchSimulator: (PracticeTarget) -> Unit,
    onQuizPassed: (String) -> Unit,
    onNextLesson: () -> Unit,
    onAskMentor: (String) -> Unit
) {
    val questionCount = lesson.quizzes.size
    val initialEncoded = rememberSaveable(lesson.id) {
        List(questionCount) { -1 }.joinToString(",")
    }
    var encodedAnswers by rememberSaveable(lesson.id) { mutableStateOf(initialEncoded) }
    val selectedAnswers = encodedAnswers.split(",").map { it.toIntOrNull() ?: -1 }.let { parsed ->
        if (parsed.size == questionCount) parsed else List(questionCount) { -1 }
    }

    val answeredCount = selectedAnswers.count { it != -1 }
    val correctCount = lesson.quizzes.indices.count { idx ->
        selectedAnswers[idx] == lesson.quizzes[idx].correctIndex
    }
    val allAnswered = answeredCount == questionCount && questionCount > 0
    val passedNow = allAnswered && correctCount >= 4

    LaunchedEffect(passedNow, lesson.id) {
        if (passedNow && !isQuizPassed) {
            onQuizPassed(lesson.id)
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
                            text = moduleTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onBackground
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
                    .widthIn(max = 780.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Status Badges & Completion Gate Summary
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                text = "${lesson.durationMinutes} min · Bootcamp",
                                accentColor = CyberCyan,
                                containerColor = CyberCyanContainer
                            )
                            StatusBadge(
                                text = if (isCompleted) "Clase Completada" else "En Progreso",
                                accentColor = if (isCompleted) CyberGreen else CyberAmber,
                                containerColor = if (isCompleted) CyberGreenContainer else CyberAmberContainer
                            )
                        }

                        CyberCard(
                            borderColor = if (isCompleted) CyberGreen.copy(alpha = 0.55f) else CyberBorder
                        ) {
                            Text(
                                text = "Requisitos para aprobar esta clase",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            MilestoneRow(
                                label = "1. Práctica obligatoria en Consola",
                                done = isLabValidated,
                                xpTag = "+50 XP"
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            MilestoneRow(
                                label = "2. Evaluación técnica (mínimo 4/5 aciertos)",
                                done = isQuizPassed || passedNow,
                                xpTag = "+50 XP"
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isCompleted) {
                                    "¡Ambos requisitos aprobados! Ganaste el bono completo (+150 XP totales) y desbloqueaste la siguiente clase."
                                } else {
                                    "Completa la práctica en consola y aprueba 4/5 del examen para desbloquear la siguiente clase (+50 XP bono final)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCompleted) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Bloque 1 — "💡 En Palabras Simples" + Botón "🤔 Explícamelo con otro ejemplo"
                item {
                    SimpleWordsBlockCard(lesson = lesson)
                }

                // Bloque 2 — "🗺️ Esquema Visual" ([Equipo Local] ➔ [Proceso de Red] ➔ [Destino])
                item {
                    VisualFlowThreeCardsBlock(lesson = lesson)
                }

                // Mini-Glosario Tocable de términos técnicos
                item {
                    TouchableMiniGlossaryCard(lesson = lesson)
                }

                // Bloque 3 — "🧩 Anatomía del Comando"
                item {
                    LessonCommandAnatomyBlock(lesson = lesson)
                }

                // Bloque 4 — "🛡️ Buenas Prácticas" + Caso Real Colapsable
                item {
                    BestPracticesBlockCard(lesson = lesson)
                }

                // Mandatory Console Lab Mission Card
                item {
                    CyberCard(
                        borderColor = if (isLabValidated) CyberGreen.copy(alpha = 0.65f) else CyberCyan.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "4. Práctica Obligatoria en Consola",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusBadge(
                                text = if (isLabValidated) "Validada" else "Pendiente",
                                accentColor = if (isLabValidated) CyberGreen else CyberAmber,
                                containerColor = if (isLabValidated) CyberGreenContainer else CyberAmberContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Objetivo: ${lesson.practice.objective}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (lesson.practice.phases.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                lesson.practice.phases.forEach { phase ->
                                    Text(
                                        text = "• Paso ${phase.phaseNumber}/${lesson.practice.phases.size} (${phase.role.shortLabel}): ${phase.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberCyan
                                    )
                                }
                            }
                        }
                        if (isLabValidated) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lesson.practice.validationRule.successMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onLaunchClassLab(lesson) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("launch_lesson_practice_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLabValidated) CyberGreen else CyberCyan,
                                contentColor = CyberBackground
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLabValidated) "Volver a Abrir Laboratorio" else lesson.practice.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        val sim = lesson.simulatorShortcut
                        if (sim != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onLaunchSimulator(sim.second) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("launch_lesson_simulator_button"),
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                            ) {
                                Text(text = sim.first, color = CyberCyan)
                            }
                        }
                    }
                }

                // 5-Question Technical Evaluation (>= 4/5 to pass)
                item {
                    val quizDonePassed = isQuizPassed || passedNow
                    CyberCard(
                        borderColor = if (quizDonePassed) CyberGreen.copy(alpha = 0.65f) else CyberBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Quiz,
                                    contentDescription = null,
                                    tint = CyberGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "5. Evaluación Técnica (5 Preguntas)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            StatusBadge(
                                text = if (quizDonePassed) "Aprobado" else "$answeredCount/$questionCount",
                                accentColor = if (quizDonePassed) CyberGreen else CyberCyan,
                                containerColor = if (quizDonePassed) CyberGreenContainer else CyberCyanContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Responde las 5 preguntas de escenario. Necesitas al menos 4/5 aciertos para aprobar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        lesson.quizzes.forEachIndexed { qIdx, q ->
                            val selectedIdx = selectedAnswers[qIdx]
                            val isQuestionAnswered = selectedIdx != -1
                            val isQuestionCorrect = selectedIdx == q.correctIndex

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = CyberSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        !isQuestionAnswered -> CyberBorder
                                        isQuestionCorrect -> CyberGreen.copy(alpha = 0.6f)
                                        else -> CyberRed.copy(alpha = 0.6f)
                                    }
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Pregunta ${qIdx + 1} de $questionCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = q.question,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    q.options.forEachIndexed { optIdx, option ->
                                        val isChosen = selectedIdx == optIdx
                                        val isRightOption = optIdx == q.correctIndex
                                        val optBorder = when {
                                            !isQuestionAnswered -> CyberBorder
                                            isChosen && isRightOption -> CyberGreen
                                            isChosen && !isRightOption -> CyberRed
                                            isRightOption -> CyberGreen.copy(alpha = 0.5f)
                                            else -> CyberBorder
                                        }
                                        val optBg = when {
                                            !isQuestionAnswered -> CyberSurface
                                            isChosen && isRightOption -> CyberGreenContainer.copy(alpha = 0.6f)
                                            isChosen && !isRightOption -> CyberRedContainer.copy(alpha = 0.6f)
                                            else -> CyberSurface
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = !isQuestionAnswered) {
                                                    val updated = selectedAnswers.toMutableList()
                                                    updated[qIdx] = optIdx
                                                    encodedAnswers = updated.joinToString(",")
                                                }
                                                .testTag("quiz_q${qIdx}_opt_$optIdx"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = optBg,
                                            border = BorderStroke(1.dp, optBorder)
                                        ) {
                                            Text(
                                                text = option,
                                                modifier = Modifier.padding(12.dp),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }

                                    if (isQuestionAnswered) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        val chosenFeedback = q.optionExplanations.getOrNull(selectedIdx).orEmpty()
                                        Text(
                                            text = if (isQuestionCorrect) {
                                                "✓ Correcto: $chosenFeedback"
                                            } else {
                                                "✗ Tu elección: $chosenFeedback"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isQuestionCorrect) CyberGreen else CyberRed
                                        )
                                        if (!isQuestionCorrect) {
                                            val correctNote = q.optionExplanations.getOrNull(q.correctIndex).orEmpty()
                                            if (correctNote.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Por qué es correcta la opción válida: $correctNote",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = CyberCyan
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (allAnswered) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (passedNow) CyberGreenContainer.copy(alpha = 0.5f) else CyberAmberContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, if (passedNow) CyberGreen else CyberAmber)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (passedNow) {
                                            "¡Evaluación Aprobada! Puntaje: $correctCount / $questionCount"
                                        } else {
                                            "Puntaje: $correctCount / $questionCount · Se requieren al menos 4/5 aciertos."
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (passedNow) CyberGreen else CyberAmber
                                    )
                                    if (!passedNow) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                encodedAnswers = List(questionCount) { -1 }.joinToString(",")
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("retry_quiz_button"),
                                            border = BorderStroke(1.dp, CyberAmber)
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Reintentar Evaluación", color = CyberAmber)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Mentor IA + Next Class Action
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onAskMentor(lesson.mentorPrompt) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("ask_mentor_lesson_button"),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Preguntar duda al Mentor IA",
                                color = CyberCyan,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (hasNextLesson) {
                            Button(
                                onClick = onNextLesson,
                                enabled = isCompleted,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("next_lesson_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGreen,
                                    contentColor = CyberBackground,
                                    disabledContainerColor = CyberSurfaceElevated,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCompleted) "Avanzar a la Siguiente Clase" else "Completa el Lab y 4/5 para Avanzar",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        } else if (isCompleted) {
                            Button(
                                onClick = onBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("finish_module_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGreen,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Módulo Completado · Volver al Plan")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneRow(
    label: String,
    done: Boolean,
    xpTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (done) "Completado" else "Pendiente",
                tint = if (done) CyberGreen else CyberCyan,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = if (done) CyberGreen else MaterialTheme.colorScheme.onBackground
            )
        }
        StatusBadge(
            text = if (done) "Listo" else xpTag,
            accentColor = if (done) CyberGreen else CyberAmber,
            containerColor = if (done) CyberGreenContainer else CyberAmberContainer
        )
    }
}
