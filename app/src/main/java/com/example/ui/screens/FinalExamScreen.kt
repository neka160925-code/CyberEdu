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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FinalExamQuestion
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
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.DiplomaGenerator
import com.example.viewmodel.CyberLabUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinalExamScreen(
    uiState: CyberLabUiState,
    onBack: () -> Unit,
    onExamPassed: (studentName: String, scorePercent: Int) -> Unit,
    onUpdateHolderName: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var retakeRequested by rememberSaveable { mutableStateOf(false) }
    var studentNameInput by rememberSaveable(uiState.certificateHolderName) {
        mutableStateOf(uiState.certificateHolderName.ifBlank { "Estudiante CyberLab" })
    }
    var lastFailedScore by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Examen Final y Diploma",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Certificación Práctica CyberLab AI (Mín. 80%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("exam_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = CyberGreen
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
                .padding(innerPadding)
                .background(CyberBackground)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!uiState.allModulesCompleted && !uiState.hasEarnedDiploma) {
                LockedExamView(
                    completedLessons = uiState.completedLessonsCount,
                    totalLessons = uiState.totalLessonsCount,
                    progress = uiState.courseProgress,
                    onReturnToCourse = onBack
                )
            } else if (uiState.hasEarnedDiploma && !retakeRequested) {
                DiplomaEarnedView(
                    uiState = uiState,
                    editableName = studentNameInput,
                    onNameChange = { studentNameInput = it },
                    onSaveName = { onUpdateHolderName(studentNameInput) },
                    onShareDiploma = {
                        val effectiveName = studentNameInput.trim().ifEmpty { uiState.certificateHolderName }
                        if (effectiveName != uiState.certificateHolderName) {
                            onUpdateHolderName(effectiveName)
                        }
                        DiplomaGenerator.createAndShareDiploma(
                            context = context,
                            studentName = effectiveName,
                            folio = uiState.certificateFolio,
                            scorePercent = uiState.certificateScore,
                            dateLabel = uiState.certificateDate
                        )
                    },
                    onRetakeExam = {
                        selectedAnswers.clear()
                        lastFailedScore = null
                        retakeRequested = true
                    }
                )
            } else {
                val questions = uiState.finalExamQuestions
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CyberCard(borderColor = CyberCyan.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = CyberCyan)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Evaluación Integral", style = MaterialTheme.typography.titleMedium)
                                }
                                StatusBadge(
                                    text = "${selectedAnswers.size}/${questions.size} respondidas",
                                    accentColor = CyberGreen,
                                    containerColor = CyberGreenContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Responde las ${questions.size} preguntas prácticas. Al obtener 80% o más recibirás tu Diploma Digital con folio único (+300 XP).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = studentNameInput,
                                onValueChange = { studentNameInput = it },
                                label = { Text("Nombre completo para tu Diploma") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("exam_student_name_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberGreen,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }
                    }

                    if (lastFailedScore != null) {
                        item {
                            CyberCard(
                                borderColor = CyberRed.copy(alpha = 0.6f),
                                containerColor = CyberRedContainer
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = CyberRed)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Calificación obtenida: ${lastFailedScore}% — Necesitas al menos 80%.",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Revisa tus respuestas o consulta la Guía Offline y vuelve a intentarlo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }

                    itemsIndexed(questions, key = { _, q -> q.id }) { idx, question ->
                        ExamQuestionCard(
                            number = idx + 1,
                            question = question,
                            selectedOption = selectedAnswers[question.id],
                            onSelectOption = { optIdx ->
                                selectedAnswers[question.id] = optIdx
                            }
                        )
                    }

                    item {
                        val allAnswered = selectedAnswers.size == questions.size
                        Button(
                            onClick = {
                                val correct = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
                                val scorePercent = ((correct * 100f) / questions.size).toInt()
                                if (scorePercent >= 80) {
                                    lastFailedScore = null
                                    retakeRequested = false
                                    onExamPassed(studentNameInput, scorePercent)
                                } else {
                                    lastFailedScore = scorePercent
                                }
                            },
                            enabled = allAnswered,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("submit_final_exam_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberGreen,
                                contentColor = CyberBackground
                            )
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (allAnswered) "Calificar Examen y Generar Diploma"
                                else "Responde todas las preguntas (${selectedAnswers.size}/${questions.size})"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LockedExamView(
    completedLessons: Int,
    totalLessons: Int,
    progress: Float,
    onReturnToCourse: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CyberCard(borderColor = CyberAmber.copy(alpha = 0.5f)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Examen bloqueado",
                    tint = CyberAmber,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Examen Final Bloqueado",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Completa todas las lecciones de los 8 módulos para habilitar el Examen Práctico Final y obtener tu Diploma Digital.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = CyberAmber,
                    trackColor = CyberBorder
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$completedLessons de $totalLessons lecciones completadas",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberAmber
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onReturnToCourse,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("exam_locked_return_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberGreen,
                        contentColor = CyberBackground
                    )
                ) {
                    Text("Continuar Módulos del Curso")
                }
            }
        }
    }
}

@Composable
private fun ExamQuestionCard(
    number: Int,
    question: FinalExamQuestion,
    selectedOption: Int?,
    onSelectOption: (Int) -> Unit
) {
    CyberCard(
        borderColor = if (selectedOption != null) CyberGreen.copy(alpha = 0.45f) else CyberBorder
    ) {
        StatusBadge(
            text = "Pregunta $number · ${question.topic}",
            accentColor = CyberCyan,
            containerColor = CyberCyanContainer
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = question.question,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        question.options.forEachIndexed { idx, opt ->
            val selected = selectedOption == idx
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectOption(idx) }
                    .testTag("exam_q_${question.id}_opt_$idx"),
                shape = RoundedCornerShape(10.dp),
                color = if (selected) CyberGreenContainer else CyberSurfaceElevated,
                border = BorderStroke(1.dp, if (selected) CyberGreen else CyberBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelectOption(idx) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = CyberGreen,
                            unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun DiplomaEarnedView(
    uiState: CyberLabUiState,
    editableName: String,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onShareDiploma: () -> Unit,
    onRetakeExam: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 700.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CyberSurface,
                border = BorderStroke(2.dp, CyberGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("diploma_preview_card")
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Diploma verificado",
                        tint = CyberGreen,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "CYBERLAB AI · CIBERSEGURIDAD ÉTICA",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "DIPLOMA DIGITAL",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Otorgado a:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.certificateHolderName.ifBlank { editableName }.uppercase(),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberGreen,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = CyberCyan.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Por aprobar satisfactoriamente los 8 módulos, las prácticas de laboratorio en red simulada y Python defensivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    StatusBadge(
                        text = "CALIFICACIÓN FINAL: ${uiState.certificateScore}%",
                        accentColor = CyberGreen,
                        containerColor = CyberGreenContainer
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Folio: ${uiState.certificateFolio}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Text(
                            text = "Fecha: ${uiState.certificateDate}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            CyberCard(borderColor = CyberBorder) {
                Text("Personalizar nombre en el Diploma", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = editableName,
                        onValueChange = onNameChange,
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    OutlinedButton(
                        onClick = onSaveName,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                    ) {
                        Text("Guardar", color = CyberCyan)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onShareDiploma,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("share_diploma_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compartir Diploma como Imagen (PNG)")
            }
        }

        item {
            OutlinedButton(
                onClick = onRetakeExam,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("retake_exam_button"),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Repetir Examen para Mejorar Nota", color = CyberCyan)
            }
        }
    }
}
