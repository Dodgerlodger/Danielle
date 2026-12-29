package com.example.data.model

enum class EngineLayout(val label: String, val cylinders: Int, val defaultFiringOrder: String) {
    INLINE_4("Inline-4", 4, "1-3-4-2"),
    INLINE_5("Inline-5", 5, "1-2-4-5-3"),
    INLINE_6("Inline-6", 6, "1-5-3-6-2-4"),
    V6("60° V6", 6, "1-2-3-4-5-6"),
    V8("90° V8", 8, "1-5-4-8-6-3-7-2"),
    V10("90° V10", 10, "1-10-9-4-3-6-5-8-7-2"),
    BOXER_4("Flat-4 Boxer", 4, "1-3-2-4"),
    BOXER_6("Flat-6 Boxer", 6, "1-6-2-4-3-5")
}

enum class InductionType(val label: String) {
    NA("Naturally Aspirated"),
    TURBO("Turbocharged"),
    SUPERCHARGED("Supercharged")
}

enum class FuelType(val label: String, val octane: Int, val knockResistanceBoost: Float, val powerFactor: Float) {
    OCT_87("87 Regular", 87, 0f, 0.96f),
    OCT_91("91 Premium", 91, 4f, 1.00f),
    OCT_93("93 Super", 93, 6f, 1.03f),
    E85("E85 Flex", 105, 14f, 1.11f)
}

enum class ComponentGroup(val displayName: String, val shortLabel: String) {
    BLOCK("Engine Block", "Block"),
    CRANKSHAFT("Crankshaft", "Crank"),
    PISTONS("Pistons", "Pistons"),
    RODS("Connecting Rods", "Rods"),
    HEAD("Cylinder Head", "Head"),
    VALVES("Valves", "Valves")
}

enum class CostTier(val label: String, val level: Int) {
    BUDGET("$", 1),
    STREET("$$", 2),
    PERFORMANCE("$$$", 3),
    RACE("$$$$", 4)
}

enum class WarningSeverity(val label: String) {
    SAFE("Safe"),
    CAUTION("Caution"),
    CRITICAL("Critical")
}

data class MaterialSpec(
    val id: String,
    val name: String,
    val componentGroup: ComponentGroup,
    val weightDeltaKg: Float,
    val maxBoostPsi: Int,
    val maxSafeRpm: Int,
    val maxTempC: Int,
    val maxTorqueLbFt: Int,
    val costTier: CostTier,
    val thermalExpansionLabel: String,
    val dailyReliabilityNote: String,
    val tradeOffSummary: String,
    val hpBonusFactor: Float = 1.0f,
    val spoolNote: String = ""
)

data class MaterialComparisonResult(
    val componentGroup: ComponentGroup,
    val current: MaterialSpec,
    val candidate: MaterialSpec,
    val weightDeltaKg: Float,
    val boostDeltaPsi: Int,
    val rpmDelta: Int,
    val tempDeltaC: Int,
    val torqueLimitDeltaLbFt: Int,
    val costDeltaLevel: Int,
    val impactBullets: List<String>
)

data class DynoPoint(
    val rpm: Int,
    val horsepower: Float,
    val torqueLbFt: Float
)

data class CompatibilityWarning(
    val id: String,
    val title: String,
    val detail: String,
    val severity: WarningSeverity,
    val componentGroup: ComponentGroup? = null
)

data class DynoReport(
    val points: List<DynoPoint>,
    val peakHorsepower: Int,
    val peakHpRpm: Int,
    val peakTorqueLbFt: Int,
    val peakTorqueRpm: Int,
    val displacementLiters: Float,
    val meanPistonSpeedMs: Float,
    val estimatedEngineWeightKg: Float,
    val effectiveCompressionRatio: Float,
    val warnings: List<CompatibilityWarning>
)

enum class StorageTier(val label: String, val sizeLabel: String, val description: String) {
    LITE("Lite Local", "12 MB", "Fast offline schematics for compact devices"),
    STANDARD("Standard", "48 MB", "Full cutaway specs, torque maps & quizzes"),
    CLOUD_CAD("Cloud Telemetry", "185 MB", "Extended multi-angle CAD logs synced on Wi-Fi")
}

enum class Subsystem(val displayName: String) {
    BOTTOM_END("Bottom End"),
    VALVETRAIN("Valvetrain"),
    IGNITION("Ignition"),
    FUEL_AIR("Fuel & Air"),
    COOLING("Cooling & Oil")
}

