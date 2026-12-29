package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "engine_builds")
data class EngineBuildEntity(
    @PrimaryKey val engineId: String,
    val installedPartIdsCsv: String,
    val customLabel: String,
    val lastRpm: Int,
    val isCompleted: Boolean,
    val updatedAtMillis: Long,
    val syncStatus: String
)

@Entity(tableName = "repair_step_progress")
data class RepairStepProgressEntity(
    @PrimaryKey val key: String, // "{tutorialId}:{stepNumber}"
    val tutorialId: String,
    val stepNumber: Int,
    val isCompleted: Boolean,
    val updatedAtMillis: Long,
    val syncStatus: String
)

@Entity(tableName = "learning_history")
data class LearningHistoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val eventType: String, // PART_INSTALLED, TUTORIAL_STEP, QUIZ_ANSWER, ENGINE_COMPLETE, AI_PATH
    val subsystem: String,
    val title: String,
    val scoreDeltaXp: Int,
    val accuracyPercent: Int?,
    val createdAtMillis: Long,
    val syncStatus: String
)

@Entity(tableName = "learning_paths")
data class LearningPathEntity(
    @PrimaryKey val pathId: String,
    val title: String,
    val rationale: String,
    val skillLevel: String,
    val pace: String,
    val method: String,
    val stepsJson: String,
    val isPlaceholderSample: Boolean,
    val generatedAtMillis: Long,
    val syncStatus: String
)

@Entity(tableName = "sync_outbox")
data class SyncOutboxEntity(
    @PrimaryKey val mutationId: String,
    val entityType: String,
    val entityId: String,
    val payloadJson: String,
    val createdAtMillis: Long,
    val retryCount: Int = 0,
    val status: String = "PENDING_UPLOAD"
)

@Entity(tableName = "custom_engines")
data class CustomEngineEntity(
    @PrimaryKey val engineId: String,
    val isCustom: Boolean,
    val code: String,
    val name: String,
    val vehicleFitment: String,
    val layoutName: String,
    val boreMm: Float,
    val strokeMm: Float,
    val compressionValue: Float,
    val redlineRpm: Int,
    val firingOrder: String,
    val inductionName: String,
    val boostPsi: Float,
    val fuelName: String,
    val storageTierName: String,
    val materialsJson: String,
    val partsJson: String,
    val updatedAtMillis: Long,
    val syncStatus: String = "PENDING_UPLOAD"
)
