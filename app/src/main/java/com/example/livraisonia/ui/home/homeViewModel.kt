package com.example.livraisonia.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livraisonia.data.remote.dto.DeliveryDto
import com.example.livraisonia.data.remote.dto.DeliveryStatus
import com.example.livraisonia.data.repository.AuthResult
import com.example.livraisonia.data.repository.DeliveryRepository
import com.example.livraisonia.data.repository.TrackingRepository
import com.example.livraisonia.ui.tracking.LivreurTrackingViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val deliveries: List<DeliveryDto> = emptyList(),
    val deliveryEnCours: DeliveryDto? = null,
    val errorMessage: String? = null,
    val actionEnCoursId: Int? = null
)


class HomeViewModel(
    private val deliveryRepository: DeliveryRepository,
    trackingRepository: TrackingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    val trackingViewModel = LivreurTrackingViewModel(trackingRepository)

    init {
        loadDeliveries()
    }

    fun loadDeliveries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = deliveryRepository.getMyDeliveries()) {
                is AuthResult.Success -> {
                    val allDeliveries = result.data
                    val enCours = allDeliveries.find { it.status == DeliveryStatus.EN_ROUTE || it.status == DeliveryStatus.PICKED_UP || it.status == DeliveryStatus.IN_TRANSIT }
                    _uiState.update { it.copy(
                        isLoading = false,
                        deliveries = allDeliveries,
                        deliveryEnCours = enCours
                    ) }
                    
                    if (enCours != null) {
                        trackingViewModel.startTracking(enCours.id)
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun startDelivery(deliveryId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionEnCoursId = deliveryId, errorMessage = null) }

            when (val result = deliveryRepository.startDelivery(deliveryId)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionEnCoursId = null,
                            deliveryEnCours = result.data
                        )
                    }
                    trackingViewModel.startTracking(deliveryId)
                    loadDeliveries()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(actionEnCoursId = null, errorMessage = result.message) }
                }
            }
        }
    }

    fun completeDelivery(deliveryId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = deliveryRepository.completeDelivery(deliveryId)) {
                is AuthResult.Success -> {
                    trackingViewModel.stopTracking()
                    _uiState.update { it.copy(isLoading = false, deliveryEnCours = null) }
                    loadDeliveries()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onLocationUpdate(latitude: Double, longitude: Double) {
        trackingViewModel.onLocationUpdate(latitude, longitude)
    }

    override fun onCleared() {
        super.onCleared()
        trackingViewModel.stopTracking()
    }
}
