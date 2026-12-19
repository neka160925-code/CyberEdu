package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CtfChallenge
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
fun CtfChallengesScreen(
    challenges: List<CtfChallenge>,
    solvedCtfIds: Set<String>,
    unlockedCtfHints: Set<String>,
    onBack: () -> Unit,
    onOpenInPython: (CtfChallenge) -> Unit,
    onUnlockHint: (String, Int) -> Unit,
    onSubmitFlag: (String, String) -> Boolean,
    onAskBeginnerMentor: (CtfChallenge) -> Unit = {}
) {
    var selectedLevel by remember { mutableIntStateOf(0) } // 0 = Todos, 1..3 = Nivel
    val flagInputs = remember { mutableStateMapOf<String, String>() }
    val flagErrors = remember { mutableStateMapOf<String, String?>() }

    val filtered = remember(challenges, selectedLevel) {
        if (selectedLevel == 0) challenges else challenges.filter { it.level == selectedLevel }
    }
    val solvedCount = challenges.count { it.id in solvedCtfIds }
    val earnedCtfXp = challenges.filter { it.id in solvedCtfIds }.sumOf { it.xpReward }
    val totalCtfXp = challenges.sumOf { it.xpReward }
    val progress = if (challenges.isEmpty()) 0f else solvedCount.toFloat() / challenges.size.toFloat()

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Retos Prácticos · Python + Defensa",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Text(
                            text = "Arena CTF (FLAG{...})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ctf_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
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
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    CyberCard(borderColor = CyberGreen.copy(alpha = 0.55f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = CyberGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Progreso Capture The Flag",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            StatusBadge(
                                text = "$solvedCount/${challenges.size} banderas",
                                accentColor = if (solvedCount == challenges.size) CyberGreen else CyberCyan,
                                containerColor = if (solvedCount == challenges.size) CyberGreenContainer else CyberCyanContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CyberGreen,
                            trackColor = CyberSurfaceElevated
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Resuelve los artefactos en Python y captura la bandera FLAG{...}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$earnedCtfXp/$totalCtfXp XP",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberAmber
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val levels = listOf(0 to "Todos", 1 to "Nivel 1 · Base", 2 to "Nivel 2 · SOC", 3 to "Nivel 3 · Avanzado")
                        levels.forEach { (lvl, label) ->
                            FilterChip(
                                selected = selectedLevel == lvl,
                                onClick = { selectedLevel = lvl },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("ctf_filter_level_$lvl"),
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CyberSurface,
                                    selectedContainerColor = CyberGreenContainer,
                                    selectedLabelColor = CyberGreen,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                items(filtered, key = { it.id }) { challenge ->
                    val isSolved = challenge.id in solvedCtfIds
                    val input = flagInputs[challenge.id] ?: if (isSolved) challenge.expectedFlag else ""
                    val errorMsg = flagErrors[challenge.id]

                    CtfChallengeCard(
                        challenge = challenge,
                        isSolved = isSolved,
                        unlockedCtfHints = unlockedCtfHints,
                        flagInput = input,
                        errorMessage = errorMsg,
                        onFlagInputChange = {
                            flagInputs[challenge.id] = it
                            flagErrors[challenge.id] = null
                        },
                        onUnlockHint = { idx -> onUnlockHint(challenge.id, idx) },
                        onOpenInPython = { onOpenInPython(challenge) },
                        onValidateFlag = {
                            val ok = onSubmitFlag(challenge.id, input)
                            if (ok) {
                                flagErrors[challenge.id] = null
                                flagInputs[challenge.id] = challenge.expectedFlag
                            } else {
                                flagErrors[challenge.id] = "Bandera incorrecta. Revisa el formato exacto FLAG{...} o abre el reto en Python."
                            }
                        },
                        onAskMentor = { onAskBeginnerMentor(challenge) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CtfChallengeCard(
    challenge: CtfChallenge,
    isSolved: Boolean,
    unlockedCtfHints: Set<String>,
    flagInput: String,
    errorMessage: String?,
    onFlagInputChange: (String) -> Unit,
    onUnlockHint: (Int) -> Unit,
    onOpenInPython: () -> Unit,
    onValidateFlag: () -> Unit,
    onAskMentor: () -> Unit
) {
    val borderColor = if (isSolved) CyberGreen.copy(alpha = 0.7f) else CyberBorder
    var showBeginnerGuide by remember(challenge.id) { mutableStateOf(false) }

    CyberCard(borderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(
                    text = "Nivel ${challenge.level}",
                    accentColor = CyberCyan,
                    containerColor = CyberCyanContainer
                )
                StatusBadge(
                    text = challenge.category.label,
                    accentColor = CyberAmber,
                    containerColor = CyberAmberContainer
                )
            }
            if (isSolved) {
                StatusBadge(
                    text = "Capturada",
                    accentColor = CyberGreen,
                    containerColor = CyberGreenContainer
                )
            } else {
                StatusBadge(
                    text = "+${challenge.xpReward} XP",
                    accentColor = CyberGreen,
                    containerColor = CyberSurfaceElevated
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = challenge.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = challenge.scenario,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))
        TerminalCodeBox(
            title = "artefacto_${challenge.id}",
            code = challenge.artifactText
        )

        // Pistas desbloqueables
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Pistas desbloqueables",
            style = MaterialTheme.typography.labelMedium,
            color = CyberAmber
        )
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            challenge.hints.forEachIndexed { index, hintText ->
                val hintKey = "${challenge.id}:$index"
                val unlocked = isSolved || hintKey in unlockedCtfHints
                if (unlocked) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberAmberContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = CyberAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pista ${index + 1}: $hintText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { onUnlockHint(index) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("ctf_unlock_hint_${challenge.id}_$index"),
                        border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = CyberAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Desbloquear Pista ${index + 1}", color = CyberAmber)
                    }
                }
            }
        }

        // Modo Guiado (Principiantes) + Botón para resolver en Consola Python
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = CyberCyanContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Explore,
                            contentDescription = "Modo guiado principiantes",
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Modo Guiado (Principiantes)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberCyan
                        )
                    }
                    OutlinedButton(
                        onClick = { showBeginnerGuide = !showBeginnerGuide },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ctf_guided_toggle_${challenge.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (showBeginnerGuide) "Ocultar" else "Ver pasos",
                            color = CyberCyan,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                AnimatedVisibility(visible = showBeginnerGuide) {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "1. Lee el artefacto arriba: ahí está oculta la pista o cadena de la categoría ${challenge.category.label}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "2. Pulsa 'Resolver en Consola Python (Skulpt)': te cargaremos un script base listo para estudiar y ejecutar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "3. Pulsa 'Ejecutar Python': cuando el script imprima FLAG{...}, CyberLab la validará automáticamente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberGreen
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenInPython,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ctf_open_python_${challenge.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = CyberBackground
                )
            ) {
                Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Resolver en Python",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
            OutlinedButton(
                onClick = onAskMentor,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ctf_mentor_help_${challenge.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.6f))
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = "Pedir ayuda al Mentor",
                    tint = CyberAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Ayuda IA",
                    color = CyberAmber,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Campo de validación FLAG{...}
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = flagInput,
                onValueChange = onFlagInputChange,
                label = { Text("Bandera FLAG{...}") },
                placeholder = { Text("FLAG{...}", fontFamily = JetBrainsMonoFontFamily) },
                singleLine = true,
                enabled = !isSolved,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ctf_flag_input_${challenge.id}"),
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = CyberBorder,
                    disabledBorderColor = CyberGreen.copy(alpha = 0.5f),
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    disabledTextColor = CyberGreen
                )
            )
            Button(
                onClick = onValidateFlag,
                enabled = !isSolved && flagInput.isNotBlank(),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ctf_validate_${challenge.id}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                Icon(
                    if (isSolved) Icons.Default.Verified else Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isSolved) "OK" else "Validar")
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberRedContainer,
                border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.65f))
            ) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberRed
                )
            }
        }

        if (isSolved) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberGreenContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "¡Reto completado! ${challenge.expectedFlag}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = challenge.solutionExplanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}
