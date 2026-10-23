package com.example.triplejardines7.ui.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface JardinUiState {
    object Loading : JardinUiState
    data class Success(val jardines: List<Jardin>) : JardinUiState
    object Empty : JardinUiState
    object Error : JardinUiState
}

sealed interface JardinNavegacion {
    data class Detalle(val jardinId: Long) : JardinNavegacion
    data class Nuevo(val clienteId: Long) : JardinNavegacion
}

class JardinViewModel(
    private val repository: JardinRepository,
    private val clienteId: Long
) : ViewModel() {

    private val _state = MutableLiveData<JardinUiState>(JardinUiState.Loading)
    val state: LiveData<JardinUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is JardinUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is JardinUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is JardinUiState.Empty }

    private val _navigationEvent = MutableLiveData<Event<JardinNavegacion>>()
    val navigationEvent: LiveData<Event<JardinNavegacion>> get() = _navigationEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // La lista se actualiza sola cuando se agrega un jardín (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = JardinUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarJardines(clienteId)
                .catch { _state.value = JardinUiState.Error }
                .collect { jardines ->
                    _state.value = if (jardines.isEmpty()) {
                        JardinUiState.Empty
                    } else {
                        JardinUiState.Success(jardines)
                    }
                }
        }
    }

    fun onJardinSeleccionado(jardinId: Long) {
        _navigationEvent.value = Event(JardinNavegacion.Detalle(jardinId))
    }

    fun onNuevoJardin() {
        _navigationEvent.value = Event(JardinNavegacion.Nuevo(clienteId))
    }
}
