package com.example.triplejardines7.ui.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.launch

sealed interface ClienteUiState {
    object Loading : ClienteUiState
    data class Success(val clientes: List<Cliente>) : ClienteUiState
    object Error : ClienteUiState
}

class ClienteViewModel(private val repository: ClienteRepository) : ViewModel() {

    private val _state = MutableLiveData<ClienteUiState>(ClienteUiState.Loading)
    val state: LiveData<ClienteUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is ClienteUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is ClienteUiState.Error }
    val hasEmpty: LiveData<Boolean> =
        _state.map { it is ClienteUiState.Success && it.clientes.isEmpty() }

    private val _navigationEvent = MutableLiveData<Event<Int>>()
    val navigationEvent: LiveData<Event<Int>> get() = _navigationEvent

    fun onClienteSeleccionado(clienteId: Int) {
        _navigationEvent.value = Event(clienteId)
    }

    init {
        viewModelScope.launch {
            repository.obtenerClientes().fold(
                onSuccess = { _state.value = ClienteUiState.Success(it) },
                onFailure = { _state.value = ClienteUiState.Error }
            )
        }
    }
}
