package com.example.triplejardines7.ui.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.domain.Planta
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface PlantaUiState {
    object Loading : PlantaUiState
    data class Success(val plantas: List<Planta>) : PlantaUiState
    object Empty : PlantaUiState
    object Error : PlantaUiState
}

sealed interface PlantaNavegacion {
    data class Detalle(val plantaId: Long) : PlantaNavegacion
    object Nueva : PlantaNavegacion
}

class PlantaViewModel(private val repository: PlantaRepository) : ViewModel() {

    private val _state = MutableLiveData<PlantaUiState>(PlantaUiState.Loading)
    val state: LiveData<PlantaUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PlantaUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PlantaUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is PlantaUiState.Empty }

    private val _navigationEvent = MutableLiveData<Event<PlantaNavegacion>>()
    val navigationEvent: LiveData<Event<PlantaNavegacion>> get() = _navigationEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // El catálogo se actualiza solo cuando se agrega una planta (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = PlantaUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarPlantas()
                .catch { _state.value = PlantaUiState.Error }
                .collect { plantas ->
                    _state.value = if (plantas.isEmpty()) {
                        PlantaUiState.Empty
                    } else {
                        PlantaUiState.Success(plantas)
                    }
                }
        }
    }

    fun onPlantaSeleccionada(plantaId: Long) {
        _navigationEvent.value = Event(PlantaNavegacion.Detalle(plantaId))
    }

    fun onNuevaPlanta() {
        _navigationEvent.value = Event(PlantaNavegacion.Nueva)
    }
}
