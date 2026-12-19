package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Http
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomHttpRequestSpec
import com.example.data.CyberToolsEngine
import com.example.data.FieldSwissKnifeEngine
import com.example.data.WifiLiveDetails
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
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.RealAuditLabState
import kotlin.math.roundToInt

@Composable
fun FieldSwissKnifeSection(
    state: RealAuditLabState,
    onRefreshWifi: () -> Unit,
    onGrabBanner: (String, Int) -> Unit,
    onCalculateCidr: (String) -> Unit,
    onSendWol: (String, String) -> Unit,
    onSendHttpRequest: (CustomHttpRequestSpec) -> Unit,
    onStartLocalServer: () -> Unit,
    onGeneratePassword: (Int, Boolean) -> String,
    onCheckPwned: (String) -> Unit,
    onOpenTcpScannerTab: () -> Unit
) {
    // 0 = Todas, 1 = Wi-Fi/CIDR/WoL, 2 = HTTP Tester, 3 = Claves/k-Anonymity, 4 = Banner TCP
    var toolFilter by rememberSaveable { mutableIntStateOf(0) }
    val swiss = state.swissKnife

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CyberCard(
            borderColor = CyberCyan.copy(alpha = 0.65f),
            containerColor = CyberSurface
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = "Navaja Suiza de Campo",
                    tint = CyberCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🛠️ Navaja Suiza de Campo (Utilidades Reales)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Utilidades reales de auditoría de campo: Banner Grabbing TCP, Inspector Wi-Fi + CIDR + Wake-on-LAN UDP, Mini-Cliente HTTP/API y verificador SHA-1 k-Anonymity.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            val filters = listOf(
                "Todas",
                "Wi-Fi / CIDR / WoL",
                "Cliente HTTP",
                "Claves / HIBP",
                "Banner TCP"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = toolFilter == idx,
                        onClick = { toolFilter = idx },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("swiss_filter_$idx"),
                        label = {
                            Text(
                                text = label,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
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
        }

        if (toolFilter == 0 || toolFilter == 4) {
            DirectBannerGrabberCard(
                defaultIp = state.selectedPortTargetIp.ifBlank {
                    state.detectedGatewayIp.ifBlank { "127.0.0.1" }
                },
                isLocalServerRunning = state.isLocalServerRunning,
                localServerPort = state.localServerPort,
                isGrabbing = swiss.isGrabbingBanner,
                bannerOutput = swiss.directBannerOutput,
                onGrabBanner = onGrabBanner,
                onOpenTcpScannerTab = onOpenTcpScannerTab
            )
        }

        if (toolFilter == 0 || toolFilter == 1) {
            WifiLiveInspectorCard(
                wifi = swiss.wifiDetails,
                onRefreshWifi = onRefreshWifi
            )
            CidrAndWolCard(
                wifi = swiss.wifiDetails,
                cidrResult = swiss.cidrResult,
                cidrError = swiss.cidrError,
                isSendingWol = swiss.isSendingWol,
                wolResult = swiss.wolResult,
                wolError = swiss.wolError,
                onCalculateCidr = onCalculateCidr,
                onSendWol = onSendWol
            )
        }

        if (toolFilter == 0 || toolFilter == 2) {
            HttpApiTesterCard(
                isLocalServerRunning = state.isLocalServerRunning,
                localServerPort = state.localServerPort,
                isSending = swiss.isSendingHttpRequest,
                response = swiss.httpResponse,
                error = swiss.httpError,
                onStartLocalServer = onStartLocalServer,
                onSendRequest = onSendHttpRequest
            )
        }

        if (toolFilter == 0 || toolFilter == 3) {
            PasswordEntropyAndHibpCard(
                generatedPassword = swiss.generatedPassword,
                isChecking = swiss.isCheckingPwned,
                pwnedResult = swiss.pwnedResult,
                pwnedError = swiss.pwnedError,
                onGeneratePassword = onGeneratePassword,
                onCheckPwned = onCheckPwned
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectBannerGrabberCard(
    defaultIp: String,
    isLocalServerRunning: Boolean,
    localServerPort: Int,
    isGrabbing: Boolean,
    bannerOutput: String?,
    onGrabBanner: (String, Int) -> Unit,
    onOpenTcpScannerTab: () -> Unit
) {
    var ipInput by rememberSaveable(defaultIp) { mutableStateOf(defaultIp) }
    var portInput by rememberSaveable { mutableStateOf("80") }
    val bannerPorts = listOf(21, 22, 23, 25, 80, 110, 443, 8080)

    CyberCard(borderColor = CyberGreen.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Radar, contentDescription = "Banner Grabbing", tint = CyberGreen, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "1. Banner Grabbing de Servicios (Socket)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Lee los primeros bytes del Socket en puertos abiertos (enviando HEAD / HTTP/1.0\\r\\n\\r\\n en web) para identificar servidor y versión. También funciona en automático desde el Escáner TCP.",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = ipInput,
                onValueChange = { ipInput = it },
                modifier = Modifier
                    .weight(1.7f)
                    .testTag("swiss_banner_ip"),
                singleLine = true,
                label = { Text("IP objetivo") },
                colors = swissTextFieldColors(CyberGreen)
            )
            OutlinedTextField(
                value = portInput,
                onValueChange = { portInput = it.filter { ch -> ch.isDigit() }.take(5) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("swiss_banner_port"),
                singleLine = true,
                label = { Text("Puerto") },
                colors = swissTextFieldColors(CyberGreen)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            bannerPorts.forEach { p ->
                FilterChip(
                    selected = portInput == p.toString(),
                    onClick = { portInput = p.toString() },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    label = { Text("$p", fontFamily = JetBrainsMonoFontFamily) }
                )
            }
            if (isLocalServerRunning) {
                FilterChip(
                    selected = ipInput == "127.0.0.1" && portInput == localServerPort.toString(),
                    onClick = {
                        ipInput = "127.0.0.1"
                        portInput = localServerPort.toString()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    label = { Text("127.0.0.1:$localServerPort", fontFamily = JetBrainsMonoFontFamily) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val parsedPort = portInput.toIntOrNull() ?: 80
                    onGrabBanner(ipInput, parsedPort)
                },
                enabled = !isGrabbing,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("swiss_grab_banner_btn"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                if (isGrabbing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberBackground)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Leyendo...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "Capturar Banner",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            OutlinedButton(
                onClick = onOpenTcpScannerTab,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("swiss_open_tcp_tab_btn"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "Escáner 16P",
                    color = CyberCyan,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (!bannerOutput.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            TerminalCodeBox(
                title = "Banner del Servicio",
                code = bannerOutput
            )
        }
    }
}

@Composable
private fun WifiLiveInspectorCard(
    wifi: WifiLiveDetails?,
    onRefreshWifi: () -> Unit
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onRefreshWifi()
    }

    CyberCard(borderColor = CyberCyan.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Wifi, contentDescription = "Inspector Wi-Fi", tint = CyberCyan, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "2. Inspector Técnico de Wi-Fi Actual",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyberTextPrimary
                )
            }
            IconButton(
                onClick = onRefreshWifi,
                modifier = Modifier.testTag("swiss_wifi_refresh_btn")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar parámetros Wi-Fi", tint = CyberCyan)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        if (wifi == null) {
            Text(
                text = "Pulsa Actualizar para inspeccionar la interfaz Wi-Fi actual.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
        } else {
            val statusColor = if (wifi.isConnectedWifi) CyberGreen else CyberAmber
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (wifi.isConnectedWifi) "Wi-Fi Activo · ${wifi.signalQualityLabel}" else "Sin Wi-Fi activo",
                    accentColor = statusColor,
                    containerColor = if (wifi.isConnectedWifi) CyberGreenContainer else CyberAmberContainer
                )
                Text(
                    text = "Act: ${wifi.refreshedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberSurfaceElevated,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WifiParamRow("SSID", wifi.ssid, CyberGreen)
                    WifiParamRow("BSSID (AP MAC)", wifi.bssid, CyberCyan)
                    WifiParamRow("Frecuencia", wifi.frequencyGhz, CyberTextPrimary)
                    WifiParamRow(
                        "Potencia señal",
                        wifi.rssiDbm?.let { "$it dBm (${wifi.signalQualityLabel})" } ?: "N/D",
                        when {
                            wifi.rssiDbm == null -> CyberTextSecondary
                            wifi.rssiDbm >= -67 -> CyberGreen
                            wifi.rssiDbm >= -78 -> CyberAmber
                            else -> CyberRed
                        }
                    )
                    if (wifi.linkSpeedMbps != null) {
                        WifiParamRow("Enlace", "${wifi.linkSpeedMbps} Mbps", CyberTextPrimary)
                    }
                    HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))
                    WifiParamRow("IP Local", wifi.localIp, CyberGreen)
                    WifiParamRow("Subred CIDR", wifi.subnetCidr, CyberCyan)
                    WifiParamRow("Puerta de enlace", wifi.gatewayIp, CyberAmber)
                    WifiParamRow(
                        "Servidores DNS",
                        if (wifi.dnsServers.isEmpty()) "N/D" else wifi.dnsServers.joinToString(", "),
                        CyberTextPrimary
                    )
                }
            }

            if (wifi.requiresLocationPermission) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("swiss_wifi_location_perm_btn"),
                    border = BorderStroke(1.dp, CyberAmber)
                ) {
                    Text(
                        text = "Permitir Ubicación para leer SSID y BSSID reales",
                        color = CyberAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun WifiParamRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CyberTextSecondary,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@Composable
private fun CidrAndWolCard(
    wifi: WifiLiveDetails?,
    cidrResult: com.example.data.SubnetCalculationResult?,
    cidrError: String?,
    isSendingWol: Boolean,
    wolResult: com.example.data.WakeOnLanResult?,
    wolError: String?,
    onCalculateCidr: (String) -> Unit,
    onSendWol: (String, String) -> Unit
) {
    val defaultCidr = wifi?.subnetCidr?.takeIf { it != "N/D" } ?: "192.168.1.0/24"
    var cidrInput by rememberSaveable(defaultCidr) { mutableStateOf(defaultCidr) }
    var macInput by rememberSaveable { mutableStateOf("AA:BB:CC:DD:EE:FF") }
    var broadcastInput by rememberSaveable(cidrResult?.broadcastAddress) {
        mutableStateOf(cidrResult?.broadcastAddress ?: "192.168.1.255")
    }

    CyberCard(borderColor = CyberBorder) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lan, contentDescription = "Calculadora CIDR", tint = CyberGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Calculadora CIDR y Wake-on-LAN (UDP)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Calcula rango de hosts, máscara y broadcast de cualquier subred y envía un Paquete Mágico UDP real (puerto 9).",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        val presets = buildList {
            if (wifi != null && wifi.subnetCidr != "N/D") add(wifi.subnetCidr)
            add("192.168.1.0/24")
            add("10.0.0.0/26")
            add("172.16.0.0/16")
        }.distinct()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = cidrInput == preset,
                    onClick = {
                        cidrInput = preset
                        onCalculateCidr(preset)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    label = { Text(preset, fontFamily = JetBrainsMonoFontFamily) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = cidrInput,
                onValueChange = { cidrInput = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("swiss_cidr_input"),
                singleLine = true,
                label = { Text("IP / Prefijo (ej. 192.168.1.0/24)") },
                colors = swissTextFieldColors(CyberCyan)
            )
            Button(
                onClick = { onCalculateCidr(cidrInput) },
                modifier = Modifier
                    .height(52.dp)
                    .testTag("swiss_cidr_calc_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
            ) {
                Text("Calcular", fontWeight = FontWeight.Bold)
            }
        }

        if (cidrError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = cidrError, style = MaterialTheme.typography.labelSmall, color = CyberRed)
        }

        cidrResult?.let { sub ->
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberSurfaceElevated,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    WifiParamRow("Red CIDR", sub.cidrNotation, CyberCyan)
                    WifiParamRow("Máscara", sub.subnetMask, CyberTextPrimary)
                    WifiParamRow("Broadcast", sub.broadcastAddress, CyberAmber)
                    WifiParamRow("Rango útil", "${sub.firstHost} → ${sub.lastHost}", CyberGreen)
                    WifiParamRow("Hosts utilizables", "${sub.usableHosts}", CyberGreen)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = CyberBorder)
        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.PowerSettingsNew, contentDescription = "Wake-on-LAN", tint = CyberAmber, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Emisor Real Wake-on-LAN (Magic Packet UDP/9)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = CyberAmber
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = macInput,
            onValueChange = { macInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("swiss_wol_mac_input"),
            singleLine = true,
            label = { Text("Dirección MAC objetivo (AA:BB:CC:DD:EE:FF)") },
            colors = swissTextFieldColors(CyberAmber)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = broadcastInput,
            onValueChange = { broadcastInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("swiss_wol_broadcast_input"),
            singleLine = true,
            label = { Text("IP de Broadcast (ej. 192.168.1.255)") },
            colors = swissTextFieldColors(CyberAmber)
        )
        if (wolError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = wolError, style = MaterialTheme.typography.labelSmall, color = CyberRed)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onSendWol(macInput, broadcastInput) },
            enabled = !isSendingWol,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("swiss_wol_send_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberAmber, contentColor = CyberBackground)
        ) {
            if (isSendingWol) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberBackground)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviando UDP...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviar Paquete Mágico UDP", fontWeight = FontWeight.Bold)
            }
        }
        wolResult?.let { wol ->
            Spacer(modifier = Modifier.height(10.dp))
            TerminalCodeBox(
                title = "Paquete Mágico enviado (${wol.sentAt})",
                code = "MAC: ${wol.normalizedMac}\nDestino UDP: ${wol.broadcastIp}:${wol.udpPort}\nTrama (102 B): ${wol.packetHexPreview}"
            )
        }
    }
}

@Composable
private fun HttpApiTesterCard(
    isLocalServerRunning: Boolean,
    localServerPort: Int,
    isSending: Boolean,
    response: com.example.data.CustomHttpResponseResult?,
    error: String?,
    onStartLocalServer: () -> Unit,
    onSendRequest: (CustomHttpRequestSpec) -> Unit
) {
    var method by rememberSaveable { mutableStateOf("GET") }
    var urlInput by rememberSaveable { mutableStateOf("http://127.0.0.1:$localServerPort/") }
    var userAgentInput by rememberSaveable { mutableStateOf("CyberLabAI-HttpTester/1.0") }
    var authInput by rememberSaveable { mutableStateOf("") }
    var cookieInput by rememberSaveable { mutableStateOf("") }
    var bodyInput by rememberSaveable { mutableStateOf("user=admin' OR '1'='1&pass=demo") }

    CyberCard(borderColor = CyberCyan.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Http, contentDescription = "Mini-Cliente HTTP", tint = CyberCyan, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "3. Mini-Cliente HTTP / API Tester",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Envía peticiones GET, POST u OPTIONS con cabeceras editables (User-Agent, Authorization, Cookie) contra 127.0.0.1:$localServerPort o tus sitios HTTPS.",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("GET", "POST", "OPTIONS").forEach { m ->
                FilterChip(
                    selected = method == m,
                    onClick = { method = m },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("swiss_http_method_$m"),
                    label = { Text(m, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGreenContainer,
                        selectedLabelColor = CyberGreen
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val targetPresets = listOf(
            "http://127.0.0.1:$localServerPort/",
            "http://127.0.0.1:$localServerPort/login",
            "http://127.0.0.1:$localServerPort/.env",
            "https://httpbin.org/anything"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            targetPresets.forEach { preset ->
                FilterChip(
                    selected = urlInput == preset,
                    onClick = {
                        urlInput = preset
                        if (preset.endsWith("/login")) method = "POST"
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    label = { Text(preset.removePrefix("http://").removePrefix("https://"), fontFamily = JetBrainsMonoFontFamily) }
                )
            }
        }

        if (!isLocalServerRunning && urlInput.contains("127.0.0.1")) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onStartLocalServer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("swiss_start_local_server_btn"),
                border = BorderStroke(1.dp, CyberGreen)
            ) {
                Text("Encender Blanco Local 127.0.0.1:$localServerPort", color = CyberGreen, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("swiss_http_url_input"),
            singleLine = true,
            label = { Text("URL destino") },
            colors = swissTextFieldColors(CyberCyan)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = userAgentInput,
            onValueChange = { userAgentInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("swiss_http_ua_input"),
            singleLine = true,
            label = { Text("Cabecera: User-Agent") },
            colors = swissTextFieldColors(CyberCyan)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = authInput,
            onValueChange = { authInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("swiss_http_auth_input"),
            singleLine = true,
            label = { Text("Cabecera: Authorization (opcional, ej. Bearer ...)") },
            colors = swissTextFieldColors(CyberCyan)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = cookieInput,
            onValueChange = { cookieInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("swiss_http_cookie_input"),
            singleLine = true,
            label = { Text("Cabecera: Cookie (opcional, ej. session=demo)") },
            colors = swissTextFieldColors(CyberCyan)
        )

        if (method == "POST") {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = bodyInput,
                onValueChange = { bodyInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("swiss_http_body_input"),
                minLines = 2,
                maxLines = 4,
                label = { Text("Cuerpo POST (Form o JSON)") },
                colors = swissTextFieldColors(CyberCyan)
            )
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = error, style = MaterialTheme.typography.bodySmall, color = CyberRed)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                onSendRequest(
                    CustomHttpRequestSpec(
                        method = method,
                        url = urlInput,
                        userAgent = userAgentInput,
                        authorization = authInput,
                        cookie = cookieInput,
                        body = bodyInput
                    )
                )
            },
            enabled = !isSending,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("swiss_http_send_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
        ) {
            if (isSending) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberBackground)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviando petición...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enviar $method HTTP", fontWeight = FontWeight.Bold)
            }
        }

        response?.let { resp ->
            Spacer(modifier = Modifier.height(12.dp))
            val statusAccent = when {
                resp.statusCode in 200..299 -> CyberGreen
                resp.statusCode in 300..399 -> CyberCyan
                resp.statusCode in 400..499 -> CyberAmber
                else -> CyberRed
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = "HTTP ${resp.statusCode} ${resp.statusMessage}",
                    accentColor = statusAccent,
                    containerColor = CyberSurfaceElevated
                )
                Text(
                    text = "${resp.elapsedMs} ms",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val headersText = if (resp.responseHeaders.isEmpty()) {
                "(Sin cabeceras recibidas)"
            } else {
                resp.responseHeaders.joinToString("\n") { (k, v) -> "$k: $v" }
            }
            TerminalCodeBox(
                title = "Cabeceras de Respuesta (${resp.responseHeaders.size})",
                code = headersText
            )
            Spacer(modifier = Modifier.height(8.dp))
            val bodyDisplay = buildString {
                if (resp.rawBody.isBlank()) {
                    append("(Cuerpo vacío)")
                } else {
                    append(resp.rawBody)
                    if (resp.bodyTruncated) append("\n\n[… cuerpo truncado a 16 KB …]")
                }
            }
            TerminalCodeBox(
                title = "Cuerpo Crudo (${resp.method} ${resp.finalUrl})",
                code = bodyDisplay
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PasswordEntropyAndHibpCard(
    generatedPassword: String,
    isChecking: Boolean,
    pwnedResult: com.example.data.PwnedPasswordCheckResult?,
    pwnedError: String?,
    onGeneratePassword: (Int, Boolean) -> String,
    onCheckPwned: (String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var lengthSlider by rememberSaveable { mutableFloatStateOf(18f) }
    var includeSymbols by rememberSaveable { mutableStateOf(true) }
    var candidateInput by rememberSaveable { mutableStateOf(generatedPassword) }
    var hideCandidate by rememberSaveable { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf(false) }

    val analysis = remember(generatedPassword) { CyberToolsEngine.analyzePassword(generatedPassword) }
    val localSha1 = remember(candidateInput) {
        if (candidateInput.isEmpty()) "" else FieldSwissKnifeEngine.computeSha1Upper(candidateInput)
    }

    CyberCard(borderColor = CyberGreen.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Key, contentDescription = "Generador y k-Anonymity", tint = CyberGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "4. Claves de Alta Entropía y k-Anonymity (HIBP)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CyberTextPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Genera claves aleatorias con SecureRandom y comprueba filtraciones reales calculando SHA-1 en tu teléfono: solo se envían los primeros 5 caracteres del hash.",
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = CyberBackground,
            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = generatedPassword,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${analysis.entropyBits.roundToInt()} bits · ${analysis.strengthLabel} · ${analysis.estimatedCrackTime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(generatedPassword))
                        copiedNotice = true
                    },
                    modifier = Modifier.testTag("swiss_copy_pwd_btn")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar clave generada", tint = CyberCyan)
                }
            }
        }
        if (copiedNotice) {
            Text("Clave copiada al portapapeles.", style = MaterialTheme.typography.labelSmall, color = CyberGreen)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Longitud: ${lengthSlider.roundToInt()} caracteres",
                style = MaterialTheme.typography.labelMedium,
                color = CyberTextPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Símbolos", style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = includeSymbols,
                    onCheckedChange = { includeSymbols = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = CyberBackground, checkedTrackColor = CyberGreen)
                )
            }
        }
        Slider(
            value = lengthSlider,
            onValueChange = { lengthSlider = it },
            valueRange = 12f..32f,
            colors = SliderDefaults.colors(thumbColor = CyberGreen, activeTrackColor = CyberGreen)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val pwd = onGeneratePassword(lengthSlider.roundToInt(), includeSymbols)
                    candidateInput = pwd
                    copiedNotice = false
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("swiss_generate_pwd_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = CyberBackground)
            ) {
                Text("Generar Clave Segura", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = CyberBorder)
        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Shield, contentDescription = "Verificador k-Anonymity", tint = CyberCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Verificador de Filtraciones (SHA-1 k-Anonymity)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = CyberCyan
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = candidateInput == generatedPassword,
                onClick = { candidateInput = generatedPassword },
                modifier = Modifier.minimumInteractiveComponentSize(),
                label = { Text("Usar generada", fontSize = 12.sp, textAlign = TextAlign.Center) }
            )
            FilterChip(
                selected = candidateInput == "123456",
                onClick = { candidateInput = "123456" },
                modifier = Modifier.minimumInteractiveComponentSize(),
                label = { Text("Probar filtrada ('123456')", fontSize = 12.sp, textAlign = TextAlign.Center) }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = candidateInput,
            onValueChange = { candidateInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("swiss_hibp_pwd_input"),
            singleLine = true,
            visualTransformation = if (hideCandidate) PasswordVisualTransformation() else VisualTransformation.None,
            label = { Text("Contraseña de prueba a verificar") },
            trailingIcon = {
                IconButton(onClick = { hideCandidate = !hideCandidate }) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = if (hideCandidate) "Mostrar texto" else "Ocultar texto",
                        tint = CyberCyan
                    )
                }
            },
            colors = swissTextFieldColors(CyberCyan)
        )

        if (localSha1.length == 40) {
            Spacer(modifier = Modifier.height(8.dp))
            TerminalCodeBox(
                title = "Cálculo SHA-1 Local (Privacidad k-Anonymity)",
                code = "Solo se envía → ${localSha1.take(5)} (api.pwnedpasswords.com/range/${localSha1.take(5)})\nRetenido local → ${localSha1.substring(5)}"
            )
        }

        if (pwnedError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = pwnedError, style = MaterialTheme.typography.bodySmall, color = CyberRed)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onCheckPwned(candidateInput) },
            enabled = !isChecking && candidateInput.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("swiss_hibp_check_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
        ) {
            if (isChecking) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberBackground)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Consultando rango SHA-1...", fontWeight = FontWeight.Bold)
            } else {
                Text("Verificar Filtración (k-Anonymity)", fontWeight = FontWeight.Bold)
            }
        }

        pwnedResult?.let { res ->
            Spacer(modifier = Modifier.height(10.dp))
            val resultColor = if (res.isPwned) CyberRed else CyberGreen
            val resultContainer = if (res.isPwned) CyberRedContainer else CyberGreenContainer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(resultContainer.copy(alpha = 0.55f))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = if (res.isPwned) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                        contentDescription = if (res.isPwned) "Contraseña filtrada" else "Sin filtraciones detectadas",
                        tint = resultColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (res.isPwned) {
                                "¡ALERTA! Aparece en ${res.breachCount} filtraciones públicas"
                            } else {
                                "Segura: 0 coincidencias encontradas para el sufijo SHA-1 (${res.checkedAt})"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = resultColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (res.isPwned) {
                                "Nunca uses esta contraseña: los atacantes la incluyen en diccionarios de relleno de credenciales."
                            } else {
                                "La contraseña completa nunca salió de tu dispositivo; solo se consultó el prefijo '${res.prefix5}'."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun swissTextFieldColors(focusColor: androidx.compose.ui.graphics.Color) =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = focusColor,
        unfocusedBorderColor = CyberBorder,
        focusedTextColor = CyberTextPrimary,
        unfocusedTextColor = CyberTextPrimary
    )
