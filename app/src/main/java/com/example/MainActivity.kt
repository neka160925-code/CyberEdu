package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.data.ApkDownloadState
import com.example.data.ApkInstallerHelper
import com.example.data.AppUpdateCheckState
import com.example.data.GitHubUpdateChecker
import com.example.model.PracticeTarget
import com.example.ui.components.UpdateAvailableDialog
import java.io.File
import com.example.ui.screens.ApkAnalysisLabScreen
import com.example.ui.screens.CheatSheetScreen
import com.example.ui.screens.ConsoleScreen
import com.example.ui.screens.CourseScreen
import com.example.ui.screens.CtfChallengesScreen
import com.example.ui.screens.CyberToolsScreen
import com.example.ui.screens.DailyChallengeScreen
import com.example.ui.screens.FinalExamScreen
import com.example.ui.screens.ForensicCasesScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LevelZeroScreen
import com.example.ui.screens.MentorScreen
import com.example.ui.screens.MetadataSimScreen
import com.example.ui.screens.PacketInspectorScreen
import com.example.ui.screens.PentestSandboxScreen
import com.example.ui.screens.PhishingSimulatorScreen
import com.example.ui.screens.PracticeLabsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.PythonRedTeamWorkshopScreen
import com.example.ui.screens.RealAuditLabScreen
import com.example.ui.screens.RedTeamLogbookScreen
import com.example.ui.screens.RedTeamOpsScreen
import com.example.ui.screens.RouterLabScreen
import com.example.ui.screens.SpacedRepetitionScreen
import com.example.ui.screens.WebSecuritySimScreen
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberGreenContainer
import com.example.ui.theme.CyberLabTheme
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.viewmodel.CyberLabViewModel

object AppRoutes {
    const val COURSE = "course"
    const val LAB = "lab"
    const val CONSOLE = "console"
    const val TOOLS = "tools"
    const val CHEATSHEET = "cheatsheet"
    const val MENTOR = "mentor"
    const val LESSON_DETAIL = "lesson/{lessonId}"
    const val PHISHING_SIM = "sim_phishing"
    const val WEB_SEC_SIM = "sim_websec"
    const val METADATA_SIM = "sim_metadata"
    const val FORENSIC_CASES = "forensic_cases"
    const val FINAL_EXAM = "final_exam"
    const val CTF_ARENA = "ctf_arena"
    const val PACKET_INSPECTOR = "packet_inspector"
    const val DAILY_CHALLENGE = "daily_challenge"
    const val PENTEST_SANDBOX = "pentest_sandbox"
    const val LEVEL_ZERO = "level_zero"
    const val GLOSSARY = "glossary"
    const val REAL_AUDIT_LAB = "real_audit_lab"
    const val PROFILE_SETTINGS = "profile_settings"
    const val PYTHON_WORKSHOP = "python_workshop"
    const val RED_TEAM_OPS = "red_team_ops"
    const val APK_ANALYSIS_LAB = "apk_analysis_lab"
    const val SPACED_REPETITION = "spaced_repetition"
    const val RED_TEAM_LOGBOOK = "red_team_logbook"

    fun lessonDetail(lessonId: String) = "lesson/$lessonId"
}

private data class NavTabItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelTabs = listOf(
    NavTabItem(
        route = AppRoutes.COURSE,
        labelRes = R.string.nav_course,
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_tab_course"
    ),
    NavTabItem(
        route = AppRoutes.LAB,
        labelRes = R.string.nav_lab,
        selectedIcon = Icons.Filled.Router,
        unselectedIcon = Icons.Outlined.Router,
        testTag = "nav_tab_lab"
    ),
    NavTabItem(
        route = AppRoutes.CONSOLE,
        labelRes = R.string.nav_console,
        selectedIcon = Icons.Filled.Terminal,
        unselectedIcon = Icons.Outlined.Terminal,
        testTag = "nav_tab_console"
    ),
    NavTabItem(
        route = AppRoutes.TOOLS,
        labelRes = R.string.nav_tools,
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_tab_tools"
    ),
    NavTabItem(
        route = AppRoutes.MENTOR,
        labelRes = R.string.nav_mentor,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_mentor"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check before UI, ViewModels, or Firebase AI calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            CyberLabTheme {
                CyberLabApp()
            }
        }
    }
}

