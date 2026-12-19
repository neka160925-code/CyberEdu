package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.getValue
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
import com.example.ai.SocraticChallengeContext
import com.example.data.MemoryWeakPointItem
import com.example.data.RedTeamPythonLab
import com.example.data.RedTeamPythonLabsRepository
import com.example.ui.components.CyberCard
import com.example.ui.components.SaveWriteupButton
import com.example.ui.components.SocraticTutorButton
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
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PythonRedTeamWorkshopScreen(
    completedLabIds: Set<String>,
    onBack: () -> Unit,
    onOpenLabInPythonConsole: (RedTeamPythonLab) -> Unit,
    onAskMentor: (String) -> Unit,
    userGeminiApiKey: String = "",
    onOpenProfileSettings: () -> Unit = {},
    onLogWeakPoint: (MemoryWeakPointItem) -> Unit = {},
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit = { _, _, _, _ -> }
) {
    val labs = remember { RedTeamPythonLabsRepository.getLabs() }
    val doneCount = labs.count { it.id in completedLabIds }

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Nivel 3 · Taller Python Red Team",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "4 Laboratorios Prácticos en Skulpt (100% Offline)",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("python_workshop_back")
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
                    .widthIn(max = 740.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "workshop_header") {
                    CyberCard(borderColor = CyberCyan.copy(alpha = 0.6f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Code, contentDescription = "Taller Python", tint = CyberCyan, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Progreso del Taller",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyberTextPrimary
                                )
                            }
                            StatusBadge(
                                text = "$doneCount/${labs.size} completados",
                                accentColor = if (doneCount == labs.size) CyberGreen else CyberCyan,
                                containerColor = if (doneCount == labs.size) CyberGreenContainer else CyberCyanContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (doneCount.toFloat() / labs.size.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CyberGreen,
                            trackColor = CyberSurfaceElevated
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Abre cada laboratorio en la Consola Python (Skulpt), estudia su código línea por línea y pulsa 'Ejecutar Python' para validar automáticamente (+75 XP por lab).",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }

                items(labs, key = { it.id }) { lab ->
                    val isDone = lab.id in completedLabIds
                    var showCodePreview by remember(lab.id) { mutableStateOf(false) }

                    CyberCard(
                        borderColor = if (isDone) CyberGreen else CyberBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                text = "Lab ${lab.number}",
                                accentColor = CyberCyan,
                                containerColor = CyberCyanContainer
                            )
                            if (isDone) {
                                StatusBadge(
                                    text = "Validado ✓",
                                    accentColor = CyberGreen,
                                    containerColor = CyberGreenContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = lab.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = lab.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberAmber
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lab.objective,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            lab.steps.forEach { step ->
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberGreenContainer.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = "Lección defensiva", tint = CyberGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = lab.defenseLesson,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showCodePreview = !showCodePreview },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("rt_py_preview_${lab.id}")
                        ) {
                            Text(if (showCodePreview) "Ocultar Código Base" else "Ver Código Guiado Python", color = CyberCyan)
                        }

                        AnimatedVisibility(visible = showCodePreview) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                TerminalCodeBox(
                                    title = "${lab.id}.py",
                                    code = lab.starterCode
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenLabInPythonConsole(lab) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("rt_py_launch_${lab.id}"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDone) CyberCyan else CyberGreen,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                    contentDescription = "Abrir en Consola Python",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isDone) "Re-abrir en Skulpt" else "Abrir en Consola Python",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onAskMentor("Explícame paso a paso cómo funciona el Lab ${lab.number} '${lab.title}' en Python y cuál es la lección defensiva clave para Blue Team.")
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("rt_py_mentor_${lab.id}"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = "Mentor Ético",
                                    tint = CyberAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Mentor",
                                    color = CyberAmber,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SocraticTutorButton(
                                context = SocraticChallengeContext(
                                    challengeId = "py_workshop_${lab.id}",
                                    domain = "Python",
                                    title = lab.title,
                                    goal = lab.objective,
                                    fallbackHints = listOf(
                                        "Nivel 1 (Concepto): Lee el objetivo de '${lab.title}'. ¿Qué datos de entrada recibe este script y qué señal de alerta debe detectar?",
                                        "Nivel 2 (Estructura): Revisa los pasos guiados y ubica qué módulo estándar o bucle valida la regla principal en el código base.",
                                        "Nivel 3 (Paso a paso): Abre el lab en Skulpt, ejecuta el código sin modificar para ver el marcador esperado y aplica la lección defensiva: ${lab.defenseLesson}"
                                    )
                                ),
                                apiKey = userGeminiApiKey,
                                onOpenSettings = onOpenProfileSettings,
                                onWeakPointLogged = onLogWeakPoint,
                                label = "🧠 Pista IA",
                                testTag = "rt_py_socratic_${lab.id}"
                            )
                            SaveWriteupButton(
                                labTitle = "Python Lab ${lab.number}: ${lab.title}",
                                category = "Python",
                                onSaveWriteup = onSaveWriteup,
                                label = "📓 Bitácora",
                                testTag = "rt_py_writeup_${lab.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}
