package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceKind
import com.example.model.LabMission
import com.example.model.RouterLabState
import com.example.model.VirtualDevice
import com.example.model.WifiEncryption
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
import com.example.ui.theme.CyberRed
import com.example.ui.theme.CyberRedContainer
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RouterLabScreen(
    labState: RouterLabState,
    onScanNetwork: () -> Unit,
    onLoginAdmin: (String, String) -> Boolean,
    onLogoutAdmin: () -> Unit,
    onUpdateAdminPassword: (String) -> String?,
    onSelectEncryption: (WifiEncryption) -> Unit,
    onToggleWps: (Boolean) -> Unit,
    onToggleFirewall: (Boolean) -> Unit,
    onToggleRemoteWan: (Boolean) -> Unit,
    onToggleGuestIsolation: (Boolean) -> Unit,
    onToggleBlockDevice: (String, Boolean) -> Unit,
    onInspectInTerminal: (String) -> Unit,
    onAskMentorHint: (String) -> Unit,
    onResetLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RouterSecurityOverviewCard(
                    labState = labState,
                    onScanNetwork = onScanNetwork,
                    onResetLab = onResetLab
                )
            }

            item {
                Text(
                    text = "Misiones Éticas del Módem",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(labState.missions, key = { it.id }) { mission ->
                MissionCard(
                    mission = mission,
                    onAskHint = { onAskMentorHint("Dame una pista paso a paso y en lenguaje sencillo para ${mission.hintTopic}") }
                )
            }

            item {
                VirtualRouterAdminPanelCard(
                    labState = labState,
                    onLoginAdmin = onLoginAdmin,
                    onLogoutAdmin = onLogoutAdmin,
                    onUpdateAdminPassword = onUpdateAdminPassword,
                    onSelectEncryption = onSelectEncryption,
                    onToggleWps = onToggleWps,
                    onToggleFirewall = onToggleFirewall,
                    onToggleRemoteWan = onToggleRemoteWan,
                    onToggleGuestIsolation = onToggleGuestIsolation
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Dispositivos en ${labState.ssid}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (labState.networkScanCompleted) {
                                "${labState.devices.size} dispositivos detectados en 192.168.1.0/24"
                            } else {
                                "Pulsa Escanear Red para descubrir los equipos conectados"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(
                        text = if (labState.networkScanCompleted) "Escaneado" else "Sin escanear",
                        accentColor = if (labState.networkScanCompleted) CyberGreen else CyberAmber,
                        containerColor = if (labState.networkScanCompleted) CyberGreenContainer else CyberAmberContainer
                    )
                }
            }

            if (labState.networkScanCompleted) {
                items(labState.devices, key = { it.id }) { device ->
                    VirtualDeviceCard(
                        device = device,
                        labState = labState,
                        onToggleBlock = { onToggleBlockDevice(device.id, !device.isBlocked) },
                        onInspectNmap = { onInspectInTerminal("nmap -sV ${device.ip}") }
                    )
                }
            } else {
                item {
                    CyberCard(borderColor = CyberAmber.copy(alpha = 0.5f)) {
                        Text(
                            text = "Red aún no mapeada",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberAmber
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "En una auditoría ética, el primer paso es descubrir qué equipos están conectados a tu red. Pulsa el botón de escaneo o ejecuta 'nmap 192.168.1.0/24' en la Terminal.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onScanNetwork,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("scan_network_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGreen,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Escanear Red",
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            OutlinedButton(
                                onClick = { onInspectInTerminal("nmap 192.168.1.0/24") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_nmap_terminal_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                border = BorderStroke(1.dp, CyberCyan)
                            ) {
                                Icon(Icons.Default.Terminal, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ir a Terminal",
                                    color = CyberCyan,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouterSecurityOverviewCard(
    labState: RouterLabState,
    onScanNetwork: () -> Unit,
    onResetLab: () -> Unit
) {
    val score = labState.securityScore
    val scoreColor by animateColorAsState(
        targetValue = when {
            score >= 85 -> CyberGreen
            score >= 50 -> CyberAmber
            else -> CyberRed
        },
        label = "scoreColor"
    )
    val scoreBg = when {
        score >= 85 -> CyberGreenContainer
        score >= 50 -> CyberAmberContainer
        else -> CyberRedContainer
    }
    val statusLabel = when {
        score >= 95 -> "Módem Blindado (100% Ético)"
        score >= 70 -> "Protección Intermedia"
        else -> "Red Doméstica Vulnerable"
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = CyberSurface,
        border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_router_lab),
                    contentDescription = stringResource(id = R.string.cd_router_banner),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, CyberBackground.copy(alpha = 0.85f), CyberSurface)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "${labState.ssid} · ${labState.gatewayIp}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                        Text(
                            text = "Módem de Casa Virtual",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    StatusBadge(
                        text = "$score% Seguro",
                        accentColor = scoreColor,
                        containerColor = scoreBg
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = scoreColor
                    )
                    TextButton(
                        onClick = onResetLab,
                        modifier = Modifier.testTag("reset_lab_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reiniciar Lab", color = CyberCyan)
                    }
                }
                LinearProgressIndicator(
                    progress = { score / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = scoreColor,
                    trackColor = CyberBorder
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onScanNetwork,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("overview_scan_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyanContainer,
                            contentColor = CyberCyan
                        ),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (labState.networkScanCompleted) "Re-escanear Red" else "Escanear 192.168.1.0/24")
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: LabMission,
    onAskHint: () -> Unit
) {
    CyberCard(
        borderColor = if (mission.isCompleted) CyberGreen.copy(alpha = 0.5f) else CyberBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (mission.isCompleted) Icons.Default.CheckCircle else Icons.Default.Security,
                contentDescription = if (mission.isCompleted) "Misión completada" else "Misión pendiente",
                tint = if (mission.isCompleted) CyberGreen else CyberAmber,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MISIÓN ${mission.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mission.isCompleted) CyberGreen else CyberAmber
                )
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!mission.isCompleted) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onAskHint,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mission_hint_${mission.id}"),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pedir pista al Mentor IA", color = CyberCyan, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualRouterAdminPanelCard(
    labState: RouterLabState,
    onLoginAdmin: (String, String) -> Boolean,
    onLogoutAdmin: () -> Unit,
    onUpdateAdminPassword: (String) -> String?,
    onSelectEncryption: (WifiEncryption) -> Unit,
    onToggleWps: (Boolean) -> Unit,
    onToggleFirewall: (Boolean) -> Unit,
    onToggleRemoteWan: (Boolean) -> Unit,
    onToggleGuestIsolation: (Boolean) -> Unit
) {
    var userInput by remember { mutableStateOf("admin") }
    var passInput by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }

    var newAdminPass by remember { mutableStateOf("") }
    var passwordFeedback by remember { mutableStateOf<String?>(null) }
    var passwordSuccess by remember { mutableStateOf(false) }

    CyberCard(
        borderColor = CyberCyan.copy(alpha = 0.55f),
        containerColor = CyberSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Router, contentDescription = null, tint = CyberCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Panel Router Virtual",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "http://${labState.gatewayIp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberGreen
                    )
                }
            }
            if (labState.adminPanelLoggedIn) {
                TextButton(
                    onClick = onLogoutAdmin,
                    modifier = Modifier.testTag("router_logout_button")
                ) {
                    Text("Cerrar sesión", color = CyberCyan)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!labState.adminPanelLoggedIn) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberSurfaceElevated,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (!labState.adminPasswordHardened) {
                            "Auditoría ética: El router usa la contraseña de fábrica. Prueba iniciar sesión con usuario 'admin' y clave 'admin'."
                        } else {
                            "Panel protegido con tu contraseña personalizada."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!labState.adminPasswordHardened) CyberAmber else CyberGreen
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = userInput,
                        onValueChange = { userInput = it; loginError = null },
                        label = { Text("Usuario") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("router_user_input"),
                        colors = cyberTextFieldColors()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passInput,
                        onValueChange = { passInput = it; loginError = null },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("router_pass_input"),
                        colors = cyberTextFieldColors()
                    )
                    if (loginError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(loginError!!, color = CyberRed, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val ok = onLoginAdmin(userInput, passInput)
                            if (!ok) {
                                loginError = "Credenciales incorrectas para ${labState.gatewayIp}."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("router_login_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = CyberBackground
                        )
                    ) {
                        Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Entrar al Panel 192.168.1.254")
                    }
                }
            }
        } else {
            // Section 1: Admin Credentials
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (labState.adminPasswordHardened) CyberGreen.copy(alpha = 0.45f) else CyberRed.copy(alpha = 0.6f)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (labState.adminPasswordHardened) Icons.Default.Lock else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (labState.adminPasswordHardened) CyberGreen else CyberRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "1. Credenciales del Administrador",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (labState.adminPasswordHardened) {
                            "Estado: Protegido. Contraseña personalizada aplicada."
                        } else {
                            "ALERTA: Contraseña de fábrica (admin/admin) activa. Cámbiala (mín. 12 caracteres, mayúscula y número)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (labState.adminPasswordHardened) CyberGreen else CyberRed
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newAdminPass,
                        onValueChange = {
                            newAdminPass = it
                            passwordFeedback = null
                        },
                        label = { Text("Nueva clave (ej. C4s4Lab_Defensa99)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_admin_password_input"),
                        colors = cyberTextFieldColors()
                    )
                    if (passwordFeedback != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = passwordFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (passwordSuccess) CyberGreen else CyberRed
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val err = onUpdateAdminPassword(newAdminPass)
                            if (err != null) {
                                passwordSuccess = false
                                passwordFeedback = err
                            } else {
                                passwordSuccess = true
                                passwordFeedback = "Contraseña de administrador actualizada con éxito."
                                newAdminPass = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("save_admin_password_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberGreen,
                            contentColor = CyberBackground
                        )
                    ) {
                        Text("Guardar Nueva Contraseña")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Section 2: Wi-Fi Encryption & WPS
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurfaceElevated,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "2. Cifrado Wi-Fi y WPS (${labState.ssid})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    WifiEncryption.entries.forEach { enc ->
                        val selected = labState.encryption == enc
                        val accent = if (enc.isSecure) CyberGreen else CyberRed
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectEncryption(enc) }
                                .testTag("encryption_option_${enc.name}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) accent.copy(alpha = 0.14f) else CyberBackground,
                            border = BorderStroke(1.dp, if (selected) accent else CyberBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = enc.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = enc.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(
                                    text = enc.securityLevel,
                                    accentColor = accent,
                                    containerColor = accent.copy(alpha = 0.15f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    DefenseToggleRow(
                        title = "WPS (PIN de 8 dígitos)",
                        subtitle = if (labState.wpsEnabled) "RIESGO: El PIN WPS puede atacarse por fuerza bruta. Desactívalo." else "Seguro: WPS desactivado.",
                        checked = labState.wpsEnabled,
                        isWarningWhenChecked = true,
                        testTag = "wps_switch",
                        onCheckedChange = onToggleWps
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Section 3: Firewall & Isolation
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurfaceElevated,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "3. Firewall y Segmentación de Red",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    DefenseToggleRow(
                        title = "Firewall SPI del Módem",
                        subtitle = if (labState.firewallEnabled) "Activo: Filtra conexiones entrantes no solicitadas." else "Desactivado: Puertos internos expuestos.",
                        checked = labState.firewallEnabled,
                        isWarningWhenChecked = false,
                        testTag = "firewall_switch",
                        onCheckedChange = onToggleFirewall
                    )
                    DefenseToggleRow(
                        title = "Administración Remota WAN (8080)",
                        subtitle = if (labState.remoteWanEnabled) "PELIGRO: Panel visible desde Internet." else "Seguro: Solo accesible desde tu red local.",
                        checked = labState.remoteWanEnabled,
                        isWarningWhenChecked = true,
                        testTag = "remote_wan_switch",
                        onCheckedChange = onToggleRemoteWan
                    )
                    DefenseToggleRow(
                        title = "Aislamiento de Red IoT / Invitados",
                        subtitle = if (labState.guestIsolationEnabled) "Activo: Cámaras y TV separadas de tu laptop." else "Desactivado: Un equipo IoT podría alcanzar tu PC.",
                        checked = labState.guestIsolationEnabled,
                        isWarningWhenChecked = false,
                        testTag = "guest_isolation_switch",
                        onCheckedChange = onToggleGuestIsolation
                    )
                }
            }
        }
    }
}

@Composable
private fun DefenseToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    isWarningWhenChecked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val isBad = if (isWarningWhenChecked) checked else !checked
    val accent = if (isBad) CyberAmber else CyberGreen
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = accent
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = CyberBackground,
                checkedTrackColor = if (isWarningWhenChecked) CyberRed else CyberGreen
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VirtualDeviceCard(
    device: VirtualDevice,
    labState: RouterLabState,
    onToggleBlock: () -> Unit,
    onInspectNmap: () -> Unit
) {
    val borderColor = when {
        device.isBlocked -> CyberCyan.copy(alpha = 0.5f)
        device.isSuspicious -> CyberRed.copy(alpha = 0.7f)
        device.ports.any { it.riskNote?.contains("Riesgo") == true } -> CyberAmber.copy(alpha = 0.55f)
        else -> CyberBorder
    }

    CyberCard(borderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (device.isSuspicious && !device.isBlocked) CyberRedContainer else CyberCyanContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = deviceIcon(device.kind),
                    contentDescription = device.kind.label,
                    tint = if (device.isSuspicious && !device.isBlocked) CyberRed else CyberCyan
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = device.hostname,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (device.isSuspicious && !device.isBlocked) {
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge("Sospechoso", CyberRed, CyberRedContainer)
                    } else if (device.isBlocked) {
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge("Bloqueado", CyberGreen, CyberGreenContainer)
                    }
                }
                Text(
                    text = "${device.ip} · MAC ${device.mac}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberGreen
                )
                Text(
                    text = device.vendor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (device.ports.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                device.ports.forEach { port ->
                    val isRisk = port.port == 23 || (port.port == 8080 && labState.remoteWanEnabled) || port.port == 4444
                    StatusBadge(
                        text = "${port.port}/${port.service}",
                        accentColor = if (isRisk) CyberRed else CyberCyan,
                        containerColor = if (isRisk) CyberRedContainer else CyberCyanContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onInspectNmap,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("nmap_device_${device.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Terminal, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Nmap -sV",
                    color = CyberCyan,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
            if (device.kind != DeviceKind.ROUTER) {
                Button(
                    onClick = onToggleBlock,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("block_device_${device.id}"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (device.isBlocked) CyberCyanContainer else CyberRedContainer,
                        contentColor = if (device.isBlocked) CyberCyan else CyberRed
                    ),
                    border = BorderStroke(1.dp, if (device.isBlocked) CyberCyan else CyberRed)
                ) {
                    Icon(
                        imageVector = if (device.isBlocked) Icons.Default.Shield else Icons.Default.Block,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (device.isBlocked) "Desbloquear" else "Bloquear IP",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun deviceIcon(kind: DeviceKind): ImageVector = when (kind) {
    DeviceKind.ROUTER -> Icons.Default.Router
    DeviceKind.LAPTOP -> Icons.Default.Computer
    DeviceKind.PHONE -> Icons.Default.Smartphone
    DeviceKind.TV -> Icons.Default.Tv
    DeviceKind.IOT -> Icons.Default.Videocam
    DeviceKind.UNKNOWN -> Icons.Default.DevicesOther
}

@Composable
private fun cyberTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CyberCyan,
    unfocusedBorderColor = CyberBorder,
    focusedLabelColor = CyberCyan,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedTextColor = MaterialTheme.colorScheme.onBackground,
    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
    cursorColor = CyberGreen
)