@Composable
fun CyberLabApp(
    viewModel: CyberLabViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevelRoute = TopLevelTabs.any { it.route == currentRoute }
    val snackbarHostState = remember { SnackbarHostState() }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val ready = uiState.apkDownloadState as? ApkDownloadState.ReadyToInstall
        if (ApkInstallerHelper.canRequestPackageInstalls(context)) {
            viewModel.setNeedsUnknownSourcesPermission(false)
            if (ready != null) {
                ApkInstallerHelper.launchApkInstaller(context, File(ready.apkFilePath))
            }
        } else {
            viewModel.setNeedsUnknownSourcesPermission(true)
        }
    }

    fun installOrRequestPermission(apkFile: File) {
        if (ApkInstallerHelper.canRequestPackageInstalls(context)) {
            viewModel.setNeedsUnknownSourcesPermission(false)
            val launched = ApkInstallerHelper.launchApkInstaller(context, apkFile)
            if (launched.isFailure) {
                viewModel.setNeedsUnknownSourcesPermission(true)
            }
        } else {
            viewModel.setNeedsUnknownSourcesPermission(true)
            unknownSourcesLauncher.launch(ApkInstallerHelper.createUnknownAppSourcesIntent(context))
        }
    }

    LaunchedEffect(uiState.recentXpNotice) {
        val msg = uiState.recentXpNotice
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissXpNotice()
        }
    }

    val availableUpdate = uiState.updateCheckState as? AppUpdateCheckState.UpdateAvailable
    if (uiState.showUpdateDialog &&
        availableUpdate != null &&
        GitHubUpdateChecker.isRemoteVersionNewer(availableUpdate.release.tagName, availableUpdate.currentVersion)
    ) {
        UpdateAvailableDialog(
            currentVersion = availableUpdate.currentVersion,
            release = availableUpdate.release,
            isDownloading = uiState.isDownloading,
            downloadState = uiState.apkDownloadState,
            needsUnknownSourcesPermission = uiState.needsUnknownSourcesPermission,
            persistedTag = uiState.persistedUpdateTag,
            persistedDownloadId = uiState.persistedUpdateDownloadId,
            statusMessage = uiState.updateStatusMessage,
            onUpdateNow = { release ->
                viewModel.startApkDownloadAndInstall(release, ::installOrRequestPermission)
            },
            onInstallReadyApk = ::installOrRequestPermission,
            onRequestUnknownSourcesPermission = {
                unknownSourcesLauncher.launch(ApkInstallerHelper.createUnknownAppSourcesIntent(context))
            },
            onResetLock = viewModel::resetUpdateLock,
            onDismiss = viewModel::dismissUpdateDialog
        )
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun handlePracticeLaunch(target: PracticeTarget, payload: String) {
        when (target) {
            PracticeTarget.TERMINAL -> {
                viewModel.openTerminalWithCommand(payload)
                navigateToTab(AppRoutes.CONSOLE)
            }
            PracticeTarget.PYTHON -> {
                viewModel.openPythonWithCode(payload)
                navigateToTab(AppRoutes.CONSOLE)
            }
            PracticeTarget.PHISHING_SIM -> navController.navigate(AppRoutes.PHISHING_SIM)
            PracticeTarget.WEB_SEC_SIM -> navController.navigate(AppRoutes.WEB_SEC_SIM)
            PracticeTarget.METADATA_SIM -> navController.navigate(AppRoutes.METADATA_SIM)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
    ) {
        val useNavigationRail = maxWidth >= 640.dp

        Scaffold(
            containerColor = CyberBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CyberSurfaceElevated,
                        contentColor = CyberGreen
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail && isTopLevelRoute) {
                    NavigationBar(containerColor = CyberSurface) {
                        TopLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(id = tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                alwaysShowLabel = true,
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CyberGreen,
                                    selectedTextColor = CyberGreen,
                                    indicatorColor = CyberGreenContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (useNavigationRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = CyberSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        TopLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(id = tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CyberGreen,
                                    selectedTextColor = CyberGreen,
                                    indicatorColor = CyberGreenContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.COURSE,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.COURSE) {
                        CourseScreen(
                            uiState = uiState,
                            onOpenLesson = { lessonId ->
                                navController.navigate(AppRoutes.lessonDetail(lessonId))
                            },
                            onOpenPhishingSim = { navController.navigate(AppRoutes.PHISHING_SIM) },
                            onOpenWebSecSim = { navController.navigate(AppRoutes.WEB_SEC_SIM) },
                            onOpenMetadataSim = { navController.navigate(AppRoutes.METADATA_SIM) },
                            onOpenFinalExam = { navController.navigate(AppRoutes.FINAL_EXAM) },
                            onOpenLevelZero = { navController.navigate(AppRoutes.LEVEL_ZERO) },
                            onOpenGlossary = { navController.navigate(AppRoutes.GLOSSARY) },
                            onOpenDailyChallenge = { navController.navigate(AppRoutes.DAILY_CHALLENGE) },
                            onOpenPentestSandbox = { navController.navigate(AppRoutes.PENTEST_SANDBOX) },
                            onOpenRealAuditLab = { navController.navigate(AppRoutes.REAL_AUDIT_LAB) },
                            onOpenPythonWorkshop = { navController.navigate(AppRoutes.PYTHON_WORKSHOP) },
                            onOpenCtfArena = { navController.navigate(AppRoutes.CTF_ARENA) },
                            onOpenRedTeamOps = { navController.navigate(AppRoutes.RED_TEAM_OPS) },
                            onOpenApkAnalysisLab = { navController.navigate(AppRoutes.APK_ANALYSIS_LAB) },
                            onToggleFreeExploration = viewModel::setFreeExplorationMode,
                            onOpenProfileSettings = { navController.navigate(AppRoutes.PROFILE_SETTINGS) },
                            onDismissUpdateBanner = viewModel::dismissUpdateBanner,
                            onOpenSpacedRepetition = { navController.navigate(AppRoutes.SPACED_REPETITION) },
                            onOpenRedTeamLogbook = { navController.navigate(AppRoutes.RED_TEAM_LOGBOOK) }
                        )
                    }

                    composable(
                        route = AppRoutes.LESSON_DETAIL,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        val module = uiState.modules.firstOrNull { mod ->
                            mod.lessons.any { it.id == lessonId }
                        } ?: uiState.modules.first()
                        val lessonIndex = module.lessons.indexOfFirst { it.id == lessonId }.coerceAtLeast(0)
                        val lesson = module.lessons[lessonIndex]
                        val nextLessonInModule = module.lessons.getOrNull(lessonIndex + 1)

                        LessonDetailScreen(
                            lesson = lesson,
                            moduleTitle = "Módulo ${module.number}: ${module.title}",
                            isCompleted = lesson.id in uiState.completedLessonIds,
                            isLabValidated = lesson.id in uiState.validatedLabLessonIds,
                            isQuizPassed = lesson.id in uiState.passedQuizLessonIds,
                            hasNextLesson = nextLessonInModule != null,
                            onBack = { navController.popBackStack() },
                            onLaunchClassLab = { targetLesson ->
                                viewModel.startLessonLab(targetLesson)
                                navigateToTab(AppRoutes.CONSOLE)
                            },
                            onLaunchSimulator = { simTarget ->
                                handlePracticeLaunch(simTarget, "")
                            },
                            onQuizPassed = { id -> viewModel.recordLessonQuizPassed(id) },
                            onNextLesson = {
                                if (nextLessonInModule != null) {
                                    navController.navigate(AppRoutes.lessonDetail(nextLessonInModule.id)) {
                                        popUpTo(AppRoutes.LESSON_DETAIL) { inclusive = true }
                                    }
                                }
                            },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            }
                        )
                    }

                    composable(AppRoutes.LAB) {
                        PracticeLabsScreen(
                            uiState = uiState,
                            selectedSubTab = uiState.selectedLabSubTab,
                            onSelectSubTab = viewModel::selectLabSubTab,
                            onOpenRealAuditLab = { navController.navigate(AppRoutes.REAL_AUDIT_LAB) },
                            onOpenPacketInspector = { navController.navigate(AppRoutes.PACKET_INSPECTOR) },
                            onOpenWebSecSim = { navController.navigate(AppRoutes.WEB_SEC_SIM) },
                            onOpenPythonConsole = { navigateToTab(AppRoutes.CONSOLE) },
                            onOpenCryptoLab = { navigateToTab(AppRoutes.TOOLS) },
                            onOpenPhishingSim = { navController.navigate(AppRoutes.PHISHING_SIM) },
                            onOpenPythonWorkshop = { navController.navigate(AppRoutes.PYTHON_WORKSHOP) },
                            onOpenCtfArena = { navController.navigate(AppRoutes.CTF_ARENA) },
                            onOpenRedTeamOps = { navController.navigate(AppRoutes.RED_TEAM_OPS) },
                            onOpenPentestSandbox = { navController.navigate(AppRoutes.PENTEST_SANDBOX) },
                            onOpenMetadataSim = { navController.navigate(AppRoutes.METADATA_SIM) },
                            onOpenForensicCases = { navController.navigate(AppRoutes.FORENSIC_CASES) },
                            onScanNetwork = viewModel::runLabNetworkScan,
                            onLoginAdmin = viewModel::loginAdminPanel,
                            onLogoutAdmin = viewModel::logoutAdminPanel,
                            onUpdateAdminPassword = viewModel::updateRouterAdminPassword,
                            onSelectEncryption = viewModel::updateWifiEncryption,
                            onToggleWps = viewModel::toggleWps,
                            onToggleFirewall = viewModel::toggleFirewall,
                            onToggleRemoteWan = viewModel::toggleRemoteWan,
                            onToggleGuestIsolation = viewModel::toggleGuestIsolation,
                            onToggleBlockDevice = viewModel::toggleDeviceBlocked,
                            onInspectInTerminal = { command ->
                                viewModel.openTerminalWithCommand(command)
                                navigateToTab(AppRoutes.CONSOLE)
                            },
                            onAskMentorHint = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            },
                            onResetLab = viewModel::resetRouterLab,
                            onToggleFreeExploration = viewModel::setFreeExplorationMode,
                            onOpenApkAnalysisLab = { navController.navigate(AppRoutes.APK_ANALYSIS_LAB) },
                            onGenerateDynamicCtf = { topic, difficulty ->
                                viewModel.generateDynamicCtfMission(topic, difficulty) {
                                    navigateToTab(AppRoutes.CONSOLE)
                                }
                            },
                            onResetDynamicCtfState = viewModel::resetDynamicCtfState
                        )
                    }

                    composable(AppRoutes.CONSOLE) {
                        ConsoleScreen(
                            uiState = uiState,
                            onSelectMode = viewModel::setConsoleMode,
                            onExecuteTerminal = viewModel::executeTerminalCommand,
                            onConsumePendingTerminalCommand = viewModel::consumePendingTerminalCommand,
                            onUpdatePythonCode = viewModel::updatePythonCode,
                            onSelectTemplate = viewModel::selectPythonTemplate,
                            onPythonRunStarted = viewModel::onPythonRunStarted,
                            onPythonOutput = viewModel::onPythonOutputChunk,
                            onPythonError = viewModel::onPythonError,
                            onPythonFinished = viewModel::onPythonFinished,
                            onAskMentorReviewPython = {
                                viewModel.askMentorToReviewPython()
                                navigateToTab(AppRoutes.MENTOR)
                            },
                            onTryCheatSheetInConsole = { target, payload ->
                                handlePracticeLaunch(target, payload)
                            },
                            onBackToActiveLesson = { activeLessonId ->
                                if (uiState.activeLessonLab?.isDynamicAiCtf == true || activeLessonId.startsWith("dyn_ctf_")) {
                                    navigateToTab(AppRoutes.LAB)
                                } else {
                                    navController.navigate(AppRoutes.lessonDetail(activeLessonId)) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onDismissActiveLessonLab = viewModel::clearActiveLessonLab,
                            onRevealLabHint = viewModel::revealNextLabHint,
                            onBackToCtfArena = {
                                val targetRoute = if (uiState.activeCtfMission?.ctfId?.startsWith("pc_") == true) {
                                    AppRoutes.PENTEST_SANDBOX
                                } else {
                                    AppRoutes.CTF_ARENA
                                }
                                navController.navigate(targetRoute) {
                                    launchSingleTop = true
                                }
                            },
                            onDismissActiveCtf = viewModel::dismissActiveCtfMission,
                            onAskMentorHelp = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            },
                            onUpdatePythonAiPrompt = viewModel::updatePythonAiPrompt,
                            onGeneratePythonWithAi = viewModel::generatePythonScriptWithGemini,
                            onSaveCurrentPythonScript = viewModel::saveCurrentPythonScript,
                            onLoadSavedPythonScript = viewModel::loadSavedPythonScript,
                            onDeleteSavedPythonScript = viewModel::deleteSavedPythonScript,
                            onOpenProfileSettings = { navController.navigate(AppRoutes.PROFILE_SETTINGS) },
                            onLogWeakPoint = viewModel::recordWeakPoint,
                            onSaveWriteup = viewModel::saveRedTeamWriteup,
                            onNavigateWebPortalUrl = viewModel::navigateWebOwaspUrl
                        )
                    }

                    composable(AppRoutes.TOOLS) {
                        CyberToolsScreen()
                    }

                    composable(AppRoutes.CHEATSHEET) {
                        CheatSheetScreen(
                            items = uiState.cheatSheetItems,
                            onTryInConsole = { target, payload ->
                                handlePracticeLaunch(target, payload)
                            }
                        )
                    }

                    composable(AppRoutes.MENTOR) {
                        MentorScreen(
                            uiState = uiState,
                            onSendMessage = { msg -> viewModel.sendMentorMessage(msg) },
                            onReviewPython = viewModel::askMentorToReviewPython,
                            onClearChat = viewModel::clearMentorChat,
                            onGenerateChallenge = viewModel::generateNewChallenge,
                            onSubmitChallengeAnswer = viewModel::evaluateChallengeAnswer,
                            onDismissChallenge = viewModel::clearActiveChallenge
                        )
                    }

                    composable(AppRoutes.PHISHING_SIM) {
                        PhishingSimulatorScreen(
                            onBack = { navController.popBackStack() },
                            onCompleted = {
                                viewModel.markSimulatorCompleted("phishing", "¿Real o Phishing?")
                            }
                        )
                    }

                    composable(AppRoutes.WEB_SEC_SIM) {
                        WebSecuritySimScreen(
                            onBack = { navController.popBackStack() },
                            onCompleted = {
                                viewModel.markSimulatorCompleted("websec", "Seguridad Web SQLi/XSS")
                            }
                        )
                    }

                    composable(AppRoutes.METADATA_SIM) {
                        MetadataSimScreen(
                            onBack = { navController.popBackStack() },
                            onCompleted = {
                                viewModel.markSimulatorCompleted("metadata", "Metadatos y Estego")
                            }
                        )
                    }

                    composable(AppRoutes.FORENSIC_CASES) {
                        ForensicCasesScreen(
                            cases = uiState.forensicCases,
                            checklistItems = uiState.androidChecklistItems,
                            checkedChecklistIds = uiState.checkedAndroidChecklistIds,
                            onBack = { navController.popBackStack() },
                            onToggleChecklistItem = viewModel::toggleAndroidChecklistItem,
                            onLaunchTool = { target, payload ->
                                if (target == null) {
                                    viewModel.selectLabSubTab(1)
                                    navigateToTab(AppRoutes.LAB)
                                } else {
                                    handlePracticeLaunch(target, payload)
                                }
                            }
                        )
                    }

                    composable(AppRoutes.FINAL_EXAM) {
                        FinalExamScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onExamPassed = { studentName, score ->
                                viewModel.submitFinalExam(studentName, score)
                            },
                            onUpdateHolderName = viewModel::updateCertificateHolderName
                        )
                    }

                    composable(AppRoutes.CTF_ARENA) {
                        CtfChallengesScreen(
                            challenges = uiState.ctfChallenges,
                            solvedCtfIds = uiState.solvedCtfIds,
                            unlockedCtfHints = uiState.unlockedCtfHints,
                            onBack = { navController.popBackStack() },
                            onOpenInPython = { challenge ->
                                viewModel.startCtfInPython(challenge)
                                navigateToTab(AppRoutes.CONSOLE)
                            },
                            onUnlockHint = viewModel::unlockCtfHint,
                            onSubmitFlag = viewModel::submitCtfFlag,
                            onAskBeginnerMentor = { challenge ->
                                viewModel.sendMentorMessage(
                                    "Estoy empezando desde cero en el reto CTF '${challenge.title}' (${challenge.category.label}). Dame una pista progresiva y una explicación sencilla con enfoque ético y defensivo sin arruinarme todo el aprendizaje."
                                )
                                navigateToTab(AppRoutes.MENTOR)
                            }
                        )
                    }

                    composable(AppRoutes.PACKET_INSPECTOR) {
                        PacketInspectorScreen(
                            packets = uiState.capturedPackets,
                            persistedAuditedIds = uiState.inspectedPacketIds,
                            onBack = { navController.popBackStack() },
                            onPacketClassifiedCorrectly = viewModel::recordPacketAudited
                        )
                    }

                    composable(AppRoutes.DAILY_CHALLENGE) {
                        DailyChallengeScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onFinishRound = viewModel::recordDailyChallengeFinished,
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            }
                        )
                    }

                    composable(AppRoutes.PENTEST_SANDBOX) {
                        PentestSandboxScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSubmitFlag = viewModel::submitPentestFlag,
                            onSubmitRemediation = viewModel::submitPentestRemediation,
                            onOpenCryptoInPython = { audit ->
                                viewModel.startPentestCryptoInPython(audit)
                                navigateToTab(AppRoutes.CONSOLE)
                            },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            }
                        )
                    }

                    composable(AppRoutes.LEVEL_ZERO) {
                        LevelZeroScreen(
                            isAlreadyCompleted = uiState.levelZeroCompleted,
                            onBack = { navController.popBackStack() },
                            onCompleted = viewModel::markLevelZeroCompleted,
                            onGoToPractice = { navigateToTab(AppRoutes.CONSOLE) },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            }
                        )
                    }

                    composable(AppRoutes.GLOSSARY) {
                        GlossaryScreen(
                            onBack = { navController.popBackStack() },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            }
                        )
                    }

                    composable(AppRoutes.REAL_AUDIT_LAB) {
                        RealAuditLabScreen(
                            state = uiState.realAuditLab,
                            homeAuditChecklistIds = uiState.homeAuditChecklistIds,
                            onBack = { navController.popBackStack() },
                            onRefreshNetwork = viewModel::refreshLocalNetworkInfo,
                            onStartLanScan = viewModel::startLanScan,
                            onCancelLanScan = viewModel::cancelLanScan,
                            onGatewayIpChange = viewModel::updateGatewayIpInput,
                            onRunGatewayAudit = { viewModel.auditDetectedGateway() },
                            onSelectPortTargetIp = viewModel::setPortScanTargetIp,
                            onStartPortScan = viewModel::startTcpPortScan,
                            onStartLocalServer = viewModel::startLocalTargetServer,
                            onStopLocalServer = viewModel::stopLocalTargetServer,
                            onSendLocalLogin = { user, pass ->
                                viewModel.sendLocalServerRequest(
                                    method = "POST",
                                    endpoint = "/login",
                                    params = mapOf("user" to user, "pass" to pass)
                                )
                            },
                            onSendLocalSearch = { query ->
                                viewModel.sendLocalServerRequest(
                                    method = "GET",
                                    endpoint = "/search",
                                    params = mapOf("q" to query)
                                )
                            },
                            onSendLocalAdmin = { user, pass ->
                                viewModel.sendLocalServerRequest(
                                    method = "POST",
                                    endpoint = "/admin",
                                    params = mapOf("user" to user, "pass" to pass)
                                )
                            },
                            onSendLocalFuzzRoute = { route ->
                                viewModel.sendLocalServerRequest(
                                    method = "GET",
                                    endpoint = route
                                )
                            },
                            onRunControlledDictionary = viewModel::runControlledAdminDictionaryAudit,
                            onUpdateWebUrl = viewModel::updateWebAuditUrl,
                            onRunWebAudit = viewModel::runWebSecurityAudit,
                            onUpdateDnsDomain = viewModel::updateDnsDomain,
                            onRunDnsQuery = viewModel::runDnsOverHttpsQuery,
                            onToggleHomeAuditStep = viewModel::toggleHomeAuditChecklistStep,
                            onOpenRouterLab = {
                                viewModel.selectLabSubTab(1)
                                navigateToTab(AppRoutes.LAB)
                            },
                            onRefreshWifi = viewModel::refreshWifiInspector,
                            onGrabBanner = viewModel::grabSinglePortBanner,
                            onCalculateCidr = viewModel::calculateSwissSubnet,
                            onSendWol = viewModel::sendWakeOnLan,
                            onSendCustomHttpRequest = viewModel::sendCustomHttpRequest,
                            onGenerateSwissPassword = viewModel::generateSwissPassword,
                            onCheckPasswordPwned = viewModel::checkPasswordPwnedKAnonymity,
                            onRunMobileAppsAudit = viewModel::runInstalledAppsPrivacyAudit,
                            onOpenApkAnalysisLab = { navController.navigate(AppRoutes.APK_ANALYSIS_LAB) },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            },
                            onSaveWriteup = viewModel::saveRedTeamWriteup
                        )
                    }

                    composable(AppRoutes.APK_ANALYSIS_LAB) {
                        ApkAnalysisLabScreen(
                            onBack = { navController.popBackStack() },
                            onCompleted = {
                                viewModel.markSimulatorCompleted("apk_audit", "Laboratorio de Análisis de APK")
                            },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            }
                        )
                    }

                    composable(AppRoutes.PYTHON_WORKSHOP) {
                        PythonRedTeamWorkshopScreen(
                            completedLabIds = uiState.redTeamPythonLabIds,
                            onBack = { navController.popBackStack() },
                            onOpenLabInPythonConsole = { lab ->
                                viewModel.launchRedTeamPythonLab(lab)
                                navigateToTab(AppRoutes.CONSOLE)
                            },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            },
                            userGeminiApiKey = uiState.userGeminiApiKey,
                            onOpenProfileSettings = { navController.navigate(AppRoutes.PROFILE_SETTINGS) },
                            onLogWeakPoint = viewModel::recordWeakPoint,
                            onSaveWriteup = viewModel::saveRedTeamWriteup
                        )
                    }

                    composable(AppRoutes.RED_TEAM_OPS) {
                        RedTeamOpsScreen(
                            adSolvedStepIds = uiState.adSolvedStepIds,
                            c2CompletedIds = uiState.c2CompletedIds,
                            mitreCompletedIds = uiState.mitreCompletedIds,
                            socNoiseLevel = uiState.socNoiseLevel,
                            onApplyAdChoice = viewModel::applyAdTacticalChoice,
                            onMarkC2Completed = viewModel::markC2ModuleCompleted,
                            onApplyMitreChoice = viewModel::applyMitreChoice,
                            onResetSocNoise = viewModel::resetSocNoise,
                            onBack = { navController.popBackStack() },
                            onAskMentor = { prompt ->
                                viewModel.sendMentorMessage(prompt)
                                navigateToTab(AppRoutes.MENTOR)
                            },
                            userGeminiApiKey = uiState.userGeminiApiKey,
                            onOpenProfileSettings = { navController.navigate(AppRoutes.PROFILE_SETTINGS) },
                            onLogWeakPoint = viewModel::recordWeakPoint,
                            onSaveWriteup = viewModel::saveRedTeamWriteup
                        )
                    }

                    composable(AppRoutes.SPACED_REPETITION) {
                        SpacedRepetitionScreen(
                            savedWeakPoints = uiState.memoryWeakPoints,
                            streakSummary = uiState.studyStreakSummary,
                            sessionsCompleted = uiState.memorySessionsCompleted,
                            onCardOutcome = viewModel::submitMemoryFlashcardOutcome,
                            onSessionFinished = viewModel::completeMemoryReviewSession,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.RED_TEAM_LOGBOOK) {
                        RedTeamLogbookScreen(
                            writeups = uiState.redTeamWriteups,
                            streakSummary = uiState.studyStreakSummary,
                            onSaveWriteup = viewModel::saveRedTeamWriteup,
                            onDeleteWriteup = viewModel::deleteRedTeamWriteup,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.PROFILE_SETTINGS) {
                        ProfileSettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onCheckForUpdates = { viewModel.checkForAppUpdates(isAutomaticStartup = false) },
                            onUpdateNow = { release ->
                                viewModel.startApkDownloadAndInstall(release, ::installOrRequestPermission)
                            },
                            onInstallReadyApk = ::installOrRequestPermission,
                            onRequestUnknownSourcesPermission = {
                                unknownSourcesLauncher.launch(ApkInstallerHelper.createUnknownAppSourcesIntent(context))
                            },
                            onResetUpdateLock = viewModel::resetUpdateLock,
                            onSaveGeminiApiKey = viewModel::saveUserGeminiApiKey
                        )
                    }
                }
            }
        }
    }
}
