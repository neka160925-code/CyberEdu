package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.MentorRepository
import com.example.data.AndroidSecurityCheckItem
import com.example.data.CyberAdvancedModules
import com.example.data.CyberCourseRepository
import com.example.data.CyberForensicRepository
import com.example.data.CyberPreferencesRepository
import com.example.data.FinalExamQuestion
import com.example.data.ForensicCase
import com.example.data.PersistedCyberState
import com.example.data.SimulatedTerminalEngine
import com.example.model.ActiveLessonLab
import com.example.model.AiChallenge
import com.example.model.ChallengeEvaluation
import com.example.model.CheatSheetItem
import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.CyberBadge
import com.example.model.CyberRankInfo
import com.example.model.LabValidationRule
import com.example.model.MentorMessage
import com.example.model.PracticeTarget
import com.example.model.PythonTemplate
import com.example.model.RouterLabState
import com.example.model.TerminalEntry
import com.example.model.WifiEncryption
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "CyberLabViewModel"

enum class ConsoleMode {
    TERMINAL,
    PYTHON,
    GUIDE
}

sealed interface MentorRequestState {
    data object Idle : MentorRequestState
    data object Loading : MentorRequestState
    data object Streaming : MentorRequestState
    data class Error(val message: String) : MentorRequestState
}

sealed interface ChallengeUiState {
    data object Idle : ChallengeUiState
    data object Generating : ChallengeUiState
    data class Active(
        val challenge: AiChallenge,
        val isEvaluating: Boolean = false,
        val evaluation: ChallengeEvaluation? = null,
        val evalError: String? = null
    ) : ChallengeUiState
    data class Error(val message: String) : ChallengeUiState
}

object LabValidationEvaluator {
    fun evaluate(
        rule: LabValidationRule,
        userInput: String,
        output: String,
        hasError: Boolean
    ): Boolean {
        if (hasError || output.isBlank()) return false
        val requiredFragment = rule.requiredInputFragment
        if (!requiredFragment.isNullOrBlank() && !userInput.contains(requiredFragment, ignoreCase = true)) {
            return false
        }
        if (rule.expectedKeywordsInOutput.isEmpty()) return true
        return if (rule.requireAnyKeyword) {
            rule.expectedKeywordsInOutput.any { keyword -> output.contains(keyword, ignoreCase = true) }
        } else {
            rule.expectedKeywordsInOutput.all { keyword -> output.contains(keyword, ignoreCase = true) }
        }
    }
}

