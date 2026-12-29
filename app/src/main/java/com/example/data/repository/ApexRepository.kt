package com.example.data.repository

import android.content.Context
import android.os.Build
import com.example.data.ai.AiTeacherRepository
import com.example.data.ai.LocalPlaceholderAiTeacherRepository
import com.example.data.catalog.EngineAndVehicleCatalog
import com.example.data.catalog.EnginePhysicsEvaluator
import com.example.data.catalog.MaterialsCatalog
import com.example.data.local.ApexDatabase
import com.example.data.local.CustomEngineEntity
import com.example.data.local.EngineBuildEntity
import com.example.data.local.LearningHistoryEntity
import com.example.data.local.LearningPathEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.RepairStepProgressEntity
import com.example.data.local.SyncOutboxEntity
import com.example.data.model.ComponentGroup
import com.example.data.model.EngineLayout
import com.example.data.model.EnginePartSpec
import com.example.data.model.EnginePlatform
import com.example.data.model.FuelType
import com.example.data.model.GeneratedLearningPath
import com.example.data.model.InductionType
import com.example.data.model.LearnerMetricsSnapshot
import com.example.data.model.LearningMethod
import com.example.data.model.LearningPace
import com.example.data.model.LearningPathStep
import com.example.data.model.SkillLevel
import com.example.data.model.StorageTier
import com.example.data.model.Subsystem
import com.example.data.model.TeacherChatMessage
import com.example.data.model.UserPreferences
import com.example.data.network.ConnectivityObserver
import com.example.data.network.RetrofitSyncFactory
import com.example.data.network.SyncBatchRequestDto
import com.example.data.network.SyncMutationDto
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface SyncActionResult {
    data class Success(val syncedCount: Int, val pulledCount: Int, val message: String) : SyncActionResult
    data class PendingLocal(val message: String) : SyncActionResult
    data class Error(val message: String) : SyncActionResult
}

class ApexRepository(context: Context) {
    private val db = ApexDatabase.getInstance(context)
    private val dao = db.apexDao()
    val preferencesManager = PreferencesManager(context)
    val connectivityObserver = ConnectivityObserver(context)
    val aiTeacherRepository: AiTeacherRepository = LocalPlaceholderAiTeacherRepository()

