package com.example.livraisonia.data.repository

import com.example.livraisonia.data.remote.api.ApiService
import com.example.livraisonia.data.remote.dto.DeliveryDto
import retrofit2.HttpException
import java.io.IOException


class DeliveryRepository(
    private val api: ApiService
) {

    suspend fun getMyDeliveries(): AuthResult<List<DeliveryDto>> = try {
        val response = api.getMyDeliveries()
        AuthResult.Success(response.deliveries)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun startDelivery(deliveryId: Int): AuthResult<DeliveryDto> = try {
        val response = api.startDelivery(deliveryId)
        AuthResult.Success(response.delivery)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    suspend fun completeDelivery(deliveryId: Int): AuthResult<DeliveryDto> = try {
        val response = api.completeDelivery(deliveryId)
        AuthResult.Success(response.delivery)
    } catch (e: HttpException) {
        AuthResult.Error(mapHttpError(e))
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur. Vérifie ta connexion.")
    }

    private fun mapHttpError(e: HttpException): String = when (e.code()) {
        400 -> "Cette livraison ne peut pas changer de statut maintenant."
        403 -> "Cette livraison ne t'est pas assignée."
        404 -> "Livraison introuvable."
        else -> "Erreur serveur (${e.code()}). Réessaie plus tard."
    }
}