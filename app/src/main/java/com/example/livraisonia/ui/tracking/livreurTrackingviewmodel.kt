package com.example.livraisonia.ui.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livraisonia.data.repository.AuthResult
import com.example.livraisonia.data.repository.TrackingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class LivreurTrackingViewModel(
    private val trackingRepository: TrackingRepository
) : ViewModel() {

    private var trackingJob: Job? = null

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError

    private var currentLat: Double? = null
    private var currentLng: Double? = null


    fun onLocationUpdate(latitude: Double, longitude: Double) {
        currentLat = latitude
        currentLng = longitude
    }


    fun startTracking(deliveryId: Int, intervalMillis: Long = 7000) {
        stopTracking()
        trackingJob = viewModelScope.launch {
            while (true) {
                val lat = currentLat
                val lng = currentLng
                if (lat != null && lng != null) {
                    val result = trackingRepository.envoyerPosition(deliveryId, lat, lng)
                    if (result is AuthResult.Error) {
                        _lastError.value = result.message
                    }
                }
                delay(intervalMillis)
            }
        }
    }


    fun stopTracking() {
        trackingJob?.cancel()
        trackingJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTracking()
    }
}