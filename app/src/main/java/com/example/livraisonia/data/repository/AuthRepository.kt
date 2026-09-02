package com.example.livraisonia.data.repository

import com.example.livraisonia.data.local.datastore.UserPreferences
import com.example.livraisonia.data.remote.api.ApiService
import com.example.livraisonia.data.remote.dto.ForgotPasswordRequest
import com.example.livraisonia.data.remote.dto.LoginRequest
import com.example.livraisonia.data.remote.dto.RegisterRequest
import com.example.livraisonia.data.remote.dto.ResetPasswordRequest
import com.example.livraisonia.data.remote.dto.UserDto
import com.example.livraisonia.data.remote.dto.VerifyEmailRequest
import retrofit2.HttpException
import java.io.IOException

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
}

/**
 * Résultat propre au login (email + mot de passe), distinct du AuthResult
 * générique utilisé par les autres repositories (DeliveryRepository, etc.).
 */
sealed class LoginResult {
    data class Success(val user: UserDto) : LoginResult()
    data class Error(val message: String) : LoginResult()
    object EmailNotVerified : LoginResult()
}

class AuthRepository(
    private val api: ApiService,
    private val userPreferences: UserPreferences
) {
    suspend fun register(
        name: String,
        email: String,
        password: String,
        phone: String?
    ): AuthResult<UserDto> = try {
        val response = api.register(RegisterRequest(name, email, password, phone))
        AuthResult.Success(response.user)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun verifyEmail(email: String, code: String): AuthResult<Unit> = try {
        api.verifyEmail(VerifyEmailRequest(email, code))
        AuthResult.Success(Unit)
    } catch (e: HttpException) {
        AuthResult.Error(mapVerifyError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }


    suspend fun login(email: String, password: String): LoginResult = try {
        val response = api.login(LoginRequest(email, password))
        userPreferences.saveSession(
            token = response.token,
            userId = response.user.id,
            nom = response.user.name,
            phone = response.user.phone ?: ""
        )
        LoginResult.Success(response.user)
    } catch (e: HttpException) {
        if (e.code() == 403) {
            LoginResult.EmailNotVerified
        } else {
            LoginResult.Error(mapHttpError(e))
        }
    } catch (e: IOException) {
        LoginResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun forgotPassword(email: String): AuthResult<Unit> = try {
        api.forgotPassword(ForgotPasswordRequest(email))
        AuthResult.Success(Unit)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun resetPassword(email: String, code: String, newPassword: String): AuthResult<Unit> = try {
        api.resetPassword(ResetPasswordRequest(email, code, newPassword))
        AuthResult.Success(Unit)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun logout() {
        userPreferences.clearSession()
    }

    private fun mapHttpError(e: HttpException): String = when (e.code()) {
        400 -> "Requête invalide (email déjà utilisé, champs manquants...)."
        401 -> "Mot de passe incorrect."
        404 -> "Aucun compte associé à cet email."
        else -> "Erreur serveur (${e.code()}). Réessaie plus tard."
    }

    private fun mapVerifyError(e: HttpException): String = when (e.code()) {
        400, 422 -> "Code invalide ou expiré."
        404 -> "Aucun compte associé à cet email."
        429 -> "Trop de tentatives, réessaie dans quelques instants."
        else -> "Erreur serveur (${e.code()}). Réessaie plus tard."
    }
}