package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ApkDownloadState
import com.example.data.GitHubReleaseInfo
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
import java.io.File
import java.util.Locale

@Composable
fun UpdateAvailableDialog(
    currentVersion: String,
    release: GitHubReleaseInfo,
    isDownloading: Boolean,
    downloadState: ApkDownloadState,
    needsUnknownSourcesPermission: Boolean,
    persistedTag: String,
    persistedDownloadId: Long,
    statusMessage: String?,
    onUpdateNow: (GitHubReleaseInfo) -> Unit,
    onInstallReadyApk: (File) -> Unit,
    onRequestUnknownSourcesPermission: () -> Unit,
    onResetLock: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurface,
        titleContentColor = CyberTextPrimary,
        textContentColor = CyberTextPrimary,
        shape = RoundedCornerShape(18.dp),
        icon = {
            Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = "Nueva actualización disponible",
                tint = CyberGreen,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Nueva Versión ${release.tagName}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CyberGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Instalada: v$currentVersion → GitHub: ${release.tagName}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceElevated,
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = release.releaseName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = release.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary,
                            maxLines = 4
                        )
                    }
                }

                when (downloadState) {
                    is ApkDownloadState.Downloading -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyberCyanContainer.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Candado de descarga",
                                            tint = CyberCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Descargando APK...",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CyberCyan
                                        )
                                    }
                                    val pctLabel = if (downloadState.progressPercent >= 0) {
                                        "${downloadState.progressPercent}%"
                                    } else {
                                        "..."
                                    }
                                    Text(
                                        text = pctLabel,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = CyberGreen,
                                        modifier = Modifier.testTag("download_progress_percent")
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                if (downloadState.progressPercent >= 0) {
                                    LinearProgressIndicator(
                                        progress = { (downloadState.progressPercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .testTag("download_progress_bar"),
                                        color = CyberGreen,
                                        trackColor = CyberBorder
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .testTag("download_progress_bar"),
                                        color = CyberGreen,
                                        trackColor = CyberBorder
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                val downloadedMb = downloadState.downloadedBytes / (1024f * 1024f)
                                val totalLabel = if (downloadState.totalBytes > 0L) {
                                    String.format(Locale.US, "%.1f / %.1f MB", downloadedMb, downloadState.totalBytes / (1024f * 1024f))
                                } else {
                                    String.format(Locale.US, "%.1f MB descargados", downloadedMb)
                                }
                                Text(
                                    text = "$totalLabel · ID #${downloadState.downloadId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                    }

                    is ApkDownloadState.ReadyToInstall -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyberGreenContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, CyberGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "APK listo",
                                        tint = CyberGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (downloadState.reusedCachedApk) {
                                            "APK ${downloadState.tagName} ya estaba descargado en caché (sin duplicar)."
                                        } else {
                                            "Descarga 100% completada (${String.format(Locale.US, "%.1f", downloadState.totalBytes / (1024f * 1024f))} MB)."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberGreen
                                    )
                                }
                                if (needsUnknownSourcesPermission) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = CyberAmberContainer.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, CyberAmber)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Security,
                                                contentDescription = "Permiso requerido",
                                                tint = CyberAmber,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Activa 'Instalar aplicaciones desconocidas' para CyberLab AI y al volver se abrirá el instalador automáticamente.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberAmber
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is ApkDownloadState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyberRedContainer,
                            border = BorderStroke(1.dp, CyberRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Error",
                                    tint = CyberRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = downloadState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberRed
                                )
                            }
                        }
                    }

                    ApkDownloadState.Idle -> {
                        if (persistedTag == release.tagName && persistedDownloadId > 0L) {
                            Text(
                                text = "Candado DataStore activo (#$persistedDownloadId) para $persistedTag.",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (downloadState) {
                    is ApkDownloadState.ReadyToInstall -> {
                        if (needsUnknownSourcesPermission) {
                            Button(
                                onClick = onRequestUnknownSourcesPermission,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .testTag("dialog_grant_install_permission_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberAmber,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Autorizar e Instalar", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { onInstallReadyApk(File(downloadState.apkFilePath)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .testTag("dialog_install_apk_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGreen,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Instalar APK Ahora", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    else -> {
                        Button(
                            onClick = { onUpdateNow(release) },
                            enabled = !isDownloading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("dialog_update_now_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberGreen,
                                contentColor = CyberBackground,
                                disabledContainerColor = CyberGreenContainer,
                                disabledContentColor = CyberGreen
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = "Actualizar Ahora",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDownloading) "Descargando en curso..." else "Actualizar Ahora",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isDownloading || downloadState is ApkDownloadState.Error || (persistedTag == release.tagName && persistedDownloadId > 0L)) {
                        OutlinedButton(
                            onClick = onResetLock,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dialog_reset_update_lock_button"),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reiniciar candado",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isDownloading) "Cancelar" else "Reiniciar", color = CyberCyan)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_dismiss_update_button")
                    ) {
                        Text(if (isDownloading) "Ocultar" else "Más tarde", color = CyberTextSecondary)
                    }
                }
            }
        }
    )
}
