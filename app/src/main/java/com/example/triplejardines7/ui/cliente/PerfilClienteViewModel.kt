package com.example.triplejardines7.ui.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface PerfilClienteUiState {
    object Loading : PerfilClienteUiState
    data class Success(val cliente: Cliente) : PerfilClienteUiState
    object Error : PerfilClienteUiState
}

// Accesos del perfil; todos con el cliente de la cuenta ligada, menos el catálogo.
enum class PerfilDestino {
    MI_JARDIN,
    MIS_PEDIDOS,
    ESTADO_CUENTA,
    HISTORIAL,
    CALIFICAR,
    CATALOGO
}

// Perfil del cliente con sesión (fase 4): su pantalla de inicio. Los datos son los del Cliente
// ligado a su cuenta (clienteId del Usuario). Sin sesión, o al cerrarla, regresa al Login.
class PerfilClienteViewModel(
    private val authRepository: AuthRepository,
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    private val _state = MutableLiveData<PerfilClienteUiState>(PerfilClienteUiState.Loading)
    val state: LiveData<PerfilClienteUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PerfilClienteUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PerfilClienteUiState.Error }
    val hasCliente: LiveData<Boolean> = _state.map { it is PerfilClienteUiState.Success }

    private val cliente: LiveData<Cliente?> = _state.map { (it as? PerfilClienteUiState.Success)?.cliente }
    val nombre: LiveData<String> = cliente.map { it?.nombres?.nombreCompleto.orEmpty() }
    val correo: LiveData<String> = cliente.map { c -> c?.correos?.joinToString(", ") { it.correoElectronico }.orEmpty() }
    val telefono: LiveData<String> = cliente.map { c -> c?.telefonos?.joinToString(", ") { it.numeroTelefono }.orEmpty() }
    val direccion: LiveData<String> = cliente.map { it?.direccion.orEmpty() }
    val tieneCorreo: LiveData<Boolean> = correo.map { it.isNotEmpty() }

    // Destino con el id del cliente ligado.
    private val _navigationEvent = MutableLiveData<Event<Pair<PerfilDestino, Long>>>()
    val navigationEvent: LiveData<Event<Pair<PerfilDestino, Long>>> get() = _navigationEvent

    private val _sinSesionEvent = MutableLiveData<Event<Unit>>()
    val sinSesionEvent: LiveData<Event<Unit>> get() = _sinSesionEvent

    init {
        viewModelScope.launch {
            authRepository.observarSesion().collect { usuario ->
                if (usuario == null) {
                    _sinSesionEvent.value = Event(Unit)
                } else {
                    cargar()
                }
            }
        }
    }

    fun cargar() {
        val clienteId = authRepository.observarSesion().value?.clienteId
        if (clienteId == null) {
            _state.value = PerfilClienteUiState.Error
            return
        }
        _state.value = PerfilClienteUiState.Loading
        viewModelScope.launch {
            llamadaSegura { clienteRepository.obtenerCliente(clienteId) }.fold(
                onSuccess = { _state.value = PerfilClienteUiState.Success(it) },
                onFailure = { _state.value = PerfilClienteUiState.Error }
            )
        }
    }

    fun onAcceso(destino: PerfilDestino) {
        val actual = _state.value as? PerfilClienteUiState.Success ?: return
        _navigationEvent.value = Event(destino to actual.cliente.id)
    }

    // La sesión pasa a null y el colector de init manda al Login.
    fun cerrarSesion() {
        authRepository.cerrarSesion()
    }
}
