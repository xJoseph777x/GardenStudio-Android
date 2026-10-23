package com.example.triplejardines7.ui.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface ClienteDetalleUiState {
    object Loading : ClienteDetalleUiState
    data class Success(val cliente: Cliente) : ClienteDetalleUiState
    object Error : ClienteDetalleUiState
}

// Datos del cliente (módulo 3). Jardines, contratos y adeudo se conectan con los módulos 4 y 10.
class ClienteDetalleViewModel(
    private val repository: ClienteRepository,
    private val clienteId: Long
) : ViewModel() {

    private val _state = MutableLiveData<ClienteDetalleUiState>(ClienteDetalleUiState.Loading)
    val state: LiveData<ClienteDetalleUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is ClienteDetalleUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is ClienteDetalleUiState.Error }
    val hasCliente: LiveData<Boolean> = _state.map { it is ClienteDetalleUiState.Success }

    private val cliente: LiveData<Cliente?> = _state.map { (it as? ClienteDetalleUiState.Success)?.cliente }

    val nombre: LiveData<String> = cliente.map { it?.nombres?.nombreCompleto.orEmpty() }
    val curp: LiveData<String> = cliente.map { it?.curp.orEmpty() }
    val rfc: LiveData<String> = cliente.map { it?.rfc.orEmpty() }
    val telefonos: LiveData<String> =
        cliente.map { c -> c?.telefonos?.joinToString(", ") { it.numeroTelefono }.orEmpty() }
    val correos: LiveData<String> =
        cliente.map { c -> c?.correos?.joinToString(", ") { it.correoElectronico }.orEmpty() }
    val direccion: LiveData<String> = cliente.map { it?.direccion.orEmpty() }
    val codigoPostal: LiveData<String> = cliente.map { it?.codigoPostal.orEmpty() }

    // Los datos opcionales que faltan se ocultan.
    val tieneCurp: LiveData<Boolean> = curp.map { it.isNotEmpty() }
    val tieneRfc: LiveData<Boolean> = rfc.map { it.isNotEmpty() }
    val tieneCorreos: LiveData<Boolean> = correos.map { it.isNotEmpty() }
    val tieneCodigoPostal: LiveData<Boolean> = codigoPostal.map { it.isNotEmpty() }

    private val _verJardinesEvent = MutableLiveData<Event<Long>>()
    val verJardinesEvent: LiveData<Event<Long>> get() = _verJardinesEvent

    init {
        cargar()
    }

    fun cargar() {
        _state.value = ClienteDetalleUiState.Loading
        viewModelScope.launch {
            llamadaSegura { repository.obtenerCliente(clienteId) }.fold(
                onSuccess = { _state.value = ClienteDetalleUiState.Success(it) },
                onFailure = { _state.value = ClienteDetalleUiState.Error }
            )
        }
    }

    fun onVerJardines() {
        _verJardinesEvent.value = Event(clienteId)
    }
}
