package com.example.triplejardines7.ui.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.domain.Insumo
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface InsumoUiState {
    object Loading : InsumoUiState
    data class Success(val insumos: List<Insumo>) : InsumoUiState
    object Empty : InsumoUiState
    object Error : InsumoUiState
}

sealed interface InsumoNavegacion {
    data class Movimiento(val insumoId: Long) : InsumoNavegacion
    object Historial : InsumoNavegacion
    object Nuevo : InsumoNavegacion
}

class InsumoViewModel(private val repository: InsumoRepository) : ViewModel() {

    private val _state = MutableLiveData<InsumoUiState>(InsumoUiState.Loading)
    val state: LiveData<InsumoUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is InsumoUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is InsumoUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is InsumoUiState.Empty }

    private val _navigationEvent = MutableLiveData<Event<InsumoNavegacion>>()
    val navigationEvent: LiveData<Event<InsumoNavegacion>> get() = _navigationEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // El inventario se actualiza solo con cada alta o movimiento (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = InsumoUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarInsumos()
                .catch { _state.value = InsumoUiState.Error }
                .collect { insumos ->
                    _state.value = if (insumos.isEmpty()) {
                        InsumoUiState.Empty
                    } else {
                        InsumoUiState.Success(insumos)
                    }
                }
        }
    }

    // Tocar un insumo abre la ventana para registrar una entrada o un ajuste.
    fun onInsumoSeleccionado(insumoId: Long) {
        _navigationEvent.value = Event(InsumoNavegacion.Movimiento(insumoId))
    }

    fun onVerMovimientos() {
        _navigationEvent.value = Event(InsumoNavegacion.Historial)
    }

    fun onNuevoInsumo() {
        _navigationEvent.value = Event(InsumoNavegacion.Nuevo)
    }
}
