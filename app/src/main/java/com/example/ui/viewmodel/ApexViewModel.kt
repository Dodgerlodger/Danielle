package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.EngineAndVehicleCatalog
import com.example.data.catalog.EnginePhysicsEvaluator
import com.example.data.local.EngineBuildEntity
import com.example.data.local.LearningHistoryEntity
import com.example.data.local.RepairStepProgressEntity
import com.example.data.local.SyncOutboxEntity
import com.example.data.model.ComponentGroup
import com.example.data.model.EnginePlatform
import com.example.data.model.GeneratedLearningPath
import com.example.data.model.LearnerMetricsSnapshot
import com.example.data.model.LearningMethod
import com.example.data.model.LearningPace
import com.example.data.model.SkillLevel
import com.example.data.model.Subsystem
import com.example.data.model.TeacherChatMessage
import com.example.data.model.UserPreferences
import com.example.data.repository.ApexRepository
import com.example.data.repository.SyncActionResult
import com.example.util.NotificationAndShareHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppDestination {
    BUILDER, TUTORIALS, TEACHER, DASHBOARD, SETTINGS
}

enum class BuilderSubScreen {
    LAB, EDIT_SPECS, MATERIALS_LAB
}

class ApexViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ApexRepository(application)

    val preferences: StateFlow<UserPreferences> = repository.preferences

    val allEngines: StateFlow<List<EnginePlatform>> = repository.allEngines.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EngineAndVehicleCatalog.engines
    )

    val isOnline: StateFlow<Boolean> = repository.isOnline.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.connectivityObserver.isCurrentlyOnline()
    )

    val engineBuilds: StateFlow<List<EngineBuildEntity>> = repository.engineBuilds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val repairProgress: StateFlow<List<RepairStepProgressEntity>> = repository.repairProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val learningHistory: StateFlow<List<LearningHistoryEntity>> = repository.learningHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val outboxItems: StateFlow<List<SyncOutboxEntity>> = repository.outboxItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val latestLearningPath: StateFlow<GeneratedLearningPath?> = repository.latestLearningPath.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val metrics: StateFlow<LearnerMetricsSnapshot> = combine(
        engineBuilds,
        repairProgress,
        learningHistory
    ) { builds, repairs, history ->
        computeMetrics(builds, repairs, history)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = computeMetrics(emptyList(), emptyList(), emptyList())
    )

    private val _selectedDestination = MutableStateFlow(AppDestination.BUILDER)
    val selectedDestination: StateFlow<AppDestination> = _selectedDestination.asStateFlow()

    private val _builderSubScreen = MutableStateFlow(BuilderSubScreen.LAB)
    val builderSubScreen: StateFlow<BuilderSubScreen> = _builderSubScreen.asStateFlow()

    private val _editingNewEngine = MutableStateFlow(false)
    val editingNewEngine: StateFlow<Boolean> = _editingNewEngine.asStateFlow()

    private val _selectedEngineId = MutableStateFlow(EngineAndVehicleCatalog.engines.first().id)
    val selectedEngineId: StateFlow<String> = _selectedEngineId.asStateFlow()

    private val _selectedTutorialId = MutableStateFlow<String?>(null)
    val selectedTutorialId: StateFlow<String?> = _selectedTutorialId.asStateFlow()

    private val _isEngineRunning = MutableStateFlow(true)
    val isEngineRunning: StateFlow<Boolean> = _isEngineRunning.asStateFlow()

    private val _currentRpm = MutableStateFlow(2200)
    val currentRpm: StateFlow<Int> = _currentRpm.asStateFlow()

    private val _isGeneratingPath = MutableStateFlow(false)
    val isGeneratingPath: StateFlow<Boolean> = _isGeneratingPath.asStateFlow()

    private val _isTeacherThinking = MutableStateFlow(false)
    val isTeacherThinking: StateFlow<Boolean> = _isTeacherThinking.asStateFlow()

    private val _syncBannerMessage = MutableStateFlow<String?>(null)
    val syncBannerMessage: StateFlow<String?> = _syncBannerMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _builderFeedbackMessage = MutableStateFlow<String?>(null)
    val builderFeedbackMessage: StateFlow<String?> = _builderFeedbackMessage.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            TeacherChatMessage(
                id = "welcome_sample",
                fromUser = false,
                text = "[Sample Response] Welcome to Apex Engine! Ask about spark plugs, torque sequences, timing chains, oil/coolant checks, or V6 vs V8 layouts — or generate a personalized learning path tailored to your pace.",
                isPlaceholderSample = true
            )
        )
    )
    val chatMessages: StateFlow<List<TeacherChatMessage>> = _chatMessages.asStateFlow()

    private val _quizIndex = MutableStateFlow(0)
    val quizIndex: StateFlow<Int> = _quizIndex.asStateFlow()

    private val _quizFeedback = MutableStateFlow<String?>(null)
    val quizFeedback: StateFlow<String?> = _quizFeedback.asStateFlow()

    fun activeEngine(): EnginePlatform {
        return allEngines.value.firstOrNull { it.id == _selectedEngineId.value }
            ?: allEngines.value.firstOrNull()
            ?: EngineAndVehicleCatalog.engines.first()
    }

    fun navigateTo(destination: AppDestination) {
        _selectedDestination.value = destination
        if (destination != AppDestination.TUTORIALS) {
            _selectedTutorialId.value = null
        }
        if (destination == AppDestination.BUILDER) {
            _builderSubScreen.value = BuilderSubScreen.LAB
        }
    }

    fun openCreateNewEngine() {
        _editingNewEngine.value = true
        _builderSubScreen.value = BuilderSubScreen.EDIT_SPECS
        _selectedDestination.value = AppDestination.BUILDER
    }

    fun openEditActiveEngine() {
        _editingNewEngine.value = false
        _builderSubScreen.value = BuilderSubScreen.EDIT_SPECS
        _selectedDestination.value = AppDestination.BUILDER
    }

    fun openMaterialsLab() {
        _builderSubScreen.value = BuilderSubScreen.MATERIALS_LAB
        _selectedDestination.value = AppDestination.BUILDER
    }

    fun closeBuilderSubScreen() {
        _builderSubScreen.value = BuilderSubScreen.LAB
        _editingNewEngine.value = false
    }

    fun selectEngine(engineId: String) {
        _selectedEngineId.value = engineId
        val engine = allEngines.value.firstOrNull { it.id == engineId } ?: EngineAndVehicleCatalog.engineById(engineId)
        val storedRpm = engineBuilds.value.firstOrNull { it.engineId == engineId }?.lastRpm
        _currentRpm.value = (storedRpm ?: 2200).coerceIn(700, engine.redlineRpm)
    }

    fun saveEngineSpec(engine: EnginePlatform) {
        viewModelScope.launch {
            repository.saveCustomEngine(engine)
            _selectedEngineId.value = engine.id
            _currentRpm.value = _currentRpm.value.coerceIn(700, engine.redlineRpm)
            _builderSubScreen.value = BuilderSubScreen.LAB
            _editingNewEngine.value = false
            _builderFeedbackMessage.value = if (engine.isCustom) {
                "Saved custom engine ${engine.code} offline."
            } else {
                "Updated ${engine.code} specs (Reset to Stock available)."
            }
        }
    }

    fun applyMaterialSwap(engine: EnginePlatform, group: ComponentGroup, materialId: String) {
        viewModelScope.launch {
            repository.updateEngineMaterial(engine, group, materialId)
            _builderFeedbackMessage.value = "Updated ${group.displayName} material on ${engine.code}."
        }
    }

    fun deleteOrResetEngine(engine: EnginePlatform) {
        viewModelScope.launch {
            repository.deleteOrResetEngine(engine.id, engine.isCustom)
            if (engine.isCustom) {
                _selectedEngineId.value = EngineAndVehicleCatalog.engines.first().id
                _builderFeedbackMessage.value = "Deleted custom build ${engine.code}."
            } else {
                _builderFeedbackMessage.value = "Restored ${engine.code} to factory specs."
            }
            _builderSubScreen.value = BuilderSubScreen.LAB
        }
    }

    fun clearBuilderFeedback() {
        _builderFeedbackMessage.value = null
    }

    fun openTutorial(tutorialId: String?) {
        _selectedTutorialId.value = tutorialId
        if (tutorialId != null) {
            _selectedDestination.value = AppDestination.TUTORIALS
        }
    }

    fun openEngineInBuilder(engineId: String) {
        selectEngine(engineId)
        _builderSubScreen.value = BuilderSubScreen.LAB
        _selectedDestination.value = AppDestination.BUILDER
    }

    fun toggleEngineRunning() {
        _isEngineRunning.value = !_isEngineRunning.value
    }

    fun setRpm(rpm: Int) {
        val engine = activeEngine()
        _currentRpm.value = rpm.coerceIn(700, engine.redlineRpm)
    }

    fun commitRpm() {
        val engine = activeEngine()
        val rpm = _currentRpm.value
        viewModelScope.launch { repository.updateEngineRpm(engine, rpm) }
    }

    fun toggleEnginePart(engine: EnginePlatform, partId: String) {
        viewModelScope.launch {
            val completedNow = repository.toggleEnginePart(engine, partId, _currentRpm.value)
            if (completedNow && preferences.value.notificationsEnabled) {
                NotificationAndShareHelper.postStudyNotification(
                    context = getApplication(),
                    title = "Engine Build Complete!",
                    message = "You fully assembled the ${engine.code} ${engine.name} (+120 XP). Ready to share your progress!"
                )
            }
        }
    }

    fun installNextPart(engine: EnginePlatform) {
        viewModelScope.launch {
            val completedNow = repository.installNextEnginePart(engine)
            if (completedNow && preferences.value.notificationsEnabled) {
                NotificationAndShareHelper.postStudyNotification(
                    context = getApplication(),
                    title = "Engine Build Complete!",
                    message = "You completed the ${engine.code} assembly sequence (+120 XP)."
                )
            }
        }
    }

    fun resetEngine(engine: EnginePlatform) {
        viewModelScope.launch { repository.resetEngineBuild(engine) }
    }

    fun toggleRepairStep(tutorialId: String, stepNumber: Int, checked: Boolean) {
        viewModelScope.launch { repository.setRepairStepCompleted(tutorialId, stepNumber, checked) }
    }

    fun answerQuiz(selectedOptionIndex: Int) {
        val questions = EngineAndVehicleCatalog.quizQuestions
        val q = questions[_quizIndex.value % questions.size]
        val isCorrect = selectedOptionIndex == q.correctIndex
        _quizFeedback.value = if (isCorrect) {
            "Correct! (+35 XP) ${q.explanation}"
        } else {
            "Not quite (+10 XP). ${q.explanation}"
        }
        viewModelScope.launch {
            repository.recordQuizAnswer(q.subsystem, isCorrect, q.question)
        }
    }

    fun nextQuizQuestion() {
        _quizIndex.value = (_quizIndex.value + 1) % EngineAndVehicleCatalog.quizQuestions.size
        _quizFeedback.value = null
    }

    fun generateLearningPath() {
        if (_isGeneratingPath.value) return
        viewModelScope.launch {
            _isGeneratingPath.value = true
            try {
                repository.generateAndSaveLearningPath(metrics.value)
            } finally {
                _isGeneratingPath.value = false
            }
        }
    }

    fun sendTeacherQuestion(questionText: String) {
        val trimmed = questionText.trim()
        if (trimmed.isEmpty() || _isTeacherThinking.value) return
        _chatMessages.value = _chatMessages.value + TeacherChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = trimmed
        )
        viewModelScope.launch {
            _isTeacherThinking.value = true
            try {
                val reply = repository.askAiTeacher(trimmed, metrics.value)
                _chatMessages.value = _chatMessages.value + reply
            } finally {
                _isTeacherThinking.value = false
            }
        }
    }

    fun triggerSyncNow() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            _syncBannerMessage.value = null
            try {
                val result = repository.triggerCloudSync()
                _syncBannerMessage.value = when (result) {
                    is SyncActionResult.Success -> result.message
                    is SyncActionResult.PendingLocal -> result.message
                    is SyncActionResult.Error -> result.message
                }
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        repository.preferencesManager.update { it.copy(darkMode = enabled) }
    }

    fun updateAccent(accentName: String) {
        repository.preferencesManager.update { it.copy(accentName = accentName) }
    }

    fun updateScale(scaleName: String) {
        repository.preferencesManager.update { it.copy(scaleName = scaleName) }
    }

    fun updateNotifications(enabled: Boolean) {
        repository.preferencesManager.update { it.copy(notificationsEnabled = enabled) }
    }

    fun updateSyncUrl(url: String) {
        repository.preferencesManager.update { it.copy(customSyncBaseUrl = url) }
    }

    fun updateLearnerName(name: String) {
        repository.preferencesManager.update { it.copy(learnerName = name) }
    }

    fun updateSkillLevel(level: SkillLevel) {
        repository.preferencesManager.update { it.copy(skillLevel = level) }
    }

    fun updatePace(pace: LearningPace) {
        repository.preferencesManager.update { it.copy(pace = pace) }
    }

    fun updateMethod(method: LearningMethod) {
        repository.preferencesManager.update { it.copy(method = method) }
    }

    fun buildShareSummary(engine: EnginePlatform? = null): String {
        val m = metrics.value
        val activeEngine = engine ?: activeEngine()
        val dyno = EnginePhysicsEvaluator.evaluate(activeEngine)
        val installedCount = engineBuilds.value
            .firstOrNull { it.engineId == activeEngine.id }
            ?.installedPartIdsCsv
            ?.split(",")
            ?.count { it.isNotBlank() } ?: 0
        val mats = EnginePhysicsEvaluator.resolveMaterials(activeEngine)
            .entries.joinToString(", ") { "${it.key.shortLabel}: ${it.value.name}" }
        return "Apex Engine Progress — Level ${m.level} (${m.totalXp} XP)\n" +
            "Build: ${activeEngine.code} ${activeEngine.name} (${String.format("%.1f", dyno.displacementLiters)}L ${activeEngine.layout.label})\n" +
            "Est. Dyno: ${dyno.peakHorsepower} HP @ ${dyno.peakHpRpm} | ${dyno.peakTorqueLbFt} lb-ft @ ${dyno.peakTorqueRpm}\n" +
            "Assembly: $installedCount/${activeEngine.parts.size} parts | Est. Weight: ${dyno.estimatedEngineWeightKg.toInt()} kg\n" +
            "Metals: $mats"
    }

    private fun computeMetrics(
        builds: List<EngineBuildEntity>,
        repairs: List<RepairStepProgressEntity>,
        history: List<LearningHistoryEntity>
    ): LearnerMetricsSnapshot {
        val xpFromHistory = history.sumOf { it.scoreDeltaXp }
        val assembledParts = builds.sumOf { build ->
            build.installedPartIdsCsv.split(",").count { it.isNotBlank() }
        }
        val completedEngines = builds.count { it.isCompleted }
        val completedSteps = repairs.count { it.isCompleted }
        val completedTutorials = EngineAndVehicleCatalog.tutorials.count { tutorial ->
            val doneForTutorial = repairs.count { it.tutorialId == tutorial.id && it.isCompleted }
            doneForTutorial >= tutorial.steps.size
        }

        val quizEvents = history.filter { it.eventType == "QUIZ_ANSWER" }
        val quizCorrect = quizEvents.count { (it.accuracyPercent ?: 0) >= 100 }

        val masteryMap = Subsystem.entries.associateWith { subsystem ->
            val subEvents = history.filter { it.subsystem == subsystem.name }
            val subXp = subEvents.sumOf { it.scoreDeltaXp }
            (subXp / 150f).coerceIn(0.08f, 1.0f)
        }

        val weakest = masteryMap.minByOrNull { it.value }?.key ?: Subsystem.IGNITION
        val activeDays = history.map { it.createdAtMillis / 86_400_000L }.distinct().size.coerceAtLeast(if (history.isEmpty()) 0 else 1)

        return LearnerMetricsSnapshot(
            totalXp = xpFromHistory,
            level = (xpFromHistory / 250) + 1,
            assembledPartsCount = assembledParts,
            completedEnginesCount = completedEngines,
            completedRepairStepsCount = completedSteps,
            completedTutorialsCount = completedTutorials,
            quizAttempts = quizEvents.size,
            quizCorrect = quizCorrect,
            streakDays = activeDays,
            subsystemMastery = masteryMap,
            weakestSubsystem = weakest
        )
    }
}