    private val stepsListAdapter = RetrofitSyncFactory.moshi.adapter<List<LearningPathStep>>(
        Types.newParameterizedType(List::class.java, LearningPathStep::class.java)
    )
    private val partsListAdapter = RetrofitSyncFactory.moshi.adapter<List<EnginePartSpec>>(
        Types.newParameterizedType(List::class.java, EnginePartSpec::class.java)
    )
    private val materialMapAdapter = RetrofitSyncFactory.moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    )

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferences
    val isOnline: Flow<Boolean> = connectivityObserver.isOnline
    val engineBuilds: Flow<List<EngineBuildEntity>> = dao.observeEngineBuilds()
    val repairProgress: Flow<List<RepairStepProgressEntity>> = dao.observeRepairProgress()
    val learningHistory: Flow<List<LearningHistoryEntity>> = dao.observeLearningHistory()
    val outboxItems: Flow<List<SyncOutboxEntity>> = dao.observeOutbox()

    val allEngines: Flow<List<EnginePlatform>> = dao.observeCustomEngines().map { entities ->
        val presetIds = EngineAndVehicleCatalog.engines.map { it.id }.toSet()
        val overridesById = entities.filter { !it.isCustom }.associateBy { it.engineId }
        val customEngines = entities.filter { it.isCustom && it.engineId !in presetIds }.map { entityToPlatform(it, isModifiedFromStock = false) }

        val mergedPresets = EngineAndVehicleCatalog.engines.map { stock ->
            val override = overridesById[stock.id]
            if (override != null) {
                entityToPlatform(override, isModifiedFromStock = true)
            } else {
                stock
            }
        }
        mergedPresets + customEngines
    }

    val latestLearningPath: Flow<GeneratedLearningPath?> = dao.observeLatestLearningPath().map { entity ->
        entity?.let {
            val decodedSteps = runCatching { stepsListAdapter.fromJson(it.stepsJson) }.getOrNull().orEmpty()
            GeneratedLearningPath(
                pathId = it.pathId,
                title = it.title,
                rationale = it.rationale,
                skillLevel = SkillLevel.entries.firstOrNull { s -> s.name == it.skillLevel } ?: SkillLevel.BEGINNER,
                pace = LearningPace.entries.firstOrNull { p -> p.name == it.pace } ?: LearningPace.STANDARD,
                method = LearningMethod.entries.firstOrNull { m -> m.name == it.method } ?: LearningMethod.HANDS_ON,
                steps = decodedSteps,
                isPlaceholderSample = it.isPlaceholderSample,
                generatedAtMillis = it.generatedAtMillis
            )
        }
    }

    private fun entityToPlatform(entity: CustomEngineEntity, isModifiedFromStock: Boolean): EnginePlatform {
        val layout = EngineLayout.entries.firstOrNull { it.name == entity.layoutName } ?: EngineLayout.INLINE_4
        val induction = InductionType.entries.firstOrNull { it.name == entity.inductionName } ?: InductionType.NA
        val fuel = FuelType.entries.firstOrNull { it.name == entity.fuelName } ?: FuelType.OCT_91
        val tier = StorageTier.entries.firstOrNull { it.name == entity.storageTierName } ?: StorageTier.STANDARD
        val rawMatMap = runCatching { materialMapAdapter.fromJson(entity.materialsJson) }.getOrNull().orEmpty()
        val materials = ComponentGroup.entries.associateWith { group ->
            rawMatMap[group.name] ?: MaterialsCatalog.defaultStreetMap[group] ?: MaterialsCatalog.forGroup(group).first().id
        }
        val decodedParts = runCatching { partsListAdapter.fromJson(entity.partsJson) }.getOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?: EngineAndVehicleCatalog.engineById(entity.engineId).parts

        val disp = EnginePhysicsEvaluator.calculateDisplacementLiters(entity.boreMm, entity.strokeMm, layout.cylinders)
        val tempPlatform = EnginePlatform(
            id = entity.engineId,
            code = entity.code,
            name = entity.name,
            vehicleFitment = entity.vehicleFitment,
            layout = layout,
            displacementLiters = disp,
            compressionRatio = String.format("%.1f:1", entity.compressionValue),
            horsepower = 0,
            redlineRpm = entity.redlineRpm,
            firingOrder = entity.firingOrder,
            storageTier = tier,
            parts = decodedParts,
            isCustom = entity.isCustom,
            isModifiedFromStock = isModifiedFromStock,
            boreMm = entity.boreMm,
            strokeMm = entity.strokeMm,
            compressionValue = entity.compressionValue,
            inductionType = induction,
            boostPsi = entity.boostPsi,
            fuelType = fuel,
            materialIds = materials
        )
        val report = EnginePhysicsEvaluator.evaluate(tempPlatform)
        return tempPlatform.copy(horsepower = report.peakHorsepower)
    }

    suspend fun saveCustomEngine(engine: EnginePlatform) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val rawMatMap = engine.materialIds.mapKeys { it.key.name }
        val entity = CustomEngineEntity(
            engineId = engine.id,
            isCustom = engine.isCustom,
            code = engine.code.trim().ifBlank { "CUSTOM" },
            name = engine.name.trim().ifBlank { "Custom Engine Build" },
            vehicleFitment = engine.vehicleFitment.trim().ifBlank { "Custom Chassis" },
            layoutName = engine.layout.name,
            boreMm = engine.boreMm.coerceIn(60f, 120f),
            strokeMm = engine.strokeMm.coerceIn(55f, 120f),
            compressionValue = engine.compressionValue.coerceIn(7.0f, 15.0f),
            redlineRpm = engine.redlineRpm.coerceIn(3500, 11000),
            firingOrder = engine.firingOrder.trim().ifBlank { engine.layout.defaultFiringOrder },
            inductionName = engine.inductionType.name,
            boostPsi = if (engine.inductionType == InductionType.NA) 0f else engine.boostPsi.coerceIn(0f, 40f),
            fuelName = engine.fuelType.name,
            storageTierName = engine.storageTier.name,
            materialsJson = materialMapAdapter.toJson(rawMatMap),
            partsJson = partsListAdapter.toJson(engine.parts),
            updatedAtMillis = now,
            syncStatus = "PENDING_UPLOAD"
        )
        dao.upsertCustomEngine(entity)
        recordLearningEvent(
            eventType = if (engine.isCustom) "CUSTOM_ENGINE_SAVED" else "PRESET_MODIFIED",
            subsystem = Subsystem.BOTTOM_END,
            title = if (engine.isCustom) "Saved custom ${entity.code}" else "Tuned ${entity.code} specs",
            xp = 30,
            accuracyPercent = null
        )
        enqueueOutbox(
            entityType = "ENGINE_UPSERT",
            entityId = entity.engineId,
            payloadJson = """{"engineId":"${entity.engineId}","code":"${entity.code}","isCustom":${entity.isCustom},"updatedAt":$now}"""
        )
    }

    suspend fun deleteOrResetEngine(engineId: String, isCustom: Boolean) = withContext(Dispatchers.IO) {
        dao.deleteCustomEngine(engineId)
        enqueueOutbox(
            entityType = if (isCustom) "ENGINE_DELETE" else "ENGINE_RESET_STOCK",
            entityId = engineId,
            payloadJson = """{"engineId":"$engineId","ts":${System.currentTimeMillis()}}"""
        )
    }

    suspend fun updateEngineMaterial(engine: EnginePlatform, group: ComponentGroup, materialId: String) =
        withContext(Dispatchers.IO) {
            val mat = MaterialsCatalog.byId(materialId, group)
            val updatedMaterials = engine.materialIds.toMutableMap().apply { put(group, materialId) }
            // Also reflect selected metal inside matching assembly checklist part description if present
            val updatedParts = engine.parts.map { part ->
                val matches = when (group) {
                    ComponentGroup.BLOCK -> "block" in part.name.lowercase()
                    ComponentGroup.CRANKSHAFT -> "crank" in part.name.lowercase()
                    ComponentGroup.PISTONS -> "piston" in part.name.lowercase()
                    ComponentGroup.RODS -> "rod" in part.name.lowercase() || "piston" in part.name.lowercase()
                    ComponentGroup.HEAD -> "head" in part.name.lowercase()
                    ComponentGroup.VALVES -> "cam" in part.name.lowercase() || "valve" in part.name.lowercase()
                }
                if (matches) part.copy(material = mat.name) else part
            }
            val updatedEngine = engine.copy(
                materialIds = updatedMaterials,
                parts = updatedParts,
                isModifiedFromStock = if (!engine.isCustom) true else engine.isModifiedFromStock
            )
            saveCustomEngine(updatedEngine)
            recordLearningEvent(
                eventType = "MATERIAL_SWAPPED",
                subsystem = if (group == ComponentGroup.HEAD || group == ComponentGroup.VALVES) Subsystem.VALVETRAIN else Subsystem.BOTTOM_END,
                title = "Swapped ${group.shortLabel} to ${mat.name} (${engine.code})",
                xp = 15,
                accuracyPercent = null
            )
        }

    suspend fun toggleEnginePart(engine: EnginePlatform, partId: String, customRpm: Int? = null): Boolean =
        withContext(Dispatchers.IO) {
            val existing = dao.getEngineBuild(engine.id)
            val currentSet = existing?.installedPartIdsCsv
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableSet()
                ?: mutableSetOf()

            val wasAdded = if (currentSet.contains(partId)) {
                currentSet.remove(partId)
                false
            } else {
                currentSet.add(partId)
                true
            }

            val isCompleted = currentSet.size >= engine.parts.size
            val now = System.currentTimeMillis()
            val build = EngineBuildEntity(
                engineId = engine.id,
                installedPartIdsCsv = currentSet.joinToString(","),
                customLabel = existing?.customLabel ?: engine.name,
                lastRpm = customRpm ?: existing?.lastRpm ?: 1800,
                isCompleted = isCompleted,
                updatedAtMillis = now,
                syncStatus = "PENDING_UPLOAD"
            )
            dao.upsertEngineBuild(build)

            val part = engine.parts.firstOrNull { it.id == partId }
            if (wasAdded && part != null) {
                recordLearningEvent(
                    eventType = if (isCompleted) "ENGINE_COMPLETE" else "PART_INSTALLED",
                    subsystem = part.subsystem,
                    title = if (isCompleted) "Completed ${engine.code} build" else "Installed ${part.name} (${engine.code})",
                    xp = if (isCompleted) 120 else 25,
                    accuracyPercent = null
                )
            }

            enqueueOutbox(
                entityType = "ENGINE_BUILD",
                entityId = engine.id,
                payloadJson = """{"engineId":"${engine.id}","installedCount":${currentSet.size},"completed":$isCompleted,"updatedAt":$now}"""
            )
            isCompleted && wasAdded
        }

    suspend fun installNextEnginePart(engine: EnginePlatform): Boolean = withContext(Dispatchers.IO) {
        val existing = dao.getEngineBuild(engine.id)
        val installed = existing?.installedPartIdsCsv
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()
        val nextPart = engine.parts.sortedBy { it.orderIndex }.firstOrNull { it.id !in installed }
            ?: return@withContext false
        toggleEnginePart(engine, nextPart.id)
    }

    suspend fun resetEngineBuild(engine: EnginePlatform) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.upsertEngineBuild(
            EngineBuildEntity(
                engineId = engine.id,
                installedPartIdsCsv = "",
                customLabel = engine.name,
                lastRpm = 1200,
                isCompleted = false,
                updatedAtMillis = now,
                syncStatus = "PENDING_UPLOAD"
            )
        )
    }

    suspend fun updateEngineRpm(engine: EnginePlatform, rpm: Int) = withContext(Dispatchers.IO) {
        val existing = dao.getEngineBuild(engine.id)
        dao.upsertEngineBuild(
            EngineBuildEntity(
                engineId = engine.id,
                installedPartIdsCsv = existing?.installedPartIdsCsv ?: "",
                customLabel = existing?.customLabel ?: engine.name,
                lastRpm = rpm,
                isCompleted = existing?.isCompleted ?: false,
                updatedAtMillis = System.currentTimeMillis(),
                syncStatus = existing?.syncStatus ?: "PENDING_UPLOAD"
            )
        )
    }

    suspend fun setRepairStepCompleted(tutorialId: String, stepNumber: Int, completed: Boolean) =
        withContext(Dispatchers.IO) {
            val tutorial = EngineAndVehicleCatalog.tutorialById(tutorialId)
            val now = System.currentTimeMillis()
            dao.upsertRepairStep(
                RepairStepProgressEntity(
                    key = "$tutorialId:$stepNumber",
                    tutorialId = tutorialId,
                    stepNumber = stepNumber,
                    isCompleted = completed,
                    updatedAtMillis = now,
                    syncStatus = "PENDING_UPLOAD"
                )
            )
            if (completed) {
                recordLearningEvent(
                    eventType = "TUTORIAL_STEP",
                    subsystem = tutorial.subsystem,
                    title = "${tutorial.make} ${tutorial.model} · Step $stepNumber",
                    xp = 20,
                    accuracyPercent = null
                )
            }
            enqueueOutbox(
                entityType = "REPAIR_STEP",
                entityId = "$tutorialId:$stepNumber",
                payloadJson = """{"tutorialId":"$tutorialId","step":$stepNumber,"completed":$completed,"updatedAt":$now}"""
            )
        }

    suspend fun recordQuizAnswer(subsystem: Subsystem, correct: Boolean, questionTitle: String) =
        withContext(Dispatchers.IO) {
            recordLearningEvent(
                eventType = "QUIZ_ANSWER",
                subsystem = subsystem,
                title = "Quiz: ${questionTitle.take(42)}",
                xp = if (correct) 35 else 10,
                accuracyPercent = if (correct) 100 else 0
            )
        }

    suspend fun generateAndSaveLearningPath(metrics: LearnerMetricsSnapshot): GeneratedLearningPath =
        withContext(Dispatchers.IO) {
            val prefs = preferences.value
            val path = aiTeacherRepository.generatePersonalizedPath(
                metrics = metrics,
                skillLevel = prefs.skillLevel,
                pace = prefs.pace,
                method = prefs.method
            )
            val entity = LearningPathEntity(
                pathId = path.pathId,
                title = path.title,
                rationale = path.rationale,
                skillLevel = path.skillLevel.name,
                pace = path.pace.name,
                method = path.method.name,
                stepsJson = stepsListAdapter.toJson(path.steps),
                isPlaceholderSample = path.isPlaceholderSample,
                generatedAtMillis = path.generatedAtMillis,
                syncStatus = "PENDING_UPLOAD"
            )
            dao.upsertLearningPath(entity)
            recordLearningEvent(
                eventType = "AI_PATH",
                subsystem = metrics.weakestSubsystem,
                title = "Generated ${prefs.skillLevel.displayName} path",
                xp = 15,
                accuracyPercent = null
            )
            enqueueOutbox(
                entityType = "LEARNING_PATH",
                entityId = path.pathId,
                payloadJson = """{"pathId":"${path.pathId}","skill":"${path.skillLevel.name}","pace":"${path.pace.name}"}"""
            )
            path
        }

    suspend fun askAiTeacher(question: String, metrics: LearnerMetricsSnapshot): TeacherChatMessage {
        val prefs = preferences.value
        return aiTeacherRepository.askTeacher(
            question = question,
            metrics = metrics,
            skillLevel = prefs.skillLevel,
            method = prefs.method
        )
    }

    suspend fun triggerCloudSync(): SyncActionResult = withContext(Dispatchers.IO) {
        val pending = dao.getPendingOutboxItems()
        val baseUrl = preferences.value.customSyncBaseUrl.trim()

        if (!connectivityObserver.isCurrentlyOnline()) {
            return@withContext SyncActionResult.PendingLocal(
                "Offline mode active. ${pending.size} change(s) safely stored in Room outbox."
            )
        }

        if (baseUrl.isBlank() || (!baseUrl.startsWith("https://") && !baseUrl.startsWith("http://"))) {
            return@withContext SyncActionResult.PendingLocal(
                "${pending.size} local change(s) queued in Room. Enter a REST sync base URL in Customize or enable Firebase cloud sync."
            )
        }

        return@withContext try {
            val api = RetrofitSyncFactory.createClient(baseUrl)
            val userId = "local_${preferences.value.learnerName.lowercase().replace(Regex("[^a-z0-9]"), "_")}"
            val req = SyncBatchRequestDto(
                deviceId = "${Build.MANUFACTURER}_${Build.MODEL}",
                clientTimestampMillis = System.currentTimeMillis(),
                mutations = pending.map {
                    SyncMutationDto(
                        mutationId = it.mutationId,
                        entityType = it.entityType,
                        entityId = it.entityId,
                        payloadJson = it.payloadJson,
                        createdAtMillis = it.createdAtMillis
                    )
                }
            )
            val pushResp = api.pushSyncBatch(userId = userId, request = req)
            var acceptedCount = 0
            if (pushResp.isSuccessful) {
                val accepted = pushResp.body()?.acceptedMutationIds.orEmpty().toSet()
                pending.filter { it.mutationId in accepted }.forEach {
                    dao.updateOutboxStatus(it.mutationId, "SYNCED", it.retryCount)
                }
                dao.markHistorySynced(pending.filter { it.entityType == "HISTORY_EVENT" && it.mutationId in accepted }.map { it.entityId })
                dao.clearSyncedOutbox()
                acceptedCount = accepted.size
            } else {
                return@withContext SyncActionResult.Error("Sync server returned HTTP ${pushResp.code()}. Changes stay queued locally.")
            }

            val since = preferencesManager.getLastSyncTimestamp()
            val pullResp = api.pullLearningHistory(userId = userId, sinceMillis = since)
            var pulledCount = 0
            if (pullResp.isSuccessful) {
                val body = pullResp.body()
                if (body != null) {
                    val mapped = body.events.map {
                        LearningHistoryEntity(
                            id = it.id,
                            userId = it.userId,
                            eventType = it.eventType,
                            subsystem = it.subsystem,
                            title = it.title,
                            scoreDeltaXp = it.scoreDeltaXp,
                            accuracyPercent = it.accuracyPercent,
                            createdAtMillis = it.createdAtMillis,
                            syncStatus = "SYNCED"
                        )
                    }
                    if (mapped.isNotEmpty()) {
                        dao.insertHistoryEvents(mapped)
                        pulledCount = mapped.size
                    }
                    preferencesManager.setLastSyncTimestamp(body.serverTimestampMillis)
                }
            }

            SyncActionResult.Success(
                syncedCount = acceptedCount,
                pulledCount = pulledCount,
                message = "Synced $acceptedCount outbox item(s), pulled $pulledCount event(s) via Retrofit."
            )
        } catch (e: Exception) {
            SyncActionResult.Error("Could not reach sync endpoint (${e.javaClass.simpleName}). Data remains safe in Room.")
        }
    }

    private suspend fun recordLearningEvent(
        eventType: String,
        subsystem: Subsystem,
        title: String,
        xp: Int,
        accuracyPercent: Int?
    ) {
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        dao.insertHistoryEvent(
            LearningHistoryEntity(
                id = id,
                userId = preferences.value.learnerName,
                eventType = eventType,
                subsystem = subsystem.name,
                title = title,
                scoreDeltaXp = xp,
                accuracyPercent = accuracyPercent,
                createdAtMillis = now,
                syncStatus = "PENDING_UPLOAD"
            )
        )
        enqueueOutbox(
            entityType = "HISTORY_EVENT",
            entityId = id,
            payloadJson = """{"id":"$id","type":"$eventType","subsystem":"${subsystem.name}","xp":$xp,"ts":$now}"""
        )
    }

    private suspend fun enqueueOutbox(entityType: String, entityId: String, payloadJson: String) {
        dao.enqueueMutation(
            SyncOutboxEntity(
                mutationId = UUID.randomUUID().toString(),
                entityType = entityType,
                entityId = entityId,
                payloadJson = payloadJson,
                createdAtMillis = System.currentTimeMillis(),
                retryCount = 0,
                status = "PENDING_UPLOAD"
            )
        )
    }
}
