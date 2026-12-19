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

                // Analogy Card
                item {
                    CyberCard(
                        borderColor = CyberCyan.copy(alpha = 0.45f),
                        containerColor = CyberCyanContainer.copy(alpha = 0.35f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Analogía Inicial",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = lesson.analogy,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                // (a) Technical Foundation + Visual ASCII Diagram + Key Terms
                item {
                    CyberCard {
                        Text(
                            text = "1. Fundamento Técnico a Profundidad",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberGreen
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = lesson.explanation,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Diagrama Visual del Flujo",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TerminalCodeBox(
                            title = "esquema_tecnico.txt",
                            code = lesson.diagram
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Vocabulario Técnico Clave",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        lesson.keyTerms.forEach { (term, desc) ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = CyberSurfaceElevated,
                                border = BorderStroke(1.dp, CyberBorder)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = term,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberGreen
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // (b) Complete Code/Commands + Line-by-Line Explanation
                item {
                    val isPython = lesson.practice.targetTab == PracticeTarget.PYTHON
                    CyberCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isPython) Icons.Default.Code else Icons.Default.Terminal,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "2. Código / Comandos y Desglose Línea por Línea",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        TerminalCodeBox(
                            title = if (isPython) "clase_${lesson.id}.py" else "sesion_${lesson.id}.sh",
                            code = lesson.codeOrCommandExample
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Explicación Línea por Línea",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        lesson.lineByLineBreakdown.forEachIndexed { idx, (codeLine, meaning) ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = CyberSurfaceElevated,
                                border = BorderStroke(1.dp, CyberBorder)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Línea ${idx + 1}: $codeLine",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CyberCyan
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = meaning,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // (c) Real-World Case Study & Step-by-Step Defense
                item {
                    CyberCard(
                        borderColor = CyberAmber.copy(alpha = 0.5f),
                        containerColor = CyberSurface
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = CyberAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "3. Caso Real y Defensa Paso a Paso",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = lesson.caseStudy.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Incidente: ${lesson.caseStudy.incidentScenario}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = CyberRedContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "Impacto: ${lesson.caseStudy.impact}",
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberRed
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = CyberGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Defensa Paso a Paso:",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        lesson.caseStudy.defenseSteps.forEachIndexed { stepIdx, step ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(CyberGreenContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${stepIdx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CyberGreen
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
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
