package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.SocraticChallengeContext
import com.example.ai.SocraticHintResult
import com.example.ai.SocraticTutorAi
import com.example.data.MemoryWeakPointItem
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

@Composable
fun SocraticTutorButton(
    context: SocraticChallengeContext,
    apiKey: String,
    onOpenSettings: () -> Unit,
    onWeakPointLogged: (MemoryWeakPointItem) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "🧠 Pista del Tutor IA",
    testTag: String = "socratic_tutor_button",
    compact: Boolean = false
) {
    var showDialog by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showDialog = true },
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        contentPadding = if (compact) PaddingValues(horizontal = 8.dp, vertical = 4.dp) else PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CyberCyanContainer.copy(alpha = 0.45f),
            contentColor = CyberCyan
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Psychology,
            contentDescription = "Pista del Tutor IA",
            modifier = Modifier.size(if (compact) 16.dp else 18.dp)
        )
        Spacer(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
        Text(
            text = label,
            style = (if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge)
                .copy(fontSize = if (compact) 12.sp else 13.sp, fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            maxLines = if (compact) 1 else 2,
            softWrap = !compact,
            overflow = TextOverflow.Ellipsis
        )
    }

    if (showDialog) {
        SocraticTutorDialog(
            context = context,
            apiKey = apiKey,
            onOpenSettings = {
                showDialog = false
                onOpenSettings()
            },
            onWeakPointLogged = onWeakPointLogged,
            onDismiss = { showDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocraticTutorDialog(
    context: SocraticChallengeContext,
    apiKey: String,
    onOpenSettings: () -> Unit,
    onWeakPointLogged: (MemoryWeakPointItem) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedLevel by remember(context.challengeId) { mutableIntStateOf(1) }
    var isLoading by remember(context.challengeId) { mutableStateOf(true) }
    val cachedHints = remember(context.challengeId, apiKey) { mutableStateMapOf<Int, SocraticHintResult>() }
    var loggedHelpWeakPoint by remember(context.challengeId) { mutableStateOf(false) }

    LaunchedEffect(context.challengeId, selectedLevel, apiKey) {
        if (selectedLevel !in cachedHints) {
            isLoading = true
            val result = SocraticTutorAi.requestSocraticHint(
                apiKey = apiKey,
                context = context,
                hintLevel = selectedLevel
            )
            cachedHints[selectedLevel] = result
            isLoading = false
        } else {
            isLoading = false
        }
        // Automatically save as weak point when student escalates to Level 2 or 3
        if (selectedLevel >= 2 && !loggedHelpWeakPoint) {
            loggedHelpWeakPoint = true
            val cleanSlug = context.challengeId
                .lowercase()
                .replace(Regex("[^a-z0-9_]+"), "_")
                .take(28)
            val fallbackAnswer = cachedHints[selectedLevel]?.hintText?.take(180)
                ?: context.fallbackHints.lastOrNull()
                ?: context.goal
            onWeakPointLogged(
                MemoryWeakPointItem(
                    id = "wp_tutor_$cleanSlug",
                    topic = "${context.domain}: ${context.title}",
                    category = context.domain,
                    promptQuestion = "Pediste ayuda en '${context.title}'. ¿Cuál era el enfoque correcto para lograr: ${context.goal}?",
                    expectedAnswer = fallbackAnswer,
                    explanation = "Tema guardado automáticamente tras pedir pista Nivel $selectedLevel al Tutor Socrático.",
                    isUserMistake = true
                )
            )
        }
    }

    val currentResult = cachedHints[selectedLevel]

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurface,
        titleContentColor = CyberTextPrimary,
        textContentColor = CyberTextPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Tutor IA Socrático",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${context.domain} · ${context.title}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberTextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Elige cuánta guía necesitas. En el Nivel 1 nunca regala la respuesta directa para entrenar tu razonamiento:",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val levels = listOf(
                        1 to "Nivel 1 · Concepto",
                        2 to "Nivel 2 · Estructura",
                        3 to "Nivel 3 · Paso a paso"
                    )
                    levels.forEach { (lvl, caption) ->
                        val selected = selectedLevel == lvl
                        FilterChip(
                            selected = selected,
                            onClick = { selectedLevel = lvl },
                            modifier = Modifier.testTag("socratic_level_$lvl"),
                            label = {
                                Text(
                                    text = caption,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyanContainer,
                                selectedLabelColor = CyberCyan,
                                containerColor = CyberSurfaceElevated,
                                labelColor = CyberTextSecondary
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CyberSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (currentResult?.usedGeminiApi == true) CyberGreen.copy(alpha = 0.45f)
                        else CyberBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = CyberCyan
                                )
                                Text(
                                    text = "Pensando pista socrática Nivel $selectedLevel...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }
                        } else if (currentResult != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (currentResult.usedGeminiApi) CyberGreen else CyberAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = currentResult.sourceBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentResult.usedGeminiApi) CyberGreen else CyberAmber,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = currentResult.hintText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberTextPrimary
                            )
                        }
                    }
                }

                if (apiKey.isBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberAmberContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Modo respaldo local activo. Si configuras tu GEMINI_API_KEY gratuita en Ajustes, el Tutor IA responderá adaptado a tu intento actual con gemini-2.5-flash.",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberTextPrimary
                            )
                            TextButton(
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("socratic_open_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = CyberAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Configurar API Key en Ajustes",
                                    color = CyberAmber,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedLevel < 3) {
                Button(
                    onClick = { selectedLevel = (selectedLevel + 1).coerceAtMost(3) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("socratic_next_level_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberBackground
                    )
                ) {
                    Text(
                        text = "Siguiente pista (Nivel ${selectedLevel + 1})",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberGreen,
                        contentColor = CyberBackground
                    )
                ) {
                    Text("¡Entendido!", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cerrar", color = CyberTextSecondary)
            }
        }
    )
}

@Composable
fun SaveWriteupButton(
    labTitle: String,
    category: String,
    onSaveWriteup: (title: String, category: String, findings: String, defense: String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "📓 Anotar en Mi Bitácora",
    testTag: String = "save_writeup_button",
    compact: Boolean = false
) {
    var showDialog by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showDialog = true },
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        contentPadding = if (compact) PaddingValues(horizontal = 8.dp, vertical = 4.dp) else PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.65f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CyberGreenContainer.copy(alpha = 0.45f),
            contentColor = CyberGreen
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.EditNote,
            contentDescription = "Anotar en Mi Bitácora Red Team",
            modifier = Modifier.size(if (compact) 16.dp else 18.dp)
        )
        Spacer(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
        Text(
            text = label,
            style = (if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge)
                .copy(fontSize = if (compact) 12.sp else 13.sp, fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            maxLines = if (compact) 1 else 2,
            softWrap = !compact,
            overflow = TextOverflow.Ellipsis
        )
    }

    if (showDialog) {
        QuickWriteupDialog(
            defaultLabTitle = labTitle,
            defaultCategory = category,
            onSave = { title, cat, findings, defense ->
                onSaveWriteup(title, cat, findings, defense)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
fun QuickWriteupDialog(
    defaultLabTitle: String,
    defaultCategory: String,
    onSave: (title: String, category: String, findings: String, defense: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(defaultLabTitle) { mutableStateOf(defaultLabTitle) }
    var selectedCategory by remember(defaultCategory) {
        mutableStateOf(defaultCategory.ifBlank { "Laboratorio Real" })
    }
    var findings by remember { mutableStateOf("") }
    var defense by remember { mutableStateOf("") }

    val categories = listOf("Linux", "Python", "Laboratorio Real", "Red Team", "CTF")
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberGreen,
        unfocusedBorderColor = CyberBorder,
        focusedLabelColor = CyberGreen,
        unfocusedLabelColor = CyberTextSecondary,
        focusedTextColor = CyberTextPrimary,
        unfocusedTextColor = CyberTextPrimary,
        cursorColor = CyberGreen
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurface,
        titleContentColor = CyberTextPrimary,
        textContentColor = CyberTextPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "📓 Nuevo Write-up Personal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Explicar con tus palabras fija el conocimiento el doble de rápido.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del laboratorio o práctica") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writeup_title_input")
                )

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberGreenContainer,
                                selectedLabelColor = CyberGreen,
                                containerColor = CyberSurfaceElevated,
                                labelColor = CyberTextSecondary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = findings,
                    onValueChange = { findings = it },
                    label = { Text("¿Qué descubriste o qué comando te funcionó?") },
                    placeholder = { Text("Ej. Con nmap -sV detecté puerto 23 abierto y su banner...") },
                    minLines = 3,
                    maxLines = 5,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writeup_findings_input")
                )

                OutlinedTextField(
                    value = defense,
                    onValueChange = { defense = it },
                    label = { Text("¿Cómo lo protegerías? (Opcional · Blue Team)") },
                    placeholder = { Text("Ej. Desactivar Telnet en el router y usar SSH con clave...") },
                    minLines = 2,
                    maxLines = 4,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writeup_defense_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (findings.isNotBlank()) {
                        onSave(title, selectedCategory, findings, defense)
                    }
                },
                enabled = findings.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("writeup_save_confirm_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                Text("Guardar en Bitácora", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = CyberTextSecondary)
            }
        }
    )
}
