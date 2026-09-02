package com.example.livraisonia.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Point de tracking GPS d'une livraison.
 */
@JsonClass(generateAdapter = true)
data class TrackingPointDto(
    val id: Int,
    val deliveryId: Int,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Double? = null,
    val createdAt: String? = null
)



@JsonClass(generateAdapter = true)
data class AddTrackingPointRequest(
    val deliveryId: Int,
    val latitude: Double,
    val longitude: Double
)

/**
 * Utilisé par l'endpoint webhook (n8n), sans authentification.
 */
@JsonClass(generateAdapter = true)
data class WebhookLocationRequest(
    val deliveryId: Int? = null,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Double? = null,
    val userId: Int? = null,
    val role: String? = null
)

// --- Réponses ---

@JsonClass(generateAdapter = true)
data class TrackingListResponse(
    val count: Int,
    val tracking: List<TrackingPointDto>
)

@JsonClass(generateAdapter = true)
data class TrackingActionResponse(
    val message: String,
    val tracking: TrackingPointDto
)
