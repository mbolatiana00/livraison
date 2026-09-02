package com.example.livraisonia.data.repository

import android.location.Location
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class LocationManager {
    private val _locationUpdates = MutableSharedFlow<Location>(replay = 1)
    val locationUpdates: SharedFlow<Location> = _locationUpdates.asSharedFlow()

    suspend fun updateLocation(location: Location) {
        _locationUpdates.emit(location)
    }
}
