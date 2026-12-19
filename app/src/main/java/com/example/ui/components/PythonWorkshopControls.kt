package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PythonTemplate
import com.example.model.SavedPythonScript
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

@Composable
fun PythonTemplateSelectorCard(
    templates: List<PythonTemplate>,
    selectedTemplate: PythonTemplate?,
    onSelectTemplate: (PythonTemplate) -> Unit
) {
    // 0 = Todas, 1 = Skulpt Offline, 2 = Termux Real
    var filterMode by remember { mutableIntStateOf(0) }
    val skulptCount = remember(templates) { templates.count { !it.isTermuxRecommended } }
    val termuxCount = remember(templates) { templates.count { it.isTermuxRecommended } }
    val filteredTemplates = remember(templates, filterMode) {
        when (filterMode) {
            1 -> templates.filter { !it.isTermuxRecommended }
            2 -> templates.filter { it.isTermuxRecommended }
            else -> templates
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Selector de Plantillas Python",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberGreen
                )
                StatusBadge(
                    text = selectedTemplate?.let {
                        if (it.isTermuxRecommended) "Termux Real" else it.levelLabel
                    } ?: "${templates.size} scripts",
                    accentColor = if (selectedTemplate?.isTermuxRecommended == true) CyberCyan else CyberGreen,
                    containerColor = if (selectedTemplate?.isTermuxRecommended == true) CyberCyanContainer else CyberGreenContainer
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val filterLabels = listOf(
                    "Todas (${templates.size})",
                    "Skulpt Offline ($skulptCount)",
                    "Termux Real ($termuxCount)"
                )
                filterLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("python_tpl_filter_$idx"),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CyberSurfaceElevated,
                            selectedContainerColor = if (idx == 2) CyberCyanContainer else CyberGreenContainer,
                            labelColor = CyberTextSecondary,
                            selectedLabelColor = if (idx == 2) CyberCyan else CyberGreen
                        )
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
                filteredTemplates.forEach { tpl ->
                    val isSelected = selectedTemplate?.id == tpl.id
                    val accent = if (tpl.isTermuxRecommended) CyberCyan else CyberGreen
                    val container = if (tpl.isTermuxRecommended) CyberCyanContainer else CyberGreenContainer
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectTemplate(tpl) },
                        leadingIcon = if (tpl.isTermuxRecommended) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Terminal,
                                    contentDescription = "Recomendado para Termux Real",
                                    tint = accent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else null,
                        label = {
                            Text(
                                text = tpl.title,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("python_tpl_${tpl.id}"),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CyberSurfaceElevated,
                            selectedContainerColor = container,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedLabelColor = accent
                        )
                    )
                }
            }

            if (selectedTemplate != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = selectedTemplate.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (selectedTemplate.isTermuxRecommended) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tip: Usa el botón '▶ Ejecutar en Termux Real' para correr este script con acceso real a archivos y red.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }
    }
}

@Composable
fun PythonAiGeneratorCard(
    prompt: String,
    isGenerating: Boolean,
    statusMessage: String?,
    isError: Boolean,
    hasApiKey: Boolean,
    onPromptChange: (String) -> Unit,
    onGenerate: (String?) -> Unit,
    onOpenSettings: () -> Unit
) {
    val quickPrompts = remember {
        listOf(
            "Auditor cabeceras HTTPS" to "Crea un script que revise las cabeceras de seguridad HTTPS de un dominio propio usando urllib.",
            "Detector fuerza bruta" to "Crea un script que analice un archivo de logs y muestre qué IPs superan 3 intentos fallidos.",
            "Verificador SHA-256" to "Crea un script que calcule el hash SHA-256 de archivos en ~/cyberlab_scripts para verificar integridad."
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CyberSurface,
        border = BorderStroke(
            1.dp,
            if (hasApiKey) CyberCyan.copy(alpha = 0.55f) else CyberAmber.copy(alpha = 0.6f)
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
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
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Generador IA de código Python",
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pedir Código Python con IA",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
                StatusBadge(
                    text = if (hasApiKey) "API Key lista" else "Sin API Key",
                    accentColor = if (hasApiKey) CyberGreen else CyberAmber,
                    containerColor = if (hasApiKey) CyberGreenContainer else CyberAmberContainer
                )
            }

            if (!hasApiKey) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyberAmberContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Añade tu clave API de Gemini en Ajustes para generar scripts defensivos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onOpenSettings,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("python_ai_open_settings_button"),
                            border = BorderStroke(1.dp, CyberAmber)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "Ir a Ajustes",
                                tint = CyberAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Ajustes",
                                color = CyberAmber,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPrompts.forEachIndexed { idx, (label, fullPrompt) ->
                    FilterChip(
                        selected = prompt == fullPrompt,
                        onClick = { onPromptChange(fullPrompt) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("python_ai_idea_$idx"),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CyberSurfaceElevated,
                            selectedContainerColor = CyberCyanContainer,
                            labelColor = CyberTextSecondary,
                            selectedLabelColor = CyberCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = prompt,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        text = "Ej. Crea un script que verifique certificados SSL de mi dominio...",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("python_ai_prompt_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary,
                    cursorColor = CyberGreen
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onGenerate(null) },
                enabled = !isGenerating && prompt.trim().length >= 6,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("python_ai_generate_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = CyberBackground,
                    disabledContainerColor = CyberSurfaceElevated,
                    disabledContentColor = CyberTextSecondary
                )
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CyberBackground
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generando script ético...",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Generar script con IA",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Generar Código con Gemini",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isError) CyberRedContainer.copy(alpha = 0.6f) else CyberGreenContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, if (isError) CyberRed.copy(alpha = 0.7f) else CyberGreen.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isError) CyberRed else CyberGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .testTag("python_ai_status_text")
                    )
                }
            }
        }
    }
}

@Composable
fun PythonSavedScriptsCard(
    activeTitle: String,
    savedScripts: List<SavedPythonScript>,
    onSaveCurrentScript: (String) -> Unit,
    onLoadScript: (SavedPythonScript) -> Unit,
    onDeleteScript: (String) -> Unit
) {
    var titleInput by remember { mutableStateOf(activeTitle) }

    LaunchedEffect(activeTitle) {
        if (activeTitle.isNotBlank() && titleInput != activeTitle) {
            titleInput = activeTitle
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Scripts guardados",
                        tint = CyberGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Guardar y Mis Scripts",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary
                    )
                }
                StatusBadge(
                    text = "${savedScripts.size} guardados",
                    accentColor = CyberGreen,
                    containerColor = CyberGreenContainer
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    singleLine = true,
                    placeholder = { Text("mi_herramienta.py", style = MaterialTheme.typography.bodySmall) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("python_save_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberGreen,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary,
                        cursorColor = CyberGreen
                    )
                )
                Button(
                    onClick = { onSaveCurrentScript(titleInput) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("python_save_script_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberGreen,
                        contentColor = CyberBackground
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Guardar script actual",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Guardar",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (savedScripts.isEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Aún no tienes scripts guardados. Dale un nombre arriba y pulsa 'Guardar' para conservar tu código en este dispositivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    savedScripts.forEach { script ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceElevated,
                            border = BorderStroke(1.dp, CyberBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderOpen,
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = script.title,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(
                                        onClick = { onLoadScript(script) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("saved_script_load_${script.id}"),
                                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = "Cargar",
                                            color = CyberCyan,
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteScript(script.id) },
                                        modifier = Modifier.testTag("saved_script_delete_${script.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Eliminar ${script.title}",
                                            tint = CyberRed,
                                            modifier = Modifier.size(18.dp)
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
}
