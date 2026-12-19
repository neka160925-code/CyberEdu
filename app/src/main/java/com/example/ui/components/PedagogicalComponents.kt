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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommandAnatomyEngine
import com.example.data.CommandTokenBlock
import com.example.data.CommandTokenRole
import com.example.data.FriendlyCommandDiagnostic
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
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandAnatomyBreakdown(
    command: String,
    modifier: Modifier = Modifier,
    headerLabel: String = "Anatomía del comando",
    insertButtonLabel: String? = null,
    insertTestTag: String? = null,
    onInsertCommand: ((String) -> Unit)? = null
) {
    val blocks = remember(command) { CommandAnatomyEngine.parseCommandAnatomy(command) }
    if (blocks.isEmpty()) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberSurfaceElevated.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = headerLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )

            // Visual color-coded token pills
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                blocks.forEach { block ->
                    val (accent, container) = roleColors(block.role)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = container,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = block.role.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Text(
                                text = block.token,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CyberTextPrimary
                            )
                        }
                    }
                }
            }

            // Everyday Spanish explanation per block
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                blocks.forEach { block ->
                    val (accent, _) = roleColors(block.role)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = block.token,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "→ ${block.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (onInsertCommand != null && insertButtonLabel != null) {
                OutlinedButton(
                    onClick = { onInsertCommand(command) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .then(if (insertTestTag != null) Modifier.testTag(insertTestTag) else Modifier),
                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = CyberGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = insertButtonLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        textAlign = TextAlign.Center,
                        color = CyberGreen
                    )
                }
            }
        }
    }
}

@Composable
fun FriendlyCommandHelpCard(
    diagnostic: FriendlyCommandDiagnostic,
    onAutocomplete: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "auto_help"
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card"),
        shape = RoundedCornerShape(14.dp),
        color = CyberAmberContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Ayuda automática",
                        tint = CyberAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ayuda sin estrés · ${diagnostic.headline}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CyberAmber
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("${testTagPrefix}_dismiss")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar ayuda automática",
                        tint = CyberTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = diagnostic.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextPrimary
            )

            CommandAnatomyBreakdown(
                command = diagnostic.suggestedCommand,
                headerLabel = "Comando sugerido paso a paso"
            )

            Button(
                onClick = { onAutocomplete(diagnostic.suggestedCommand) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_autocomplete_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                Icon(
                    imageVector = Icons.Default.AutoFixHigh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Autocompletar comando correcto",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun FreeExplorationToggleBar(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "free_exploration_switch"
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) CyberCyanContainer.copy(alpha = 0.4f) else CyberSurface,
        border = BorderStroke(
            1.dp,
            if (enabled) CyberCyan.copy(alpha = 0.6f) else CyberBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (enabled) Icons.Default.LockOpen else Icons.Default.Explore,
                    contentDescription = "Modo exploración libre",
                    tint = if (enabled) CyberCyan else CyberTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Desbloquear vista libre",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = if (enabled) {
                            "Vista libre activa: puedes entrar a cualquier nivel y laboratorio."
                        } else {
                            "Ruta progresiva activa (Niveles 1–4) para avanzar sin saturarte."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }

            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CyberBackground,
                    checkedTrackColor = CyberCyan,
                    uncheckedThumbColor = CyberTextSecondary,
                    uncheckedTrackColor = CyberSurfaceElevated
                )
            )
        }
    }
}

private fun roleColors(role: CommandTokenRole): Pair<Color, Color> = when (role) {
    CommandTokenRole.TOOL -> CyberGreen to CyberGreenContainer.copy(alpha = 0.65f)
    CommandTokenRole.FLAG -> CyberAmber to CyberAmberContainer.copy(alpha = 0.55f)
    CommandTokenRole.TARGET -> CyberCyan to CyberCyanContainer.copy(alpha = 0.6f)
    CommandTokenRole.ARGUMENT -> CyberTextPrimary to CyberSurface
}
