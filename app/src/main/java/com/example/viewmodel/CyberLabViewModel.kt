package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.GeminiScriptGenerator
import com.example.ai.MentorRepository
import com.example.data.AnalystRankProgress
import com.example.data.AndroidSecurityCheckItem
import com.example.data.ApkDownloadState
import com.example.data.AppUpdateCheckState
import com.example.data.CtfRepository
import com.example.data.CustomHttpRequestSpec
import com.example.data.CustomHttpResponseResult
import com.example.data.CyberAdvancedModules
import com.example.data.CyberCourseRepository
import com.example.data.CyberForensicRepository
import com.example.data.CyberPreferencesRepository
import com.example.data.CyberToolsEngine
import com.example.data.DailyChallengeRepository
import com.example.data.DnsLookupBundle
import com.example.data.FieldSwissKnifeEngine
import com.example.data.FinalExamQuestion
import com.example.data.FindingSeverity
import com.example.data.ForensicCase
import com.example.data.GitHubUpdateChecker
import com.example.data.InstalledAppsAuditReport
import com.example.data.LabPhaseCommandMatcher
import com.example.data.LanHostResult
import com.example.data.LocalHttpResponse
import com.example.data.LocalNetworkInfo
import com.example.data.LocalVulnerableHttpServer
import com.example.data.MemoryWeakPointItem
import com.example.data.MobileAuditEngine
import com.example.data.PacketInspectorRepository
import com.example.data.PedagogyEngine
import com.example.data.PentestCryptoAudit
import com.example.data.PentestSandboxRepository
import com.example.data.PentestTargetMachine
import com.example.data.PersistedCyberState
import com.example.data.PwnedPasswordCheckResult
import com.example.data.RealNetworkAuditEngine
import com.example.data.RedTeamWriteup
import com.example.data.RouterGatewayAuditResult
import com.example.data.SimulatedPacket
import com.example.data.SimulatedTerminalEngine
import com.example.data.StudyStreakSummary
import com.example.data.SubnetCalculationResult
import com.example.data.TcpPortScanResult
import com.example.data.TerminalCheatSheetCatalog
import com.example.data.TerminalCommandResult
import com.example.data.WakeOnLanResult
import com.example.data.WebOwaspBrowserState
import com.example.data.WebOwaspPortalEngine
import com.example.data.WebSecurityAuditResult
import com.example.data.WifiLiveDetails
import com.example.model.ActiveCtfMission
import com.example.model.ActiveLessonLab
import com.example.model.AiChallenge
import com.example.model.ChallengeEvaluation
import com.example.model.CheatSheetItem
import com.example.model.CourseLesson
import com.example.model.CourseModule
import com.example.model.CtfChallenge
import com.example.model.CyberBadge
import com.example.model.CyberRankInfo
import com.example.model.DynamicCtfDifficulty
import com.example.model.DynamicCtfTopic
import com.example.model.LabValidationRule
import com.example.model.MentorMessage
import com.example.model.PracticeTarget
import com.example.model.PythonTemplate
import com.example.model.RouterLabState
import com.example.model.SavedPythonScript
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
import java.io.File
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

