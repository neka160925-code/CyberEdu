package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.TermuxBridge
import com.example.model.CheatSheetCategory
import com.example.model.CheatSheetItem
import com.example.model.PracticeTarget
import com.example.ui.components.CommandAnatomyBreakdown
import com.example.ui.components.CyberCard
import com.example.ui.components.RunInTermuxButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalCodeBox
import com.example.ui.components.rememberTermuxCommandLauncher
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberGreenContainer
import com.example.ui.theme.CyberSurface

@Composable
fun CheatSheetScreen(
    items: List<CheatSheetItem>,
    onTryInConsole: (PracticeTarget, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<CheatSheetCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val launchInTermux = rememberTermuxCommandLauncher()

    val filtered = remember(items, selectedCategory, searchQuery) {
        items.filter { item ->
            val matchesCat = selectedCategory == null || item.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesText = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.explanation.lowercase().contains(q) ||
                item.commandOrCode.lowercase().contains(q)
            matchesCat && matchesText
        }
    }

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
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = CyberCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Comandos y Sintaxis",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Guía Rápida para consultar sin conexión",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusBadge(
                            text = "100% Offline",
                            accentColor = CyberGreen,
                            containerColor = CyberGreenContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar comando o sintaxis (ej. nmap, for, sha256)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cheatsheet_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                            cursorColor = CyberGreen
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Todos") },
                            modifier = Modifier.testTag("cheatsheet_filter_all"),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                selectedContainerColor = CyberGreenContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedLabelColor = CyberGreen
                            )
                        )
                        CheatSheetCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                label = { Text(cat.label) },
                                modifier = Modifier.testTag("cheatsheet_filter_${cat.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CyberSurface,
                                    selectedContainerColor = CyberCyanContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedLabelColor = CyberCyan
                                )
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    CyberCard {
                        Text(
                            text = "No se encontraron ejemplos para \"$searchQuery\". Prueba con 'nmap', 'ping', 'for' o 'sha256'.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    CheatSheetCard(
                        item = item,
                        onTryClick = { onTryInConsole(item.targetTab, item.commandOrCode) },
                        onRunInTermux = {
                            val cmd = if (item.targetTab == PracticeTarget.PYTHON) {
                                TermuxBridge.buildPythonTermuxCommand(item.commandOrCode)
                            } else {
                                item.commandOrCode
                            }
                            launchInTermux(cmd)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CheatSheetCard(
    item: CheatSheetItem,
    onTryClick: () -> Unit,
    onRunInTermux: () -> Unit
) {
    val isPython = item.targetTab == PracticeTarget.PYTHON
    val accent = if (isPython) CyberCyan else CyberGreen
    val container = if (isPython) CyberCyanContainer else CyberGreenContainer

    CyberCard(borderColor = accent.copy(alpha = 0.35f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            StatusBadge(
                text = item.category.label,
                accentColor = accent,
                containerColor = container
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.explanation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        TerminalCodeBox(
            title = if (isPython) "sintaxis_python.py" else "comando_terminal",
            code = item.commandOrCode
        )

        if (!isPython) {
            Spacer(modifier = Modifier.height(8.dp))
            CommandAnatomyBreakdown(
                command = item.commandOrCode,
                headerLabel = "Anatomía visual del comando"
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Consejo: ${item.tip}",
            style = MaterialTheme.typography.bodySmall,
            color = CyberCyan
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onTryClick,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("cheatsheet_try_${item.id}"),
            colors = ButtonDefaults.buttonColors(
                containerColor = container,
                contentColor = accent
            ),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Probar en consola",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        RunInTermuxButton(
            command = if (isPython) TermuxBridge.buildPythonTermuxCommand(item.commandOrCode) else item.commandOrCode,
            onRunInTermux = { onRunInTermux() },
            modifier = Modifier.fillMaxWidth(),
            label = if (isPython) "▶ Ejecutar en Termux Real (python3)" else "▶ Ejecutar en Termux Real",
            testTag = "cheatsheet_termux_${item.id}"
        )
    }
}
