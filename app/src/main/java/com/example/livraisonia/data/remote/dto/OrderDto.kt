package com.example.livraisonia.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Statut d'une commande — correspond à l'enum Prisma OrderStatus.
 */
enum class OrderStatus {
    PENDING,
    CONFIRMED,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED,
    CANCELED
}

/**
 * Résumé utilisateur imbriqué dans Driver/Order.
 */
@JsonClass(generateAdapter = true)
data class UserSummaryDto(
    val id: Int,
    val name: String,
    val email: String? = null,
    val phone: String?
)

/**
 * Commande.
 */
@JsonClass(generateAdapter = true)
data class OrderDto(
    val id: Int,
    val userId: Int,
    val restaurantId: Int,
    val status: OrderStatus,
    val pickupAddress: String,
    val deliveryAddress: String,
    val pickupLat: Double? = null,
    val pickupLng: Double? = null,
    val deliveryLat: Double? = null,
    val deliveryLng: Double? = null,
    val totalPrice: Double,
    val note: String? = null,
    val discountAmount: Double = 0.0,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val user: UserSummaryDto? = null,
    val delivery: DeliveryDto? = null,
    val payment: PaymentDto? = null
)

// --- Requêtes ---

@JsonClass(generateAdapter = true)
data class CreateOrderRequest(
    val pickupAddress: String,
    val deliveryAddress: String,
    val price: Double,
    val restaurantId: Int
)

@JsonClass(generateAdapter = true)
data class UpdateOrderStatusRequest(
    val status: OrderStatus
)

// --- Réponses ---

@JsonClass(generateAdapter = true)
data class OrdersListResponse(
    val count: Int,
    val orders: List<OrderDto>
)

@JsonClass(generateAdapter = true)
data class CreateOrderResponse(
    val message: String,
    val order: OrderDto
)

@JsonClass(generateAdapter = true)
data class OrderActionResponse(
    val message: String,
    val order: OrderDto
)
