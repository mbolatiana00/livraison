package com.example.livraisonia.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Type de véhicule — correspond à l'enum Prisma VehicleType.
 */
enum class VehicleType {
    BIKE,
    MOTORBIKE,
    CAR,
    TRUCK
}

@JsonClass(generateAdapter = true)
data class VehicleDto(
    val id: Int,
    val driverId: Int,
    val type: VehicleType,
    val plateNumber: String,
    val color: String?,
    val year: Int?
)

@JsonClass(generateAdapter = true)
data class DriverDto(
    val id: Int,
    val userId: Int,
    val licenseNo: String,
    val isAvailable: Boolean,
    val user: UserSummaryDto? = null,
    val vehicle: VehicleDto? = null
)

// --- Requêtes ---

@JsonClass(generateAdapter = true)
data class UpdateAvailabilityRequest(
    val isAvailable: Boolean
)

// --- Réponses ---

@JsonClass(generateAdapter = true)
data class DriversListResponse(
    val count: Int,
    val drivers: List<DriverDto>
)

@JsonClass(generateAdapter = true)
data class UpdateAvailabilityResponse(
    val message: String,
    val driver: DriverDto
)
