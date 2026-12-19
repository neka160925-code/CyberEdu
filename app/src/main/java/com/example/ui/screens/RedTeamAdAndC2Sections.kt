package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdTacticalOption
import com.example.data.RedTeamOpsRepository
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
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.roundToInt

@Composable
fun ActiveDirectorySimulatorSection(
    solvedStepIds: Set<String>,
    isSocLockedOut: Boolean,
    onApplyTacticalChoice: (stepId: String, option: AdTacticalOption) -> Unit,
    onAskMentor: (String) -> Unit
) {
    val nodes = remember { RedTeamOpsRepository.getAdGraphNodes() }
    val steps = remember { RedTeamOpsRepository.getAdAttackSteps() }
    var selectedNodeId by rememberSaveable { mutableStateOf("usr_estandar") }
    var feedbackByStep by remember { mutableStateOf<Map<String, Pair<Boolean, String>>>(emptyMap()) }

    val unlockedNodeIds = remember(solvedStepIds) {
        buildSet {
            add("usr_estandar")
            steps.forEach { step ->
                if (step.id in solvedStepIds) add(step.targetNodeId)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CyberCard(borderColor = CyberCyan.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountTree, contentDescription = "Mapa Active Directory", tint = CyberCyan, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Simulador Active Directory (BloodHound)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
                StatusBadge(
                    text = "${solvedStepIds.size}/${steps.size}",
                    accentColor = if (solvedStepIds.size == steps.size) CyberGreen else CyberCyan,
                    containerColor = if (solvedStepIds.size == steps.size) CyberGreenContainer else CyberCyanContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Mapa visual conceptual de confianza en dominio corporativo. Selecciona decisiones sigilosas para avanzar desde Usuario Estándar hasta DC-01 (Domain Admin) sin disparar el SOC.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Visual AD Graph Canvas
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberBackground,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        for (i in 0 until nodes.size - 1) {
                            val from = nodes[i]
                            val to = nodes[i + 1]
                            val pathUnlocked = to.id in unlockedNodeIds
                            drawLine(
                                color = if (pathUnlocked) CyberGreen else CyberBorder,
                                start = Offset(from.xFraction * w, from.yFraction * h),
                                end = Offset(to.xFraction * w, to.yFraction * h),
                                strokeWidth = if (pathUnlocked) 6f else 3f,
                                pathEffect = if (pathUnlocked) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                            )
                        }
                        nodes.forEach { node ->
                            val cx = node.xFraction * w
                            val cy = node.yFraction * h
                            val unlocked = node.id in unlockedNodeIds
                            val isSelected = node.id == selectedNodeId
                            val nodeColor = when {
                                node.id == "dc_01" && unlocked -> CyberGreen
                                node.id == "dc_01" -> CyberAmber
                                unlocked -> CyberCyan
                                else -> CyberTextSecondary
                            }
                            if (isSelected) {
                                drawCircle(
                                    color = nodeColor.copy(alpha = 0.25f),
                                    radius = 30f,
                                    center = Offset(cx, cy)
                                )
                            }
                            drawCircle(
                                color = CyberSurfaceElevated,
                                radius = 20f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = nodeColor,
                                radius = 14f,
                                center = Offset(cx, cy)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        nodes.forEach { node ->
                            val unlocked = node.id in unlockedNodeIds
                            FilterChip(
                                selected = selectedNodeId == node.id,
                                onClick = { selectedNodeId = node.id },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                label = {
                                    Text(
                                        text = if (unlocked) "✓ ${node.label}" else node.label,
                                        fontFamily = JetBrainsMonoFontFamily
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (unlocked) CyberGreenContainer else CyberCyanContainer,
                                    selectedLabelColor = if (unlocked) CyberGreen else CyberCyan
                                )
                            )
                        }
                    }

                    val activeNode = nodes.firstOrNull { it.id == selectedNodeId } ?: nodes.first()
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Nodo seleccionado: ${activeNode.label} — ${activeNode.role}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }

        steps.forEach { step ->
            val isSolved = step.id in solvedStepIds
            val feedback = feedbackByStep[step.id]
            CyberCard(borderColor = if (isSolved) CyberGreen else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "Fase ${step.stepNumber} · ${step.mitreTag}",
                        accentColor = CyberAmber,
                        containerColor = CyberAmberContainer
                    )
                    if (isSolved) {
                        StatusBadge("Completada ✓", CyberGreen, CyberGreenContainer)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step.scenario,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                step.options.forEach { option ->
                    OutlinedButton(
                        onClick = {
                            if (!isSocLockedOut) {
                                feedbackByStep = feedbackByStep + (step.id to (option.isStealthy to option.feedback))
                                selectedNodeId = step.targetNodeId
                                onApplyTacticalChoice(step.id, option)
                            }
                        },
                        enabled = !isSocLockedOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("ad_opt_${option.id}"),
                        border = BorderStroke(
                            1.dp,
                            if (feedback != null && option.isStealthy && isSolved) CyberGreen else CyberBorder
                        )
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                    }
                }

                if (feedback != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (feedback.first) CyberGreenContainer.copy(alpha = 0.45f) else CyberRedContainer,
                        border = BorderStroke(1.dp, if (feedback.first) CyberGreen else CyberRed)
                    ) {
                        Text(
                            text = feedback.second,
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (feedback.first) CyberGreen else CyberRed
                        )
                    }
                }

                if (isSolved) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = step.defenseFix,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberCyan
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        onAskMentor("Explícame de forma ética y defensiva qué significa '${step.title}' (${step.mitreTag}) en Active Directory y cómo proteger el dominio.")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("ad_mentor_${step.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Mentor Ético AD",
                        tint = CyberAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ayuda del Mentor Ético", color = CyberAmber)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun C2PersistenceAndWafSection(
    completedIds: Set<String>,
    onMarkCompleted: (String, String) -> Unit,
    onAskMentor: (String) -> Unit
) {
    var sleepSecondsFloat by rememberSaveable { mutableFloatStateOf(30f) }
    var jitterPercentFloat by rememberSaveable { mutableFloatStateOf(25f) }
    val sleepSeconds = sleepSecondsFloat.roundToInt()
    val jitterPercent = jitterPercentFloat.roundToInt()
    val intervals = remember(sleepSeconds, jitterPercent) {
        RedTeamOpsRepository.calculateBeaconIntervals(sleepSeconds, jitterPercent)
    }

    val linuxCases = remember { RedTeamOpsRepository.getLinuxPersistenceCases() }
    val wafCases = remember { RedTeamOpsRepository.getWafEducationalCases() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Sleep & Jitter Simulator
        val c2Done = "c2_sleep_jitter" in completedIds
        CyberCard(borderColor = if (c2Done) CyberGreen else CyberCyan.copy(alpha = 0.6f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.SettingsEthernet, contentDescription = "Simulador C2", tint = CyberCyan, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Simulador C2: Sleep & Jitter (Telemetría)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
                if (c2Done) StatusBadge("Auditado ✓", CyberGreen, CyberGreenContainer)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Compara cómo un canal periódico (Jitter 0%) genera un pico periódico obvio para herramientas Blue Team (RITA/NetFlow), frente a intervalos variables.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Sleep base: ${sleepSeconds}s · Jitter: $jitterPercent%",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = if (jitterPercent == 0) CyberRed else CyberGreen
            )
            Slider(
                value = sleepSecondsFloat,
                onValueChange = { sleepSecondsFloat = it },
                valueRange = 5f..120f,
                modifier = Modifier.testTag("c2_sleep_slider"),
                colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
            )
            Slider(
                value = jitterPercentFloat,
                onValueChange = { jitterPercentFloat = it },
                valueRange = 0f..50f,
                modifier = Modifier.testTag("c2_jitter_slider"),
                colors = SliderDefaults.colors(thumbColor = CyberGreen, activeTrackColor = CyberGreen)
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberBackground,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    val maxBar = (intervals.maxOrNull() ?: 1f).coerceAtLeast(1f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(95.dp)
                    ) {
                        val barCount = intervals.size
                        val slot = size.width / barCount
                        val barW = slot * 0.56f
                        intervals.forEachIndexed { idx, sec ->
                            val frac = (sec / maxBar).coerceIn(0.15f, 1f)
                            val bh = size.height * frac
                            drawRoundRect(
                                color = if (jitterPercent == 0) CyberRed else CyberGreen,
                                topLeft = Offset(idx * slot + (slot - barW) / 2f, size.height - bh),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (jitterPercent == 0) {
                            "Alerta SOC Alta: Jitter 0% produce periodicidad exacta (${sleepSeconds}s constantes), detectable al instante por análisis espectral."
                        } else {
                            "Detección Blue Team: Con ${jitterPercent}% de Jitter (${intervals.joinToString("s, ")}s), el SOC usa correlación de destinos y análisis TLS JA3/sni."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (jitterPercent == 0) CyberRed else CyberCyan
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onMarkCompleted("c2_sleep_jitter", "Análisis Sleep & Jitter") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("c2_validate_sleep_jitter_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = CyberBackground)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (c2Done) "Telemetría C2 Auditada (+50 XP)" else "Registrar Análisis C2 & Blue Team", fontWeight = FontWeight.Bold)
            }
        }

        // 2. Linux Persistence Auditor
        val linDone = "c2_linux_persist" in completedIds
        CyberCard(borderColor = if (linDone) CyberGreen else CyberBorder) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auditoría de Persistencia Linux (cron · systemd · SSH)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (linDone) StatusBadge("Auditado ✓", CyberGreen, CyberGreenContainer)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                linuxCases.forEach { lc ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberBackground,
                        border = BorderStroke(1.dp, CyberBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(lc.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CyberCyan)
                            Text("Ruta: ${lc.artifactPath}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = CyberAmber)
                            Text(lc.mechanismSummary, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            TerminalCodeBox(title = "Auditoría Blue Team", code = lc.socDetectionCommand)
                            Text("Endurecimiento: ${lc.hardeningFix}", style = MaterialTheme.typography.bodySmall, color = CyberGreen)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onMarkCompleted("c2_linux_persist", "Auditoría Persistencia Linux") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("c2_validate_linux_persist_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
            ) {
                Text(if (linDone) "Persistencia Linux Completada ✓" else "Marcar Persistencia Linux Auditada", fontWeight = FontWeight.Bold)
            }
        }

        // 3. WAF Educational Comparator
        val wafDone = "c2_waf_defensive" in completedIds
        CyberCard(borderColor = if (wafDone) CyberGreen else CyberBorder) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Shield, contentDescription = "WAF Educativo", tint = CyberAmber, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WAF Defensivo vs Técnicas de Ofuscación",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
                if (wafDone) StatusBadge("Auditado ✓", CyberGreen, CyberGreenContainer)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                wafCases.forEach { wc ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberBackground,
                        border = BorderStroke(1.dp, CyberBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(wc.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CyberAmber)
                            Text("Concepto evaluado: ${wc.attackerConcept}", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                            Text("Cómo responde un WAF moderno: ${wc.whyModernWafBlocksIt}", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                            Text("Solución raíz en código: ${wc.definitiveCodeFix}", style = MaterialTheme.typography.bodySmall, color = CyberGreen)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onMarkCompleted("c2_waf_defensive", "Estudio WAF y Normalización") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("c2_validate_waf_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = CyberBackground)
                ) {
                    Text(
                        text = if (wafDone) "WAF Completado ✓" else "Completar Módulo WAF",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
                OutlinedButton(
                    onClick = {
                        onAskMentor("Explícame por qué un WAF moderno normaliza entradas antes de inspeccionarlas y por qué no sustituye nunca a las consultas parametrizadas.")
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("c2_waf_mentor_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Mentor Ético", tint = CyberAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Mentor",
                        color = CyberAmber,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
