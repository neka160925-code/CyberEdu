package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TermuxBridge
import com.example.data.TermuxLaunchResult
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

private data class TermuxWizardState(
    val command: String,
    val reason: String,
    val isTermuxMissing: Boolean
)

@Composable
fun rememberTermuxCommandLauncher(): (String) -> Unit {
    val context = LocalContext.current
    val bridge = remember(context) { TermuxBridge(context) }
    var pendingCommand by remember { mutableStateOf<String?>(null) }
    var wizardState by remember { mutableStateOf<TermuxWizardState?>(null) }

    fun handleResult(result: TermuxLaunchResult) {
        when (result) {
            is TermuxLaunchResult.Launched -> {
                wizardState = null
                Toast.makeText(
                    context,
                    "Abriendo Termux Real con: ${result.command.take(40)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
            is TermuxLaunchResult.TermuxNotInstalled -> {
                wizardState = TermuxWizardState(
                    command = result.command,
                    reason = "No se detectó Termux (com.termux) instalado en este teléfono. Instálalo desde F-Droid o GitHub Releases y sigue estos 2 pasos.",
                    isTermuxMissing = true
                )
            }
            is TermuxLaunchResult.PermissionRequired -> {
                wizardState = TermuxWizardState(
                    command = result.command,
                    reason = "Falta conceder el permiso com.termux.permission.RUN_COMMAND para ejecutar comandos en Termux.",
                    isTermuxMissing = false
                )
            }
            is TermuxLaunchResult.SetupWizardRequired -> {
                wizardState = TermuxWizardState(
                    command = result.command,
                    reason = result.reason,
                    isTermuxMissing = false
                )
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val cmd = pendingCommand
        pendingCommand = null
        if (granted && !cmd.isNullOrBlank()) {
            handleResult(bridge.executeInTermux(cmd))
        } else if (!cmd.isNullOrBlank()) {
            wizardState = TermuxWizardState(
                command = cmd,
                reason = "Android requiere activar el permiso adicional de Termux manualmente desde Ajustes de la aplicación.",
                isTermuxMissing = false
            )
        }
    }

    fun launchCommand(command: String) {
        val clean = command.trim()
        if (clean.isEmpty()) return
        when (val res = bridge.executeInTermux(clean)) {
            is TermuxLaunchResult.PermissionRequired -> {
                pendingCommand = clean
                permissionLauncher.launch(TermuxBridge.TERMUX_RUN_COMMAND_PERMISSION)
            }
            else -> handleResult(res)
        }
    }

    wizardState?.let { state ->
        TermuxSetupWizardDialog(
            command = state.command,
            reason = state.reason,
            isTermuxMissing = state.isTermuxMissing,
            onCopySetupCommand = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(
                    ClipData.newPlainText(
                        "Termux allow-external-apps",
                        TermuxBridge.SETUP_EXTERNAL_APPS_COMMAND
                    )
                )
                Toast.makeText(context, "Comando copiado para pegar en Termux", Toast.LENGTH_SHORT).show()
            },
            onOpenTermux = {
                val launchIntent = bridge.createLaunchTermuxIntent()
                if (launchIntent != null) {
                    runCatching { context.startActivity(launchIntent) }
                } else {
                    Toast.makeText(context, "Termux no está instalado todavía.", Toast.LENGTH_SHORT).show()
                }
            },
            onOpenAppSettings = {
                runCatching { context.startActivity(bridge.createAppSettingsIntent()) }
            },
            onRequestPermissionAgain = {
                pendingCommand = state.command
                permissionLauncher.launch(TermuxBridge.TERMUX_RUN_COMMAND_PERMISSION)
            },
            onRetryCommand = {
                launchCommand(state.command)
            },
            onDismiss = { wizardState = null }
        )
    }

    return ::launchCommand
}

@Composable
fun RunInTermuxButton(
    command: String,
    onRunInTermux: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "▶ Ejecutar en Termux Real",
    testTag: String = "run_in_termux_button",
    compact: Boolean = false
) {
    OutlinedButton(
        onClick = { onRunInTermux(command) },
        enabled = command.isNotBlank(),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        contentPadding = if (compact) PaddingValues(horizontal = 8.dp, vertical = 4.dp) else PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CyberCyanContainer.copy(alpha = 0.35f),
            contentColor = CyberCyan
        )
    ) {
        Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = "Ejecutar en Termux Real",
            modifier = Modifier.size(16.dp)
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TermuxSetupWizardDialog(
    command: String,
    reason: String,
    isTermuxMissing: Boolean,
    onCopySetupCommand: () -> Unit,
    onOpenTermux: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRequestPermissionAgain: () -> Unit,
    onRetryCommand: () -> Unit,
    onDismiss: () -> Unit
) {
    var copied by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("termux_setup_wizard_dialog"),
            shape = RoundedCornerShape(18.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            imageVector = Icons.Default.Terminal,
                            contentDescription = "Asistente puente Termux",
                            tint = CyberCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Configurar Puente con Termux",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("termux_wizard_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar asistente de Termux",
                            tint = CyberTextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyberAmberContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = CyberAmber,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                    }
                }

                // Paso 1: Habilitar allow-external-apps en Termux
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceElevated,
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadge(
                            text = "PASO 1 · HABILITAR EN TERMUX",
                            accentColor = CyberGreen,
                            containerColor = CyberGreenContainer
                        )
                        Text(
                            text = "Copia y pega este comando dentro de Termux para permitir que CyberLab AI envíe comandos de forma segura:",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        TerminalCodeBox(
                            title = "termux.properties",
                            code = TermuxBridge.SETUP_EXTERNAL_APPS_COMMAND
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    copied = true
                                    onCopySetupCommand()
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("termux_wizard_copy_cmd"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGreen,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (copied) "¡Copiado!" else "Copiar comando",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (!isTermuxMissing) {
                                OutlinedButton(
                                    onClick = onOpenTermux,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("termux_wizard_open_termux"),
                                    border = BorderStroke(1.dp, CyberCyan)
                                ) {
                                    Text(
                                        text = "Abrir Termux",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        textAlign = TextAlign.Center,
                                        color = CyberCyan
                                    )
                                }
                            }
                        }
                    }
                }

                // Paso 2: Activar permiso adicional en Ajustes de Android
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceElevated,
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadge(
                            text = "PASO 2 · PERMISOS ADICIONALES",
                            accentColor = CyberCyan,
                            containerColor = CyberCyanContainer
                        )
                        Text(
                            text = "Ve a Ajustes > Aplicaciones > CyberLab AI > Permisos > Permisos adicionales y activa \"Ejecutar comandos en el entorno de Termux\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenAppSettings,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("termux_wizard_open_settings"),
                                border = BorderStroke(1.dp, CyberCyan)
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Abrir Ajustes",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    textAlign = TextAlign.Center,
                                    color = CyberCyan
                                )
                            }
                            if (!isTermuxMissing) {
                                OutlinedButton(
                                    onClick = onRequestPermissionAgain,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("termux_wizard_request_perm"),
                                    border = BorderStroke(1.dp, CyberAmber)
                                ) {
                                    Text(
                                        text = "Pedir permiso",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        textAlign = TextAlign.Center,
                                        color = CyberAmber
                                    )
                                }
                            }
                        }
                    }
                }

                if (command.isNotBlank() && !isTermuxMissing) {
                    Button(
                        onClick = onRetryCommand,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("termux_wizard_retry_cmd"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = CyberBackground
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reintentar en Termux Real", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
