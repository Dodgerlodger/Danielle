package com.example.data.ai

import com.example.data.catalog.EngineAndVehicleCatalog
import com.example.data.model.GeneratedLearningPath
import com.example.data.model.LearnerMetricsSnapshot
import com.example.data.model.LearningMethod
import com.example.data.model.LearningPace
import com.example.data.model.LearningPathStep
import com.example.data.model.SkillLevel
import com.example.data.model.Subsystem
import com.example.data.model.TeacherChatMessage
import kotlinx.coroutines.delay
import java.util.UUID

interface AiTeacherRepository {
    val isLiveCloudAiConnected: Boolean
    suspend fun generatePersonalizedPath(
        metrics: LearnerMetricsSnapshot,
        skillLevel: SkillLevel,
        pace: LearningPace,
        method: LearningMethod
    ): GeneratedLearningPath

    suspend fun askTeacher(
        question: String,
        metrics: LearnerMetricsSnapshot,
        skillLevel: SkillLevel,
        method: LearningMethod
    ): TeacherChatMessage
}

/**
 * Offline placeholder implementation used because Firebase AI Logic setup was declined.
 * All responses are clearly flagged as sample guidance until live Firebase AI Logic is enabled.
 */
class LocalPlaceholderAiTeacherRepository : AiTeacherRepository {
    override val isLiveCloudAiConnected: Boolean = false

    override suspend fun generatePersonalizedPath(
        metrics: LearnerMetricsSnapshot,
        skillLevel: SkillLevel,
        pace: LearningPace,
        method: LearningMethod
    ): GeneratedLearningPath {
        delay(450) // brief transition for smooth loading state
        val weak = metrics.weakestSubsystem
        val matchingTutorial = EngineAndVehicleCatalog.tutorials.firstOrNull { it.subsystem == weak }
            ?: EngineAndVehicleCatalog.tutorials.first()
        val secondaryTutorial = EngineAndVehicleCatalog.tutorials.firstOrNull { it.id != matchingTutorial.id }
            ?: EngineAndVehicleCatalog.tutorials.last()

        val methodHint = when (method) {
            LearningMethod.VISUAL -> "Start with the animated cutaway view and watch valve timing before wrenching."
            LearningMethod.HANDS_ON -> "Focus on completing each torque sequence directly inside the interactive builder."
            LearningMethod.THEORY_FIRST -> "Review compression ratio, firing order, and failure symptoms prior to assembly."
        }

        val steps = listOf(
            LearningPathStep(
                id = "step_weak_focus_${weak.name}",
                title = "Strengthen ${weak.displayName} Basics",
                subtitle = "${skillLevel.displayName} drill · ${weak.displayName}",
                subsystem = weak,
                estimatedMinutes = pace.dailyMinutes.coerceAtMost(15),
                teachingTip = "[Sample Tip] $methodHint",
                relatedEngineId = if (skillLevel == SkillLevel.BEGINNER) "k20_i4" else "2gr_v6"
            ),
            LearningPathStep(
                id = "step_tutorial_${matchingTutorial.id}",
                title = "${matchingTutorial.make} ${matchingTutorial.model}: ${matchingTutorial.title}",
                subtitle = "${matchingTutorial.engineCode} · ${matchingTutorial.estimatedMinutes} min",
                subsystem = matchingTutorial.subsystem,
                estimatedMinutes = matchingTutorial.estimatedMinutes,
                teachingTip = "[Sample Tip] Verify tool list first and respect cold-engine torque specs.",
                relatedTutorialId = matchingTutorial.id
            ),
            LearningPathStep(
                id = "step_engine_cycle",
                title = "Run 4-Stroke Timing Inspection",
                subtitle = "Observe Intake → Compression → Power → Exhaust",
                subsystem = Subsystem.VALVETRAIN,
                estimatedMinutes = 12,
                teachingTip = "[Sample Tip] Notice the 2:1 crankshaft-to-camshaft rotation ratio as you adjust RPM.",
                relatedEngineId = when (skillLevel) {
                    SkillLevel.BEGINNER -> "k20_i4"
                    SkillLevel.INTERMEDIATE -> "fa20_boxer"
                    SkillLevel.ADVANCED -> "coyote_v8"
                }
            ),
            LearningPathStep(
                id = "step_secondary_${secondaryTutorial.id}",
                title = "Cross-Platform Check: ${secondaryTutorial.make} ${secondaryTutorial.model}",
                subtitle = "${secondaryTutorial.engineCode} · ${secondaryTutorial.difficulty.displayName}",
                subsystem = secondaryTutorial.subsystem,
                estimatedMinutes = secondaryTutorial.estimatedMinutes,
                teachingTip = "[Sample Tip] Compare how ${secondaryTutorial.engineCode} packaging changes repair access.",
                relatedTutorialId = secondaryTutorial.id
            )
        )

        return GeneratedLearningPath(
            pathId = "sample_${UUID.randomUUID()}",
            title = "[Sample] ${skillLevel.displayName} ${weak.displayName} Mastery Track",
            rationale = "[Sample Evaluation] Based on your offline progress (${metrics.completedEnginesCount} engines, ${metrics.completedTutorialsCount} tutorials, weakest area: ${weak.displayName}), this path prioritizes ${method.displayName} drills at a ${pace.displayName} rhythm. Enable Firebase setup for live Gemini evaluations.",
            skillLevel = skillLevel,
            pace = pace,
            method = method,
            steps = steps,
            isPlaceholderSample = true
        )
    }

    override suspend fun askTeacher(
        question: String,
        metrics: LearnerMetricsSnapshot,
        skillLevel: SkillLevel,
        method: LearningMethod
    ): TeacherChatMessage {
        delay(350)
        val q = question.lowercase()
        val answerBody = when {
            "spark" in q || "misfire" in q || "ignition" in q ->
                "A misfire usually starts with fuel, air, or spark. On aluminum heads like the Civic K20C2, inspect ignition coils for carbon tracking, torque new iridium plugs on a cold engine (18 Nm), and check gap clearance. (Suggested next area: ${metrics.weakestSubsystem.displayName}.)"
            "torque" in q || "bolt" in q || "tight" in q ->
                "Always follow the manufacturer's cross-pattern or center-out torque sequence—especially for cylinder heads and valve covers—so gaskets compress evenly and aluminum threads never strip."
            "oil" in q || "coolant" in q || "overheat" in q ->
                "Milky oil signals coolant mixing past a head gasket or oil cooler. Low oil pressure starves hydraulic timing tensioners and main bearings, so check oil grade and sump level first."
            "timing" in q || "cam" in q || "chain" in q || "belt" in q ->
                "In a 4-stroke gas engine, the crankshaft turns twice for every one camshaft turn (2:1). If timing slips even one tooth, cold starts rattle and valves can contact pistons on interference engines."
            "v6" in q || "v8" in q || "boxer" in q || "inline" in q ->
                "Inline-4s prioritize simplicity and compact front access; V6/V8 layouts pack more displacement into shorter length at the cost of tighter dual-bank service; Boxer engines lower the center of gravity with horizontally opposed cylinders."
            else ->
                "Here is a ${skillLevel.displayName} ${method.displayName} tip: break engine diagnosis into the 4-stroke essentials — Intake (air/fuel), Compression (sealed rings & valves), Power (timed spark BTDC), and Exhaust. Check your weakest tracked subsystem (${metrics.weakestSubsystem.displayName}) in the Builder or Tutorials tab."
        }

        return TeacherChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = false,
            text = "[Sample Response] $answerBody",
            isPlaceholderSample = true
        )
    }
}
