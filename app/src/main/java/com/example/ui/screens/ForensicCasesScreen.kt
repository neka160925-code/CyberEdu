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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Terminal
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AndroidSecurityCheckItem
import com.example.data.ForensicCase
import com.example.model.PracticeTarget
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
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForensicCasesScreen(
    cases: List<ForensicCase>,
    checklistItems: List<AndroidSecurityCheckItem>,
    checkedChecklistIds: Set<String>,
    onBack: () -> Unit,
    onToggleChecklistItem: (String) -> Unit,
    onLaunchTool: (PracticeTarget?, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val solvedCount = cases.count { it.isSolved }
    val checkedCount = checkedChecklistIds.size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Casos Prácticos Forenses",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Investigación guiada + Checklist real Android",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("forensic_back_btn")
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
                .background(CyberBackground),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Policy, contentDescription = null, tint = CyberCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Misiones de Investigación", style = MaterialTheme.typography.titleMedium)
                            }
                            StatusBadge(
                                text = "$solvedCount/${cases.size} resueltos",
                                accentColor = if (solvedCount == cases.size) CyberGreen else CyberCyan,
                                containerColor = if (solvedCount == cases.size) CyberGreenContainer else CyberCyanContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Combina la Terminal Linux, la consola Python y el Módem Virtual (192.168.1.254) para resolver cada incidente (+150 XP por caso).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(cases, key = { it.id }) { forensicCase ->
                    ForensicCaseCard(
                        forensicCase = forensicCase,
                        onLaunchStep = { target, payload -> onLaunchTool(target, payload) }
                    )
                }

                item {
                    CyberCard(borderColor = CyberGreen.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = CyberGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Checklist de Seguridad Real Android", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Aplica estas medidas reales en tu teléfono (+100 XP)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberCyan
                                    )
                                }
                            }
                            StatusBadge(
                                text = "$checkedCount/${checklistItems.size}",
                                accentColor = if (checkedCount == checklistItems.size) CyberGreen else CyberAmber,
                                containerColor = if (checkedCount == checklistItems.size) CyberGreenContainer else CyberAmberContainer
                            )
                        }
                    }
                }

                items(checklistItems, key = { it.id }) { item ->
                    val checked = item.id in checkedChecklistIds
                    AndroidChecklistCard(
                        item = item,
                        checked = checked,
                        onToggle = { onToggleChecklistItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ForensicCaseCard(
    forensicCase: ForensicCase,
    onLaunchStep: (PracticeTarget?, String) -> Unit
) {
    val accent = if (forensicCase.isSolved) CyberGreen else CyberCyan
    CyberCard(borderColor = accent.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${forensicCase.codeName} · +${forensicCase.xpReward} XP",
                style = MaterialTheme.typography.labelMedium,
                color = CyberAmber
            )
            StatusBadge(
                text = if (forensicCase.isSolved) "RESUELTO" else "${forensicCase.steps.count { it.isCompleted }}/${forensicCase.steps.size} pasos",
                accentColor = if (forensicCase.isSolved) CyberGreen else CyberCyan,
                containerColor = if (forensicCase.isSolved) CyberGreenContainer else CyberCyanContainer
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = forensicCase.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = forensicCase.scenario,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            forensicCase.steps.forEach { step ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (step.isCompleted) CyberGreen.copy(alpha = 0.45f) else CyberBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (step.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (step.isCompleted) "Paso completado" else "Paso pendiente",
                                tint = if (step.isCompleted) CyberGreen else CyberCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (step.isCompleted) CyberGreen else MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step.instruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!step.isCompleted) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val btnIcon = when (step.toolTarget) {
                                PracticeTarget.TERMINAL -> Icons.Default.Terminal
                                PracticeTarget.PYTHON -> Icons.Default.Code
                                else -> Icons.Default.Router
                            }
                            val btnLabel = when (step.toolTarget) {
                                PracticeTarget.TERMINAL -> "Abrir en Terminal"
                                PracticeTarget.PYTHON -> "Abrir en Python"
                                else -> "Ir al Lab Módem"
                            }
                            OutlinedButton(
                                onClick = { onLaunchStep(step.toolTarget, step.toolPayload) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("forensic_step_btn_${step.id}"),
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                            ) {
                                Icon(btnIcon, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(btnLabel, color = CyberCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AndroidChecklistCard(
    item: AndroidSecurityCheckItem,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .testTag("android_check_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        color = CyberSurface,
        border = BorderStroke(
            1.dp,
            if (checked) CyberGreen.copy(alpha = 0.55f) else CyberBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (checked) "Verificado" else "Pendiente",
                tint = if (checked) CyberGreen else CyberCyan,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (checked) CyberGreen else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    StatusBadge(
                        text = item.category,
                        accentColor = CyberCyan,
                        containerColor = CyberCyanContainer
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