sealed interface DynamicCtfUiState {
    data object Idle : DynamicCtfUiState
    data class Generating(
        val topic: DynamicCtfTopic,
        val difficulty: DynamicCtfDifficulty
    ) : DynamicCtfUiState
    data class Error(val message: String) : DynamicCtfUiState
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

data class FieldSwissKnifeState(
    val wifiDetails: WifiLiveDetails? = null,
    val cidrResult: SubnetCalculationResult? = CyberToolsEngine.calculateSubnet("192.168.1.0/24").getOrNull(),
    val cidrError: String? = null,
    val isSendingWol: Boolean = false,
    val wolResult: WakeOnLanResult? = null,
    val wolError: String? = null,
    val isSendingHttpRequest: Boolean = false,
    val httpResponse: CustomHttpResponseResult? = null,
    val httpError: String? = null,
    val generatedPassword: String = CyberToolsEngine.generateSecurePassword(18, true, true, true),
    val isCheckingPwned: Boolean = false,
    val pwnedResult: PwnedPasswordCheckResult? = null,
    val pwnedError: String? = null,
    val isGrabbingBanner: Boolean = false,
    val directBannerOutput: String? = null
)

data class RealAuditLabState(
    val detectedNetwork: LocalNetworkInfo? = null,
    val isLanScanning: Boolean = false,
    val lanScannedCount: Int = 0,
    val lanHosts: List<LanHostResult> = emptyList(),
    val lanError: String? = null,
    val selectedPortTargetIp: String = "",
    val isPortScanning: Boolean = false,
    val portsScannedCount: Int = 0,
    val portResults: List<TcpPortScanResult> = emptyList(),
    val portError: String? = null,
    val webAuditUrl: String = "https://cloudflare.com",
    val isWebAuditing: Boolean = false,
    val webAuditResult: WebSecurityAuditResult? = null,
    val webAuditError: String? = null,
    val dnsQueryDomain: String = "cloudflare.com",
    val isDnsQuerying: Boolean = false,
    val dnsBundle: DnsLookupBundle? = null,
    val dnsError: String? = null,
    val detectedGatewayIp: String = "",
    val isRouterAuditing: Boolean = false,
    val routerAuditResult: RouterGatewayAuditResult? = null,
    val routerAuditError: String? = null,
    val isLocalServerRunning: Boolean = false,
    val localServerPort: Int = LocalVulnerableHttpServer.DEFAULT_PORT,
    val localServerLogs: List<String> = emptyList(),
    val localServerLastResponse: LocalHttpResponse? = null,
    val solvedLocalServerIds: Set<String> = emptySet(),
    val isBruteAuditing: Boolean = false,
    val localServerError: String? = null,
    val swissKnife: FieldSwissKnifeState = FieldSwissKnifeState(),
    val isScanningInstalledApps: Boolean = false,
    val installedAppsAuditReport: InstalledAppsAuditReport? = null,
    val installedAppsAuditError: String? = null
)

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
    val pythonTemplates: List<PythonTemplate> = CyberCourseRepository.getAllPythonWorkshopTemplates(),
    val pythonCode: String = CyberCourseRepository.getPythonTemplates().first().code,
    val activePythonScriptTitle: String = "generador_claves.py",
    val savedPythonScripts: List<SavedPythonScript> = emptyList(),
    val userGeminiApiKey: String = "",
    val pythonAiPrompt: String = "",
    val isGeneratingPythonScript: Boolean = false,
    val pythonAiStatusMessage: String? = null,
    val pythonAiIsError: Boolean = false,
    val pythonOutput: String = "Pulsa 'Ejecutar en Skulpt' para probar offline o 'Ejecutar en Termux Real' para scripts con red/archivos.",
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
    val dynamicCtfState: DynamicCtfUiState = DynamicCtfUiState.Idle,
    val executedTerminalCommands: Set<String> = emptySet(),
    val hasRunPython: Boolean = false,
    val checkedAndroidChecklistIds: Set<String> = emptySet(),
    val androidChecklistItems: List<AndroidSecurityCheckItem> = CyberForensicRepository.getAndroidSecurityChecklist(),
    val finalExamQuestions: List<FinalExamQuestion> = CyberForensicRepository.getFinalExamQuestions(),
    val certificateHolderName: String = "",
    val certificateFolio: String = "",
    val certificateScore: Int = 0,
    val certificateDate: String = "",
    val ctfChallenges: List<CtfChallenge> = CtfRepository.getChallenges(),
    val solvedCtfIds: Set<String> = emptySet(),
    val unlockedCtfHints: Set<String> = emptySet(),
    val activeCtfMission: ActiveCtfMission? = null,
    val lastDetectedFlagInConsole: String? = null,
    val capturedPackets: List<SimulatedPacket> = PacketInspectorRepository.getCapturedPackets(),
    val inspectedPacketIds: Set<String> = emptySet(),
    val dailyCompletedDates: Set<String> = emptySet(),
    val dailyStreakCount: Int = 0,
    val dailyBestScore: Int = 0,
    val dailyRoundsCompleted: Int = 0,
    val pentestMachines: List<PentestTargetMachine> = PentestSandboxRepository.getTargetMachines(),
    val pentestCryptoAudits: List<PentestCryptoAudit> = PentestSandboxRepository.getCryptoAudits(),
    val pentestSolvedIds: Set<String> = emptySet(),
    val pentestRemediatedIds: Set<String> = emptySet(),
    val levelZeroCompleted: Boolean = false,
    val homeAuditChecklistIds: Set<String> = emptySet(),
    val redTeamPythonLabIds: Set<String> = emptySet(),
    val adSolvedStepIds: Set<String> = emptySet(),
    val c2CompletedIds: Set<String> = emptySet(),
    val mitreCompletedIds: Set<String> = emptySet(),
    val socNoiseLevel: Int = 0,
    val selectedRoadmapLevel: Int = 1,
    val freeExplorationMode: Boolean = false,
    val selectedLabSubTab: Int = 0,
    val realAuditLab: RealAuditLabState = RealAuditLabState(),
    val updateCheckState: AppUpdateCheckState = AppUpdateCheckState.Idle,
    val updateBannerDismissed: Boolean = false,
    val showUpdateDialog: Boolean = false,
    val isDownloading: Boolean = false,
    val apkDownloadState: ApkDownloadState = ApkDownloadState.Idle,
    val needsUnknownSourcesPermission: Boolean = false,
    val updateStatusMessage: String? = null,
    val persistedUpdateTag: String = "",
    val persistedUpdateDownloadId: Long = 0L,
    val memoryWeakPoints: List<MemoryWeakPointItem> = emptyList(),
    val redTeamWriteups: List<RedTeamWriteup> = emptyList(),
    val studyActiveDates: Set<String> = emptySet(),
    val studyBestStreak: Int = 0,
    val memorySessionsCompleted: Int = 0,
    val webOwaspBrowser: WebOwaspBrowserState = WebOwaspBrowserState()
) {
    val studyStreakSummary: StudyStreakSummary
        get() = PedagogyEngine.computeStudyStreak(studyActiveDates, studyBestStreak)

    val dueMemoryItemsCount: Int
        get() = PedagogyEngine.countDueWeakPoints(memoryWeakPoints)

    val totalLessonsCount: Int
        get() = modules.sumOf { it.lessons.size }

    val completedLessonsCount: Int
        get() = completedLessonIds.size

    val courseProgress: Float
        get() = if (totalLessonsCount == 0) 0f else completedLessonsCount.toFloat() / totalLessonsCount.toFloat()

    // Structured 4-Level Red Team Roadmap Progress (0f..1f)
    val level1Progress: Float
        get() {
            val introDone = if (levelZeroCompleted) 1 else 0
            val mod1And2 = modules.take(2).flatMap { it.lessons }
            val modDone = mod1And2.count { it.id in completedLessonIds }
            val total = 1 + mod1And2.size
            return if (total == 0) 0f else ((introDone + modDone).toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }

    val level2Progress: Float
        get() {
            val localChallengesDone = realAuditLab.solvedLocalServerIds.size.coerceAtMost(4)
            val checklistDone = homeAuditChecklistIds.size.coerceAtMost(5)
            val simKeys = listOf("sim:phishing", "sim:websec", "sim:metadata").count { it in awardedXpKeys }
            val total = 4 + 5 + 3
            return ((localChallengesDone + checklistDone + simKeys).toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }

    val level3Progress: Float
        get() {
            val workshopDone = redTeamPythonLabIds.size.coerceAtMost(4)
            val ctfDone = solvedCtfIds.size.coerceAtMost(ctfChallenges.size)
            val total = 4 + ctfChallenges.size
            return if (total == 0) 0f else ((workshopDone + ctfDone).toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }

    val level4Progress: Float
        get() {
            val adDone = adSolvedStepIds.size.coerceAtMost(4)
            val c2Done = c2CompletedIds.size.coerceAtMost(3)
            val mitreDone = mitreCompletedIds.size.coerceAtMost(7)
            val total = 4 + 3 + 7
            return ((adDone + c2Done + mitreDone).toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }

    val overallAcademyProgress: Float
        get() = ((level1Progress + level2Progress + level3Progress + level4Progress) / 4f).coerceIn(0f, 1f)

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

    val analystRankProgress: AnalystRankProgress
        get() = DailyChallengeRepository.computeAnalystRank(xpPoints)

    val isDailyCompletedToday: Boolean
        get() = DailyChallengeRepository.todayKey() in dailyCompletedDates

    val badges: List<CyberBadge>
        get() = CyberAdvancedModules.computeBadges(
            completedLessons = completedLessonIds,
            awardedKeys = awardedXpKeys,
            routerLab = routerLab,
            solvedChallengesCount = solvedChallengesCount,
            solvedForensicCasesCount = forensicCases.count { it.isSolved },
            androidChecklistDone = androidChecklistItems.isNotEmpty() && checkedAndroidChecklistIds.size >= androidChecklistItems.size,
            certificateEarned = hasEarnedDiploma,
            solvedCtfCount = solvedCtfIds.size,
            inspectedPacketsCount = inspectedPacketIds.size,
            dailyRoundsCompleted = dailyRoundsCompleted,
            pentestRemediatedCount = pentestRemediatedIds.size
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
    private var activeLanScanJob: Job? = null
    private var activePortScanJob: Job? = null
    private var activeWebAuditJob: Job? = null
    private var activeDnsJob: Job? = null
    private var activeRouterAuditJob: Job? = null
    private var activeLocalServerClientJob: Job? = null
    private var activeHttpTesterJob: Job? = null
    private var activePwnedJob: Job? = null
    private var activeApkDownloadJob: Job? = null
    private var activePythonScriptGenJob: Job? = null
    private var activeDynamicCtfJob: Job? = null
    private var localHttpServer: LocalVulnerableHttpServer? = null
    private var terminalSeq = 2L

    init {
        viewModelScope.launch {
            prefsRepo.stateFlow.collect { saved ->
                applyPersistedState(saved)
            }
        }
        // Silent startup check for newer GitHub releases (neka160925-code/CyberEdu)
        checkForAppUpdates(isAutomaticStartup = true)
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
                if (lab.lessonId in saved.validatedLabLessonIds) {
                    lab.copy(
                        isValidated = true,
                        completedPhaseIds = lab.phases.map { it.id }.toSet()
                    )
                } else {
                    lab
                }
            }
            val syncedActiveCtf = current.activeCtfMission?.let { ctf ->
                if (ctf.ctfId in saved.solvedCtfIds || ctf.ctfId in saved.pentestSolvedIds) ctf.copy(isSolved = true) else ctf
            }
            current.copy(
                completedLessonIds = saved.completedLessonIds,
                validatedLabLessonIds = saved.validatedLabLessonIds,
                passedQuizLessonIds = saved.passedQuizLessonIds,
                activeLessonLab = syncedActiveLab,
                activeCtfMission = syncedActiveCtf,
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
                certificateDate = saved.certificateDate,
                solvedCtfIds = saved.solvedCtfIds,
                unlockedCtfHints = saved.unlockedCtfHints,
                inspectedPacketIds = saved.inspectedPacketIds,
                dailyCompletedDates = saved.dailyCompletedDates,
                dailyStreakCount = saved.dailyStreakCount,
                dailyBestScore = saved.dailyBestScore,
                dailyRoundsCompleted = saved.dailyRoundsCompleted,
                pentestSolvedIds = saved.pentestSolvedIds,
                pentestRemediatedIds = saved.pentestRemediatedIds,
                levelZeroCompleted = saved.levelZeroCompleted,
                homeAuditChecklistIds = saved.homeAuditChecklistIds,
                redTeamPythonLabIds = saved.redTeamPythonLabIds,
                adSolvedStepIds = saved.adSolvedStepIds,
                c2CompletedIds = saved.c2CompletedIds,
                mitreCompletedIds = saved.mitreCompletedIds,
                socNoiseLevel = saved.socNoiseLevel,
                selectedRoadmapLevel = saved.selectedRoadmapLevel,
                freeExplorationMode = saved.freeExplorationMode,
                persistedUpdateTag = saved.updateTrackingTag,
                persistedUpdateDownloadId = saved.updateDownloadId,
                savedPythonScripts = saved.savedPythonScripts,
                userGeminiApiKey = saved.userGeminiApiKey,
                memoryWeakPoints = saved.memoryWeakPoints,
                redTeamWriteups = saved.redTeamWriteups,
                studyActiveDates = saved.studyActiveDates,
                studyBestStreak = saved.studyBestStreak,
                memorySessionsCompleted = saved.memorySessionsCompleted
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
        val hasPhases = practice.phases.isNotEmpty()
        val initialCompletedPhases = if (alreadyValidated && hasPhases) {
            practice.phases.map { it.id }.toSet()
        } else {
            emptySet()
        }
        val firstPhase = practice.phases.firstOrNull()
        val activeLab = ActiveLessonLab(
            lessonId = lesson.id,
            lessonTitle = lesson.title,
            targetTab = practice.targetTab,
            objective = practice.objective,
            validationRule = practice.validationRule,
            isValidated = alreadyValidated,
            expectedCommand = firstPhase?.referenceCommand ?: practice.payload,
            phases = practice.phases,
            completedPhaseIds = initialCompletedPhases,
            completionFlag = practice.completionFlag,
            revealedHintLevel = 0,
            lastPhaseFeedback = null
        )
        when (practice.targetTab) {
            PracticeTarget.TERMINAL -> {
                val briefingEntry = if (hasPhases && firstPhase != null) {
                    val statusLine = if (alreadyValidated) {
                        "Estado: Misión ya completada (${practice.phases.size}/${practice.phases.size} fases). Bandera: ${practice.completionFlag}"
                    } else {
                        "Paso 1/${practice.phases.size} [${firstPhase.role.shortLabel}]: ${firstPhase.title}\n" +
                            "Objetivo: ${firstPhase.objective}\n" +
                            "Tip: Escribe el comando adecuado o usa el botón 'Pista 1/2' si necesitas orientación."
                    }
                    TerminalEntry(
                        id = terminalSeq++,
                        command = "mision --iniciar ${lesson.id}",
                        output = "=== MISIÓN DE LABORATORIO: ${lesson.title} ===\n$statusLine"
                    )
                } else {
                    null
                }
                val updatedBrowserState = if (WebOwaspPortalEngine.isWebOwaspLesson(lesson.id)) {
                    val startUrl = WebOwaspPortalEngine.getInitialUrlForLesson(lesson.id)
                    val initialFlags = _uiState.value.webOwaspBrowser.flags
                    val initialResp = WebOwaspPortalEngine.requestUrl(startUrl, initialFlags, sourceTag = "LAB")
                    _uiState.value.webOwaspBrowser.copy(
                        currentUrl = initialResp.normalizedUrl,
                        lastResponse = initialResp,
                        serverLogs = (_uiState.value.webOwaspBrowser.serverLogs + initialResp.serverLogEntry).takeLast(30)
                    )
                } else {
                    _uiState.value.webOwaspBrowser
                }
                _uiState.update { current ->
                    current.copy(
                        activeLessonLab = activeLab,
                        consoleMode = ConsoleMode.TERMINAL,
                        pendingTerminalCommand = if (hasPhases) "" else practice.payload,
                        webOwaspBrowser = updatedBrowserState,
                        terminalHistory = if (briefingEntry != null) {
                            (current.terminalHistory + briefingEntry).takeLast(50)
                        } else {
                            current.terminalHistory
                        }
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

    fun revealNextLabHint() {
        _uiState.update { current ->
            val lab = current.activeLessonLab ?: return@update current
            if (lab.phases.isEmpty() || lab.isValidated) return@update current
            val nextLevel = (lab.revealedHintLevel + 1).coerceAtMost(2)
            current.copy(
                activeLessonLab = lab.copy(
                    revealedHintLevel = nextLevel,
                    lastPhaseFeedback = null
                )
            )
        }
    }

    fun clearActiveLessonLab() {
        _uiState.update { it.copy(activeLessonLab = null) }
    }

    fun resetDynamicCtfState() {
        activeDynamicCtfJob?.cancel()
        _uiState.update { it.copy(dynamicCtfState = DynamicCtfUiState.Idle) }
    }

    fun generateDynamicCtfMission(
        topic: DynamicCtfTopic,
        difficulty: DynamicCtfDifficulty,
        onScenarioReady: () -> Unit
    ) {
        activeDynamicCtfJob?.cancel()
        _uiState.update {
            it.copy(dynamicCtfState = DynamicCtfUiState.Generating(topic, difficulty))
        }
        activeDynamicCtfJob = viewModelScope.launch {
            try {
                val scenario = mentorRepo.generateDynamicCtfScenario(topic, difficulty)
                val firstPhase = scenario.phases.first()
                val dynamicLab = ActiveLessonLab(
                    lessonId = scenario.id,
                    lessonTitle = "CTF IA (${topic.label} · ${difficulty.label}): ${scenario.title}",
                    targetTab = PracticeTarget.TERMINAL,
                    objective = scenario.missionSummary,
                    validationRule = LabValidationRule(
                        expectedKeywordsInOutput = listOf(scenario.completionFlag),
                        requiredInputFragment = null,
                        successMessage = "¡Reto CTF Dinámico completado! Bandera capturada: ${scenario.completionFlag}"
                    ),
                    isValidated = false,
                    expectedCommand = firstPhase.referenceCommand,
                    phases = scenario.phases,
                    completedPhaseIds = emptySet(),
                    completionFlag = scenario.completionFlag,
                    revealedHintLevel = 0,
                    lastPhaseFeedback = null,
                    isDynamicAiCtf = true,
                    bonusXpReward = difficulty.xpReward,
                    dynamicPhaseOutputs = scenario.phaseOutputs
                )
                val briefingEntry = TerminalEntry(
                    id = terminalSeq++,
                    command = "ctf-ia --generar --tema ${topic.name.lowercase()} --nivel ${difficulty.name.lowercase()}",
                    output = """
                        === 🎯 NUEVO RETO CTF DINÁMICO (IA) ===
                        Misión: ${scenario.title}
                        Tema: ${topic.label} | Dificultad: ${difficulty.label} | Recompensa: +${difficulty.xpReward} XP
                        Contexto: ${scenario.missionSummary}

                        Paso 1/3 [${firstPhase.role.shortLabel}]: ${firstPhase.title}
                        Objetivo: ${firstPhase.objective}
                        Tip: Escribe el comando en la consola o toca 'Pista 1/2' arriba si necesitas guía.
                    """.trimIndent()
                )
                _uiState.update { current ->
                    current.copy(
                        dynamicCtfState = DynamicCtfUiState.Idle,
                        activeCtfMission = null,
                        activeLessonLab = dynamicLab,
                        consoleMode = ConsoleMode.TERMINAL,
                        pendingTerminalCommand = "",
                        terminalHistory = (current.terminalHistory + briefingEntry).takeLast(50)
                    )
                }
                onScenarioReady()
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Timeout generating dynamic CTF scenario", e)
                _uiState.update {
                    it.copy(
                        dynamicCtfState = DynamicCtfUiState.Error(
                            "La IA tardó demasiado en responder. Verifica tu conexión e inténtalo de nuevo."
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error generating dynamic CTF scenario", e)
                _uiState.update {
                    it.copy(
                        dynamicCtfState = DynamicCtfUiState.Error(
                            "No se pudo generar el reto CTF con Gemini: ${e.localizedMessage ?: "error inesperado"}."
                        )
                    )
                }
            }
        }
    }

    fun setFreeExplorationMode(enabled: Boolean) {
        _uiState.update { it.copy(freeExplorationMode = enabled) }
        viewModelScope.launch {
            prefsRepo.setFreeExplorationMode(enabled)
        }
    }

    fun runInstalledAppsPrivacyAudit() {
        if (_uiState.value.realAuditLab.isScanningInstalledApps) return
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    isScanningInstalledApps = true,
                    installedAppsAuditError = null
                )
            )
        }
        viewModelScope.launch {
            runCatching {
                MobileAuditEngine.scanInstalledApps(getApplication())
            }.onSuccess { report ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            isScanningInstalledApps = false,
                            installedAppsAuditReport = report,
                            installedAppsAuditError = null
                        )
                    )
                }
                val awarded = prefsRepo.awardXpOnce("mobile_apps_audit", 40)
                if (awarded) {
                    showXpNotice("+40 XP · Auditoría de Permisos Android completada")
                }
            }.onFailure { err ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            isScanningInstalledApps = false,
                            installedAppsAuditError = "No se pudo completar la auditoría de apps: ${err.localizedMessage ?: "error inesperado"}"
                        )
                    )
                }
            }
        }
    }

    // --- CTF Missions Actions ---
    fun startCtfInPython(challenge: CtfChallenge) {
        val alreadySolved = challenge.id in _uiState.value.solvedCtfIds
        _uiState.update {
            it.copy(
                activeLessonLab = null,
                activeCtfMission = ActiveCtfMission(
                    ctfId = challenge.id,
                    title = challenge.title,
                    categoryLabel = challenge.category.label,
                    expectedFlag = challenge.expectedFlag,
                    isSolved = alreadySolved
                ),
                lastDetectedFlagInConsole = if (alreadySolved) challenge.expectedFlag else null,
                consoleMode = ConsoleMode.PYTHON,
                pythonCode = challenge.starterPythonCode,
                pythonHasError = false,
                pythonOutput = "Reto CTF Nivel ${challenge.level}: '${challenge.title}' cargado.\nPulsa 'Ejecutar Python' para obtener la bandera FLAG{...} y validarla automáticamente."
            )
        }
        viewModelScope.launch {
            prefsRepo.savePythonCode(challenge.starterPythonCode)
        }
    }

    fun dismissActiveCtfMission() {
        _uiState.update { it.copy(activeCtfMission = null, lastDetectedFlagInConsole = null) }
    }

    fun unlockCtfHint(ctfId: String, hintIndex: Int) {
        viewModelScope.launch {
            prefsRepo.unlockCtfHint(ctfId, hintIndex)
        }
    }

    fun submitCtfFlag(ctfId: String, submittedFlag: String): Boolean {
        val challenge = _uiState.value.ctfChallenges.find { it.id == ctfId } ?: return false
        val isValid = CtfRepository.validateFlag(challenge, submittedFlag)
        if (isValid) {
            _uiState.update { current ->
                current.copy(
                    solvedCtfIds = current.solvedCtfIds + ctfId,
                    activeCtfMission = current.activeCtfMission?.let { active ->
                        if (active.ctfId == ctfId) active.copy(isSolved = true) else active
                    },
                    lastDetectedFlagInConsole = if (current.activeCtfMission?.ctfId == ctfId) {
                        challenge.expectedFlag
                    } else current.lastDetectedFlagInConsole
                )
            }
            viewModelScope.launch {
                val newlySolved = prefsRepo.markCtfSolved(ctfId, challenge.xpReward)
                prefsRepo.recordDailyStudyActivity()
                if (newlySolved) {
                    showXpNotice("+${challenge.xpReward} XP · ¡Bandera capturada: ${challenge.expectedFlag}!")
                } else {
                    showXpNotice("¡Bandera verificada: ${challenge.expectedFlag}!")
                }
            }
        }
        return isValid
    }

    // --- Mini-Wireshark Packet Inspector ---
    fun recordPacketAudited(packetId: String) {
        val total = _uiState.value.capturedPackets.size
        viewModelScope.launch {
            val xp = prefsRepo.recordPacketClassified(packetId, total)
            if (xp > 0) {
                showXpNotice("+$xp XP · Paquete auditado correctamente en Mini-Wireshark")
            }
        }
    }

    // --- Daily 5-Question Timed SOC Challenge ---
    fun recordDailyChallengeFinished(correctCount: Int, speedBonusXp: Int) {
        val today = DailyChallengeRepository.todayKey()
        viewModelScope.launch {
            val xp = prefsRepo.recordDailyChallengeResult(today, correctCount, speedBonusXp)
            prefsRepo.recordDailyStudyActivity()
            if (xp > 0) {
                showXpNotice("+$xp XP · Reto Diario completado ($correctCount/5 aciertos)")
            }
        }
    }

    // --- Ethical Hacking & Pentesting Sandbox ---
    fun startPentestCryptoInPython(audit: PentestCryptoAudit) {
        val challenge = audit.ctfChallenge
        val alreadySolved = audit.id in _uiState.value.pentestSolvedIds
        _uiState.update {
            it.copy(
                activeLessonLab = null,
                activeCtfMission = ActiveCtfMission(
                    ctfId = audit.id,
                    title = audit.title,
                    categoryLabel = "Pentest Python",
                    expectedFlag = challenge.expectedFlag,
                    isSolved = alreadySolved
                ),
                lastDetectedFlagInConsole = if (alreadySolved) challenge.expectedFlag else null,
                consoleMode = ConsoleMode.PYTHON,
                pythonCode = challenge.starterPythonCode,
                pythonHasError = false,
                pythonOutput = "Reto Pentest Cripto #${audit.number}: '${audit.title}' cargado.\nPulsa 'Ejecutar Python' para auditar y capturar la bandera automáticamente."
            )
        }
        viewModelScope.launch {
            prefsRepo.savePythonCode(challenge.starterPythonCode)
        }
    }

    fun submitPentestFlag(targetId: String, submittedFlag: String): Boolean {
        val cleaned = submittedFlag.trim()
        val machine = _uiState.value.pentestMachines.find { it.id == targetId }
        val cryptoAudit = _uiState.value.pentestCryptoAudits.find { it.id == targetId }
        val expected = machine?.expectedFlag ?: cryptoAudit?.ctfChallenge?.expectedFlag ?: return false
        val xpReward = machine?.flagXp ?: cryptoAudit?.ctfChallenge?.xpReward ?: 120

        val isValid = cleaned.equals(expected, ignoreCase = true)
        if (isValid) {
            _uiState.update { current ->
                current.copy(
                    pentestSolvedIds = current.pentestSolvedIds + targetId,
                    activeCtfMission = current.activeCtfMission?.let { active ->
                        if (active.ctfId == targetId) active.copy(isSolved = true) else active
                    },
                    lastDetectedFlagInConsole = if (current.activeCtfMission?.ctfId == targetId) expected else current.lastDetectedFlagInConsole
                )
            }
            viewModelScope.launch {
                val newly = prefsRepo.markPentestFlagCaptured(targetId, xpReward)
                prefsRepo.recordDailyStudyActivity()
                if (newly) {
                    showXpNotice("+$xpReward XP · ¡Bandera Sandbox capturada! Completa la Ficha de Remediación.")
                } else {
                    showXpNotice("¡Bandera verificada: $expected!")
                }
            }
        }
        return isValid
    }

    fun submitPentestRemediation(
        targetId: String,
        selectedSeverity: FindingSeverity,
        selectedFixIndex: Int
    ): Boolean {
        val machine = _uiState.value.pentestMachines.find { it.id == targetId }
        val cryptoAudit = _uiState.value.pentestCryptoAudits.find { it.id == targetId }
        val remediation = machine?.remediation ?: cryptoAudit?.remediation ?: return false
        val bonusXp = machine?.reportBonusXp ?: cryptoAudit?.reportBonusXp ?: 75

        val ok = selectedSeverity == remediation.expectedSeverity &&
            selectedFixIndex == remediation.correctFixIndex
        if (ok) {
            _uiState.update { current ->
                current.copy(pentestRemediatedIds = current.pentestRemediatedIds + targetId)
            }
            viewModelScope.launch {
                val newly = prefsRepo.markPentestRemediationCompleted(targetId, bonusXp)
                if (newly) {
                    showXpNotice("+$bonusXp XP extra · Ficha de Remediación Ética aprobada")
                }
            }
        }
        return ok
    }

    fun markLevelZeroCompleted() {
        _uiState.update { it.copy(levelZeroCompleted = true) }
        viewModelScope.launch {
            val newly = prefsRepo.markLevelZeroCompleted()
            prefsRepo.recordDailyStudyActivity()
            if (newly) {
                showXpNotice("+100 XP · ¡Nivel 0 completado! Ya dominas los fundamentos clave.")
            }
        }
    }

    // --- Real Network & Server Audit Lab ---
    fun refreshLocalNetworkInfo() {
        val detected = RealNetworkAuditEngine.detectLocalNetwork(getApplication())
        val gateway = RealNetworkAuditEngine.detectGatewayIp(getApplication())
        val wifiDetails = FieldSwissKnifeEngine.inspectCurrentWifi(getApplication())
        _uiState.update { current ->
            val defaultTarget = current.realAuditLab.selectedPortTargetIp.ifBlank {
                gateway ?: detected?.let { "${it.subnetPrefix}.1" } ?: ""
            }
            val resolvedGateway = current.realAuditLab.detectedGatewayIp.ifBlank {
                gateway ?: detected?.let { "${it.subnetPrefix}.1" } ?: "192.168.1.1"
            }
            val updatedCidr = if (wifiDetails.subnetCidr != "N/D") {
                CyberToolsEngine.calculateSubnet(wifiDetails.subnetCidr).getOrNull()
                    ?: current.realAuditLab.swissKnife.cidrResult
            } else {
                current.realAuditLab.swissKnife.cidrResult
            }
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    detectedNetwork = detected,
                    detectedGatewayIp = resolvedGateway,
                    selectedPortTargetIp = defaultTarget,
                    lanError = if (detected == null) {
                        "No se detectó una interfaz Wi-Fi/LAN IPv4 activa. Conéctate a tu Wi-Fi local y vuelve a intentar."
                    } else null,
                    swissKnife = current.realAuditLab.swissKnife.copy(
                        wifiDetails = wifiDetails,
                        cidrResult = updatedCidr
                    )
                )
            )
        }
    }

    fun refreshWifiInspector() {
        val wifiDetails = FieldSwissKnifeEngine.inspectCurrentWifi(getApplication())
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    swissKnife = current.realAuditLab.swissKnife.copy(wifiDetails = wifiDetails)
                )
            )
        }
    }

    fun calculateSwissSubnet(cidrInput: String) {
        val res = CyberToolsEngine.calculateSubnet(cidrInput)
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    swissKnife = current.realAuditLab.swissKnife.copy(
                        cidrResult = res.getOrNull() ?: current.realAuditLab.swissKnife.cidrResult,
                        cidrError = res.exceptionOrNull()?.localizedMessage
                    )
                )
            )
        }
    }

    fun sendWakeOnLan(macAddress: String, broadcastIp: String) {
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    swissKnife = current.realAuditLab.swissKnife.copy(
                        isSendingWol = true,
                        wolError = null
                    )
                )
            )
        }
        viewModelScope.launch {
            FieldSwissKnifeEngine.sendWakeOnLanPacket(macAddress, broadcastIp).onSuccess { res ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            swissKnife = current.realAuditLab.swissKnife.copy(
                                isSendingWol = false,
                                wolResult = res,
                                wolError = null
                            )
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            swissKnife = current.realAuditLab.swissKnife.copy(
                                isSendingWol = false,
                                wolError = err.localizedMessage ?: "No se pudo enviar el Paquete Mágico UDP."
                            )
                        )
                    )
                }
            }
        }
    }

    fun sendCustomHttpRequest(spec: CustomHttpRequestSpec) {
        activeHttpTesterJob?.cancel()
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    swissKnife = current.realAuditLab.swissKnife.copy(
                        isSendingHttpRequest = true,
                        httpError = null
                    )
                )
            )
        }
        activeHttpTesterJob = viewModelScope.launch {
            FieldSwissKnifeEngine.executeHttpApiRequest(spec).onSuccess { res ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            swissKnife = current.realAuditLab.swissKnife.copy(
                                isSendingHttpRequest = false,
                                httpResponse = res,
                                httpError = null
                            )
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            swissKnife = current.realAuditLab.swissKnife.copy(
                                isSendingHttpRequest = false,
                                httpError = err.localizedMessage ?: "No se pudo completar la petición HTTP."
                            )
                        )
                    )
                }
            }
        }
    }

    fun generateSwissPassword(length: Int, includeSymbols: Boolean): String {
        val pwd = CyberToolsEngine.generateSecurePassword(
            length = length,
            includeUppercase = true,
            includeDigits = true,
            includeSymbols = includeSymbols
        )
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    swissKnife = current.realAuditLab.swissKnife.copy(
                        generatedPassword = pwd,
                        pwnedResult = null,
                        pwnedError = null
                    )
                )
            )
        }
        return pwd
    }

    fun checkPasswordPwnedKAnonymity(password: String) {
        activePwnedJob?.cancel()
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    swissKnife = current.realAuditLab.swissKnife.copy(
                        isCheckingPwned = true,
                        pwnedError = null
                    )
                )
            )
        }
        activePwnedJob = viewModelScope.launch {
            FieldSwissKnifeEngine.checkPasswordPwnedKAnonymity(password).onSuccess { res ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            swissKnife = current.realAuditLab.swissKnife.copy(
                                isCheckingPwned = false,
                                pwnedResult = res,
                                pwnedError = null
                            )
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update { current ->
                    current.copy(
                        realAuditLab = current.realAuditLab.copy(
                            swissKnife = current.realAuditLab.swissKnife.copy(
                                isCheckingPwned = false,
                                pwnedError = err.localizedMessage ?: "No se pudo consultar Pwned Passwords."
                            )
                        )
                    )
                }
            }
        }
    }

    fun grabSinglePortBanner(targetIp: String, port: Int) {
        val cleanIp = targetIp.trim()
        if (!RealNetworkAuditEngine.isValidIpv4(cleanIp)) {
            _uiState.update { current ->
                current.copy(
                    realAuditLab = current.realAuditLab.copy(
                        swissKnife = current.realAuditLab.swissKnife.copy(
                            directBannerOutput = "Error: Introduce una IPv4 válida (ej. 127.0.0.1 o 192.168.1.1)."
                        )
                    )
                )
            }
            return
        }
        _uiState.update { current ->
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    swissKnife = current.realAuditLab.swissKnife.copy(
                        isGrabbingBanner = true,
                        directBannerOutput = null
                    )
                )
            )
        }
        viewModelScope.launch {
            val banner = RealNetworkAuditEngine.grabServiceBanner(cleanIp, port)
            val msg = if (banner != null) {
                "TCP/$port ($cleanIp): $banner"
            } else {
                "TCP/$port ($cleanIp): Puerto cerrado, timeout o servicio sin banner inicial."
            }
            _uiState.update { current ->
                current.copy(
                    realAuditLab = current.realAuditLab.copy(
                        swissKnife = current.realAuditLab.swissKnife.copy(
                            isGrabbingBanner = false,
                            directBannerOutput = msg
                        )
                    )
                )
            }
        }
    }

    fun updateGatewayIpInput(ip: String) {
        _uiState.update {
            it.copy(realAuditLab = it.realAuditLab.copy(detectedGatewayIp = ip, routerAuditError = null))
        }
    }

    fun auditDetectedGateway(gatewayOverride: String? = null) {
        val target = (gatewayOverride ?: _uiState.value.realAuditLab.detectedGatewayIp).trim()
        if (!RealNetworkAuditEngine.isValidIpv4(target)) {
            _uiState.update {
                it.copy(
                    realAuditLab = it.realAuditLab.copy(
                        routerAuditError = "Introduce una IP de puerta de enlace válida (ej. 192.168.1.254 o 192.168.1.1)."
                    )
                )
            }
            return
        }
        activeRouterAuditJob?.cancel()
        _uiState.update {
            it.copy(
                realAuditLab = it.realAuditLab.copy(
                    detectedGatewayIp = target,
                    isRouterAuditing = true,
                    routerAuditError = null
                )
            )
        }
        activeRouterAuditJob = viewModelScope.launch {
            try {
                val res = RealNetworkAuditEngine.auditRouterGateway(target)
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isRouterAuditing = false,
                            routerAuditResult = res,
                            routerAuditError = null
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isRouterAuditing = false,
                            routerAuditError = e.localizedMessage ?: "No se pudo auditar el router."
                        )
                    )
                }
            }
        }
    }

    // --- Local Vulnerable HTTP Server (127.0.0.1:8085) ---
    fun startLocalTargetServer() {
        if (localHttpServer?.isRunning == true) return
        val server = LocalVulnerableHttpServer(
            port = LocalVulnerableHttpServer.DEFAULT_PORT,
            onRequestLogged = { line ->
                _uiState.update { state ->
                    state.copy(
                        realAuditLab = state.realAuditLab.copy(
                            localServerLogs = (state.realAuditLab.localServerLogs + line).takeLast(25)
                        )
                    )
                }
            }
        )
        server.start().onSuccess { boundPort ->
            localHttpServer = server
            _uiState.update {
                it.copy(
                    realAuditLab = it.realAuditLab.copy(
                        isLocalServerRunning = true,
                        localServerPort = boundPort,
                        localServerError = null
                    )
                )
            }
            // Fetch landing page immediately in mini-browser
            sendLocalServerRequest("GET", "/")
        }.onFailure { err ->
            // Fallback to ephemeral loopback port if 8085 is busy
            val fallbackServer = LocalVulnerableHttpServer(
                port = 0,
                onRequestLogged = { line ->
                    _uiState.update { state ->
                        state.copy(
                            realAuditLab = state.realAuditLab.copy(
                                localServerLogs = (state.realAuditLab.localServerLogs + line).takeLast(25)
                            )
                        )
                    }
                }
            )
            fallbackServer.start().onSuccess { boundPort ->
                localHttpServer = fallbackServer
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isLocalServerRunning = true,
                            localServerPort = boundPort,
                            localServerError = null
                        )
                    )
                }
                sendLocalServerRequest("GET", "/")
            }.onFailure { err2 ->
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isLocalServerRunning = false,
                            localServerError = err2.localizedMessage ?: err.localizedMessage ?: "No se pudo iniciar el servidor local."
                        )
                    )
                }
            }
        }
    }

    fun stopLocalTargetServer() {
        activeLocalServerClientJob?.cancel()
        localHttpServer?.stop()
        localHttpServer = null
        _uiState.update {
            it.copy(
                realAuditLab = it.realAuditLab.copy(
                    isLocalServerRunning = false,
                    isBruteAuditing = false
                )
            )
        }
    }

    fun sendLocalServerRequest(
        method: String,
        endpoint: String,
        params: Map<String, String> = emptyMap()
    ) {
        val srv = localHttpServer
        if (srv == null || !srv.isRunning) {
            _uiState.update {
                it.copy(
                    realAuditLab = it.realAuditLab.copy(
                        localServerError = "Enciende primero el Blanco Local (127.0.0.1:8085)."
                    )
                )
            }
            return
        }
        activeLocalServerClientJob?.cancel()
        activeLocalServerClientJob = viewModelScope.launch {
            srv.sendClientRequest(method, endpoint, params).onSuccess { resp ->
                handleLocalServerResponse(resp)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            localServerError = err.localizedMessage ?: "Error enviando petición al servidor local."
                        )
                    )
                }
            }
        }
    }

    fun runControlledAdminDictionaryAudit() {
        val srv = localHttpServer
        if (srv == null || !srv.isRunning) {
            _uiState.update {
                it.copy(
                    realAuditLab = it.realAuditLab.copy(
                        localServerError = "Enciende primero el Blanco Local (127.0.0.1:8085)."
                    )
                )
            }
            return
        }
        activeLocalServerClientJob?.cancel()
        _uiState.update {
            it.copy(realAuditLab = it.realAuditLab.copy(isBruteAuditing = true, localServerError = null))
        }
        activeLocalServerClientJob = viewModelScope.launch {
            try {
                for (candidate in LocalVulnerableHttpServer.controlledWeakWordlist) {
                    val res = srv.sendClientRequest(
                        method = "POST",
                        endpoint = "/admin",
                        formParams = mapOf("user" to "admin", "pass" to candidate)
                    ).getOrNull()
                    if (res != null) {
                        handleLocalServerResponse(res)
                        if (res.capturedChallengeId == LocalVulnerableHttpServer.CHALLENGE_ADMIN) {
                            break
                        }
                    }
                }
            } finally {
                _uiState.update {
                    it.copy(realAuditLab = it.realAuditLab.copy(isBruteAuditing = false))
                }
            }
        }
    }

    private fun handleLocalServerResponse(resp: LocalHttpResponse) {
        val capturedId = resp.capturedChallengeId
        _uiState.update { current ->
            val updatedSolved = if (capturedId != null) {
                current.realAuditLab.solvedLocalServerIds + capturedId
            } else {
                current.realAuditLab.solvedLocalServerIds
            }
            current.copy(
                realAuditLab = current.realAuditLab.copy(
                    localServerLastResponse = resp,
                    solvedLocalServerIds = updatedSolved,
                    localServerError = null
                )
            )
        }
        if (capturedId != null) {
            viewModelScope.launch {
                val awarded = prefsRepo.awardXpOnce("local_srv:$capturedId", 90)
                if (awarded) {
                    showXpNotice("+90 XP · ¡Reto en Blanco Local 127.0.0.1 superado! Revisa el parche.")
                }
            }
        }
    }

    fun toggleHomeAuditChecklistStep(stepId: String) {
        val total = RealNetworkAuditEngine.getHomeAuditChecklist().size
        viewModelScope.launch {
            val bonusAwarded = prefsRepo.toggleHomeAuditChecklistItem(stepId, total)
            if (bonusAwarded) {
                showXpNotice("+100 XP · ¡Checklist de 5 Pasos de Auditoría Doméstica completado!")
            }
        }
    }

    // --- 4-Level Red Team Academy Actions (Niveles 3 & 4) ---
    fun selectRoadmapLevel(level: Int) {
        _uiState.update { it.copy(selectedRoadmapLevel = level.coerceIn(1, 4)) }
        viewModelScope.launch {
            prefsRepo.setSelectedRoadmapLevel(level)
        }
    }

    fun selectLabSubTab(index: Int) {
        _uiState.update { it.copy(selectedLabSubTab = index.coerceIn(0, 1)) }
    }

    fun launchRedTeamPythonLab(lab: com.example.data.RedTeamPythonLab) {
        _uiState.update {
            it.copy(
                consoleMode = ConsoleMode.PYTHON,
                pythonCode = lab.starterCode,
                pythonHasError = false,
                pythonOutput = "Taller Red Team · Lab ${lab.number} ('${lab.title}') cargado.\nPulsa 'Ejecutar Python' en Skulpt para validarlo."
            )
        }
        viewModelScope.launch {
            prefsRepo.savePythonCode(lab.starterCode)
        }
    }

    fun applyAdTacticalChoice(stepId: String, option: com.example.data.AdTacticalOption) {
        viewModelScope.launch {
            val newlySolved = prefsRepo.recordAdStepAndNoise(
                stepId = if (option.isStealthy) stepId else null,
                noiseDelta = option.noiseDelta
            )
            prefsRepo.recordDailyStudyActivity()
            if (!option.isStealthy) {
                prefsRepo.recordWeakPoint(
                    MemoryWeakPointItem(
                        id = "wp_ad_$stepId",
                        topic = "Sigilo en Active Directory ($stepId)",
                        category = "Red Team",
                        promptQuestion = "¿Por qué la acción '${option.label}' dispara alertas rápidas en el SOC durante una auditoría de Active Directory?",
                        expectedAnswer = "Genera alto volumen de eventos de autenticación/escaneo (+${option.noiseDelta}% ruido SOC); se debe priorizar enumeración pasiva o mínimo privilegio.",
                        explanation = option.feedback,
                        isUserMistake = true
                    )
                )
            }
            if (newlySolved) {
                showXpNotice("+75 XP · ¡Fase Active Directory superada con sigilo!")
            }
        }
    }

    fun markC2ModuleCompleted(moduleId: String, label: String) {
        viewModelScope.launch {
            val newlyDone = prefsRepo.markC2ModuleCompleted(moduleId)
            prefsRepo.recordDailyStudyActivity()
            if (newlyDone) {
                showXpNotice("+50 XP · ¡Módulo '$label' completado!")
            }
        }
    }

    fun applyMitreChoice(mission: com.example.data.MitreTacticMission, isStealthy: Boolean) {
        val delta = if (isStealthy) mission.stealthyNoiseDelta else mission.noisyNoiseDelta
        viewModelScope.launch {
            val newlyDone = prefsRepo.recordMitreChoice(
                missionId = if (isStealthy) mission.id else null,
                noiseDelta = delta
            )
            prefsRepo.recordDailyStudyActivity()
            if (!isStealthy) {
                prefsRepo.recordWeakPoint(
                    MemoryWeakPointItem(
                        id = "wp_mitre_${mission.id}",
                        topic = "MITRE ${mission.tacticId}: ${mission.tacticName}",
                        category = "Red Team",
                        promptQuestion = "En la táctica MITRE ${mission.tacticId} (${mission.tacticName}), ¿qué opción controlada evita disparar una alerta inmediata del SOC?",
                        expectedAnswer = mission.stealthyChoice,
                        explanation = "Control Blue Team clave: ${mission.remediationControl}",
                        isUserMistake = true
                    )
                )
            }
            if (newlyDone) {
                showXpNotice("+50 XP · ¡Táctica ${mission.tacticId} (${mission.tacticName}) completada!")
            }
        }
    }

    fun resetSocNoise() {
        viewModelScope.launch {
            prefsRepo.resetSocNoiseLevel()
            showXpNotice("Medidor SOC calibrado a 0%. Listo para continuar con sigilo.")
        }
    }

    // --- Spaced Repetition, Study Streak & Red Team Write-up Logbook ---
    fun recordWeakPoint(item: MemoryWeakPointItem) {
        viewModelScope.launch {
            prefsRepo.recordWeakPoint(item)
        }
    }

    fun submitMemoryFlashcardOutcome(item: MemoryWeakPointItem, remembered: Boolean) {
        viewModelScope.launch {
            prefsRepo.applyMemoryReviewOutcome(item = item, remembered = remembered)
        }
    }

    fun completeMemoryReviewSession(reviewedCount: Int, rememberedCount: Int) {
        viewModelScope.launch {
            val xp = if (reviewedCount > 0) 40 else 0
            prefsRepo.recordMemoryReviewSessionCompleted(xpReward = xp)
            if (xp > 0) {
                showXpNotice("+$xp XP · Repaso Diario completado ($rememberedCount/$reviewedCount recordados)")
            }
        }
    }

    fun saveRedTeamWriteup(
        labTitle: String,
        category: String,
        findingsNote: String,
        defenseTakeaway: String
    ) {
        if (findingsNote.isBlank()) return
        viewModelScope.launch {
            val saved = prefsRepo.saveRedTeamWriteup(
                labTitle = labTitle,
                category = category,
                findingsNote = findingsNote,
                defenseTakeaway = defenseTakeaway
            )
            showXpNotice("Write-up '${saved.labTitle}' guardado en Mi Bitácora Red Team.")
        }
    }

    fun deleteRedTeamWriteup(writeupId: String) {
        viewModelScope.launch {
            prefsRepo.deleteRedTeamWriteup(writeupId)
            showXpNotice("Nota eliminada de tu Bitácora Red Team.")
        }
    }

    fun recordStudyActivityToday() {
        viewModelScope.launch {
            prefsRepo.recordDailyStudyActivity()
        }
    }

    override fun onCleared() {
        super.onCleared()
        localHttpServer?.stop()
        localHttpServer = null
    }

    fun startLanScan() {
        activeLanScanJob?.cancel()
        val detected = RealNetworkAuditEngine.detectLocalNetwork(getApplication())
        if (detected == null) {
            _uiState.update {
                it.copy(
                    realAuditLab = it.realAuditLab.copy(
                        detectedNetwork = null,
                        isLanScanning = false,
                        lanError = "Conéctate a una red Wi-Fi local para detectar tu subred (ej. 192.168.1.x)."
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                realAuditLab = it.realAuditLab.copy(
                    detectedNetwork = detected,
                    isLanScanning = true,
                    lanScannedCount = 0,
                    lanHosts = emptyList(),
                    lanError = null,
                    selectedPortTargetIp = it.realAuditLab.selectedPortTargetIp.ifBlank { "${detected.subnetPrefix}.1" }
                )
            )
        }

        activeLanScanJob = viewModelScope.launch {
            try {
                val hosts = RealNetworkAuditEngine.scanLanSubnet(detected) { scanned, found ->
                    _uiState.update { state ->
                        val updatedHosts = if (found != null) {
                            (state.realAuditLab.lanHosts + found)
                                .distinctBy { it.ip }
                                .sortedBy { it.ip.substringAfterLast('.').toIntOrNull() ?: 999 }
                        } else {
                            state.realAuditLab.lanHosts
                        }
                        state.copy(
                            realAuditLab = state.realAuditLab.copy(
                                lanScannedCount = scanned,
                                lanHosts = updatedHosts
                            )
                        )
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        realAuditLab = state.realAuditLab.copy(
                            isLanScanning = false,
                            lanScannedCount = 254,
                            lanHosts = hosts
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "LAN scan error", e)
                _uiState.update { state ->
                    state.copy(
                        realAuditLab = state.realAuditLab.copy(
                            isLanScanning = false,
                            lanError = e.localizedMessage ?: "Error al escanear la red local."
                        )
                    )
                }
            }
        }
    }

    fun cancelLanScan() {
        activeLanScanJob?.cancel()
        _uiState.update {
            it.copy(realAuditLab = it.realAuditLab.copy(isLanScanning = false))
        }
    }

    fun setPortScanTargetIp(ip: String) {
        _uiState.update {
            it.copy(realAuditLab = it.realAuditLab.copy(selectedPortTargetIp = ip, portError = null))
        }
    }

    fun startTcpPortScan(targetIpOverride: String? = null) {
        val targetIp = (targetIpOverride ?: _uiState.value.realAuditLab.selectedPortTargetIp).trim()
        if (!RealNetworkAuditEngine.isValidIpv4(targetIp)) {
            _uiState.update {
                it.copy(
                    realAuditLab = it.realAuditLab.copy(
                        selectedPortTargetIp = targetIp,
                        portError = "Introduce una dirección IPv4 válida (ej. 192.168.1.1)."
                    )
                )
            }
            return
        }

        activePortScanJob?.cancel()
        _uiState.update {
            it.copy(
                realAuditLab = it.realAuditLab.copy(
                    selectedPortTargetIp = targetIp,
                    isPortScanning = true,
                    portsScannedCount = 0,
                    portResults = emptyList(),
                    portError = null
                )
            )
        }

        activePortScanJob = viewModelScope.launch {
            try {
                val allResults = RealNetworkAuditEngine.scanCommonTcpPorts(targetIp) { completed, _ ->
                    _uiState.update { state ->
                        state.copy(
                            realAuditLab = state.realAuditLab.copy(portsScannedCount = completed)
                        )
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        realAuditLab = state.realAuditLab.copy(
                            isPortScanning = false,
                            portsScannedCount = RealNetworkAuditEngine.commonTcpPorts.size,
                            portResults = allResults
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "TCP port scan error", e)
                _uiState.update { state ->
                    state.copy(
                        realAuditLab = state.realAuditLab.copy(
                            isPortScanning = false,
                            portError = e.localizedMessage ?: "No se pudo completar el escaneo TCP."
                        )
                    )
                }
            }
        }
    }

    fun updateWebAuditUrl(url: String) {
        _uiState.update {
            it.copy(realAuditLab = it.realAuditLab.copy(webAuditUrl = url, webAuditError = null))
        }
    }

    fun runWebSecurityAudit(urlOverride: String? = null) {
        val target = (urlOverride ?: _uiState.value.realAuditLab.webAuditUrl).trim()
        if (target.isEmpty()) {
            _uiState.update {
                it.copy(realAuditLab = it.realAuditLab.copy(webAuditError = "Introduce una URL HTTPS para auditar."))
            }
            return
        }
        activeWebAuditJob?.cancel()
        _uiState.update {
            it.copy(
                realAuditLab = it.realAuditLab.copy(
                    webAuditUrl = target,
                    isWebAuditing = true,
                    webAuditError = null
                )
            )
        }

        activeWebAuditJob = viewModelScope.launch {
            val result = RealNetworkAuditEngine.auditWebSecurityAndSsl(target)
            result.onSuccess { audit ->
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isWebAuditing = false,
                            webAuditResult = audit,
                            webAuditError = null
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isWebAuditing = false,
                            webAuditError = err.localizedMessage ?: "No se pudo conectar por HTTPS al servidor."
                        )
                    )
                }
            }
        }
    }

    fun updateDnsDomain(domain: String) {
        _uiState.update {
            it.copy(realAuditLab = it.realAuditLab.copy(dnsQueryDomain = domain, dnsError = null))
        }
    }

    fun runDnsOverHttpsQuery(domainOverride: String? = null) {
        val target = (domainOverride ?: _uiState.value.realAuditLab.dnsQueryDomain).trim()
        if (target.isEmpty()) {
            _uiState.update {
                it.copy(realAuditLab = it.realAuditLab.copy(dnsError = "Introduce un dominio válido (ej. cloudflare.com)."))
            }
            return
        }
        activeDnsJob?.cancel()
        _uiState.update {
            it.copy(
                realAuditLab = it.realAuditLab.copy(
                    dnsQueryDomain = target,
                    isDnsQuerying = true,
                    dnsError = null
                )
            )
        }

        activeDnsJob = viewModelScope.launch {
            val res = RealNetworkAuditEngine.queryDnsOverHttps(target)
            res.onSuccess { bundle ->
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isDnsQuerying = false,
                            dnsBundle = bundle,
                            dnsError = null
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        realAuditLab = it.realAuditLab.copy(
                            isDnsQuerying = false,
                            dnsError = err.localizedMessage ?: "No se pudieron consultar los registros DNS."
                        )
                    )
                }
            }
        }
    }

    // --- GitHub Releases Update Checker ---
    fun checkForAppUpdates(isAutomaticStartup: Boolean = false) {
        if (_uiState.value.updateCheckState is AppUpdateCheckState.Checking) return
        if (!isAutomaticStartup) {
            _uiState.update {
                it.copy(
                    updateCheckState = AppUpdateCheckState.Checking,
                    updateBannerDismissed = false,
                    updateStatusMessage = null
                )
            }
        }

        viewModelScope.launch {
            val state = GitHubUpdateChecker.checkLatestRelease(BuildConfig.VERSION_NAME)
            _uiState.update { current ->
                // On automatic startup, stay quiet on offline/network errors
                if (isAutomaticStartup && state is AppUpdateCheckState.Error) {
                    current
                } else {
                    val isUpdateNewer = state is AppUpdateCheckState.UpdateAvailable
                    val shouldOpenDialog = isUpdateNewer && (
                        !isAutomaticStartup ||
                            state.release.tagName != current.persistedUpdateTag
                        )
                    current.copy(
                        updateCheckState = state,
                        showUpdateDialog = shouldOpenDialog
                    )
                }
            }
        }
    }

    fun openUpdateDialog() {
        val current = _uiState.value.updateCheckState as? AppUpdateCheckState.UpdateAvailable ?: return
        if (!GitHubUpdateChecker.isRemoteVersionNewer(current.release.tagName, current.currentVersion)) return
        _uiState.update { it.copy(showUpdateDialog = true) }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(showUpdateDialog = false) }
    }

    fun dismissUpdateBanner() {
        _uiState.update { it.copy(updateBannerDismissed = true) }
    }

    fun setNeedsUnknownSourcesPermission(needed: Boolean) {
        _uiState.update { it.copy(needsUnknownSourcesPermission = needed) }
    }

    fun resetUpdateLock() {
        activeApkDownloadJob?.cancel()
        GitHubUpdateChecker.resetDownloadLockForTest()
        viewModelScope.launch {
            prefsRepo.clearUpdateLock()
            _uiState.update {
                it.copy(
                    isDownloading = false,
                    apkDownloadState = ApkDownloadState.Idle,
                    needsUnknownSourcesPermission = false,
                    updateStatusMessage = "Estado de descarga reiniciado."
                )
            }
        }
    }

    fun startApkDownloadAndInstall(
        release: com.example.data.GitHubReleaseInfo,
        onApkReadyToInstall: (File) -> Unit
    ) {
        if (_uiState.value.isDownloading || activeApkDownloadJob?.isActive == true) {
            _uiState.update {
                it.copy(updateStatusMessage = "Ya hay una descarga en curso. Espera a que termine.")
            }
            return
        }

        val cacheDir = getApplication<Application>().cacheDir
        val existingApk = GitHubUpdateChecker.findExistingDownloadedApk(cacheDir, release.tagName)
        if (existingApk != null) {
            _uiState.update {
                it.copy(
                    isDownloading = false,
                    apkDownloadState = ApkDownloadState.ReadyToInstall(
                        tagName = release.tagName,
                        apkFilePath = existingApk.absolutePath,
                        totalBytes = existingApk.length(),
                        reusedCachedApk = true
                    ),
                    updateStatusMessage = "APK ${release.tagName} ya descargado en caché. Abriendo instalador..."
                )
            }
            onApkReadyToInstall(existingApk)
            return
        }

        val apkUrl = release.apkDownloadUrl
        if (apkUrl.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isDownloading = false,
                    apkDownloadState = ApkDownloadState.Error(
                        "El Release ${release.tagName} no tiene ningún asset .apk disponible."
                    )
                )
            }
            return
        }

        val downloadId = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                isDownloading = true,
                needsUnknownSourcesPermission = false,
                apkDownloadState = ApkDownloadState.Downloading(
                    tagName = release.tagName,
                    downloadId = downloadId,
                    progressPercent = 0,
                    downloadedBytes = 0L,
                    totalBytes = -1L
                ),
                updateStatusMessage = "Descarga iniciada (#$downloadId) y bloqueada en DataStore."
            )
        }

        activeApkDownloadJob = viewModelScope.launch {
            val acquired = prefsRepo.beginApkDownloadLock(
                tagName = release.tagName,
                downloadId = downloadId,
                nowMs = downloadId
            )
            if (!acquired) {
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        apkDownloadState = ApkDownloadState.Error(
                            "Candado DataStore activo: ya existe una descarga en curso para ${release.tagName}."
                        )
                    )
                }
                return@launch
            }

            try {
                val result = GitHubUpdateChecker.downloadApkWithProgress(
                    apkUrl = apkUrl,
                    tagName = release.tagName,
                    cacheDir = cacheDir,
                    onProgress = { pct, downloaded, total ->
                        _uiState.update { current ->
                            current.copy(
                                apkDownloadState = ApkDownloadState.Downloading(
                                    tagName = release.tagName,
                                    downloadId = downloadId,
                                    progressPercent = pct,
                                    downloadedBytes = downloaded,
                                    totalBytes = total
                                )
                            )
                        }
                    }
                )
                result.onSuccess { apkFile ->
                    prefsRepo.finishApkDownloadLock()
                    _uiState.update { current ->
                        current.copy(
                            isDownloading = false,
                            apkDownloadState = ApkDownloadState.ReadyToInstall(
                                tagName = release.tagName,
                                apkFilePath = apkFile.absolutePath,
                                totalBytes = apkFile.length(),
                                reusedCachedApk = false
                            ),
                            updateStatusMessage = "Descarga al 100%. Lanzando instalador nativo para ${release.tagName}..."
                        )
                    }
                    onApkReadyToInstall(apkFile)
                }.onFailure { err ->
                    prefsRepo.finishApkDownloadLock()
                    _uiState.update { current ->
                        current.copy(
                            isDownloading = false,
                            apkDownloadState = ApkDownloadState.Error(
                                err.localizedMessage ?: "No se pudo descargar el APK desde GitHub."
                            ),
                            updateStatusMessage = null
                        )
                    }
                }
            } catch (e: CancellationException) {
                prefsRepo.finishApkDownloadLock()
                _uiState.update {
                    it.copy(isDownloading = false, apkDownloadState = ApkDownloadState.Idle)
                }
                throw e
            }
        }
    }

    fun consumePendingTerminalCommand() {
        _uiState.update { it.copy(pendingTerminalCommand = "") }
    }

    fun recordLessonQuizPassed(lessonId: String) {
        viewModelScope.launch {
            val outcome = prefsRepo.markLessonQuizPassed(lessonId)
            prefsRepo.recordDailyStudyActivity()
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

    fun navigateWebOwaspUrl(rawUrl: String) {
        _uiState.update { current ->
            val resp = WebOwaspPortalEngine.requestUrl(
                rawUrl = rawUrl,
                flags = current.webOwaspBrowser.flags,
                sourceTag = "BROWSER"
            )
            current.copy(
                webOwaspBrowser = current.webOwaspBrowser.copy(
                    currentUrl = resp.normalizedUrl,
                    lastResponse = resp,
                    serverLogs = (current.webOwaspBrowser.serverLogs + resp.serverLogEntry).takeLast(30)
                )
            )
        }
    }

    fun executeTerminalCommand(command: String) {
        val trimmed = command.trim()
        val preActiveLab = _uiState.value.activeLessonLab
        val dynamicPhaseHit = preActiveLab
            ?.takeIf { it.isDynamicAiCtf && !it.isValidated }
            ?.currentPhase
            ?.takeIf { phase ->
                LabPhaseCommandMatcher.matchesPhase(
                    phase = phase,
                    rawCommand = trimmed,
                    terminalOutput = "",
                    isError = false
                )
            }
        val incompleteHint = if (dynamicPhaseHit == null) {
            TerminalCheatSheetCatalog.buildIncompleteCommandGuidance(trimmed, preActiveLab)
        } else {
            null
        }
        val portalOutcome = if (dynamicPhaseHit == null && incompleteHint == null && WebOwaspPortalEngine.isPortalCommand(trimmed)) {
            WebOwaspPortalEngine.executeTerminalCommand(trimmed, _uiState.value.webOwaspBrowser.flags)
        } else {
            null
        }
        val result = when {
            dynamicPhaseHit != null -> {
                val simulatedOut = preActiveLab.dynamicPhaseOutputs[dynamicPhaseHit.id]
                    ?: "[Simulador CTF IA]\nComando ejecutado correctamente.\n${dynamicPhaseHit.clueRevealed}"
                TerminalCommandResult(output = simulatedOut, isError = false)
            }
            incompleteHint != null -> TerminalCommandResult(output = incompleteHint, isError = false)
            portalOutcome != null -> portalOutcome.result
            else -> SimulatedTerminalEngine.execute(trimmed, _uiState.value.routerLab)
        }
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
        _uiState.update { current ->
            val updatedWebBrowser = if (portalOutcome != null) {
                val syncUrl = portalOutcome.browserSyncUrl ?: current.webOwaspBrowser.currentUrl
                val refreshedResp = WebOwaspPortalEngine.requestUrl(
                    rawUrl = syncUrl,
                    flags = portalOutcome.updatedFlags,
                    sourceTag = "SYNC"
                )
                val updatedLogs = if (portalOutcome.serverLogEntry != null) {
                    (current.webOwaspBrowser.serverLogs + portalOutcome.serverLogEntry).takeLast(30)
                } else {
                    current.webOwaspBrowser.serverLogs
                }
                current.webOwaspBrowser.copy(
                    currentUrl = refreshedResp.normalizedUrl,
                    flags = portalOutcome.updatedFlags,
                    lastResponse = refreshedResp,
                    serverLogs = updatedLogs
                )
            } else {
                current.webOwaspBrowser
            }
            current.copy(
                terminalHistory = (current.terminalHistory + entry).takeLast(50),
                pendingTerminalCommand = "",
                webOwaspBrowser = updatedWebBrowser
            )
        }
        if (!result.isError && trimmed.isNotEmpty() && trimmed.lowercase() != "help") {
            viewModelScope.launch {
                prefsRepo.recordExecutedTerminalCommand(trimmed.lowercase())
                prefsRepo.recordDailyStudyActivity()
            }
        } else if (result.isError && trimmed.isNotEmpty()) {
            val expectedCmd = _uiState.value.activeLessonLab?.expectedCommand
            viewModelScope.launch {
                prefsRepo.recordWeakPoint(
                    PedagogyEngine.inferWeakPointFromTerminalCommand(
                        enteredCommand = trimmed,
                        expectedCommand = expectedCmd
                    )
                )
            }
        }
        if (result.triggeredNetworkScan) {
            runLabNetworkScan()
        }

        val activeLab = _uiState.value.activeLessonLab
        if (activeLab != null && activeLab.targetTab == PracticeTarget.TERMINAL && !activeLab.isValidated) {
            if (activeLab.phases.isNotEmpty()) {
                val currentPhase = activeLab.currentPhase
                if (currentPhase != null) {
                    val matchedCurrent = dynamicPhaseHit?.id == currentPhase.id ||
                        LabPhaseCommandMatcher.matchesPhase(
                            phase = currentPhase,
                            rawCommand = trimmed,
                            terminalOutput = result.output,
                            isError = result.isError
                        )
                    if (matchedCurrent) {
                        val updatedCompleted = activeLab.completedPhaseIds + currentPhase.id
                        val allDone = activeLab.phases.all { it.id in updatedCompleted }
                        val nextPhase = activeLab.phases.firstOrNull { it.id !in updatedCompleted }
                        val feedbackText = if (allDone) {
                            "[✓ PASO ${currentPhase.phaseNumber}/${activeLab.totalPhases} COMPLETADO] ${currentPhase.clueRevealed}\n" +
                                "[★ MISIÓN COMPLETADA] Bandera verificada: ${activeLab.completionFlag}"
                        } else {
                            "[✓ PASO ${currentPhase.phaseNumber}/${activeLab.totalPhases} COMPLETADO] ${currentPhase.clueRevealed}\n" +
                                "[→ SIGUIENTE PASO ${nextPhase!!.phaseNumber}/${activeLab.totalPhases} · ${nextPhase.role.shortLabel}] ${nextPhase.title}\n" +
                                "Objetivo: ${nextPhase.objective}"
                        }
                        val progressEntry = TerminalEntry(
                            id = terminalSeq++,
                            command = "sistema --verificar-paso ${currentPhase.phaseNumber}/${activeLab.totalPhases}",
                            output = feedbackText,
                            isError = false
                        )
                        _uiState.update { current ->
                            current.copy(
                                terminalHistory = (current.terminalHistory + progressEntry).takeLast(50),
                                activeLessonLab = current.activeLessonLab?.copy(
                                    completedPhaseIds = updatedCompleted,
                                    isValidated = allDone,
                                    revealedHintLevel = 0,
                                    expectedCommand = nextPhase?.referenceCommand ?: currentPhase.referenceCommand,
                                    lastPhaseFeedback = if (allDone) {
                                        "¡Misión completada! ${activeLab.completionFlag}"
                                    } else {
                                        "Paso ${currentPhase.phaseNumber}/${activeLab.totalPhases} superado · Avanzaste al Paso ${nextPhase!!.phaseNumber}/${activeLab.totalPhases}"
                                    }
                                )
                            )
                        }
                        if (allDone) {
                            viewModelScope.launch {
                                if (activeLab.isDynamicAiCtf) {
                                    val awarded = prefsRepo.awardXpOnce(
                                        rewardKey = "dynamic_ctf:${activeLab.lessonId}",
                                        amount = activeLab.bonusXpReward
                                    )
                                    prefsRepo.recordDailyStudyActivity()
                                    if (awarded) {
                                        showXpNotice("+${activeLab.bonusXpReward} XP extra · ¡Bandera capturada: ${activeLab.completionFlag}!")
                                    } else {
                                        showXpNotice("¡Bandera CTF verificada: ${activeLab.completionFlag}!")
                                    }
                                } else {
                                    val outcome = prefsRepo.markLessonLabValidated(activeLab.lessonId)
                                    prefsRepo.recordDailyStudyActivity()
                                    when {
                                        outcome.lessonJustCompleted -> showXpNotice("+${outcome.xpEarned} XP · ¡Clase completada al 100%!")
                                        outcome.xpEarned > 0 -> showXpNotice("+${outcome.xpEarned} XP · ${activeLab.validationRule.successMessage}")
                                        else -> showXpNotice(activeLab.validationRule.successMessage)
                                    }
                                }
                            }
                        } else {
                            showXpNotice("Paso ${currentPhase.phaseNumber}/${activeLab.totalPhases} completado · Siguiente fase desbloqueada")
                        }
                    } else if (!result.isError && trimmed.isNotEmpty() && trimmed.lowercase() != "help") {
                        val laterPhase = LabPhaseCommandMatcher.matchesAnyLaterPhase(
                            phases = activeLab.phases,
                            currentPhaseIndex = activeLab.currentPhaseIndex,
                            rawCommand = trimmed,
                            terminalOutput = result.output
                        )
                        if (laterPhase != null) {
                            _uiState.update { current ->
                                current.copy(
                                    activeLessonLab = current.activeLessonLab?.copy(
                                        lastPhaseFeedback = "Ese comando corresponde al Paso ${laterPhase.phaseNumber}/${activeLab.totalPhases}. Completa primero el Paso ${currentPhase.phaseNumber}/${activeLab.totalPhases}."
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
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
                        prefsRepo.recordDailyStudyActivity()
                        when {
                            outcome.lessonJustCompleted -> showXpNotice("+${outcome.xpEarned} XP · ¡Clase completada al 100%!")
                            outcome.xpEarned > 0 -> showXpNotice("+${outcome.xpEarned} XP · ${activeLab.validationRule.successMessage}")
                            else -> showXpNotice(activeLab.validationRule.successMessage)
                        }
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
        val suggestedName = template.fileName.ifBlank { "${template.id.removePrefix("tpl_")}.py" }
        openPythonWithCode(template.code)
        val engineHint = if (template.isTermuxRecommended) {
            "Esta plantilla usa módulos reales de Python 3 (red/archivos): ejecútala con '▶ Ejecutar en Termux Real'."
        } else {
            "Pulsa 'Ejecutar en Skulpt' para correrla offline o envíala a Termux Real."
        }
        _uiState.update {
            it.copy(
                activePythonScriptTitle = suggestedName,
                pythonAiStatusMessage = null,
                pythonAiIsError = false,
                pythonOutput = "Plantilla '${template.title}' cargada. $engineHint"
            )
        }
    }

    fun updatePythonAiPrompt(prompt: String) {
        _uiState.update {
            it.copy(
                pythonAiPrompt = prompt,
                pythonAiIsError = false
            )
        }
    }

    fun saveUserGeminiApiKey(apiKey: String) {
        val clean = apiKey.trim()
        _uiState.update { it.copy(userGeminiApiKey = clean) }
        viewModelScope.launch {
            prefsRepo.saveUserGeminiApiKey(clean)
            if (clean.isEmpty()) {
                showXpNotice("Clave API de Gemini eliminada de este dispositivo.")
            } else {
                showXpNotice("Clave API de Gemini guardada localmente.")
            }
        }
    }

    fun generatePythonScriptWithGemini(promptOverride: String? = null) {
        val effectivePrompt = (promptOverride ?: _uiState.value.pythonAiPrompt).trim()
        val apiKey = _uiState.value.userGeminiApiKey.trim()
        if (effectivePrompt.isNotBlank() && promptOverride != null) {
            _uiState.update { it.copy(pythonAiPrompt = effectivePrompt) }
        }
        if (apiKey.isEmpty()) {
            _uiState.update {
                it.copy(
                    isGeneratingPythonScript = false,
                    pythonAiIsError = true,
                    pythonAiStatusMessage = "Configura primero tu GEMINI_API_KEY personal en Perfil y Ajustes para generar scripts con IA."
                )
            }
            return
        }
        if (effectivePrompt.length < 6) {
            _uiState.update {
                it.copy(
                    isGeneratingPythonScript = false,
                    pythonAiIsError = true,
                    pythonAiStatusMessage = "Describe en al menos unas palabras qué herramienta defensiva en Python necesitas."
                )
            }
            return
        }

        activePythonScriptGenJob?.cancel()
        _uiState.update {
            it.copy(
                isGeneratingPythonScript = true,
                pythonAiIsError = false,
                pythonAiStatusMessage = "Generando script Python 3 ético con ${GeminiScriptGenerator.MODEL_NAME}..."
            )
        }

        activePythonScriptGenJob = viewModelScope.launch {
            val result = GeminiScriptGenerator.generateDefensiveScript(
                apiKey = apiKey,
                userPrompt = effectivePrompt
            )
            result.onSuccess { generated ->
                prefsRepo.savePythonCode(generated.code)
                _uiState.update {
                    it.copy(
                        pythonCode = generated.code,
                        activePythonScriptTitle = generated.fileName,
                        isGeneratingPythonScript = false,
                        pythonAiIsError = false,
                        pythonAiStatusMessage = "Script '${generated.fileName}' listo. Puedes guardarlo o ejecutarlo en Skulpt / Termux Real.",
                        pythonOutput = "Código '${generated.fileName}' generado con IA. Revisa los comentarios y ejecútalo en Skulpt o Termux Real."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingPythonScript = false,
                        pythonAiIsError = true,
                        pythonAiStatusMessage = err.localizedMessage ?: "No se pudo generar el script con Gemini."
                    )
                }
            }
        }
    }

    fun saveCurrentPythonScript(titleInput: String) {
        val code = _uiState.value.pythonCode
        if (code.isBlank()) {
            showXpNotice("El editor está vacío. Escribe o genera un script antes de guardar.")
            return
        }
        val normalized = titleInput.trim()
            .ifBlank { _uiState.value.activePythonScriptTitle.ifBlank { "mi_script.py" } }
            .let { if (it.endsWith(".py", ignoreCase = true)) it else "$it.py" }
        viewModelScope.launch {
            val saved = prefsRepo.saveCustomPythonScript(title = normalized, code = code)
            _uiState.update { it.copy(activePythonScriptTitle = saved.title) }
            showXpNotice("Script '${saved.title}' guardado en Mis Scripts.")
        }
    }

    fun loadSavedPythonScript(script: SavedPythonScript) {
        openPythonWithCode(script.code)
        _uiState.update {
            it.copy(
                activePythonScriptTitle = script.title,
                pythonAiStatusMessage = null,
                pythonAiIsError = false,
                pythonOutput = "Script guardado '${script.title}' cargado en el editor."
            )
        }
    }

    fun deleteSavedPythonScript(scriptId: String) {
        viewModelScope.launch {
            prefsRepo.deleteCustomPythonScript(scriptId)
            showXpNotice("Script eliminado de Mis Scripts.")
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
        val cleanSnippet = error.lineSequence().firstOrNull { it.isNotBlank() }?.take(90) ?: "Error de sintaxis o ejecución"
        viewModelScope.launch {
            prefsRepo.recordWeakPoint(
                MemoryWeakPointItem(
                    id = "wp_python_debug",
                    topic = "Depuración Python: Sintaxis y módulos",
                    category = "Python Defensivo",
                    promptQuestion = "Apareció un error en Python ('$cleanSnippet'). ¿Qué 3 cosas debes revisar primero al depurar un script de seguridad?",
                    expectedAnswer = "1) Indentación de 4 espacios y dos puntos (:), 2) Nombres exactos de variables e imports, 3) Tipos de datos (str vs int/bytes).",
                    explanation = "En Python, los errores más comunes son SyntaxError, IndentationError, NameError y TypeError al mezclar texto con bytes.",
                    isUserMistake = true
                )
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

        val activeCtf = _uiState.value.activeCtfMission
        if (activeCtf != null && !hasError) {
            val extracted = CtfRepository.extractFlagFromOutput(finalOutput)
            val matched = (extracted != null && extracted.equals(activeCtf.expectedFlag, ignoreCase = true)) ||
                finalOutput.contains(activeCtf.expectedFlag, ignoreCase = true)
            if (matched) {
                if (activeCtf.ctfId.startsWith("pc_")) {
                    submitPentestFlag(activeCtf.ctfId, activeCtf.expectedFlag)
                } else {
                    submitCtfFlag(activeCtf.ctfId, activeCtf.expectedFlag)
                }
            }
        }

        if (!hasError) {
            viewModelScope.launch {
                prefsRepo.recordDailyStudyActivity()
            }
            com.example.data.RedTeamPythonLabsRepository.getLabs().forEach { rtLab ->
                if (finalOutput.contains(rtLab.expectedOutputMarker)) {
                    viewModelScope.launch {
                        val newlyCompleted = prefsRepo.markRedTeamPythonLabCompleted(rtLab.id)
                        if (newlyCompleted) {
                            showXpNotice("+75 XP · ¡Lab ${rtLab.number} (${rtLab.title}) validado en Skulpt!")
                        }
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
