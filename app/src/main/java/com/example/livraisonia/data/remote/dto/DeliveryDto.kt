package com.example.livraisonia.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Statut d'une livraison — correspond à l'enum Prisma DeliveryStatus.
 */
enum class DeliveryStatus {
    ASSIGNED,
    EN_ROUTE,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED,
    FAILED
}

enum class PaymentMethod {
    CASH,
    CARD,
    MOBILE_MONEY,
    WALLET
}

enum class PaymentStatus {
    PENDING,
    PAID,
    FAILED,
    REFUNDED
}

@JsonClass(generateAdapter = true)
data class PaymentDto(
    val id: Int,
    val orderId: Int,
    val amount: Double,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val paidAt: String? = null
)

@JsonClass(generateAdapter = true)
data class DeliveryDto(
    val id: Int,
    val orderId: Int,
    val driverId: Int,
    val startedAt: String? = null,
    val endedAt: String? = null,
    val status: DeliveryStatus,
    val driver: DriverDto? = null,
    val order: OrderDto? = null,
    val tracking: List<TrackingPointDto>? = null
)

// --- Requêtes (admin) ---

@JsonClass(generateAdapter = true)
data class AssignDeliveryRequest(
    val orderId: Int,
    val driverId: Int
)

// --- Réponses ---

@JsonClass(generateAdapter = true)
data class DeliveriesListResponse(
    val count: Int,
    val deliveries: List<DeliveryDto>
)

@JsonClass(generateAdapter = true)
data class DeliveryActionResponse(
    val message: String,
    val delivery: DeliveryDto
)
