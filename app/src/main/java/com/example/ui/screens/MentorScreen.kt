package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.R
import com.example.model.MentorMessage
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
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.viewmodel.ChallengeUiState
import com.example.viewmodel.CyberLabUiState
import com.example.viewmodel.MentorRequestState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MentorScreen(
    uiState: CyberLabUiState,
    onSendMessage: (String) -> Unit,
    onReviewPython: () -> Unit,
    onClearChat: () -> Unit,
    onGenerateChallenge: (String) -> Unit,
    onSubmitChallengeAnswer: (String) -> Unit,
    onDismissChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var challengeAnswer by remember { mutableStateOf("") }
    var showHint by remember { mutableStateOf(false) }
    var isInputFocused by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val isBusy = uiState.mentorState is MentorRequestState.Loading ||
        uiState.mentorState is MentorRequestState.Streaming

    LaunchedEffect(uiState.challengeState) {
        if (uiState.challengeState is ChallengeUiState.Generating) {
            challengeAnswer = ""
            showHint = false
        }
    }

    LaunchedEffect(uiState.mentorMessages.size, uiState.mentorMessages.lastOrNull()?.text) {
        if (uiState.mentorMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.mentorMessages.size)
        }
    }

    LaunchedEffect(isInputFocused, imeBottomPx) {
        if ((isInputFocused || imeBottomPx > 0) && uiState.mentorMessages.isNotEmpty()) {
            listState.scrollToItem(uiState.mentorMessages.size)
            delay(100)
            listState.animateScrollToItem(uiState.mentorMessages.size)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Mentor Header + Generate Challenge CTA
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyberCyanContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyberCyan)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Mentor Ético IA", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Nivel ${uiState.rankInfo.level} (${uiState.rankInfo.title})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberGreen
                                )
                            }
                        }

                        Button(
                            onClick = { onGenerateChallenge("Python o Seguridad Defensiva") },
                            enabled = uiState.challengeState !is ChallengeUiState.Generating,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("generate_challenge_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberGreen,
                                contentColor = CyberBackground
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Reto Nuevo",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                textAlign = TextAlign.Center
                            )
                        }

                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier.testTag("clear_mentor_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Limpiar chat",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // AI Challenge Card (when generating, active, or error)
            AnimatedVisibility(visible = uiState.challengeState !is ChallengeUiState.Idle) {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    when (val chState = uiState.challengeState) {
                        ChallengeUiState.Idle -> Unit
                        ChallengeUiState.Generating -> {
                            CyberCard(borderColor = CyberGreen.copy(alpha = 0.5f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CyberGreen)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Gemini está diseñando un reto acorde a tu nivel (${uiState.rankInfo.title})...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyberGreen
                                    )
                                }
                            }
                        }
                        is ChallengeUiState.Error -> {
                            CyberCard(borderColor = CyberRed.copy(alpha = 0.6f), containerColor = CyberRedContainer) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(chState.message, style = MaterialTheme.typography.bodySmall, color = CyberRed, modifier = Modifier.weight(1f))
                                    IconButton(onClick = onDismissChallenge) {
                                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = CyberRed)
                                    }
                                }
                            }
                        }
                        is ChallengeUiState.Active -> {
                            val ch = chState.challenge
                            CyberCard(borderColor = CyberGreen.copy(alpha = 0.6f), containerColor = CyberSurfaceElevated) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge(ch.category, CyberCyan, CyberCyanContainer)
                                        StatusBadge("+${ch.xpReward} XP", CyberAmber, CyberAmberContainer)
                                    }
                                    IconButton(onClick = onDismissChallenge) {
                                        Icon(Icons.Default.Close, contentDescription = "Cerrar reto", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(ch.title, style = MaterialTheme.typography.titleMedium, color = CyberGreen)
                                Text(ch.difficulty, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(ch.prompt, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)

                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextButton(onClick = { showHint = !showHint }) {
                                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (showHint) "Ocultar pista" else "Ver pista",
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                            textAlign = TextAlign.Center,
                                            color = CyberAmber
                                        )
                                    }
                                    TextButton(onClick = { challengeAnswer = uiState.pythonCode }) {
                                        Icon(Icons.Default.Code, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Pegar mi Python",
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                            textAlign = TextAlign.Center,
                                            color = CyberCyan
                                        )
                                    }
                                }
                                if (showHint) {
                                    Text(
                                        text = "Pista: ${ch.starterHint}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberAmber
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }

                                OutlinedTextField(
                                    value = challengeAnswer,
                                    onValueChange = { challengeAnswer = it },
                                    placeholder = { Text("Escribe aquí tu código Python o respuesta defensiva...") },
                                    minLines = 2,
                                    maxLines = 5,
                                    modifier = Modifier.fillMaxWidth().testTag("challenge_answer_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onSubmitChallengeAnswer(challengeAnswer) },
                                        enabled = challengeAnswer.isNotBlank() && !chState.isEvaluating,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("validate_challenge_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberBackground)
                                    ) {
                                        if (chState.isEvaluating) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CyberBackground)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Validando...", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), textAlign = TextAlign.Center)
                                        } else {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Validar con IA", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), textAlign = TextAlign.Center)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onGenerateChallenge("Python o Seguridad Defensiva") },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Otro reto", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), textAlign = TextAlign.Center, color = CyberGreen)
                                    }
                                }

                                if (chState.evalError != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(chState.evalError, style = MaterialTheme.typography.bodySmall, color = CyberRed)
                                }

                                if (chState.evaluation != null) {
                                    val ev = chState.evaluation
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (ev.passed) CyberGreenContainer else CyberAmberContainer,
                                        border = BorderStroke(1.dp, if (ev.passed) CyberGreen else CyberAmber)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = if (ev.passed) "¡Reto Superado! (+${ch.xpReward} XP)" else "Casi lo tienes · Revisa y vuelve a intentar",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (ev.passed) CyberGreen else CyberAmber
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(ev.feedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Consejo: ${ev.improvedTip}", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Prompt Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onSendMessage("Explícame qué es una IP y un puerto usando un ejemplo de la vida real.") },
                    enabled = !isBusy,
                    label = { Text("¿Qué es IP y Puerto?") },
                    modifier = Modifier.testTag("mentor_chip_ip"),
                    colors = AssistChipDefaults.assistChipColors(containerColor = CyberSurface, labelColor = CyberCyan)
                )
                AssistChip(
                    onClick = { onSendMessage("¿Por qué WEP y WPS son peligrosos frente a WPA3?") },
                    enabled = !isBusy,
                    label = { Text("WEP vs WPA3") },
                    modifier = Modifier.testTag("mentor_chip_wep"),
                    colors = AssistChipDefaults.assistChipColors(containerColor = CyberSurface, labelColor = CyberCyan)
                )
                AssistChip(
                    onClick = onReviewPython,
                    enabled = !isBusy,
                    label = { Text("Revisar mi Python") },
                    modifier = Modifier.testTag("mentor_chip_python"),
                    colors = AssistChipDefaults.assistChipColors(containerColor = CyberSurface, labelColor = CyberGreen)
                )
                AssistChip(
                    onClick = { onSendMessage("Dame una pista según mi progreso actual en el Módem Virtual 192.168.1.254.") },
                    enabled = !isBusy,
                    label = { Text("Pista Lab Módem") },
                    modifier = Modifier.testTag("mentor_chip_hint"),
                    colors = AssistChipDefaults.assistChipColors(containerColor = CyberSurface, labelColor = CyberGreen)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Chat Messages
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.mentorMessages, key = { it.id }) { msg ->
                    MentorBubble(message = msg)
                }
                item(key = "mentor_bottom_anchor") {
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Composer Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyberSurface)
                    .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "Pregunta sobre redes, Python, phishing o el módem...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        maxLines = 4,
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.sp,
                            color = CyberTextPrimary
                        ),
                        cursorBrush = SolidColor(CyberCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isInputFocused = it.isFocused }
                            .testTag("mentor_message_input")
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() && !isBusy) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !isBusy,
                    modifier = Modifier.testTag("mentor_send_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = CyberCyan
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(id = R.string.cd_send_message),
                            tint = if (inputText.isNotBlank()) CyberGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MentorBubble(message: MentorMessage) {
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val bgColor = when {
        message.isError -> CyberRedContainer
        message.isUser -> CyberCyanContainer
        else -> CyberSurfaceElevated
    }
    val borderColor = when {
        message.isError -> CyberRed.copy(alpha = 0.6f)
        message.isUser -> CyberCyan.copy(alpha = 0.55f)
        else -> CyberBorder
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 580.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isUser) 16.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 16.dp
            ),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!message.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (message.isError) CyberRed else CyberGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (message.isError) "Error de conexión" else "Mentor Ético · Gemini",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (message.isError) CyberRed else CyberGreen
                        )
                        if (message.isStreaming) {
                            StatusBadge(
                                text = "Escribiendo...",
                                accentColor = CyberCyan,
                                containerColor = CyberCyanContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                if (message.text.isEmpty() && message.isStreaming) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = CyberCyan
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pensando explicación sencilla...",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (message.isError) CyberRed else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}
