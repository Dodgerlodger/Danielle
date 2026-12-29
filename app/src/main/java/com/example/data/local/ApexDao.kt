package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ApexDao {
    // Engine Builds
    @Query("SELECT * FROM engine_builds")
    fun observeEngineBuilds(): Flow<List<EngineBuildEntity>>

    @Query("SELECT * FROM engine_builds WHERE engineId = :engineId LIMIT 1")
    suspend fun getEngineBuild(engineId: String): EngineBuildEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEngineBuild(build: EngineBuildEntity)

    // Repair Step Progress
    @Query("SELECT * FROM repair_step_progress")
    fun observeRepairProgress(): Flow<List<RepairStepProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRepairStep(step: RepairStepProgressEntity)

    // Learning History
    @Query("SELECT * FROM learning_history ORDER BY createdAtMillis DESC")
    fun observeLearningHistory(): Flow<List<LearningHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEvent(event: LearningHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEvents(events: List<LearningHistoryEntity>)

    // Learning Paths
    @Query("SELECT * FROM learning_paths ORDER BY generatedAtMillis DESC LIMIT 1")
    fun observeLatestLearningPath(): Flow<LearningPathEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLearningPath(path: LearningPathEntity)

    // Sync Outbox
    @Query("SELECT * FROM sync_outbox ORDER BY createdAtMillis ASC")
    fun observeOutbox(): Flow<List<SyncOutboxEntity>>

    @Query("SELECT * FROM sync_outbox WHERE status != 'SYNCED' ORDER BY createdAtMillis ASC")
    suspend fun getPendingOutboxItems(): List<SyncOutboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueMutation(mutation: SyncOutboxEntity)

    @Query("UPDATE sync_outbox SET status = :status, retryCount = :retryCount WHERE mutationId = :mutationId")
    suspend fun updateOutboxStatus(mutationId: String, status: String, retryCount: Int)

    @Query("DELETE FROM sync_outbox WHERE status = 'SYNCED'")
    suspend fun clearSyncedOutbox()

    @Query("UPDATE learning_history SET syncStatus = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markHistorySynced(ids: List<String>)

    // Custom Engines & Preset Overrides
    @Query("SELECT * FROM custom_engines ORDER BY updatedAtMillis DESC")
    fun observeCustomEngines(): Flow<List<CustomEngineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomEngine(engine: CustomEngineEntity)

    @Query("DELETE FROM custom_engines WHERE engineId = :engineId")
    suspend fun deleteCustomEngine(engineId: String)
}
