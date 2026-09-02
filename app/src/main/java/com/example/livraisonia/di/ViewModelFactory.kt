package com.example.livraisonia.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.livraisonia.ui.auth.AuthViewModel
import com.example.livraisonia.ui.auth.RegisterViewModel
import com.example.livraisonia.ui.home.HomeViewModel


class ViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(
                    appContainer.deliveryRepository,
                    appContainer.trackingRepository
                ) as T
            }
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(
                    appContainer.authRepository,
                    appContainer.driverRepository
                ) as T
            }
            modelClass.isAssignableFrom(RegisterViewModel::class.java) ->
                RegisterViewModel(appContainer.authRepository) as T
            // autres ViewModels ici
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}