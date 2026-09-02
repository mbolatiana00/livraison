package com.example.livraisonia.data.repository

import com.example.livraisonia.data.remote.api.ApiService
import com.example.livraisonia.data.remote.dto.AddTrackingPointRequest
import com.example.livraisonia.data.remote.dto.TrackingPointDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException


class TrackingRepository(
    private val api: ApiService
) {


    suspend fun envoyerPosition(
        deliveryId: Int,
        latitude: Double,
        longitude: Double
    ): AuthResult<TrackingPointDto> = try {
        val response = api.addTrackingPoint(
            AddTrackingPointRequest(deliveryId, latitude, longitude)
        )
        AuthResult.Success(response.tracking)
    } catch (e: HttpException) {
        AuthResult.Error("Erreur serveur (${e.code()}).")
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur.")
    }

    suspend fun getDernierePosition(deliveryId: Int): AuthResult<TrackingPointDto> = try {
        AuthResult.Success(api.getLatestTracking(deliveryId))
    } catch (e: HttpException) {
        AuthResult.Error("Erreur serveur (${e.code()}).")
    } catch (e: IOException) {
        AuthResult.Error("Impossible de contacter le serveur.")
    }


    fun observerPosition(
        deliveryId: Int,
        intervalMillis: Long = 30_000
    ): Flow<AuthResult<TrackingPointDto>> = flow {
        while (true) {
            emit(getDernierePosition(deliveryId))
            delay(intervalMillis)
        }
    }
}