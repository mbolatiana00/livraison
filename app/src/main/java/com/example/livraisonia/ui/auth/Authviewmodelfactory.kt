package com.example.livraisonia.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.livraisonia.data.local.datastore.UserPreferences
import com.example.livraisonia.data.remote.api.RetrofitClient
import com.example.livraisonia.data.repository.AuthRepository
import com.example.livraisonia.data.repository.DriverRepository

/**
 * Factory manuelle pour AuthViewModel (pas d'Hilt/Koin dans ce projet).
 */
class AuthViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext
    private val userPreferences = UserPreferences(appContext)
    private val apiService = RetrofitClient.create(appContext)
    private val authRepository = AuthRepository(apiService, userPreferences)
    private val driverRepository = DriverRepository(apiService, userPreferences)
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(
                authRepository,
                driverRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}