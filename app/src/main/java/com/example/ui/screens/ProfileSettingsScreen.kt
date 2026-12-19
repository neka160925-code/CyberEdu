package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.ApkDownloadState
import com.example.data.AppUpdateCheckState
import com.example.data.GitHubReleaseInfo
import com.example.data.GitHubUpdateChecker
import java.io.File
import java.util.Locale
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
import com.example.viewmodel.CyberLabUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    uiState: CyberLabUiState,
    onBack: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onUpdateNow: (GitHubReleaseInfo) -> Unit,
    onInstallReadyApk: (File) -> Unit,
    onRequestUnknownSourcesPermission: () -> Unit,
    onResetUpdateLock: () -> Unit,
    onSaveGeminiApiKey: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var downloadNotice by remember { mutableStateOf<String?>(null) }
    var apiKeyDraft by remember { mutableStateOf(uiState.userGeminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.userGeminiApiKey) {
        if (apiKeyDraft != uiState.userGeminiApiKey) {
            apiKeyDraft = uiState.userGeminiApiKey
        }
    }

    fun openReleaseDownloadSafely(url: String) {
        if (!GitHubUpdateChecker.tryAcquireDownloadLock()) {
            downloadNotice = "Descarga ya abierta recientemente (candado anti-duplicados activo)."
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            downloadNotice = "Abriendo descarga oficial en GitHub Releases..."
        } catch (_: Exception) {
            downloadNotice = "No se encontró un navegador para abrir $url"
        }
    }

    Scaffold(
        containerColor = CyberBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Perfil y Ajustes",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "CyberLab AI · v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("profile_settings_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = CyberTextPrimary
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
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    val analyst = uiState.analystRankProgress
                    CyberCard(borderColor = CyberGreen.copy(alpha = 0.6f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Perfil de analista",
                                    tint = CyberGreen,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = uiState.certificateHolderName.ifBlank { "Estudiante CyberLab" },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = "Rango: ${analyst.currentTier.title} · ${uiState.xpPoints} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberGreen
                                    )
                                }
                            }
                            StatusBadge(
                                text = "v${BuildConfig.VERSION_NAME}",
                                accentColor = CyberCyan,
                                containerColor = CyberCyanContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProfileStatChip("Lecciones", "${uiState.completedLessonsCount}/${uiState.totalLessonsCount}", Modifier.weight(1f))
                            ProfileStatChip("Banderas CTF", "${uiState.solvedCtfIds.size + uiState.pentestSolvedIds.size}", Modifier.weight(1f))
                            ProfileStatChip("Checklist Casa", "${uiState.homeAuditChecklistIds.size}/5", Modifier.weight(1f))
                        }
                    }
                }

                // Personal Gemini API Key Card for Python Script Generator
                item {
                    val hasSavedKey = uiState.userGeminiApiKey.isNotBlank()
                    CyberCard(
                        borderColor = if (hasSavedKey) CyberGreen.copy(alpha = 0.65f) else CyberAmber.copy(alpha = 0.65f)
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
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = "Clave API de Gemini",
                                    tint = if (hasSavedKey) CyberGreen else CyberAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Clave API de Gemini (Taller Python)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = "Modelo gratuito gemini-2.5-flash",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan
                                    )
                                }
                            }
                            StatusBadge(
                                text = if (hasSavedKey) "Configurada" else "Sin clave",
                                accentColor = if (hasSavedKey) CyberGreen else CyberAmber,
                                containerColor = if (hasSavedKey) CyberGreenContainer else CyberAmberContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ingresa tu propia GEMINI_API_KEY de Google AI Studio para generar scripts defensivos desde la pestaña Python. Se guarda únicamente en este teléfono (DataStore) y nunca se incluye en el APK.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            label = { Text("GEMINI_API_KEY personal") },
                            placeholder = { Text("AIzaSy...") },
                            singleLine = true,
                            visualTransformation = if (showApiKey) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showApiKey = !showApiKey },
                                    modifier = Modifier.testTag("settings_toggle_api_key_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showApiKey) "Ocultar clave API" else "Mostrar clave API",
                                        tint = CyberCyan
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_gemini_api_key_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary,
                                cursorColor = CyberGreen
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onSaveGeminiApiKey(apiKeyDraft) },
                                enabled = apiKeyDraft.trim().isNotEmpty(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_save_gemini_api_key_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGreen,
                                    contentColor = CyberBackground,
                                    disabledContainerColor = CyberSurfaceElevated,
                                    disabledContentColor = CyberTextSecondary
                                )
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Guardar Clave",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (hasSavedKey) {
                                OutlinedButton(
                                    onClick = {
                                        apiKeyDraft = ""
                                        onSaveGeminiApiKey("")
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("settings_clear_gemini_api_key_button"),
                                    border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.7f))
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Borrar clave API", tint = CyberRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Borrar",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        textAlign = TextAlign.Center,
                                        color = CyberRed
                                    )
                                }
                            }
                        }
                    }
                }

                // GitHub Releases Update Checker Card
                item {
                    val updateState = uiState.updateCheckState
                    CyberCard(
                        borderColor = when (updateState) {
                            is AppUpdateCheckState.UpdateAvailable -> CyberGreen
                            is AppUpdateCheckState.Error -> CyberAmber
                            else -> CyberCyan.copy(alpha = 0.6f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdate,
                                    contentDescription = "Actualizador GitHub",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Actualizaciones desde GitHub",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTextPrimary
                                    )
                                    Text(
                                        text = GitHubUpdateChecker.REPO_SLUG,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Versión instalada: v${BuildConfig.VERSION_NAME} (código ${BuildConfig.VERSION_CODE}). Al buscar, comparamos estrictamente tag_name contra tu versión actual.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        when (updateState) {
                            AppUpdateCheckState.Idle -> {
                                Text(
                                    text = "Pulsa el botón para comprobar si hay una versión superior en GitHub Releases.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                            }

                            AppUpdateCheckState.Checking -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberCyan)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Consultando GitHub Releases...", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                                }
                            }

                            is AppUpdateCheckState.UpToDate -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CyberGreenContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, CyberGreen)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Actualizada", tint = CyberGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Tu app está al día (actual: v${updateState.currentVersion} · última en GitHub: ${updateState.latestTag}).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyberGreen
                                        )
                                    }
                                }
                            }

                            is AppUpdateCheckState.UpdateAvailable -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CyberGreenContainer.copy(alpha = 0.5f),
                                    border = BorderStroke(1.2.dp, CyberGreen)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "¡Nueva versión disponible: ${updateState.release.tagName}!",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CyberGreen
                                        )
                                        Text(
                                            text = "Instalada: v${updateState.currentVersion} → Disponible: ${updateState.release.tagName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = updateState.release.releaseNotes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyberTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        when (val dlState = uiState.apkDownloadState) {
                                            is ApkDownloadState.Downloading -> {
                                                val pct = dlState.progressPercent
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "Descargando APK...",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = CyberCyan
                                                    )
                                                    Text(
                                                        text = if (pct >= 0) "$pct%" else "...",
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = CyberGreen
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                if (pct >= 0) {
                                                    LinearProgressIndicator(
                                                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(8.dp)
                                                            .clip(RoundedCornerShape(4.dp)),
                                                        color = CyberGreen,
                                                        trackColor = CyberBorder
                                                    )
                                                } else {
                                                    LinearProgressIndicator(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(8.dp)
                                                            .clip(RoundedCornerShape(4.dp)),
                                                        color = CyberGreen,
                                                        trackColor = CyberBorder
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                val mb = dlState.downloadedBytes / (1024f * 1024f)
                                                Text(
                                                    text = String.format(Locale.US, "%.1f MB · ID #%d", mb, dlState.downloadId),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyberTextSecondary
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }

                                            is ApkDownloadState.ReadyToInstall -> {
                                                if (uiState.needsUnknownSourcesPermission) {
                                                    Button(
                                                        onClick = onRequestUnknownSourcesPermission,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .testTag("profile_grant_install_button"),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = CyberAmber,
                                                            contentColor = CyberBackground
                                                        )
                                                    ) {
                                                        Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("Autorizar Orígenes e Instalar", fontWeight = FontWeight.Bold)
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = { onInstallReadyApk(File(dlState.apkFilePath)) },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .testTag("profile_install_apk_button"),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = CyberGreen,
                                                            contentColor = CyberBackground
                                                        )
                                                    ) {
                                                        Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("Instalar APK Ahora (${dlState.tagName})", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }

                                            is ApkDownloadState.Error -> {
                                                Text(
                                                    text = dlState.message,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyberRed
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }

                                            ApkDownloadState.Idle -> Unit
                                        }

                                        if (uiState.apkDownloadState !is ApkDownloadState.ReadyToInstall) {
                                            val isBusy = uiState.isDownloading
                                            Button(
                                                onClick = { onUpdateNow(updateState.release) },
                                                enabled = !isBusy,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("download_update_button"),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = CyberGreen,
                                                    contentColor = CyberBackground,
                                                    disabledContainerColor = CyberGreenContainer,
                                                    disabledContentColor = CyberGreen
                                                )
                                            ) {
                                                Icon(Icons.Filled.CloudDownload, contentDescription = "Actualizar Ahora", modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isBusy) "Descargando..." else "Actualizar Ahora",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        if (uiState.isDownloading || uiState.apkDownloadState is ApkDownloadState.Error || (uiState.persistedUpdateTag == updateState.release.tagName && uiState.persistedUpdateDownloadId > 0L)) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            OutlinedButton(
                                                onClick = onResetUpdateLock,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("reset_update_lock_button"),
                                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                                            ) {
                                                Icon(Icons.Filled.Refresh, contentDescription = "Reiniciar candado", tint = CyberCyan, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (uiState.isDownloading) "Cancelar Descarga" else "Reiniciar Candado", color = CyberCyan)
                                            }
                                        }
                                    }
                                }
                            }

                            is AppUpdateCheckState.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CyberRedContainer,
                                    border = BorderStroke(1.dp, CyberRed)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Warning, contentDescription = "Error", tint = CyberRed, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = updateState.message, style = MaterialTheme.typography.bodySmall, color = CyberRed)
                                    }
                                }
                            }
                        }

                        val activeStatus = uiState.updateStatusMessage ?: downloadNotice
                        if (!activeStatus.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = activeStatus, style = MaterialTheme.typography.labelSmall, color = CyberAmber)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onCheckForUpdates,
                                enabled = updateState !is AppUpdateCheckState.Checking,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("check_updates_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCyan,
                                    contentColor = CyberBackground
                                )
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Buscar actualizaciones", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Buscar Actualización",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center
                                )
                            }
                            OutlinedButton(
                                onClick = { openReleaseDownloadSafely(GitHubUpdateChecker.RELEASES_WEB_URL) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_github_releases_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Ver Releases", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "GitHub",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                item {
                    CyberCard(borderColor = CyberBorder) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Shield, contentDescription = "Uso ético", tint = CyberGreen, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Compromiso de Uso Ético y Privacidad",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "CyberLab AI almacena tu progreso localmente con DataStore. Las herramientas de diagnóstico real (LAN, Puertos, SSL, DNS y servidor local 127.0.0.1) se ejecutan bajo tu control exclusivo para auditar redes y equipos propios o autorizados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CyberSurfaceElevated,
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CyberCyan)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = CyberTextSecondary)
        }
    }
}
