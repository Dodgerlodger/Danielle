package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.BuilderScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EngineEditorScreen
import com.example.ui.screens.MaterialsLabScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TeacherScreen
import com.example.ui.screens.TutorialsScreen
import com.example.ui.theme.ApexEngineTheme
import com.example.ui.theme.LetteringAccent
import com.example.ui.theme.LetteringScale
import com.example.ui.viewmodel.ApexViewModel
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.BuilderSubScreen
import com.example.util.NotificationAndShareHelper

private data class NavTab(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navTabs = listOf(
    NavTab(AppDestination.BUILDER, R.string.nav_builder, Icons.Filled.Build, Icons.Outlined.Build, "nav_builder"),
    NavTab(AppDestination.TUTORIALS, R.string.nav_tutorials, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_tutorials"),
    NavTab(AppDestination.TEACHER, R.string.nav_teacher, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_teacher"),
    NavTab(AppDestination.DASHBOARD, R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavTab(AppDestination.SETTINGS, R.string.nav_settings, Icons.Filled.Tune, Icons.Outlined.Tune, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationAndShareHelper.ensureChannel(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: ApexViewModel = viewModel()
            ApexEngineApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun ApexEngineApp(viewModel: ApexViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val destination by viewModel.selectedDestination.collectAsStateWithLifecycle()
    val builderSubScreen by viewModel.builderSubScreen.collectAsStateWithLifecycle()
    val editingNewEngine by viewModel.editingNewEngine.collectAsStateWithLifecycle()
    val allEngines by viewModel.allEngines.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val engineBuilds by viewModel.engineBuilds.collectAsStateWithLifecycle()
    val repairProgress by viewModel.repairProgress.collectAsStateWithLifecycle()
    val learningHistory by viewModel.learningHistory.collectAsStateWithLifecycle()
    val outboxItems by viewModel.outboxItems.collectAsStateWithLifecycle()
    val latestPath by viewModel.latestLearningPath.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val selectedEngineId by viewModel.selectedEngineId.collectAsStateWithLifecycle()
    val selectedTutorialId by viewModel.selectedTutorialId.collectAsStateWithLifecycle()
    val isEngineRunning by viewModel.isEngineRunning.collectAsStateWithLifecycle()
    val currentRpm by viewModel.currentRpm.collectAsStateWithLifecycle()
    val isGeneratingPath by viewModel.isGeneratingPath.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isTeacherThinking by viewModel.isTeacherThinking.collectAsStateWithLifecycle()
    val quizIndex by viewModel.quizIndex.collectAsStateWithLifecycle()
    val quizFeedback by viewModel.quizFeedback.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncBanner by viewModel.syncBannerMessage.collectAsStateWithLifecycle()
    val builderFeedback by viewModel.builderFeedbackMessage.collectAsStateWithLifecycle()

    val accent = LetteringAccent.entries.firstOrNull { it.name == prefs.accentName } ?: LetteringAccent.AMBER
    val scale = LetteringScale.entries.firstOrNull { it.name == prefs.scaleName } ?: LetteringScale.STANDARD
    val pendingSyncCount = outboxItems.count { it.status != "SYNCED" }
    val activeEngine = allEngines.firstOrNull { it.id == selectedEngineId } ?: allEngines.first()

    ApexEngineTheme(
        darkTheme = prefs.darkMode,
        accent = accent,
        letteringScale = scale
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            navTabs.forEach { tab ->
                                val selected = destination == tab.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(tab.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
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
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            navTabs.forEach { tab ->
                                val selected = destination == tab.destination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(tab.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        ) {
                            when (destination) {
                                AppDestination.BUILDER -> when (builderSubScreen) {
                                    BuilderSubScreen.LAB -> BuilderScreen(
                                        engines = allEngines,
                                        selectedEngineId = selectedEngineId,
                                        engineBuilds = engineBuilds,
                                        isOnline = isOnline,
                                        pendingSyncCount = pendingSyncCount,
                                        isEngineRunning = isEngineRunning,
                                        currentRpm = currentRpm,
                                        feedbackMessage = builderFeedback,
                                        onDismissFeedback = viewModel::clearBuilderFeedback,
                                        onSelectEngine = viewModel::selectEngine,
                                        onCreateNewEngine = viewModel::openCreateNewEngine,
                                        onEditActiveEngine = viewModel::openEditActiveEngine,
                                        onOpenMaterialsLab = viewModel::openMaterialsLab,
                                        onToggleRunning = viewModel::toggleEngineRunning,
                                        onRpmChange = viewModel::setRpm,
                                        onRpmCommit = viewModel::commitRpm,
                                        onTogglePart = viewModel::toggleEnginePart,
                                        onInstallNext = viewModel::installNextPart,
                                        onResetEngine = viewModel::resetEngine,
                                        buildShareSummary = viewModel::buildShareSummary
                                    )

                                    BuilderSubScreen.EDIT_SPECS -> EngineEditorScreen(
                                        isCreatingNew = editingNewEngine,
                                        sourceEngine = activeEngine,
                                        onBack = viewModel::closeBuilderSubScreen,
                                        onSave = viewModel::saveEngineSpec,
                                        onDeleteOrReset = viewModel::deleteOrResetEngine,
                                        onOpenMaterialsLab = viewModel::openMaterialsLab
                                    )

                                    BuilderSubScreen.MATERIALS_LAB -> MaterialsLabScreen(
                                        engine = activeEngine,
                                        onBack = viewModel::closeBuilderSubScreen,
                                        onApplyMaterial = viewModel::applyMaterialSwap
                                    )
                                }

                                AppDestination.TUTORIALS -> TutorialsScreen(
                                    selectedTutorialId = selectedTutorialId,
                                    repairProgress = repairProgress,
                                    onSelectTutorial = viewModel::openTutorial,
                                    onToggleStep = viewModel::toggleRepairStep
                                )

                                AppDestination.TEACHER -> TeacherScreen(
                                    preferences = prefs,
                                    metrics = metrics,
                                    learningPath = latestPath,
                                    isGeneratingPath = isGeneratingPath,
                                    chatMessages = chatMessages,
                                    isTeacherThinking = isTeacherThinking,
                                    quizIndex = quizIndex,
                                    quizFeedback = quizFeedback,
                                    onSkillLevelChange = viewModel::updateSkillLevel,
                                    onPaceChange = viewModel::updatePace,
                                    onMethodChange = viewModel::updateMethod,
                                    onGeneratePath = viewModel::generateLearningPath,
                                    onSendQuestion = viewModel::sendTeacherQuestion,
                                    onAnswerQuiz = viewModel::answerQuiz,
                                    onNextQuiz = viewModel::nextQuizQuestion,
                                    onOpenTutorial = viewModel::openTutorial,
                                    onOpenEngine = viewModel::openEngineInBuilder
                                )

                                AppDestination.DASHBOARD -> DashboardScreen(
                                    learnerName = prefs.learnerName,
                                    metrics = metrics,
                                    history = learningHistory,
                                    outboxItems = outboxItems,
                                    isOnline = isOnline,
                                    isSyncing = isSyncing,
                                    syncBannerMessage = syncBanner,
                                    customSyncUrl = prefs.customSyncBaseUrl,
                                    onSyncNow = viewModel::triggerSyncNow,
                                    shareSummaryText = viewModel.buildShareSummary()
                                )

                                AppDestination.SETTINGS -> SettingsScreen(
                                    preferences = prefs,
                                    shareSummaryText = viewModel.buildShareSummary(),
                                    onDarkModeChange = viewModel::updateDarkMode,
                                    onAccentChange = viewModel::updateAccent,
                                    onScaleChange = viewModel::updateScale,
                                    onNotificationsChange = viewModel::updateNotifications,
                                    onSyncUrlChange = viewModel::updateSyncUrl,
                                    onLearnerNameChange = viewModel::updateLearnerName
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
