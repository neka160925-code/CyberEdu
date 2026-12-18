package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ApkAuditFindingQuestion
import com.example.data.MobileAuditEngine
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkAnalysisLabScreen(
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    onAskMentor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val apkCase = remember { MobileAuditEngine.getSimulatedApkCase() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Manifest, 1=Código, 2=Retos y Parches
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var completionReported by remember { mutableStateOf(false) }

    val solvedCount = apkCase.questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
    val allSolved = solvedCount == apkCase.questions.size

    LaunchedEffect(allSolved) {
        if (allSolved && !completionReported) {
            completionReported = true
            onCompleted()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CyberBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Laboratorio de Análisis de APK",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberTextPrimary
                        )
                        Text(
                            text = "OWASP Mobile · AndroidManifest y Código Seguro",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberGreen
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("apk_lab_back_button")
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
                .background(CyberBackground),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header card describing the fictional suspicious APK
                item {
                    CyberCard(borderColor = CyberAmber.copy(alpha = 0.6f)) {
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
                                    contentDescription = "Muestra APK simulada",
                                    tint = CyberAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = apkCase.appName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyberTextPrimary
                                )
                            }
                            StatusBadge(
                                text = "$solvedCount/${apkCase.questions.size} hallazgos",
                                accentColor = if (allSolved) CyberGreen else CyberAmber,
                                containerColor = if (allSolved) CyberGreenContainer else CyberAmberContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Paquete: ${apkCase.packageName} · ${apkCase.originNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Misión: Inspecciona el AndroidManifest.xml y el código fuente para descubrir permisos abusivos, contraseñas guardadas sin cifrar y tráfico HTTP vulnerable; luego responde los 3 retos para desbloquear el parche seguro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                    }
                }

                // Segmented 3-tab selector
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val labels = listOf("Manifest XML", "Código (.kt)", "Retos ($solvedCount/3)")
                        labels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = labels.size),
                                modifier = Modifier.testTag("apk_lab_tab_$idx"),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = CyberGreenContainer,
                                    activeContentColor = CyberGreen,
                                    inactiveContainerColor = CyberSurface,
                                    inactiveContentColor = CyberTextSecondary
                                )
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        item {
                            CyberCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Description, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Inspección de AndroidManifest.xml",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Fíjate bien en qué permisos solicita un simple 'limpiador de caché' y qué banderas inseguras tiene la etiqueta <application>:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                TerminalCodeBox(
                                    title = "AndroidManifest.xml (UltraCleaner Pro)",
                                    code = apkCase.manifestXml
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ManifestRedFlagTip(
                                        tag = "READ_SMS + BIND_ACCESSIBILITY_SERVICE",
                                        detail = "Un limpiador no necesita leer códigos SMS ni controlar la pantalla."
                                    )
                                    ManifestRedFlagTip(
                                        tag = "usesCleartextTraffic=\"true\" + debuggable=\"true\"",
                                        detail = "Permite tráfico HTTP sin cifrar (MitM) y depuración abierta en producción."
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            CyberCard(borderColor = CyberAmber.copy(alpha = 0.45f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Code, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Inspección de Código Descompilado",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = CyberTextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Revisa cómo guarda esta app las credenciales del usuario y a qué dirección URL envía los datos de sesión:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                TerminalCodeBox(
                                    title = "AuthStorage.kt & NetworkClient.kt",
                                    code = apkCase.sourceCodeSnippet
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { selectedTab = 2 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("apk_lab_go_to_challenges"),
                                    border = BorderStroke(1.dp, CyberGreen)
                                ) {
                                    Icon(Icons.Default.BugReport, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ir a responder los 3 retos de auditoría", color = CyberGreen)
                                }
                            }
                        }
                    }

                    2 -> {
                        if (allSolved) {
                            item {
                                CyberCard(
                                    borderColor = CyberGreen,
                                    containerColor = CyberGreenContainer.copy(alpha = 0.45f)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.GppGood, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "¡Auditoría APK Completada al 100%! (+60 XP)",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = CyberGreen
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Identificaste permisos abusivos, almacenamiento en texto plano y tráfico HTTP inseguro, junto con sus parches OWASP Mobile.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextPrimary
                                    )
                                }
                            }
                        }

                        apkCase.questions.forEach { q ->
                            item(key = q.id) {
                                ApkAuditQuestionCard(
                                    question = q,
                                    selectedIndex = selectedAnswers[q.id],
                                    onSelect = { idx -> selectedAnswers[q.id] = idx }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = {
                            onAskMentor(
                                "Estoy haciendo el Laboratorio Simulado de Análisis de APK (OWASP Mobile) en CyberLab. Explícame en lenguaje sencillo cómo auditar AndroidManifest.xml y por qué SharedPreferences sin cifrar más usesCleartextTraffic=true son riesgos críticos."
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("apk_lab_ask_mentor"),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pedir explicación sencilla al Mentor IA", color = CyberCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun ManifestRedFlagTip(tag: String, detail: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberRedContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, CyberRed.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = CyberRed,
                modifier = Modifier.size(16.dp).padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CyberRed
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextPrimary
                )
            }
        }
    }
}

@Composable
private fun ApkAuditQuestionCard(
    question: ApkAuditFindingQuestion,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit
) {
    val isCorrect = selectedIndex == question.correctIndex
    val hasAnswered = selectedIndex != null

    CyberCard(
        borderColor = when {
            isCorrect -> CyberGreen
            hasAnswered -> CyberRed.copy(alpha = 0.65f)
            else -> CyberBorder
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(
                text = question.owaspTag,
                accentColor = CyberCyan,
                containerColor = CyberCyanContainer
            )
            if (isCorrect) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Hallazgo correcto",
                    tint = CyberGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = question.stepTitle,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = CyberTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = question.question,
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            question.options.forEachIndexed { idx, opt ->
                val isSelected = selectedIndex == idx
                val optBorder = when {
                    isSelected && idx == question.correctIndex -> CyberGreen
                    isSelected -> CyberRed
                    else -> CyberBorder
                }
                val optBg = when {
                    isSelected && idx == question.correctIndex -> CyberGreenContainer.copy(alpha = 0.5f)
                    isSelected -> CyberRedContainer.copy(alpha = 0.45f)
                    else -> CyberSurfaceElevated
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(idx) }
                        .testTag("${question.id}_opt_$idx"),
                    shape = RoundedCornerShape(10.dp),
                    color = optBg,
                    border = BorderStroke(1.dp, optBorder)
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (hasAnswered) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isCorrect) question.explanation else "Casi: vuelve a revisar las etiquetas y código en las pestañas anteriores e intenta de nuevo.",
                style = MaterialTheme.typography.bodySmall,
                color = if (isCorrect) CyberGreen else CyberAmber
            )
        }

        if (isCorrect) {
            Spacer(modifier = Modifier.height(10.dp))
            TerminalCodeBox(
                title = "Cómo remediarlo (Parche OWASP Mobile)",
                code = question.remediationCode
            )
        }
    }
}
