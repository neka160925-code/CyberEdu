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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnalogyConcept
import com.example.data.BeginnerAcademyRepository
import com.example.data.LevelZeroMiniQuiz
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelZeroScreen(
    isAlreadyCompleted: Boolean,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    onGoToPractice: () -> Unit,
    onAskMentor: (String) -> Unit
) {
    val concepts = remember { BeginnerAcademyRepository.getLevelZeroConcepts() }
    val miniQuiz = remember { BeginnerAcademyRepository.getLevelZeroQuiz() }

    val understoodIds = remember { mutableStateMapOf<String, Boolean>() }
    val quizAnswers = remember { mutableStateMapOf<String, Int>() }

    val understoodCount = if (isAlreadyCompleted) concepts.size else understoodIds.count { it.value }
    val correctQuizCount = miniQuiz.count { q -> quizAnswers[q.id] == q.correctIndex }
    val allQuizAnswered = quizAnswers.size == miniQuiz.size
    val passedQuiz = isAlreadyCompleted || correctQuizCount >= 2

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Nivel 0 · Fundamentos con Analogías",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "Empieza desde cero · 7 conceptos + 3 mini-preguntas",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("level_zero_back")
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
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    CyberCard(
                        borderColor = if (isAlreadyCompleted) CyberGreen else CyberCyan.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = "Ruta Nivel 0",
                                    tint = CyberGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tu punto de partida sin tecnicismos",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberTextPrimary
                                )
                            }
                            StatusBadge(
                                text = if (isAlreadyCompleted) "Completado ✓" else "$understoodCount/${concepts.size}",
                                accentColor = if (isAlreadyCompleted) CyberGreen else CyberCyan,
                                containerColor = if (isAlreadyCompleted) CyberGreenContainer else CyberCyanContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Antes de tocar la terminal o Python, entiende con ejemplos de la vida diaria qué son IP, Puerto, DNS, Firewall, VPN, Cifrado y Hash. Al final responde 3 mini-preguntas para ganar +100 XP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (understoodCount.toFloat() / concepts.size.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CyberGreen,
                            trackColor = CyberSurfaceElevated
                        )
                    }
                }

                itemsIndexed(concepts, key = { _, item -> item.id }) { index, concept ->
                    val isRead = isAlreadyCompleted || (understoodIds[concept.id] == true)
                    AnalogyConceptCard(
                        index = index + 1,
                        concept = concept,
                        isUnderstood = isRead,
                        onToggleUnderstood = { understoodIds[concept.id] = !(understoodIds[concept.id] == true) },
                        onAskMentor = {
                            onAskMentor(
                                "Estoy empezando desde cero en Nivel 0 y quiero entender aún mejor qué es '${concept.title}'. Dame otro ejemplo cotidiano súper claro y un consejo de seguridad personal."
                            )
                        }
                    )
                }

                item {
                    CyberCard(borderColor = CyberAmber.copy(alpha = 0.65f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = "Mini-preguntas de confirmación",
                                tint = CyberAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mini-Comprobación (3 Preguntas Rápidas)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CyberTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Acierta al menos 2 de 3 para confirmar que estás listo para la consola y los laboratorios.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            miniQuiz.forEachIndexed { qIdx, q ->
                                LevelZeroQuestionBlock(
                                    number = qIdx + 1,
                                    quiz = q,
                                    selectedIndex = quizAnswers[q.id],
                                    onSelect = { idx ->
                                        quizAnswers[q.id] = idx
                                        val nowCorrect = miniQuiz.count { item ->
                                            val chosen = if (item.id == q.id) idx else quizAnswers[item.id]
                                            chosen == item.correctIndex
                                        }
                                        if (quizAnswers.size == miniQuiz.size && nowCorrect >= 2) {
                                            onCompleted()
                                        }
                                    }
                                )
                            }
                        }

                        if (allQuizAnswered || isAlreadyCompleted) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (passedQuiz) CyberGreenContainer else CyberAmberContainer,
                                border = BorderStroke(1.dp, if (passedQuiz) CyberGreen else CyberAmber)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (passedQuiz) {
                                            "¡Nivel 0 superado! Ya dominas los 7 pilares de ciberseguridad."
                                        } else {
                                            "Obtuviste $correctQuizCount/3. Repasa las analogías arriba e intenta elegir las opciones correctas."
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (passedQuiz) CyberGreen else CyberAmber
                                    )
                                    if (passedQuiz) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                if (!isAlreadyCompleted) onCompleted()
                                                onGoToPractice()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("level_zero_go_practice_button"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CyberGreen,
                                                contentColor = CyberBackground
                                            )
                                        ) {
                                            Text("¡Listo! Ir a la Consola con Modo Guiado", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalogyConceptCard(
    index: Int,
    concept: AnalogyConcept,
    isUnderstood: Boolean,
    onToggleUnderstood: () -> Unit,
    onAskMentor: () -> Unit
) {
    CyberCard(
        borderColor = if (isUnderstood) CyberGreen.copy(alpha = 0.7f) else CyberBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(
                text = "Concepto $index/7",
                accentColor = CyberCyan,
                containerColor = CyberCyanContainer
            )
            if (isUnderstood) {
                StatusBadge(
                    text = "Entendido ✓",
                    accentColor = CyberGreen,
                    containerColor = CyberGreenContainer
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = concept.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CyberTextPrimary
        )
        Text(
            text = "Analogía: ${concept.analogyTitle}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = CyberGreen
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = concept.simpleExplanation,
            style = MaterialTheme.typography.bodyMedium,
            color = CyberTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = CyberSurfaceElevated,
            border = BorderStroke(1.dp, CyberBorder)
        ) {
            Text(
                text = "Vida diaria: ${concept.everydayAnalogy}",
                modifier = Modifier.padding(10.dp),
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        TerminalCodeBox(
            title = "Esquema visual",
            code = concept.visualDiagram
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = "Consejo defensivo",
                tint = CyberGreen,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = concept.realWorldTip,
                style = MaterialTheme.typography.bodySmall,
                color = CyberGreen
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onToggleUnderstood,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("level_zero_understood_${concept.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUnderstood) CyberGreenContainer else CyberGreen,
                    contentColor = if (isUnderstood) CyberGreen else CyberBackground
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Marcar entendido",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isUnderstood) "Entendido" else "Lo entendí",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
            OutlinedButton(
                onClick = onAskMentor,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("level_zero_mentor_${concept.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = "Preguntar al Mentor",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Más fácil",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LevelZeroQuestionBlock(
    number: Int,
    quiz: LevelZeroMiniQuiz,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$number. ${quiz.question}",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = CyberTextPrimary
        )
        quiz.options.forEachIndexed { idx, opt ->
            val isSelected = selectedIndex == idx
            val isCorrect = idx == quiz.correctIndex
            val answered = selectedIndex != null
            val border = when {
                !answered -> CyberBorder
                isCorrect -> CyberGreen
                isSelected -> CyberRed
                else -> CyberBorder.copy(alpha = 0.5f)
            }
            val bg = when {
                !answered -> CyberSurfaceElevated
                isCorrect -> CyberGreenContainer
                isSelected -> CyberRedContainer
                else -> CyberSurface
            }
            Surface(
                onClick = { onSelect(idx) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("level_zero_quiz_${quiz.id}_$idx"),
                shape = RoundedCornerShape(10.dp),
                color = bg,
                border = BorderStroke(1.dp, border)
            ) {
                Text(
                    text = "${'A' + idx}) $opt",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextPrimary
                )
            }
        }
        if (selectedIndex != null) {
            Text(
                text = quiz.explanation,
                style = MaterialTheme.typography.labelSmall,
                color = if (selectedIndex == quiz.correctIndex) CyberGreen else CyberAmber
            )
        }
    }
}
