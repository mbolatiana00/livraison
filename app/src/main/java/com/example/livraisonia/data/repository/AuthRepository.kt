package com.example.livraisonia.data.repository


import com.example.livraisonia.data.local.datastore.UserPreferences
import com.example.livraisonia.data.remote.dto.ResendOtpRequest
import com.example.livraisonia.data.remote.dto.SendOtpRequest
import com.example.livraisonia.data.remote.dto.VerifyOtpRequest
import retrofit2.HttpException
import java.io.IOException

/**
 * Résultat générique pour remonter succès/erreur vers le ViewModel
 * sans exposer les exceptions Retrofit directement à l'UI.
 */
sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
}

class AuthRepository(
    private val authApi: AuthApi,
    private val userPreferences: UserPreferences
) {

    suspend fun sendOtp(phone: String): AuthResult<Unit> = try {
        val response = authApi.sendOtp(SendOtpRequest(phone))
        if (response.success) {
            AuthResult.Success(Unit)
        } else {
            AuthResult.Error(response.message ?: "Échec de l'envoi du code")
        }
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun verifyOtp(phone: String, otp: String): AuthResult<Unit> = try {
        val response = authApi.verifyOtp(VerifyOtpRequest(phone, otp))
        userPreferences.saveSession(
            token = response.token,
            livreurId = response.livreur.id,
            nom = response.livreur.nom,
            phone = response.livreur.phone
        )
        AuthResult.Success(Unit)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun resendOtp(phone: String): AuthResult<Unit> = try {
        val response = authApi.resendOtp(ResendOtpRequest(phone))
        if (response.success) {
            AuthResult.Success(Unit)
        } else {
            AuthResult.Error(response.message ?: "Échec du renvoi du code")
        }
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun logout() {
        userPreferences.clearSession()
    }

    /**
     * Traduit les codes HTTP courants en messages compréhensibles.
     * 429 correspond au cooldown de 60s déjà en place côté backend.
     */
    private fun mapHttpError(e: HttpException): String = when (e.code()) {
        400 -> "Numéro de téléphone invalide."
        401, 403 -> "Code incorrect ou expiré."
        404 -> "Aucun compte livreur associé à ce numéro."
        429 -> "Attends quelques secondes avant de redemander un code."
        else -> "Erreur serveur (${e.code()}). Réessaie plus tard."
    }
}
