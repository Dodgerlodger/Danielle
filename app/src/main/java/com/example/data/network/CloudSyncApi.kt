package com.example.data.network

import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class LearningEventDto(
    val id: String,
    val userId: String,
    val eventType: String,
    val subsystem: String,
    val title: String,
    val scoreDeltaXp: Int,
    val accuracyPercent: Int?,
    val createdAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class SyncMutationDto(
    val mutationId: String,
    val entityType: String,
    val entityId: String,
    val payloadJson: String,
    val createdAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class SyncBatchRequestDto(
    val deviceId: String,
    val clientTimestampMillis: Long,
    val mutations: List<SyncMutationDto>
)

@JsonClass(generateAdapter = true)
data class SyncBatchResponseDto(
    val acceptedMutationIds: List<String>,
    val serverTimestampMillis: Long,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteHistoryResponseDto(
    val events: List<LearningEventDto>,
    val serverTimestampMillis: Long
)

interface CloudSyncApi {
    @POST("v1/users/{userId}/sync/batch")
    suspend fun pushSyncBatch(
        @Path("userId") userId: String,
        @Body request: SyncBatchRequestDto
    ): Response<SyncBatchResponseDto>

    @GET("v1/users/{userId}/history")
    suspend fun pullLearningHistory(
        @Path("userId") userId: String,
        @Query("since") sinceMillis: Long
    ): Response<RemoteHistoryResponseDto>
}
