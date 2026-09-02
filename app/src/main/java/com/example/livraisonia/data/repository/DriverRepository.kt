package com.example.livraisonia.data.repository

import com.example.livraisonia.data.local.datastore.UserPreferences
import com.example.livraisonia.data.remote.api.ApiService
import com.example.livraisonia.data.remote.dto.DriverDto
import com.example.livraisonia.data.remote.dto.UpdateAvailabilityRequest
import retrofit2.HttpException
import java.io.IOException

class DriverRepository(
    private val api: ApiService,
    private val userPreferences: UserPreferences
) {

    suspend fun getMyProfile(): AuthResult<DriverDto> = try {
        val driver = api.getMyDriverProfile()
        userPreferences.saveDriverId(driver.id)
        AuthResult.Success(driver)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun setAvailability(isAvailable: Boolean): AuthResult<DriverDto> = try {
        val response = api.updateDriverAvailability(UpdateAvailabilityRequest(isAvailable))
        AuthResult.Success(response.driver)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    private fun mapHttpError(e: HttpException): String = when (e.code()) {
        401 -> "Session expirée, reconnecte-toi."
        404 -> "Profil livreur introuvable — ton compte a-t-il bien un rôle DRIVER ?"
        else -> "Erreur serveur (${e.code()}). Réessaie plus tard."
    }
}