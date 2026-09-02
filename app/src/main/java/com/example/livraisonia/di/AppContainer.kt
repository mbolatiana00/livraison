package com.example.livraisonia.di

import android.content.Context
import com.example.livraisonia.data.local.datastore.UserPreferences
import com.example.livraisonia.data.remote.api.ApiService
import com.example.livraisonia.data.remote.api.RetrofitClient
import com.example.livraisonia.data.repository.AuthRepository
import com.example.livraisonia.data.repository.DeliveryRepository
import com.example.livraisonia.data.repository.DriverRepository
import com.example.livraisonia.data.repository.TrackingRepository
import kotlin.getValue


class AppContainer(private val context: Context) {

    val userPreferences: UserPreferences by lazy {
        UserPreferences(context)
    }

    val locationManager: com.example.livraisonia.data.repository.LocationManager by lazy {
        com.example.livraisonia.data.repository.LocationManager()
    }

    val apiService: ApiService by lazy {
        RetrofitClient.create(context)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, userPreferences)
    }

    val driverRepository: DriverRepository by lazy {
        DriverRepository(apiService, userPreferences)
    }

    val deliveryRepository: DeliveryRepository by lazy {
        DeliveryRepository(apiService)
    }

    val trackingRepository: TrackingRepository by lazy {
        TrackingRepository(apiService)
    }


}
