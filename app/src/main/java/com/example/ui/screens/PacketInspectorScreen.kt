package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PacketProtocol
import com.example.data.SimulatedPacket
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PacketInspectorScreen(
    packets: List<SimulatedPacket>,
    persistedAuditedIds: Set<String>,
    onBack: () -> Unit,
    onPacketClassifiedCorrectly: (String) -> Unit
) {
    var selectedProtocol by remember { mutableStateOf<PacketProtocol?>(null) }
    var selectedPacketId by remember { mutableStateOf(packets.firstOrNull()?.id.orEmpty()) }
    // Local user choice: true = marked insecure, false = marked safe
    val sessionDecisions = remember { mutableStateMapOf<String, Boolean>() }

    val filteredPackets = remember(packets, selectedProtocol) {
        if (selectedProtocol == null) packets else packets.filter { it.protocol == selectedProtocol }
    }
    val selectedPacket = remember(packets, selectedPacketId, filteredPackets) {
        packets.find { it.id == selectedPacketId } ?: filteredPackets.firstOrNull() ?: packets.first()
    }

    val auditedCount = packets.count { pkt ->
        pkt.id in persistedAuditedIds || sessionDecisions[pkt.id] == pkt.isInsecure
    }
    val progress = if (packets.isEmpty()) 0f else auditedCount.toFloat() / packets.size.toFloat()

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Captura Simulada · CasaLab_WiFi",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Text(
                            text = "Mini-Wireshark Educativo",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("packet_inspector_back")) {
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
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CyberCard(borderColor = CyberCyan.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NetworkCheck, contentDescription = null, tint = CyberCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Inspector de Tráfico de Red", style = MaterialTheme.typography.titleMedium)
                            }
                            StatusBadge(
                                text = "$auditedCount/${packets.size} auditados",
                                accentColor = if (auditedCount == packets.size) CyberGreen else CyberCyan,
                                containerColor = if (auditedCount == packets.size) CyberGreenContainer else CyberCyanContainer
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
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Toca cualquier paquete en la lista, revisa sus encabezados y datos capturados (payload), y clasifícalo como Seguro o Inseguro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Protocol Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedProtocol == null,
                            onClick = { selectedProtocol = null },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("packet_filter_all"),
                            label = { Text("Todos (${packets.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                selectedContainerColor = CyberCyanContainer,
                                selectedLabelColor = CyberCyan
                            )
                        )
                        PacketProtocol.entries.forEach { proto ->
                            val accent = protocolColor(proto)
                            FilterChip(
                                selected = selectedProtocol == proto,
                                onClick = { selectedProtocol = proto },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("packet_filter_${proto.name.lowercase()}"),
                                label = { Text(proto.label, fontFamily = JetBrainsMonoFontFamily) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CyberSurface,
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }
                }

                // Wireshark-style Packet Capture List
                items(filteredPackets, key = { it.id }) { pkt ->
                    val isSelected = pkt.id == selectedPacket.id
                    val decision = sessionDecisions[pkt.id]
                    val alreadyAudited = pkt.id in persistedAuditedIds || decision == pkt.isInsecure
                    val protoColor = protocolColor(pkt.protocol)
                    val border = when {
                        isSelected -> CyberCyan
                        alreadyAudited -> CyberGreen.copy(alpha = 0.55f)
                        decision != null -> CyberRed.copy(alpha = 0.55f)
                        else -> CyberBorder
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedPacketId = pkt.id }
                            .testTag("packet_row_${pkt.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) CyberSurfaceElevated else CyberSurface,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, border)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "#${pkt.number}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    StatusBadge(
                                        text = pkt.protocol.label,
                                        accentColor = protoColor,
                                        containerColor = protoColor.copy(alpha = 0.16f)
                                    )
                                    Text(
                                        text = pkt.timestamp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (alreadyAudited) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Paquete auditado correctamente",
                                        tint = CyberGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else if (decision != null) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Clasificación incorrecta",
                                        tint = CyberRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${pkt.sourceIp}  →  ${pkt.destinationIp}  (${pkt.lengthBytes} B)",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = pkt.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Detailed Packet Inspector Panel
                item(key = "inspector_${selectedPacket.id}") {
                    val userDecision = sessionDecisions[selectedPacket.id]
                    val alreadySolved = selectedPacket.id in persistedAuditedIds
                    val showFeedback = userDecision != null || alreadySolved
                    val isCorrect = alreadySolved || (userDecision == selectedPacket.isInsecure)

                    CyberCard(borderColor = CyberCyan.copy(alpha = 0.65f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Inspección Paquete #${selectedPacket.number} (${selectedPacket.protocol.label})",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberCyan
                            )
                            Text(
                                text = "${selectedPacket.lengthBytes} bytes",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Encabezados de Red (Capas OSI)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberAmber
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberBackground,
                            border = BorderStroke(1.dp, CyberBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                selectedPacket.headers.forEach { (layer, value) ->
                                    Column {
                                        Text(
                                            text = layer,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CyberCyan
                                        )
                                        Text(
                                            text = value,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        TerminalCodeBox(
                            title = "payload_paquete_${selectedPacket.number}",
                            code = selectedPacket.payloadPreview
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "¿Este paquete es seguro o presenta un riesgo de seguridad?",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    sessionDecisions[selectedPacket.id] = false
                                    if (!selectedPacket.isInsecure) {
                                        onPacketClassifiedCorrectly(selectedPacket.id)
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("packet_mark_safe_${selectedPacket.id}"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (userDecision == false) CyberGreen else CyberBorder
                                )
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Seguro",
                                    color = CyberGreen,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Button(
                                onClick = {
                                    sessionDecisions[selectedPacket.id] = true
                                    if (selectedPacket.isInsecure) {
                                        onPacketClassifiedCorrectly(selectedPacket.id)
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("packet_mark_insecure_${selectedPacket.id}"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (userDecision == true) CyberRed else CyberRedContainer,
                                    contentColor = if (userDecision == true) CyberBackground else CyberRed
                                ),
                                border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.65f))
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Inseguro",
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (showFeedback) {
                            Spacer(modifier = Modifier.height(12.dp))
                            val feedbackColor = if (isCorrect) CyberGreen else CyberAmber
                            val feedbackContainer = if (isCorrect) CyberGreenContainer.copy(alpha = 0.4f) else CyberAmberContainer.copy(alpha = 0.35f)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = feedbackContainer,
                                border = BorderStroke(1.dp, feedbackColor.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (isCorrect) {
                                            "¡Correcto! ${selectedPacket.threatCategory}"
                                        } else {
                                            "Revisa bien: ${selectedPacket.threatCategory}"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = feedbackColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = selectedPacket.technicalExplanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Defensa recomendada: ${selectedPacket.defenseTip}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun protocolColor(protocol: PacketProtocol): Color = when (protocol) {
    PacketProtocol.HTTP -> CyberRed
    PacketProtocol.HTTPS -> CyberGreen
    PacketProtocol.DNS -> CyberCyan
    PacketProtocol.ARP -> CyberAmber
}
