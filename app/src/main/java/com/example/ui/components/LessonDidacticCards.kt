package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommandAnatomyEngine
import com.example.model.CourseLesson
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
import com.example.ui.theme.JetBrainsMonoFontFamily

private data class VisualFlowNode(
    val badge: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val container: Color
)

private data class EasierAlternativeExample(
    val title: String,
    val explanation: String,
    val takeaway: String
)

// =============================================================================
// BLOQUE 1: "💡 En Palabras Simples y Fundamento Técnico"
// =============================================================================
@Composable
fun SimpleWordsBlockCard(
    lesson: CourseLesson,
    modifier: Modifier = Modifier
) {
    var altExampleIndex by rememberSaveable(lesson.id) { mutableIntStateOf(-1) }
    var showExtraNotes by rememberSaveable(lesson.id) { mutableStateOf(false) }

    val easierExamples = remember(lesson.id, lesson.moduleId, lesson.title) {
        buildAlternativeExamples(lesson)
    }
    val deep = lesson.deepStudy

    CyberCard(
        modifier = modifier.testTag("lesson_block_1_card"),
        borderColor = CyberCyan.copy(alpha = 0.55f),
        containerColor = CyberSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(CyberCyanContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "En palabras simples y fundamento técnico",
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "BLOQUE 1 · ANALOGÍA Y FUNDAMENTO TÉCNICO",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = CyberCyan
                    )
                    Text(
                        text = "💡 En Palabras Simples y Fundamento Técnico",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Everyday analogy callout (~3 lines)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = CyberCyanContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Analogía cotidiana",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lesson.analogy,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = CyberTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Technical Paragraph 1: Internal architecture/protocol mechanics
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceElevated,
            border = BorderStroke(1.dp, CyberBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "⚙️ Funcionamiento interno (protocolo, arquitectura y permisos)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberGreen
                )
                Text(
                    text = deep?.technicalMechanismParagraph ?: lesson.explanation,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
                    color = CyberTextPrimary
                )
            }
        }

        if (deep != null) {
            Spacer(modifier = Modifier.height(8.dp))

            // Technical Paragraph 2: Why the security risk arises
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CyberAmberContainer.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "⚠️ Por qué surge el riesgo de seguridad",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberAmber
                    )
                    Text(
                        text = deep.securityRiskOriginParagraph,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
                        color = CyberTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Button: "🤔 Explícamelo con otro ejemplo"
        OutlinedButton(
            onClick = {
                altExampleIndex = (altExampleIndex + 1) % easierExamples.size
            },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("lesson_explain_easier_button"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.75f))
        ) {
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = CyberAmber,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (altExampleIndex == -1) {
                    "🤔 Explícamelo con otro ejemplo"
                } else {
                    "🤔 Ver otro ejemplo sencillo (${altExampleIndex + 1}/${easierExamples.size})"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = CyberAmber,
                textAlign = TextAlign.Center
            )
        }

        AnimatedVisibility(visible = altExampleIndex >= 0) {
            val currentAlt = easierExamples.getOrNull(altExampleIndex.coerceAtLeast(0))
            if (currentAlt != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .testTag("lesson_easier_example_card"),
                    shape = RoundedCornerShape(12.dp),
                    color = CyberAmberContainer.copy(alpha = 0.38f),
                    border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "✨ ${currentAlt.title}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CyberAmber
                        )
                        Text(
                            text = currentAlt.explanation,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "En resumen: ${currentAlt.takeaway}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CyberGreen
                        )
                    }
                }
            }
        }

        if (deep != null && lesson.explanation.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = { showExtraNotes = !showExtraNotes },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("lesson_toggle_full_theory_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (showExtraNotes) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showExtraNotes) "Ocultar síntesis rápida de repaso" else "Ver síntesis rápida de repaso",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
            }
            AnimatedVisibility(visible = showExtraNotes) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = CyberBackground.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Text(
                        text = lesson.explanation,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        color = CyberTextSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

// =============================================================================
// BLOQUE 2: "🗺️ Esquema Visual y Flujo Técnico"
// =============================================================================
@Composable
fun VisualFlowThreeCardsBlock(
    lesson: CourseLesson,
    modifier: Modifier = Modifier
) {
    val nodes = remember(lesson.id, lesson.moduleId, lesson.title) {
        buildThreeStageVisualFlow(lesson)
    }
    val deep = lesson.deepStudy
    var showAsciiDiagram by rememberSaveable(lesson.id) { mutableStateOf(false) }

    CyberCard(
        modifier = modifier.testTag("lesson_block_2_card"),
        borderColor = CyberGreen.copy(alpha = 0.45f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CyberGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Hub,
                    contentDescription = "Esquema visual y flujo técnico",
                    tint = CyberGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "BLOQUE 2 · ARQUITECTURA E INTERCAMBIO REAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = CyberGreen
                )
                Text(
                    text = "🗺️ Esquema Visual y Flujo Técnico",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useHorizontalRow = maxWidth >= 340.dp
            if (useHorizontalRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    nodes.forEachIndexed { idx, node ->
                        FlowStageNodeCard(
                            node = node,
                            modifier = Modifier.weight(1f)
                        )
                        if (idx < nodes.lastIndex) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "hacia",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    nodes.forEachIndexed { idx, node ->
                        FlowStageNodeCard(
                            node = node,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (idx < nodes.lastIndex) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "hacia",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (deep != null && deep.exchangeFlowSteps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Intercambio técnico paso a paso (Cliente ↔ Sistema)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                deep.exchangeFlowSteps.forEachIndexed { stepIdx, stepText ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurfaceElevated,
                        border = BorderStroke(1.dp, CyberBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(CyberCyanContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${stepIdx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberCyan
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                                color = CyberTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secure vs Exposed Configuration comparison
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = CyberGreenContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "✅ Cómo distinguir una configuración SEGURA",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberGreen
                        )
                        Text(
                            text = deep.secureIndicator,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                            color = CyberTextPrimary
                        )
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = CyberRedContainer.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🚨 Cómo identificar una configuración EXPUESTA",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberRed
                        )
                        Text(
                            text = deep.exposedIndicator,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                            color = CyberTextPrimary
                        )
                    }
                }
            }
        }

        if (lesson.diagram.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = { showAsciiDiagram = !showAsciiDiagram },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("lesson_toggle_ascii_diagram_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (showAsciiDiagram) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showAsciiDiagram) "Ocultar diagrama ASCII de paquetes" else "Ver diagrama ASCII de paquetes",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
            }
            AnimatedVisibility(visible = showAsciiDiagram) {
                TerminalCodeBox(
                    title = "esquema_${lesson.id}.txt",
                    code = lesson.diagram
                )
            }
        }
    }
}

@Composable
private fun FlowStageNodeCard(
    node: VisualFlowNode,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = node.container.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, node.accent.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(CyberBackground.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = node.icon,
                    contentDescription = node.badge,
                    tint = node.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = node.badge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = node.accent,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = node.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                ),
                color = CyberTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =============================================================================
// MINI-GLOSARIO TOCABLE: Diccionario rápido de términos técnicos
// =============================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TouchableMiniGlossaryCard(
    lesson: CourseLesson,
    modifier: Modifier = Modifier
) {
    val terms = remember(lesson.id, lesson.keyTerms) {
        if (lesson.keyTerms.isNotEmpty()) {
            lesson.keyTerms
        } else {
            listOf(
                "IP Local" to "Dirección numérica que identifica a tu dispositivo dentro de tu Wi-Fi.",
                "Puerto" to "Canal numerado donde escucha un servicio (por ejemplo, 443 para HTTPS)."
            )
        }
    }
    var selectedIndex by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, terms.lastIndex)
    val selectedTerm = terms[safeIndex]

    CyberCard(
        modifier = modifier,
        borderColor = CyberCyan.copy(alpha = 0.45f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CyberCyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Mini glosario",
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "DICCIONARIO RÁPIDO · TOCA UN TÉRMINO",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = CyberCyan
                )
                Text(
                    text = "📖 Mini-Glosario Interactivo",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            terms.forEachIndexed { idx, (term, _) ->
                val isSelected = idx == safeIndex
                val chipAccent = if (isSelected) CyberGreen else CyberCyan
                val chipBg = if (isSelected) CyberGreenContainer.copy(alpha = 0.65f) else CyberSurfaceElevated
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedIndex = idx }
                        .testTag("lesson_glossary_term_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = chipBg,
                        border = BorderStroke(1.dp, chipAccent.copy(alpha = if (isSelected) 0.9f else 0.45f))
                    ) {
                        Text(
                            text = if (isSelected) "✓ $term" else term,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = chipAccent,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lesson_glossary_definition_box"),
            shape = RoundedCornerShape(12.dp),
            color = CyberBackground.copy(alpha = 0.75f),
            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = selectedTerm.first,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = CyberGreen
                )
                Text(
                    text = selectedTerm.second,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = CyberTextPrimary
                )
            }
        }
    }
}

// =============================================================================
// BLOQUE 3: "🧩 Anatomía Detallada de Comandos y Lectura de Resultados"
// =============================================================================
@Composable
fun LessonCommandAnatomyBlock(
    lesson: CourseLesson,
    modifier: Modifier = Modifier
) {
    val primaryCommand = remember(lesson.id, lesson.codeOrCommandExample, lesson.practice.phases) {
        extractDisplayCommandForAnatomy(lesson)
    }
    val hasCliTokens = remember(primaryCommand) {
        primaryCommand.isNotBlank() && CommandAnatomyEngine.parseCommandAnatomy(primaryCommand).isNotEmpty()
    }
    val isPythonSnippet = remember(lesson.codeOrCommandExample) {
        lesson.codeOrCommandExample.contains("def ") ||
            lesson.codeOrCommandExample.contains("import ") ||
            lesson.codeOrCommandExample.contains("print(")
    }
    val deep = lesson.deepStudy
    var showLineByLine by rememberSaveable(lesson.id) { mutableStateOf(false) }

    CyberCard(
        modifier = modifier.testTag("lesson_block_3_card"),
        borderColor = CyberCyan.copy(alpha = 0.5f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CyberCyanContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPythonSnippet) Icons.Default.Code else Icons.Default.Terminal,
                    contentDescription = "Anatomía detallada de comandos y lectura de resultados",
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "BLOQUE 3 · COMANDOS, VARIANTES Y RESULTADOS",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = CyberCyan
                )
                Text(
                    text = "🧩 Anatomía Detallada de Comandos y Lectura de Resultados",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (hasCliTokens) {
            CommandAnatomyBreakdown(
                command = primaryCommand,
                headerLabel = "Desglose pieza por pieza del comando principal"
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        TerminalCodeBox(
            title = if (isPythonSnippet) "ejemplo_${lesson.id}.py" else "comando_${lesson.id}.sh",
            code = lesson.codeOrCommandExample
        )

        if (lesson.lineByLineBreakdown.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = { showLineByLine = !showLineByLine },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("lesson_toggle_line_by_line_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (showLineByLine) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = CyberGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showLineByLine) {
                        "Ocultar explicación línea por línea"
                    } else {
                        "Ver explicación línea por línea (${lesson.lineByLineBreakdown.size} líneas)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberGreen
                )
            }

            AnimatedVisibility(visible = showLineByLine) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lesson.lineByLineBreakdown.forEachIndexed { idx, (codeLine, meaning) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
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
                                    color = CyberTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Usage Variants (Basic & Advanced)
        if (deep != null && deep.commandVariants.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "⚡ Variantes de Uso (Básico y Avanzado)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                deep.commandVariants.forEachIndexed { vIdx, variant ->
                    val isAdvanced = vIdx > 0 || variant.levelLabel.contains("Avanzado", ignoreCase = true)
                    val accent = if (isAdvanced) CyberGreen else CyberCyan
                    val container = if (isAdvanced) CyberGreenContainer else CyberCyanContainer
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CyberSurfaceElevated,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusBadge(
                                    text = variant.levelLabel,
                                    accentColor = accent,
                                    containerColor = container
                                )
                                Text(
                                    text = variant.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyberTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = CyberBackground,
                                border = BorderStroke(1.dp, CyberBorder)
                            ) {
                                Text(
                                    text = "$ ${variant.command}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                            Text(
                                text = variant.purpose,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                                color = CyberTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Terminal Output Reading Guide ("📄 Interpretación de Salida")
        if (deep != null && deep.sampleTerminalOutput.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "📄 Interpretación de Salida",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = CyberGreen
            )
            Spacer(modifier = Modifier.height(6.dp))
            TerminalCodeBox(
                title = "salida_${lesson.id}.log",
                code = deep.sampleTerminalOutput
            )
            if (deep.outputInterpretations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    deep.outputInterpretations.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = CyberBackground.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = item.outputLine,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CyberCyan
                                )
                                Text(
                                    text = item.meaning,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                                    color = CyberTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// BLOQUE 4: "🛡️ Caso Real y Remediación Paso a Paso (Hardening)"
// =============================================================================
@Composable
fun BestPracticesBlockCard(
    lesson: CourseLesson,
    modifier: Modifier = Modifier
) {
    val deep = lesson.deepStudy

    CyberCard(
        modifier = modifier.testTag("lesson_block_4_card"),
        borderColor = CyberGreen.copy(alpha = 0.55f),
        containerColor = CyberSurface
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CyberGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Caso real y remediación paso a paso",
                    tint = CyberGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "BLOQUE 4 · INCIDENTE DOCUMENTADO Y HARDENING",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = CyberGreen
                )
                Text(
                    text = "🛡️ Caso Real y Remediación Paso a Paso (Hardening)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Documented Real-World Audit / Incident Case (always visible)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceElevated,
            border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = CyberAmber,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Caso real: ${lesson.caseStudy.title}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberAmber
                    )
                }
                if (deep != null && deep.documentedAuditCase.isNotBlank()) {
                    Text(
                        text = deep.documentedAuditCase,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                        color = CyberTextPrimary
                    )
                }
                Text(
                    text = "Escenario técnico: ${lesson.caseStudy.incidentScenario}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                    color = CyberTextSecondary
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = CyberRedContainer.copy(alpha = 0.38f),
                    border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Impacto evitado al remediar: ${lesson.caseStudy.impact}",
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = CyberRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Pasos concretos de mitigación y endurecimiento",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CyberGreen
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            lesson.caseStudy.defenseSteps.forEachIndexed { stepIdx, step ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = CyberGreenContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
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
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                            color = CyberTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (deep != null && deep.hardeningConfigSnippet.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "🔧 Configuración segura de referencia",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            TerminalCodeBox(
                title = "hardening_${lesson.id}.conf",
                code = deep.hardeningConfigSnippet
            )
        }

        if (deep != null && deep.verificationCommand.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CyberGreenContainer.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "✅ Comando de verificación posterior al hardening",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberGreen
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = CyberBackground,
                        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "$ ${deep.verificationCommand}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = CyberGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Text(
                        text = "Qué debes confirmar: ${deep.verificationExpectedResult}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                        color = CyberTextPrimary
                    )
                }
            }
        }
    }
}

// =============================================================================
// HELPERS PUROS DE PRESENTACIÓN (No modifican datos de labs ni simulador)
// =============================================================================
private fun extractEverydaySummary(explanation: String): String {
    val clean = explanation.trim().replace(Regex("\\s+"), " ")
    if (clean.length <= 220) return clean
    val firstSentenceEnd = clean.indexOf(". ")
    if (firstSentenceEnd in 40..240) {
        val secondSentenceEnd = clean.indexOf(". ", firstSentenceEnd + 2)
        return if (secondSentenceEnd in (firstSentenceEnd + 20)..310) {
            clean.substring(0, secondSentenceEnd + 1)
        } else {
            clean.substring(0, firstSentenceEnd + 1)
        }
    }
    return clean.take(220).trimEnd() + "…"
}

private fun extractDisplayCommandForAnatomy(lesson: CourseLesson): String {
    val codeLines = lesson.codeOrCommandExample
        .lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("//") && !it.startsWith("<!--") }

    val cliLine = codeLines.firstOrNull { line ->
        val firstToken = line.substringBefore(" ").lowercase()
        firstToken in setOf(
            "nmap", "ping", "ifconfig", "ip", "arp", "ss", "netstat", "curl",
            "grep", "cat", "ls", "nslookup", "dig", "tcpdump", "iptables", "ufw",
            "traceroute", "sha256sum", "exiftool", "chmod", "systemctl", "openssl",
            "iwlist", "file", "xxd", "strings", "adb", "python3", "python", "sed", "passwd", "whoami",
            "gobuster", "dirb", "nginx"
        )
    }
    if (cliLine != null) return cliLine

    // Fallback to the first phase reference command ONLY if no CLI example exists in the theory snippet
    return lesson.practice.phases.firstOrNull()?.referenceCommand.orEmpty()
}

private fun buildThreeStageVisualFlow(lesson: CourseLesson): List<VisualFlowNode> {
    return when (lesson.moduleId.lowercase()) {
        "mod1" -> listOf(
            VisualFlowNode("Equipo Local", "Tu PC o teléfono (192.168.1.10)", Icons.Default.Computer, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Envía consulta (IP, DNS o puertos)", Icons.Default.Hub, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Router o servidor responde", Icons.Default.Router, CyberGreen, CyberGreenContainer)
        )
        "mod2" -> listOf(
            VisualFlowNode("Equipo Local", "Tu script Python en consola", Icons.Default.Code, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Analiza logs, puertos o claves", Icons.Default.Hub, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Reporte claro de alertas", Icons.Default.VerifiedUser, CyberGreen, CyberGreenContainer)
        )
        "mod3" -> listOf(
            VisualFlowNode("Equipo Local", "Terminal de auditoría autorizada", Icons.Default.Terminal, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Descubre hosts y servicios", Icons.Default.Hub, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Router y equipos de CasaLab", Icons.Default.Router, CyberGreen, CyberGreenContainer)
        )
        "mod4" -> listOf(
            VisualFlowNode("Equipo Local", "Panel admin y reglas locales", Icons.Default.Computer, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Firewall SPI y cifrado WPA3", Icons.Default.Shield, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Red Wi-Fi protegida", Icons.Default.VerifiedUser, CyberGreen, CyberGreenContainer)
        )
        "mod5" -> listOf(
            VisualFlowNode("Equipo Local", "Correo o enlace recibido", Icons.Default.Computer, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Verifica DNS, SPF, DKIM y TLS", Icons.Default.Dns, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Identidad real comprobada", Icons.Default.VerifiedUser, CyberGreen, CyberGreenContainer)
        )
        "mod6" -> listOf(
            VisualFlowNode("Equipo Local", "Navegador o cliente HTTP", Icons.Default.Computer, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "HTTPS, CSP y consultas seguras", Icons.Default.Security, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Aplicación Web protegida", Icons.Default.Dns, CyberGreen, CyberGreenContainer)
        )
        "mod7" -> listOf(
            VisualFlowNode("Equipo Local", "Foto, PDF o archivo original", Icons.Default.Computer, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Revisa EXIF, firma y SHA-256", Icons.Default.Hub, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Archivo limpio y verificable", Icons.Default.VerifiedUser, CyberGreen, CyberGreenContainer)
        )
        "mod8" -> listOf(
            VisualFlowNode("Equipo Local", "Registros (auth.log) e IOCs", Icons.Default.Terminal, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Script Blue Team correlaciona", Icons.Default.Code, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Bloqueo rápido y reporte", Icons.Default.Shield, CyberGreen, CyberGreenContainer)
        )
        "mod9" -> listOf(
            VisualFlowNode("Equipo Local", "Tu teléfono Android", Icons.Default.Smartphone, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Audita permisos, TLS y USB", Icons.Default.Security, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Apps y datos protegidos", Icons.Default.VerifiedUser, CyberGreen, CyberGreenContainer)
        )
        "mod10" -> listOf(
            VisualFlowNode("Equipo Local", "Navegador / curl / gobuster", Icons.Default.Computer, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Auditoría HTTP · OWASP Lab", Icons.Default.Security, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "portal-auditoria.lab endurecido", Icons.Default.Dns, CyberGreen, CyberGreenContainer)
        )
        else -> listOf(
            VisualFlowNode("Equipo Local", "Tu dispositivo de práctica", Icons.Default.Computer, CyberCyan, CyberCyanContainer),
            VisualFlowNode("Proceso de Red", "Diagnóstico y verificación", Icons.Default.Hub, CyberAmber, CyberAmberContainer),
            VisualFlowNode("Destino", "Entorno seguro y validado", Icons.Default.VerifiedUser, CyberGreen, CyberGreenContainer)
        )
    }
}

private fun buildAlternativeExamples(lesson: CourseLesson): List<EasierAlternativeExample> {
    val firstStep = lesson.caseStudy.defenseSteps.firstOrNull()
        ?: "Verifica siempre la configuración antes de confiar en un servicio."
    val moduleExample = when (lesson.moduleId.lowercase()) {
        "mod1" -> EasierAlternativeExample(
            title = "Ejemplo del edificio de apartamentos",
            explanation = "Imagina que tu red Wi-Fi es un edificio: cada aparato tiene un número de departamento (IP), el portero que te conecta con la calle es el Router (Gateway) y las puertas de cada servicio son los Puertos.",
            takeaway = "Saber qué puertas están abiertas te permite cerrar las que no necesitas."
        )
        "mod2" -> EasierAlternativeExample(
            title = "Ejemplo de la receta de cocina automática",
            explanation = "Un script de Python es como una receta paso a paso que le das a un asistente incansable: en lugar de revisar mil líneas de texto a ojo, el programa busca errores o alertas en un segundo.",
            takeaway = "Automatizar tareas repetitivas te ahorra tiempo y evita errores humanos."
        )
        "mod3" -> EasierAlternativeExample(
            title = "Ejemplo del inventario nocturno de tu casa",
            explanation = "Auditar tu red es como dar una vuelta por casa antes de dormir para comprobar quién está adentro, qué ventanas quedaron abiertas y si la cerradura de fábrica sigue puesta.",
            takeaway = "No puedes proteger lo que primero no sabes que existe en tu red."
        )
        "mod4" -> EasierAlternativeExample(
            title = "Ejemplo de cambiar las cerraduras nuevas",
            explanation = "El hardening es como mudarte a una casa y cambiar la chapa de fábrica, poner una llave moderna (WPA3) y cerrar la puerta trasera (puerto WAN 8080) que nadie usa.",
            takeaway = "Desactivar lo innecesario reduce de golpe casi todos los riesgos comunes."
        )
        "mod5" -> EasierAlternativeExample(
            title = "Ejemplo del repartidor en la puerta",
            explanation = "Si alguien toca diciendo que viene del banco, no le entregas tus llaves solo por su uniforme: verificas su identificación oficial (DNS, SPF/DMARC y certificado TLS).",
            takeaway = "Comprobar el remitente real y usar MFA bloquea la mayoría de engaños."
        )
        "mod6" -> EasierAlternativeExample(
            title = "Ejemplo de la ventanilla con formulario cerrado",
            explanation = "En una página segura, los datos que escribe una persona van en casillas separadas (consultas parametrizadas) y nunca se mezclan con las órdenes internas del sistema.",
            takeaway = "Separar datos de instrucciones y activar cabeceras seguras blinda cualquier sitio web."
        )
        "mod7" -> EasierAlternativeExample(
            title = "Ejemplo de la etiqueta invisible en un sobre",
            explanation = "Una foto o documento suele llevar una etiqueta invisible pegada atrás con tu modelo de cámara, fecha y ubicación GPS. Limpiar metadatos es despegar esa etiqueta antes de enviarlo.",
            takeaway = "Verificar la firma real del archivo y limpiar metadatos protege tu privacidad."
        )
        "mod8" -> EasierAlternativeExample(
            title = "Ejemplo de la alarma inteligente de tienda",
            explanation = "Un monitor Blue Team vigila la puerta automáticamente: si alguien prueba la llave equivocada varias veces seguidas, dispara la alerta y bloquea el acceso sin esperar horas.",
            takeaway = "Medir umbrales y comparar huellas SHA-256 detecta cambios al instante."
        )
        "mod9" -> EasierAlternativeExample(
            title = "Ejemplo de las llaves que prestas a una app",
            explanation = "Instalar una app de linterna que pide leer tus mensajes o controlar tu pantalla es como darle las llaves de tu caja fuerte a un jardinero. Solo concede los permisos que realmente usa.",
            takeaway = "Revisar permisos, usar HTTPS y apagar depuración USB mantiene seguro tu móvil."
        )
        "mod10" -> EasierAlternativeExample(
            title = "Ejemplo de la recepción de un hotel auditado",
            explanation = "Auditar un sitio web (portal-auditoria.lab) es revisar cuatro puertas del edificio: cerrar cuartos traseros (/.env y /respaldo), comprobar que cada llave abra solo su habitación (IDOR), recibir pedidos en casillas separadas (consultas parametrizadas) y colocar reglas visibles en la entrada (cabeceras HTTP y cookies seguras).",
            takeaway = "Probar rutas, parámetros y cabeceras antes de publicar evita los fallos OWASP más comunes."
        )
        else -> EasierAlternativeExample(
            title = "Ejemplo cotidiano simplificado",
            explanation = "Piensa en este tema como una lista de revisión preventiva: primero observas cómo funciona tu sistema, luego detectas lo que sobra y finalmente aplicas la configuración segura.",
            takeaway = firstStep
        )
    }

    val practicalExample = EasierAlternativeExample(
        title = "En la práctica real de esta clase",
        explanation = "En '${lesson.title}', el riesgo real aparece en situaciones como: ${lesson.caseStudy.title}. La forma más simple de evitarlo empieza por una regla clara.",
        takeaway = firstStep
    )

    return listOf(moduleExample, practicalExample)
}
