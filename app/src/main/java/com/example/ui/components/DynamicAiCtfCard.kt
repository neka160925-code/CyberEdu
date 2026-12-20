package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DynamicCtfDifficulty
import com.example.model.DynamicCtfTopic
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberAmberContainer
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
import com.example.viewmodel.DynamicCtfUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DynamicAiCtfLauncherCard(
    dynamicCtfState: DynamicCtfUiState,
    onGenerate: (DynamicCtfTopic, DynamicCtfDifficulty) -> Unit,
    onResetState: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSelectorDialog by rememberSaveable { mutableStateOf(false) }
    var selectedTopicName by rememberSaveable { mutableStateOf(DynamicCtfTopic.REDES.name) }
    var selectedDifficultyName by rememberSaveable { mutableStateOf(DynamicCtfDifficulty.BASICO.name) }
    var wasGenerating by rememberSaveable { mutableStateOf(false) }

    val selectedTopic = DynamicCtfTopic.entries.firstOrNull { it.name == selectedTopicName }
        ?: DynamicCtfTopic.REDES
    val selectedDifficulty = DynamicCtfDifficulty.entries.firstOrNull { it.name == selectedDifficultyName }
        ?: DynamicCtfDifficulty.BASICO

    LaunchedEffect(dynamicCtfState) {
        when (dynamicCtfState) {
            is DynamicCtfUiState.Generating -> wasGenerating = true
            is DynamicCtfUiState.Idle -> {
                if (wasGenerating) {
                    wasGenerating = false
                    showSelectorDialog = false
                }
            }
            is DynamicCtfUiState.Error -> {
                wasGenerating = false
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CyberSurface,
        border = BorderStroke(1.5.dp, CyberCyan.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CyberCyanContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Reto CTF Dinámico con IA",
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusBadge(
                            text = "IA EN VIVO · 3 PASOS",
                            accentColor = CyberCyan,
                            containerColor = CyberCyanContainer
                        )
                        StatusBadge(
                            text = "+100 a +200 XP",
                            accentColor = CyberAmber,
                            containerColor = CyberAmberContainer
                        )
                    }
                    Text(
                        text = "Reto CTF Dinámico con IA",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
            }

            Text(
                text = "Genera misiones defensivas únicas en JSON con Gemini: diagnóstico, inspección y remediación en la terminal integrada, con salidas simuladas, 2 pistas escalonadas y FLAG{...} exclusiva.",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = CyberTextSecondary
            )

            Button(
                onClick = {
                    onResetState()
                    showSelectorDialog = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = Color(0xFF062112)
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_dynamic_ai_ctf_dialog_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🎯 Nuevo Reto CTF Dinámico (IA)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showSelectorDialog) {
        val isGenerating = dynamicCtfState is DynamicCtfUiState.Generating
        val errorState = dynamicCtfState as? DynamicCtfUiState.Error

        Dialog(
            onDismissRequest = {
                if (!isGenerating) {
                    onResetState()
                    showSelectorDialog = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = !isGenerating,
                dismissOnClickOutside = !isGenerating,
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CyberSurface,
                border = BorderStroke(1.5.dp, CyberCyan.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "🎯 Nuevo Reto CTF Dinámico",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "Elige tema y dificultad para tu misión de 3 pasos",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )
                        }
                        IconButton(
                            onClick = {
                                if (!isGenerating) {
                                    onResetState()
                                    showSelectorDialog = false
                                }
                            },
                            enabled = !isGenerating,
                            modifier = Modifier.testTag("close_dynamic_ai_ctf_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar selector de reto CTF",
                                tint = if (isGenerating) CyberTextSecondary.copy(alpha = 0.4f) else CyberTextSecondary
                            )
                        }
                    }

                    // Topic selection
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "1. Tema de la auditoría defensiva",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = CyberCyan
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DynamicCtfTopic.entries.forEach { topic ->
                                val selected = topic == selectedTopic
                                FilterChip(
                                    selected = selected,
                                    enabled = !isGenerating,
                                    onClick = { selectedTopicName = topic.name },
                                    label = {
                                        Text(
                                            text = topic.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dynamic_ctf_topic_${topic.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyanContainer,
                                        selectedLabelColor = CyberCyan,
                                        containerColor = CyberSurfaceElevated,
                                        labelColor = CyberTextSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = !isGenerating,
                                        selected = selected,
                                        borderColor = CyberBorder,
                                        selectedBorderColor = CyberCyan
                                    )
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceElevated,
                            border = BorderStroke(1.dp, CyberBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Enfoque: ${selectedTopic.focusSummary}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Difficulty selection
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "2. Nivel de dificultad y recompensa",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = CyberGreen
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DynamicCtfDifficulty.entries.forEach { difficulty ->
                                val selected = difficulty == selectedDifficulty
                                FilterChip(
                                    selected = selected,
                                    enabled = !isGenerating,
                                    onClick = { selectedDifficultyName = difficulty.name },
                                    label = {
                                        Text(
                                            text = "${difficulty.label} · +${difficulty.xpReward} XP",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dynamic_ctf_difficulty_${difficulty.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberGreenContainer,
                                        selectedLabelColor = CyberGreen,
                                        containerColor = CyberSurfaceElevated,
                                        labelColor = CyberTextSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = !isGenerating,
                                        selected = selected,
                                        borderColor = CyberBorder,
                                        selectedBorderColor = CyberGreen
                                    )
                                )
                            }
                        }
                    }

                    // Generating status
                    if (dynamicCtfState is DynamicCtfUiState.Generating) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyberCyanContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = CyberCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Diseñando misión con Gemini...",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = "Creando 3 pasos de ${dynamicCtfState.topic.label} (${dynamicCtfState.difficulty.label}), salidas realistas y FLAG{...}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Error feedback
                    if (errorState != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyberRedContainer,
                            border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error al generar misión",
                                    tint = CyberRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = errorState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextPrimary
                                )
                            }
                        }
                    }

                    // Footer buttons
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onResetState()
                                showSelectorDialog = false
                            },
                            enabled = !isGenerating,
                            border = BorderStroke(1.dp, CyberBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cancel_dynamic_ai_ctf_button")
                        ) {
                            Text(
                                text = "Cancelar",
                                color = CyberTextSecondary,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                textAlign = TextAlign.Center
                            )
                        }

                        Button(
                            onClick = { onGenerate(selectedTopic, selectedDifficulty) },
                            enabled = !isGenerating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberGreen,
                                contentColor = Color(0xFF062112),
                                disabledContainerColor = CyberSurfaceElevated,
                                disabledContentColor = CyberTextSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("generate_dynamic_ai_ctf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isGenerating) "Generando..." else "Generar Misión (3 Pasos)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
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
