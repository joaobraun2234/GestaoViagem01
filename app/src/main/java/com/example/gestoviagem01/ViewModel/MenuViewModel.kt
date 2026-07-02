package com.example.gestoviagem01.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gestoviagem01.data.local.entity.ViagemEntity
import com.example.gestoviagem01.data.repository.GastoRepository
import com.example.gestoviagem01.data.repository.LocationRepository
import com.example.gestoviagem01.data.repository.ViagemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.gestoviagem01.session.Session

data class MenuUiState(
    val hasPermission: Boolean = false,
    val isLoadingLocation: Boolean = false,
    val city: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val viagemAtual: ViagemEntity? = null,
    val totalGastos: Double = 0.0,
    val errorMessage: String? = null
)

class MenuViewModel(
    private val locationRepository: LocationRepository,
    private val viagemRepository: ViagemRepository,
    private val gastoRepository: GastoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    fun onPermissionGranted() {
        _uiState.update { it.copy(hasPermission = true, isLoadingLocation = true) }
        viewModelScope.launch {
            @Suppress("MissingPermission")
            locationRepository.locationWithCityFlow()
                .catch { e ->
                    _uiState.update { it.copy(isLoadingLocation = false, errorMessage = e.message) }
                }
                .collect { locationInfo ->
                    val city = locationInfo.city
                    val viagem = if (city != null) viagemRepository.findViagemAtualPorCidade(city, Session.userId) else null
                    val totalGastos = if (viagem != null) gastoRepository.getTotalGastos(viagem.id) else 0.0
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            city = city,
                            latitude = locationInfo.latitude,
                            longitude = locationInfo.longitude,
                            viagemAtual = viagem,
                            totalGastos = totalGastos
                        )
                    }
                }
        }
    }

    fun onPermissionDenied() {
        _uiState.update { it.copy(hasPermission = false, isLoadingLocation = false) }
    }

    class Factory(
        private val context: Context,
        private val viagemRepository: ViagemRepository,
        private val gastoRepository: GastoRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val locationRepo = LocationRepository(context)
            return MenuViewModel(locationRepo, viagemRepository, gastoRepository) as T
        }
    }
}
