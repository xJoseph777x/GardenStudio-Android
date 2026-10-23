package com.example.triplejardines7.ui.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface ClienteUiState {
    object Loading : ClienteUiState
    data class Success(val clientes: List<Cliente>) : ClienteUiState
    object Empty : ClienteUiState
    object Error : ClienteUiState
}

sealed interface ClienteNavegacion {
    data class Detalle(val clienteId: Long) : ClienteNavegacion
    object Nuevo : ClienteNavegacion
}

class ClienteViewModel(private val repository: ClienteRepository) : ViewModel() {

    private val _state = MutableLiveData<ClienteUiState>(ClienteUiState.Loading)
    val state: LiveData<ClienteUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is ClienteUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is ClienteUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is ClienteUiState.Empty }

    private val _navigationEvent = MutableLiveData<Event<ClienteNavegacion>>()
    val navigationEvent: LiveData<Event<ClienteNavegacion>> get() = _navigationEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // La lista se actualiza sola: el repositorio avisa cada vez que cambia (por ejemplo, tras un alta).
    // Los errores del Flow se atrapan con catch, que deja pasar la cancelación.
    fun cargar() {
        observacion?.cancel()
        _state.value = ClienteUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarClientes()
                .catch { _state.value = ClienteUiState.Error }
                .collect { clientes ->
                    _state.value = if (clientes.isEmpty()) {
                        ClienteUiState.Empty
                    } else {
                        ClienteUiState.Success(clientes)
                    }
                }
        }
    }

    fun onClienteSeleccionado(clienteId: Long) {
        _navigationEvent.value = Event(ClienteNavegacion.Detalle(clienteId))
    }

    fun onNuevoCliente() {
        _navigationEvent.value = Event(ClienteNavegacion.Nuevo)
    }
}
