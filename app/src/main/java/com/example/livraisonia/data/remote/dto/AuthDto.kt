package com.example.livraisonia.data.remote.dto

import com.squareup.moshi.JsonClass

/**
 * Rôle utilisateur — correspond à l'enum Prisma UserRole.
 */
enum class UserRole {
    ADMIN,
    CLIENT,
    DRIVER
}

/**
 * Utilisateur tel que renvoyé par l'API (register/login/me).
 */
@JsonClass(generateAdapter = true)
data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val role: UserRole,
    val isVerified: Boolean
)

// --- Requêtes ---

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phone: String? = null
)

@JsonClass(generateAdapter = true)
data class VerifyEmailRequest(
    val email: String,
    val code: String
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class ForgotPasswordRequest(
    val email: String
)

@JsonClass(generateAdapter = true)
data class ResetPasswordRequest(
    val email: String,
    val code: String,
    val newPassword: String
)

// --- Réponses ---

@JsonClass(generateAdapter = true)
data class MessageResponse(
    val message: String
)

@JsonClass(generateAdapter = true)
data class RegisterResponse(
    val message: String,
    val user: UserDto
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val token: String,
    val user: UserDto
)
