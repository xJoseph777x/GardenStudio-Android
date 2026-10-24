package com.example.triplejardines7.ui.usuario

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.UsuarioRepository
import com.example.triplejardines7.domain.CampoUsuario
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.ClienteConCuentaException
import com.example.triplejardines7.domain.DatosUsuario
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.NombreUsuarioRepetidoException
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

sealed interface UsuarioFormUiState {
    object Idle : UsuarioFormUiState
    data class Invalido(val errores: Map<CampoUsuario, ErrorCampo>) : UsuarioFormUiState
    object Guardando : UsuarioFormUiState
    object Guardado : UsuarioFormUiState
    object UsuarioRepetido : UsuarioFormUiState
    object ClienteConCuenta : UsuarioFormUiState
    object ErrorGuardar : UsuarioFormUiState
}

// Alta de usuario (módulo 1, tarea 63). La zona solo se pide al Jardinero y el cliente ligado solo
// al rol Cliente (se proponen los clientes que todavía no tienen cuenta).
class UsuarioFormViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    private val _state = MutableLiveData<UsuarioFormUiState>(UsuarioFormUiState.Idle)
    val state: LiveData<UsuarioFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is UsuarioFormUiState.Guardando }

    // Campos del formulario, enlazados en doble vía (@={viewModel.x}).
    val nombre = MutableLiveData("")
    val apellidoPaterno = MutableLiveData("")
    val apellidoMaterno = MutableLiveData("")
    val nombreUsuario = MutableLiveData("")
    val contrasena = MutableLiveData("")
    val zona = MutableLiveData("")

    private val _rol = MutableLiveData<Rol?>(null)
    val rol: LiveData<Rol?> get() = _rol
    val esJardinero: LiveData<Boolean> = _rol.map { it == Rol.JARDINERO }
    val esCliente: LiveData<Boolean> = _rol.map { it == Rol.CLIENTE }

    private val _clientesSinCuenta = MutableLiveData<List<Cliente>>(emptyList())
    val clientesSinCuenta: LiveData<List<Cliente>> get() = _clientesSinCuenta

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    init {
        viewModelScope.launch {
            combine(clienteRepository.observarClientes(), usuarioRepository.observarUsuarios()) { clientes, usuarios ->
                val conCuenta = usuarios.mapNotNull { it.clienteId }.toSet()
                clientes.filter { it.id !in conCuenta }
            }
                .catch { emit(emptyList()) }
                .collect { _clientesSinCuenta.value = it }
        }
    }

    fun onRolSeleccionado(rol: Rol) {
        _rol.value = rol
        limpiarErrores()
    }

    fun onClienteSeleccionado(cliente: Cliente) {
        _cliente.value = cliente
        limpiarErrores()
    }

    fun guardar() {
        if (_state.value is UsuarioFormUiState.Guardando) return

        val datos = DatosUsuario(
            nombre = nombre.value.orEmpty(),
            apellidoPaterno = apellidoPaterno.value.orEmpty(),
            apellidoMaterno = apellidoMaterno.value.orEmpty(),
            nombreUsuario = nombreUsuario.value.orEmpty(),
            contrasena = contrasena.value.orEmpty(),
            rol = _rol.value,
            zona = zona.value.orEmpty(),
            clienteId = _cliente.value?.id
        )
        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = UsuarioFormUiState.Invalido(errores)
            return
        }

        _state.value = UsuarioFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { usuarioRepository.agregarUsuario(datos.aUsuario()) }.fold(
                onSuccess = {
                    _state.value = UsuarioFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = {
                    _state.value = when (it) {
                        is NombreUsuarioRepetidoException -> UsuarioFormUiState.UsuarioRepetido
                        is ClienteConCuentaException -> UsuarioFormUiState.ClienteConCuenta
                        else -> UsuarioFormUiState.ErrorGuardar
                    }
                }
            )
        }
    }

    private fun limpiarErrores() {
        if (_state.value !is UsuarioFormUiState.Guardando) _state.value = UsuarioFormUiState.Idle
    }
}