data class CyberLabUiState(
    val modules: List<CourseModule> = CyberCourseRepository.getModules(),
    val cheatSheetItems: List<CheatSheetItem> = CyberAdvancedModules.getCheatSheetItems(),
    val completedLessonIds: Set<String> = emptySet(),
    val validatedLabLessonIds: Set<String> = emptySet(),
    val passedQuizLessonIds: Set<String> = emptySet(),
    val activeLessonLab: ActiveLessonLab? = null,
    val xpPoints: Int = 0,
    val awardedXpKeys: Set<String> = emptySet(),
    val solvedChallengesCount: Int = 0,
    val recentXpNotice: String? = null,
    val routerLab: RouterLabState = RouterLabState(devices = CyberCourseRepository.getInitialDevices()),
    val terminalHistory: List<TerminalEntry> = listOf(
        TerminalEntry(
            id = 1L,
            command = "help",
            output = "Bienvenido a CyberLab Terminal (CasaLab_WiFi 192.168.1.0/24).\nEscribe 'nmap 192.168.1.0/24', 'ifconfig', 'arp -a' o 'help'."
        )
    ),
    val consoleMode: ConsoleMode = ConsoleMode.TERMINAL,
    val pendingTerminalCommand: String = "",
    val pythonTemplates: List<PythonTemplate> = CyberCourseRepository.getPythonTemplates(),
    val pythonCode: String = CyberCourseRepository.getPythonTemplates().first().code,
    val pythonOutput: String = "Pulsa 'Ejecutar Python' para correr tu script localmente con Skulpt (sin internet).",
    val isPythonRunning: Boolean = false,
    val pythonHasError: Boolean = false,
    val mentorMessages: List<MentorMessage> = listOf(
        MentorMessage(
            id = "welcome",
            isUser = false,
            text = "¡Hola! Soy tu Mentor Ético de CyberLab AI. Puedo explicarte conceptos de redes, revisar tu código Python, darte pistas en el módem virtual 192.168.1.254 o crear retos a tu medida con Gemini."
        )
    ),
    val mentorState: MentorRequestState = MentorRequestState.Idle,
    val challengeState: ChallengeUiState = ChallengeUiState.Idle,
    val executedTerminalCommands: Set<String> = emptySet(),
    val hasRunPython: Boolean = false,
    val checkedAndroidChecklistIds: Set<String> = emptySet(),
    val androidChecklistItems: List<AndroidSecurityCheckItem> = CyberForensicRepository.getAndroidSecurityChecklist(),
    val finalExamQuestions: List<FinalExamQuestion> = CyberForensicRepository.getFinalExamQuestions(),
    val certificateHolderName: String = "",
    val certificateFolio: String = "",
    val certificateScore: Int = 0,
    val certificateDate: String = ""
) {
    val totalLessonsCount: Int
        get() = modules.sumOf { it.lessons.size }

    val completedLessonsCount: Int
        get() = completedLessonIds.size

    val courseProgress: Float
        get() = if (totalLessonsCount == 0) 0f else completedLessonsCount.toFloat() / totalLessonsCount.toFloat()

    val allModulesCompleted: Boolean
        get() = totalLessonsCount > 0 && completedLessonsCount >= totalLessonsCount

    val hasEarnedDiploma: Boolean
        get() = certificateFolio.isNotBlank() && certificateScore >= 80

    val forensicCases: List<ForensicCase>
        get() = CyberForensicRepository.buildForensicCases(
            labState = routerLab,
            executedTerminalCommands = executedTerminalCommands,
            hasRunPython = hasRunPython
        )

    val rankInfo: CyberRankInfo
        get() = CyberAdvancedModules.computeRankInfo(xpPoints)

    val badges: List<CyberBadge>
        get() = CyberAdvancedModules.computeBadges(
            completedLessons = completedLessonIds,
            awardedKeys = awardedXpKeys,
            routerLab = routerLab,
            solvedChallengesCount = solvedChallengesCount,
            solvedForensicCasesCount = forensicCases.count { it.isSolved },
            androidChecklistDone = androidChecklistItems.isNotEmpty() && checkedAndroidChecklistIds.size >= androidChecklistItems.size,
            certificateEarned = hasEarnedDiploma
        )
}

class CyberLabViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = CyberPreferencesRepository(application.applicationContext)
    private val mentorRepo = MentorRepository()

    private val _uiState = MutableStateFlow(CyberLabUiState())
    val uiState: StateFlow<CyberLabUiState> = _uiState.asStateFlow()

    private val chatHistory = mutableListOf<Content>()
    private var activeMentorJob: Job? = null
    private var activeChallengeJob: Job? = null
    private var terminalSeq = 2L

    init {
        viewModelScope.launch {
            prefsRepo.stateFlow.collect { saved ->
                applyPersistedState(saved)
            }
        }
    }

    private fun applyPersistedState(saved: PersistedCyberState) {
        val baseDevices = CyberCourseRepository.getInitialDevices().map { dev ->
            dev.copy(isBlocked = dev.id in saved.blockedDeviceIds)
        }
        val updatedLab = _uiState.value.routerLab.copy(
            networkScanCompleted = saved.networkScanCompleted,
            adminPasswordHardened = saved.adminPasswordHardened,
            adminPassword = saved.adminPassword,
            encryption = saved.encryption,
            wpsEnabled = saved.wpsEnabled,
            firewallEnabled = saved.firewallEnabled,
            remoteWanEnabled = saved.remoteWanEnabled,
            guestIsolationEnabled = saved.guestIsolationEnabled,
            devices = baseDevices
        )

        _uiState.update { current ->
            val syncedActiveLab = current.activeLessonLab?.let { lab ->
                if (lab.lessonId in saved.validatedLabLessonIds) lab.copy(isValidated = true) else lab
            }
            current.copy(
                completedLessonIds = saved.completedLessonIds,
                validatedLabLessonIds = saved.validatedLabLessonIds,
                passedQuizLessonIds = saved.passedQuizLessonIds,
                activeLessonLab = syncedActiveLab,
                xpPoints = saved.xpPoints,
                awardedXpKeys = saved.awardedXpKeys,
                solvedChallengesCount = saved.solvedChallengesCount,
                routerLab = updatedLab,
                pythonCode = saved.savedPythonCode ?: current.pythonCode,
                executedTerminalCommands = saved.executedTerminalCommands,
                hasRunPython = saved.hasRunPython,
                checkedAndroidChecklistIds = saved.checkedAndroidChecklistIds,
                certificateHolderName = saved.certificateHolderName,
                certificateFolio = saved.certificateFolio,
                certificateScore = saved.certificateScore,
                certificateDate = saved.certificateDate
            )
        }

        // Award XP once for any newly completed Router Lab mission
        updatedLab.missions.filter { it.isCompleted }.forEach { mission ->
            val rewardKey = "mission:${mission.id}"
            if (rewardKey !in saved.awardedXpKeys) {
                val amount = if (mission.id == "m4_hardening") 150 else 100
                viewModelScope.launch {
                    val awarded = prefsRepo.awardXpOnce(rewardKey, amount)
                    if (awarded) {
                        showXpNotice("+$amount XP · Misión '${mission.title}' completada")
                    }
                }
            }
        }

        // Award XP once for any newly solved Forensic Case
        val builtCases = CyberForensicRepository.buildForensicCases(
            labState = updatedLab,
            executedTerminalCommands = saved.executedTerminalCommands,
            hasRunPython = saved.hasRunPython
        )
        builtCases.filter { it.isSolved }.forEach { forensicCase ->
            val rewardKey = "forensic:${forensicCase.id}"
            if (rewardKey !in saved.awardedXpKeys) {
                viewModelScope.launch {
                    val awarded = prefsRepo.awardXpOnce(rewardKey, forensicCase.xpReward)
                    if (awarded) {
                        showXpNotice("+${forensicCase.xpReward} XP · ¡${forensicCase.codeName} resuelto!")
                    }
                }
            }
        }

        // Award XP once when all Android Security Checklist items are checked
        val totalChecks = CyberForensicRepository.getAndroidSecurityChecklist().size
        if (saved.checkedAndroidChecklistIds.size >= totalChecks && "android_checklist_all" !in saved.awardedXpKeys) {
            viewModelScope.launch {
                val awarded = prefsRepo.awardXpOnce("android_checklist_all", 100)
                if (awarded) {
                    showXpNotice("+100 XP · ¡Checklist de Seguridad Android completado!")
                }
            }
        }
    }

    private fun showXpNotice(message: String) {
        _uiState.update { it.copy(recentXpNotice = message) }
    }

    fun dismissXpNotice() {
        _uiState.update { it.copy(recentXpNotice = null) }
    }

    // --- Course & Simulators Actions ---
    fun startLessonLab(lesson: CourseLesson) {
        val practice = lesson.practice
        val alreadyValidated = lesson.id in _uiState.value.validatedLabLessonIds
        val activeLab = ActiveLessonLab(
            lessonId = lesson.id,
            lessonTitle = lesson.title,
            targetTab = practice.targetTab,
            objective = practice.objective,
            validationRule = practice.validationRule,
            isValidated = alreadyValidated
        )
        when (practice.targetTab) {
            PracticeTarget.TERMINAL -> {
                _uiState.update {
                    it.copy(
                        activeLessonLab = activeLab,
                        consoleMode = ConsoleMode.TERMINAL,
                        pendingTerminalCommand = practice.payload
                    )
                }
            }
            PracticeTarget.PYTHON -> {
                _uiState.update {
                    it.copy(
                        activeLessonLab = activeLab,
                        consoleMode = ConsoleMode.PYTHON,
                        pythonCode = practice.payload,
                        pythonHasError = false,
                        pythonOutput = "Escenario cargado para '${lesson.title}'. Revisa el código y pulsa 'Ejecutar Python' para validar."
                    )
                }
                viewModelScope.launch {
                    prefsRepo.savePythonCode(practice.payload)
                }
            }
            else -> Unit
        }
    }

    fun clearActiveLessonLab() {
        _uiState.update { it.copy(activeLessonLab = null) }
    }

    fun consumePendingTerminalCommand() {
        _uiState.update { it.copy(pendingTerminalCommand = "") }
    }

    fun recordLessonQuizPassed(lessonId: String) {
        viewModelScope.launch {
            val outcome = prefsRepo.markLessonQuizPassed(lessonId)
            when {
                outcome.lessonJustCompleted -> showXpNotice("+${outcome.xpEarned} XP · ¡Clase completada al 100%!")
                outcome.xpEarned > 0 -> showXpNotice("+${outcome.xpEarned} XP · ¡Evaluación aprobada! Completa el Lab en consola.")
            }
        }
    }

    fun markLessonCompleted(lessonId: String) {
        viewModelScope.launch {
            val newlyAwarded = prefsRepo.markLessonCompleted(lessonId)
            if (newlyAwarded) {
                showXpNotice("+100 XP · ¡Lección completada!")
            }
        }
    }

    fun markSimulatorCompleted(simKey: String, title: String) {
        viewModelScope.launch {
            val newlyAwarded = prefsRepo.awardXpOnce("sim:$simKey", 75)
            if (newlyAwarded) {
                showXpNotice("+75 XP · ¡Simulador '$title' superado!")
            }
        }
    }

    fun toggleAndroidChecklistItem(itemId: String) {
        viewModelScope.launch {
            prefsRepo.toggleAndroidChecklistItem(itemId)
        }
    }

    fun submitFinalExam(studentName: String, scorePercent: Int) {
        val cleanName = studentName.trim().ifEmpty { "Estudiante CyberLab" }
        if (scorePercent < 80) return

        val currentFolio = _uiState.value.certificateFolio
        val folio = currentFolio.ifBlank {
            "CLB-2026-" + UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        }
        val dateLabel = _uiState.value.certificateDate.ifBlank {
            SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-ES")).format(Date())
        }

        viewModelScope.launch {
            prefsRepo.saveCertificate(
                holderName = cleanName,
                folio = folio,
                scorePercent = scorePercent,
                dateLabel = dateLabel
            )
            val newlyAwarded = prefsRepo.awardXpOnce("final_exam_passed", 300)
            if (newlyAwarded) {
                showXpNotice("+300 XP · ¡Examen Final aprobado! Diploma listo.")
            }
        }
    }

    fun updateCertificateHolderName(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            prefsRepo.updateCertificateHolderName(clean)
        }
    }

    // --- Router Lab Actions ---
    fun runLabNetworkScan() {
        viewModelScope.launch {
            prefsRepo.setNetworkScanCompleted(true)
        }
    }

    fun loginAdminPanel(username: String, password: String): Boolean {
        val currentLab = _uiState.value.routerLab
        val valid = username.trim() == currentLab.adminUsername && password == currentLab.adminPassword
        if (valid) {
            _uiState.update { it.copy(routerLab = it.routerLab.copy(adminPanelLoggedIn = true)) }
        }
        return valid
    }

    fun logoutAdminPanel() {
        _uiState.update { it.copy(routerLab = it.routerLab.copy(adminPanelLoggedIn = false)) }
    }

    fun updateRouterAdminPassword(newPassword: String): String? {
        val trimmed = newPassword.trim()
        if (trimmed.length < 12) {
            return "La contraseña debe tener al menos 12 caracteres."
        }
        if (trimmed.equals("admin", ignoreCase = true) || trimmed == "123456789012") {
            return "Evita contraseñas predecibles o de fábrica."
        }
        val hasUpper = trimmed.any { it.isUpperCase() }
        val hasDigit = trimmed.any { it.isDigit() }
        if (!hasUpper || !hasDigit) {
            return "Incluye al menos una letra mayúscula y un número."
        }
        viewModelScope.launch {
            prefsRepo.updateAdminPassword(trimmed)
        }
        return null
    }

    fun updateWifiEncryption(encryption: WifiEncryption) {
        viewModelScope.launch {
            prefsRepo.setWifiEncryption(encryption)
        }
    }

    fun toggleWps(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setWpsEnabled(enabled)
        }
    }

    fun toggleFirewall(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setFirewallEnabled(enabled)
        }
    }

    fun toggleRemoteWan(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setRemoteWanEnabled(enabled)
        }
    }

    fun toggleGuestIsolation(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setGuestIsolationEnabled(enabled)
        }
    }

    fun toggleDeviceBlocked(deviceId: String, blocked: Boolean) {
        viewModelScope.launch {
            prefsRepo.toggleDeviceBlocked(deviceId, blocked)
        }
    }

    fun resetRouterLab() {
        _uiState.update { it.copy(routerLab = it.routerLab.copy(adminPanelLoggedIn = false)) }
        viewModelScope.launch {
            prefsRepo.resetRouterLab()
        }
    }

    // --- Console & Terminal Actions ---
    fun setConsoleMode(mode: ConsoleMode) {
        _uiState.update { it.copy(consoleMode = mode) }
    }

    fun openTerminalWithCommand(command: String) {
        _uiState.update {
            it.copy(
                consoleMode = ConsoleMode.TERMINAL,
                pendingTerminalCommand = command
            )
        }
        executeTerminalCommand(command)
    }

    fun openPythonWithCode(code: String) {
        _uiState.update {
            it.copy(
                consoleMode = ConsoleMode.PYTHON,
                pythonCode = code,
                pythonHasError = false,
                pythonOutput = "Código cargado. Pulsa 'Ejecutar Python' para correrlo localmente."
            )
        }
        viewModelScope.launch {
            prefsRepo.savePythonCode(code)
        }
    }

    fun executeTerminalCommand(command: String) {
        val trimmed = command.trim()
        val result = SimulatedTerminalEngine.execute(trimmed, _uiState.value.routerLab)
        if (result.shouldClear) {
            _uiState.update { it.copy(terminalHistory = emptyList(), pendingTerminalCommand = "") }
            return
        }
        val entry = TerminalEntry(
            id = terminalSeq++,
            command = trimmed,
            output = result.output,
            isError = result.isError
        )
        _uiState.update {
            it.copy(
                terminalHistory = (it.terminalHistory + entry).takeLast(50),
                pendingTerminalCommand = ""
            )
        }
        if (!result.isError && trimmed.isNotEmpty() && trimmed.lowercase() != "help") {
            viewModelScope.launch {
                prefsRepo.recordExecutedTerminalCommand(trimmed.lowercase())
            }
        }
        if (result.triggeredNetworkScan) {
            runLabNetworkScan()
        }

        val activeLab = _uiState.value.activeLessonLab
        if (activeLab != null && activeLab.targetTab == PracticeTarget.TERMINAL) {
            val passed = LabValidationEvaluator.evaluate(
                rule = activeLab.validationRule,
                userInput = trimmed,
                output = result.output,
                hasError = result.isError
            )
            if (passed) {
                _uiState.update { current ->
                    current.copy(
                        activeLessonLab = current.activeLessonLab?.copy(isValidated = true)
                    )
                }
                viewModelScope.launch {
                    val outcome = prefsRepo.markLessonLabValidated(activeLab.lessonId)
                    when {
                        outcome.lessonJustCompleted -> showXpNotice("+${outcome.xpEarned} XP · ¡Clase completada al 100%!")
                        outcome.xpEarned > 0 -> showXpNotice("+${outcome.xpEarned} XP · ${activeLab.validationRule.successMessage}")
                        else -> showXpNotice(activeLab.validationRule.successMessage)
                    }
                }
            }
        }
    }

    // --- Python Skulpt Actions ---
    fun updatePythonCode(code: String) {
        _uiState.update { it.copy(pythonCode = code) }
        viewModelScope.launch {
            prefsRepo.savePythonCode(code)
        }
    }

    fun selectPythonTemplate(template: PythonTemplate) {
        openPythonWithCode(template.code)
        _uiState.update {
            it.copy(
                pythonOutput = "Plantilla '${template.title}' cargada. Pulsa Ejecutar para probarla."
            )
        }
    }

    fun onPythonRunStarted() {
        _uiState.update {
            it.copy(
                isPythonRunning = true,
                pythonHasError = false,
                pythonOutput = ""
            )
        }
        viewModelScope.launch {
            prefsRepo.markPythonExecuted()
        }
    }

    fun onPythonOutputChunk(chunk: String) {
        _uiState.update {
            it.copy(pythonOutput = it.pythonOutput + chunk)
        }
    }

    fun onPythonError(error: String) {
        _uiState.update {
            val prefix = if (it.pythonOutput.isNotBlank()) "${it.pythonOutput}\n" else ""
            it.copy(
                isPythonRunning = false,
                pythonHasError = true,
                pythonOutput = "${prefix}[Error Python]\n$error"
            )
        }
    }

    fun onPythonFinished() {
        var finalOutput = ""
        var codeUsed = ""
        var hasError = false
        _uiState.update {
            finalOutput = it.pythonOutput.ifBlank { "(El script terminó sin imprimir texto en consola)" }
            codeUsed = it.pythonCode
            hasError = it.pythonHasError
            it.copy(
                isPythonRunning = false,
                pythonOutput = finalOutput
            )
        }
        val activeLab = _uiState.value.activeLessonLab
        if (activeLab != null && activeLab.targetTab == PracticeTarget.PYTHON) {
            val passed = LabValidationEvaluator.evaluate(
                rule = activeLab.validationRule,
                userInput = codeUsed,
                output = finalOutput,
                hasError = hasError
            )
            if (passed) {
                _uiState.update { current ->
                    current.copy(
                        activeLessonLab = current.activeLessonLab?.copy(isValidated = true)
                    )
                }
                viewModelScope.launch {
                    val outcome = prefsRepo.markLessonLabValidated(activeLab.lessonId)
                    when {
                        outcome.lessonJustCompleted -> showXpNotice("+${outcome.xpEarned} XP · ¡Clase completada al 100%!")
                        outcome.xpEarned > 0 -> showXpNotice("+${outcome.xpEarned} XP · ${activeLab.validationRule.successMessage}")
                        else -> showXpNotice(activeLab.validationRule.successMessage)
                    }
                }
            }
        }
    }

    // --- AI Challenge Generator & Validator ---
    fun generateNewChallenge(topicPreference: String = "Python o Seguridad Defensiva") {
        activeChallengeJob?.cancel()
        val rank = _uiState.value.rankInfo
        _uiState.update { it.copy(challengeState = ChallengeUiState.Generating) }

        activeChallengeJob = viewModelScope.launch {
            try {
                val challenge = mentorRepo.generateChallenge(
                    rankTitle = rank.title,
                    level = rank.level,
                    topicPreference = topicPreference
                )
                _uiState.update {
                    it.copy(challengeState = ChallengeUiState.Active(challenge = challenge))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Challenge generation timed out", e)
                _uiState.update {
                    it.copy(challengeState = ChallengeUiState.Error("La IA tardó demasiado generando el reto. Intenta de nuevo."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Challenge generation failed", e)
                _uiState.update {
                    it.copy(challengeState = ChallengeUiState.Error(e.localizedMessage ?: "No se pudo generar el reto con Gemini."))
                }
            }
        }
    }

    fun evaluateChallengeAnswer(userAnswer: String) {
        val current = _uiState.value.challengeState as? ChallengeUiState.Active ?: return
        val cleanAnswer = userAnswer.trim()
        if (cleanAnswer.isEmpty()) return

        activeChallengeJob?.cancel()
        _uiState.update {
            it.copy(challengeState = current.copy(isEvaluating = true, evalError = null))
        }

        activeChallengeJob = viewModelScope.launch {
            try {
                val eval = mentorRepo.evaluateChallenge(current.challenge, cleanAnswer)
                _uiState.update {
                    it.copy(
                        challengeState = current.copy(
                            isEvaluating = false,
                            evaluation = eval,
                            evalError = null
                        )
                    )
                }
                if (eval.passed) {
                    val awarded = prefsRepo.recordSolvedChallenge(
                        challengeId = current.challenge.id,
                        xpReward = current.challenge.xpReward
                    )
                    if (awarded) {
                        showXpNotice("+${current.challenge.xpReward} XP · ¡Reto IA superado!")
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Challenge evaluation timed out", e)
                _uiState.update {
                    it.copy(
                        challengeState = current.copy(
                            isEvaluating = false,
                            evalError = "La validación tardó demasiado. Intenta de nuevo."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Challenge evaluation failed", e)
                _uiState.update {
                    it.copy(
                        challengeState = current.copy(
                            isEvaluating = false,
                            evalError = e.localizedMessage ?: "Error al validar respuesta con Gemini."
                        )
                    )
                }
            }
        }
    }

    fun clearActiveChallenge() {
        activeChallengeJob?.cancel()
        _uiState.update { it.copy(challengeState = ChallengeUiState.Idle) }
    }

    // --- Mentor IA (Firebase AI Logic) ---
    fun sendMentorMessage(userText: String, includeLabContext: Boolean = true) {
        val cleanText = userText.trim()
        if (cleanText.isEmpty()) return

        activeMentorJob?.cancel()

        val userMessageId = UUID.randomUUID().toString()
        val assistantMessageId = UUID.randomUUID().toString()

        _uiState.update { state ->
            state.copy(
                mentorMessages = state.mentorMessages +
                    MentorMessage(id = userMessageId, isUser = true, text = cleanText) +
                    MentorMessage(id = assistantMessageId, isUser = false, text = "", isStreaming = true),
                mentorState = MentorRequestState.Loading
            )
        }

        val promptWithContext = if (includeLabContext) {
            val state = _uiState.value
            val lab = state.routerLab
            val rank = state.rankInfo
            """
            [Contexto actual del alumno]
            - Nivel: ${rank.level} (${rank.title}, ${rank.currentXp} XP)
            - Lecciones completadas: ${state.completedLessonsCount}/${state.totalLessonsCount}
            - Estado del Módem Virtual (192.168.1.254): Puntaje ${lab.securityScore}%, Cifrado=${lab.encryption.displayName}, WPS=${if (lab.wpsEnabled) "Activo" else "Apagado"}, ClaveAdmin=${if (lab.adminPasswordHardened) "Cambiada" else "Por defecto (admin)"}, Firewall=${lab.firewallEnabled}, WANRemota=${lab.remoteWanEnabled}

            Consulta del alumno:
            $cleanText
            """.trimIndent()
        } else {
            cleanText
        }

        activeMentorJob = viewModelScope.launch {
            try {
                var latestReply = ""
                mentorRepo.streamMentorReply(
                    history = chatHistory.toList(),
                    userPromptWithContext = promptWithContext
                ).collect { partialText ->
                    latestReply = partialText
                    _uiState.update { current ->
                        current.copy(
                            mentorState = MentorRequestState.Streaming,
                            mentorMessages = current.mentorMessages.map { msg ->
                                if (msg.id == assistantMessageId) {
                                    msg.copy(text = partialText, isStreaming = true)
                                } else msg
                            }
                        )
                    }
                }

                if (latestReply.isNotBlank()) {
                    chatHistory.add(content("user") { text(cleanText) })
                    chatHistory.add(content("model") { text(latestReply) })
                    _uiState.update { current ->
                        current.copy(
                            mentorState = MentorRequestState.Idle,
                            mentorMessages = current.mentorMessages.map { msg ->
                                if (msg.id == assistantMessageId) {
                                    msg.copy(text = latestReply, isStreaming = false)
                                } else msg
                            }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mentor IA request timed out", e)
                val errorMsg = "El Mentor IA tardó demasiado en responder. Verifica tu conexión e inténtalo de nuevo."
                markMentorMessageError(assistantMessageId, errorMsg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mentor IA request failed", e)
                val errorMsg = "No se pudo conectar con el Mentor IA: ${e.localizedMessage ?: "Error inesperado"}"
                markMentorMessageError(assistantMessageId, errorMsg)
            }
        }
    }

    fun askMentorToReviewPython() {
        val state = _uiState.value
        val prompt = """
            Por favor revisa mi script de Python y dime qué hace bien, si tiene algún error o cómo mejorarlo para ciberseguridad defensiva:

            ```python
            ${state.pythonCode}
            ```

            Resultado obtenido en consola:
            ${state.pythonOutput}
        """.trimIndent()
        sendMentorMessage(prompt, includeLabContext = false)
    }

    private fun markMentorMessageError(messageId: String, errorMsg: String) {
        _uiState.update { current ->
            current.copy(
                mentorState = MentorRequestState.Error(errorMsg),
                mentorMessages = current.mentorMessages.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(text = errorMsg, isStreaming = false, isError = true)
                    } else msg
                }
            )
        }
    }

    fun clearMentorChat() {
        activeMentorJob?.cancel()
        chatHistory.clear()
        _uiState.update {
            it.copy(
                mentorState = MentorRequestState.Idle,
                mentorMessages = listOf(
                    MentorMessage(
                        id = "welcome_${System.currentTimeMillis()}",
                        isUser = false,
                        text = "Conversación reiniciada. ¿Sobre qué tema de redes, Python, defensa web o el módem quieres preguntar?"
                    )
                )
            )
        }
    }
}
