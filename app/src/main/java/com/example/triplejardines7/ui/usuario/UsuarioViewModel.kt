package com.example.triplejardines7.ui.usuario

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.UsuarioRepository
import com.example.triplejardines7.domain.Usuario
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Fila de la lista: el usuario con el nombre de su cliente ligado (solo rol Cliente).
data class FilaUsuario(
    val usuario: Usuario,
    val nombreCliente: String?
)

sealed interface UsuarioUiState {
    object Loading : UsuarioUiState
    data class Success(val filas: List<FilaUsuario>) : UsuarioUiState
    object Empty : UsuarioUiState
    object Error : UsuarioUiState
}

// Usuarios de la app (módulo 1, tarea 63): solo el Administrador abre esta pantalla desde el menú.
class UsuarioViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    private val _state = MutableLiveData<UsuarioUiState>(UsuarioUiState.Loading)
    val state: LiveData<UsuarioUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is UsuarioUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is UsuarioUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is UsuarioUiState.Empty }

    private val _nuevoEvent = MutableLiveData<Event<Unit>>()
    val nuevoEvent: LiveData<Event<Unit>> get() = _nuevoEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada alta (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = UsuarioUiState.Loading
        observacion = viewModelScope.launch {
            combine(usuarioRepository.observarUsuarios(), clienteRepository.observarClientes()) { usuarios, clientes ->
                val clientePorId = clientes.associateBy { it.id }
                usuarios.map { usuario ->
                    FilaUsuario(usuario, usuario.clienteId?.let { clientePorId[it] }?.nombres?.nombreCompleto)
                }
            }
                .catch { _state.value = UsuarioUiState.Error }
                .collect { _state.value = if (it.isEmpty()) UsuarioUiState.Empty else UsuarioUiState.Success(it) }
        }
    }

    fun onNuevoUsuario() {
        _nuevoEvent.value = Event(Unit)
    }
}
