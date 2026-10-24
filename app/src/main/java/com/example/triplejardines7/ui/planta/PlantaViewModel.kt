package com.example.triplejardines7.ui.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.domain.Disponibilidad
import com.example.triplejardines7.domain.Planta
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Fila del catálogo: la planta con su disponibilidad según el inventario (módulo 6).
data class FilaPlanta(
    val planta: Planta,
    val disponibilidad: Disponibilidad
)

sealed interface PlantaUiState {
    object Loading : PlantaUiState
    data class Success(val plantas: List<FilaPlanta>) : PlantaUiState
    object Empty : PlantaUiState
    object Error : PlantaUiState
}

sealed interface PlantaNavegacion {
    data class Detalle(val plantaId: Long) : PlantaNavegacion
    object Nueva : PlantaNavegacion
}

class PlantaViewModel(
    private val repository: PlantaRepository,
    private val insumoRepository: InsumoRepository
) : ViewModel() {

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

    // El catálogo se actualiza solo al agregar una planta o al cambiar el inventario (Flow de los repositorios).
    // Una planta sin insumo ligado cuenta con existencia 0 (agotada).
    fun cargar() {
        observacion?.cancel()
        _state.value = PlantaUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarPlantas()
                .combine(insumoRepository.observarExistenciaPorPlanta()) { plantas, existencias ->
                    plantas.map { FilaPlanta(it, Disponibilidad.de(existencias[it.id] ?: 0)) }
                }
                .catch { _state.value = PlantaUiState.Error }
                .collect { filas ->
                    _state.value = if (filas.isEmpty()) {
                        PlantaUiState.Empty
                    } else {
                        PlantaUiState.Success(filas)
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
