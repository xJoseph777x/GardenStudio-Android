package com.example.triplejardines7.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.DashboardRepository
import com.example.triplejardines7.domain.ResumenDia
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    object Loading : DashboardUiState
    data class Success(val resumen: ResumenDia) : DashboardUiState
    object Error : DashboardUiState
}

class DashboardViewModel(private val repository: DashboardRepository) : ViewModel() {

    private val _state = MutableLiveData<DashboardUiState>(DashboardUiState.Loading)
    val state: LiveData<DashboardUiState> get() = _state

    val visitasHoy: LiveData<Int> =
        _state.map { (it as? DashboardUiState.Success)?.resumen?.visitasHoy ?: 0 }

    val pagosVencidos: LiveData<Int> =
        _state.map { (it as? DashboardUiState.Success)?.resumen?.pagosVencidos ?: 0 }

    val insumosBajos: LiveData<Int> =
        _state.map { (it as? DashboardUiState.Success)?.resumen?.insumosBajos ?: 0 }

    val isLoading: LiveData<Boolean> = _state.map { it is DashboardUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is DashboardUiState.Error }

    init {
        cargar()
    }

    fun cargar() {
        _state.value = DashboardUiState.Loading
        viewModelScope.launch {
            llamadaSegura { repository.obtenerResumen() }.fold(
                onSuccess = { _state.value = DashboardUiState.Success(it) },
                onFailure = { _state.value = DashboardUiState.Error }
            )
        }
    }
}