enum class SkillLevel(val displayName: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class LearningPace(val displayName: String, val dailyMinutes: Int) {
    RELAXED("Relaxed · 10 min/day", 10),
    STANDARD("Standard · 25 min/day", 25),
    ACCELERATED("Accelerated · 45 min/day", 45)
}

enum class LearningMethod(val displayName: String, val tagline: String) {
    VISUAL("Visual Cutaway", "Diagrams, airflow cues & color-coded cycles"),
    HANDS_ON("Hands-On Builder", "Step-by-step torque & assembly drills"),
    THEORY_FIRST("Theory First", "Thermodynamics, specs & diagnostic logic")
}

enum class SyncState(val label: String) {
    PENDING_UPLOAD("Pending"),
    SYNCED("Synced"),
    FAILED("Retry")
}

data class EnginePartSpec(
    val id: String,
    val name: String,
    val subsystem: Subsystem,
    val orderIndex: Int,
    val material: String,
    val torqueSpec: String,
    val roleSummary: String,
    val failureSymptom: String
)

data class EnginePlatform(
    val id: String,
    val code: String,
    val name: String,
    val vehicleFitment: String,
    val layout: EngineLayout,
    val displacementLiters: Float,
    val compressionRatio: String,
    val horsepower: Int,
    val redlineRpm: Int,
    val firingOrder: String,
    val storageTier: StorageTier,
    val parts: List<EnginePartSpec>,
    val isCustom: Boolean = false,
    val isModifiedFromStock: Boolean = false,
    val boreMm: Float = 86.0f,
    val strokeMm: Float = 86.0f,
    val compressionValue: Float = 10.5f,
    val inductionType: InductionType = InductionType.NA,
    val boostPsi: Float = 0f,
    val fuelType: FuelType = FuelType.OCT_91,
    val materialIds: Map<ComponentGroup, String> = emptyMap(),
    val factoryYears: String = "",
    val factoryFitments: List<String> = emptyList(),
    val howItsMade: String = "",
    val knownProblems: List<String> = emptyList()
)

data class RepairStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val torqueSpec: String?,
    val safetyNote: String? = null
)

data class VehicleRepairTutorial(
    val id: String,
    val make: String,
    val model: String,
    val years: String,
    val engineCode: String,
    val title: String,
    val subsystem: Subsystem,
    val difficulty: SkillLevel,
    val estimatedMinutes: Int,
    val tools: List<String>,
    val overview: String,
    val steps: List<RepairStep>
)

data class LearningPathStep(
    val id: String,
    val title: String,
    val subtitle: String,
    val subsystem: Subsystem,
    val estimatedMinutes: Int,
    val teachingTip: String,
    val relatedTutorialId: String? = null,
    val relatedEngineId: String? = null,
    val isCompleted: Boolean = false
)

data class GeneratedLearningPath(
    val pathId: String,
    val title: String,
    val rationale: String,
    val skillLevel: SkillLevel,
    val pace: LearningPace,
    val method: LearningMethod,
    val steps: List<LearningPathStep>,
    val isPlaceholderSample: Boolean = true,
    val generatedAtMillis: Long = System.currentTimeMillis()
)

data class TeacherChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isPlaceholderSample: Boolean = false
)

data class LearnerMetricsSnapshot(
    val totalXp: Int,
    val level: Int,
    val assembledPartsCount: Int,
    val completedEnginesCount: Int,
    val completedRepairStepsCount: Int,
    val completedTutorialsCount: Int,
    val quizAttempts: Int,
    val quizCorrect: Int,
    val streakDays: Int,
    val subsystemMastery: Map<Subsystem, Float>,
    val weakestSubsystem: Subsystem
)

data class UserPreferences(
    val darkMode: Boolean = true,
    val accentName: String = "AMBER",
    val scaleName: String = "STANDARD",
    val notificationsEnabled: Boolean = true,
    val customSyncBaseUrl: String = "",
    val learnerName: String = "Alex Rivera",
    val skillLevel: SkillLevel = SkillLevel.BEGINNER,
    val pace: LearningPace = LearningPace.STANDARD,
    val method: LearningMethod = LearningMethod.HANDS_ON
)

data class QuickQuizQuestion(
    val id: String,
    val subsystem: Subsystem,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
