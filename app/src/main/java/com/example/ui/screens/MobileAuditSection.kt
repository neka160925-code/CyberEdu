package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.InstalledAppAuditItem
import com.example.data.InstalledAppsAuditReport
import com.example.data.PrivacyExposureLevel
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
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MobileAppsAuditSection(
    isScanning: Boolean,
    report: InstalledAppsAuditReport?,
    errorMessage: String?,
    onStartScan: () -> Unit,
    onOpenApkAnalysisLab: () -> Unit
) {
    val context = LocalContext.current
    var showSystemApps by remember { mutableStateOf(false) }
    var onlyFlagged by remember { mutableStateOf(true) }
    var expandedPkg by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Scanner control card
        CyberCard(borderColor = CyberCyan.copy(alpha = 0.55f)) {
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
                        imageVector = Icons.Default.Android,
                        contentDescription = "Auditor real de apps Android",
                        tint = CyberGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Auditor de Permisos de Mis Apps",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
                StatusBadge(
                    text = "PackageManager",
                    accentColor = CyberCyan,
                    containerColor = CyberCyanContainer
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Analiza localmente las aplicaciones instaladas en este teléfono para detectar permisos críticos concedidos (Accesibilidad, SMS, Ubicación 24/7, Cámara, Micrófono e Instalar APKs). Todo se procesa 100% en tu dispositivo.",
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onStartScan,
                enabled = !isScanning,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("mobile_audit_scan_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberGreen,
                    contentColor = CyberBackground
                )
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = CyberBackground
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analizando paquetes instalados...")
                } else {
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (report == null) "Auditar Mis Apps Instaladas" else "Volver a Auditar Apps",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onOpenApkAnalysisLab,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("open_apk_lab_from_real_audit"),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
            ) {
                Icon(Icons.Default.Policy, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Practicar en Lab Simulado de Análisis de APK", color = CyberCyan)
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberRed
                )
            }
        }

        // Report summary & exposure score
        if (report != null) {
            val (expColor, expBg) = exposureColors(report.overallExposureLevel)
            CyberCard(borderColor = expColor.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Exposición de Privacidad",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    StatusBadge(
                        text = "${report.overallExposureLevel.label} (${report.overallExposureScore}/100)",
                        accentColor = expColor,
                        containerColor = expBg
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { (report.overallExposureScore / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = expColor,
                    trackColor = CyberBorder
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(
                        text = "${report.userAppsCount} apps de usuario",
                        accentColor = CyberCyan,
                        containerColor = CyberCyanContainer
                    )
                    StatusBadge(
                        text = "${report.flaggedAppsCount} con permisos críticos",
                        accentColor = if (report.flaggedAppsCount > 0) CyberAmber else CyberGreen,
                        containerColor = if (report.flaggedAppsCount > 0) CyberAmberContainer else CyberGreenContainer
                    )
                    StatusBadge(
                        text = "${report.totalScannedApps} paquetes totales",
                        accentColor = CyberTextSecondary,
                        containerColor = CyberSurfaceElevated
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    report.summaryAdvice.forEach { tip ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (report.overallExposureLevel == PrivacyExposureLevel.LOW) Icons.Default.GppGood else Icons.Default.Warning,
                                contentDescription = null,
                                tint = expColor,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Filter bar
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = onlyFlagged,
                    onClick = { onlyFlagged = !onlyFlagged },
                    label = { Text("Solo con permisos críticos") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mobile_audit_filter_flagged"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberAmberContainer,
                        selectedLabelColor = CyberAmber,
                        containerColor = CyberSurface,
                        labelColor = CyberTextSecondary
                    )
                )
                FilterChip(
                    selected = showSystemApps,
                    onClick = { showSystemApps = !showSystemApps },
                    label = { Text("Incluir apps de sistema") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mobile_audit_filter_system"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyanContainer,
                        selectedLabelColor = CyberCyan,
                        containerColor = CyberSurface,
                        labelColor = CyberTextSecondary
                    )
                )
            }

            val visibleApps = remember(report, showSystemApps, onlyFlagged) {
                report.apps.filter { item ->
                    val matchesType = showSystemApps || !item.isSystemApp
                    val matchesFlag = !onlyFlagged || item.grantedCriticalPermissions.isNotEmpty()
                    matchesType && matchesFlag
                }.take(45)
            }

            if (visibleApps.isEmpty()) {
                CyberCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No se encontraron apps con permisos críticos bajo este filtro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberGreen
                        )
                    }
                }
            } else {
                visibleApps.forEach { appItem ->
                    InstalledAppAuditCard(
                        item = appItem,
                        expanded = expandedPkg == appItem.packageName,
                        onToggleExpand = {
                            expandedPkg = if (expandedPkg == appItem.packageName) null else appItem.packageName
                        },
                        onOpenAppSettings = {
                            runCatching {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", appItem.packageName, null)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InstalledAppAuditCard(
    item: InstalledAppAuditItem,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenAppSettings: () -> Unit
) {
    val (accent, container) = exposureColors(item.riskLevel)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("audited_app_${item.packageName}"),
        shape = RoundedCornerShape(12.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, if (item.grantedCriticalPermissions.isNotEmpty()) accent.copy(alpha = 0.5f) else CyberBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = item.appName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                    Text(
                        text = item.packageName,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        text = if (item.grantedCriticalPermissions.isEmpty()) "Sin alertas" else "${item.riskLevel.label} · ${item.riskScore}",
                        accentColor = accent,
                        containerColor = container
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Contraer detalles" else "Ver permisos",
                        tint = CyberTextSecondary
                    )
                }
            }

            if (item.grantedCriticalPermissions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.grantedCriticalPermissions.forEach { hit ->
                        StatusBadge(
                            text = hit.shortLabel,
                            accentColor = if (hit.weight >= 25) CyberRed else CyberAmber,
                            containerColor = if (hit.weight >= 25) CyberRedContainer else CyberAmberContainer
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.grantedCriticalPermissions.isEmpty()) {
                        Text(
                            text = "Esta app no tiene concedidos permisos críticos de la lista OWASP Mobile revisada.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberGreen
                        )
                    } else {
                        item.grantedCriticalPermissions.forEach { hit ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberSurfaceElevated,
                                border = BorderStroke(1.dp, CyberBorder)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "${hit.shortLabel} (${hit.permissionName.substringAfterLast('.')})",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (hit.weight >= 25) CyberRed else CyberAmber
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Riesgo: ${hit.riskReason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = "Cómo protegerte: ${hit.revokeAdvice}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberCyan
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenAppSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize(),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Revisar o revocar permisos en Ajustes", color = CyberCyan)
                    }
                }
            }
        }
    }
}

private fun exposureColors(level: PrivacyExposureLevel): Pair<Color, Color> = when (level) {
    PrivacyExposureLevel.LOW -> CyberGreen to CyberGreenContainer
    PrivacyExposureLevel.MODERATE -> CyberCyan to CyberCyanContainer
    PrivacyExposureLevel.HIGH -> CyberAmber to CyberAmberContainer
    PrivacyExposureLevel.CRITICAL -> CyberRed to CyberRedContainer
}
