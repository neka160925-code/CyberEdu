package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.example.model.PracticeTarget
import com.example.ui.screens.CheatSheetScreen
import com.example.ui.screens.ConsoleScreen
import com.example.ui.screens.CourseScreen
import com.example.ui.screens.CyberToolsScreen
import com.example.ui.screens.FinalExamScreen
import com.example.ui.screens.ForensicCasesScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.MentorScreen
import com.example.ui.screens.MetadataSimScreen
import com.example.ui.screens.PhishingSimulatorScreen
import com.example.ui.screens.RouterLabScreen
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
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevelRoute = TopLevelTabs.any { it.route == currentRoute }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.recentXpNotice) {
        val msg = uiState.recentXpNotice
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissXpNotice()
        }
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
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false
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
                                label = { Text(label) },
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
                            onOpenRouterLab = { navigateToTab(AppRoutes.LAB) },
                            onOpenPhishingSim = { navController.navigate(AppRoutes.PHISHING_SIM) },
                            onOpenWebSecSim = { navController.navigate(AppRoutes.WEB_SEC_SIM) },
                            onOpenMetadataSim = { navController.navigate(AppRoutes.METADATA_SIM) },
                            onOpenForensicCases = { navController.navigate(AppRoutes.FORENSIC_CASES) },
                            onOpenFinalExam = { navController.navigate(AppRoutes.FINAL_EXAM) }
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
                        RouterLabScreen(
                            labState = uiState.routerLab,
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
                            onResetLab = viewModel::resetRouterLab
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
                                navController.navigate(AppRoutes.lessonDetail(activeLessonId)) {
                                    launchSingleTop = true
                                }
                            },
                            onDismissActiveLessonLab = viewModel::clearActiveLessonLab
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
                }
            }
        }
    }
}
