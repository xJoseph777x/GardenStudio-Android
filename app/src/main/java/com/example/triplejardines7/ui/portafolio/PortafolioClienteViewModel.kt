package com.example.triplejardines7.ui.portafolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.PortafolioRepository
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.domain.TrabajoPortafolio
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

sealed interface PortafolioClienteUiState {
    object Loading : PortafolioClienteUiState
    // Trabajos del jardín elegido; puede venir vacía si ese jardín no tiene trabajos con fotos.
    data class Success(val trabajos: List<TrabajoPortafolio>) : PortafolioClienteUiState
    object SinJardines : PortafolioClienteUiState
    object Error : PortafolioClienteUiState
}

// Portafolio del cliente, "Mi jardín" (módulo 12): los trabajos de uno de sus jardines, por fecha.
// Se abre desde el detalle del cliente (tarea 60) y desde el perfil del cliente con sesión (tarea 63).
class PortafolioClienteViewModel(
    private val portafolioRepository: PortafolioRepository,
    private val jardinRepository: JardinRepository,
    private val clienteRepository: ClienteRepository,
    private val clienteId: Long
) : ViewModel() {

    private val _state = MutableLiveData<PortafolioClienteUiState>(PortafolioClienteUiState.Loading)
    val state: LiveData<PortafolioClienteUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PortafolioClienteUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PortafolioClienteUiState.Error }
    val sinJardines: LiveData<Boolean> = _state.map { it is PortafolioClienteUiState.SinJardines }
    val hasJardin: LiveData<Boolean> = _state.map { it is PortafolioClienteUiState.Success }
    val sinTrabajos: LiveData<Boolean> = _state.map {
        it is PortafolioClienteUiState.Success && it.trabajos.isEmpty()
    }

    private val _jardines = MutableLiveData<List<Jardin>>(emptyList())
    val jardines: LiveData<List<Jardin>> get() = _jardines

    private val _jardinSeleccionado = MutableLiveData<Jardin?>(null)
    val jardinSeleccionado: LiveData<Jardin?> get() = _jardinSeleccionado
    val nombreJardin: LiveData<String> = _jardinSeleccionado.map { it?.nombre.orEmpty() }
    val direccion: LiveData<String> = _jardinSeleccionado.map { it?.direccion.orEmpty() }

    private var trabajos: List<TrabajoPortafolio> = emptyList()
    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada jardín, registro o destacado nuevo.
    fun cargar() {
        observacion?.cancel()
        _state.value = PortafolioClienteUiState.Loading
        observacion = viewModelScope.launch {
            if (llamadaSegura { clienteRepository.obtenerCliente(clienteId) }.isFailure) {
                _state.value = PortafolioClienteUiState.Error
                return@launch
            }
            combine(
                jardinRepository.observarJardines(clienteId),
                portafolioRepository.observarTrabajos()
            ) { jardines, todos -> jardines to todos }
                .catch { _state.value = PortafolioClienteUiState.Error }
                .collect { (jardines, todos) ->
                    trabajos = todos
                    _jardines.value = jardines
                    // Al abrir se elige el primer jardín; si el elegido ya no está, también.
                    val actual = _jardinSeleccionado.value
                    _jardinSeleccionado.value = jardines.find { it.id == actual?.id } ?: jardines.firstOrNull()
                    publicar()
                }
        }
    }

    fun onJardinSeleccionado(jardin: Jardin) {
        _jardinSeleccionado.value = jardin
        if (_state.value is PortafolioClienteUiState.Success) publicar()
    }

    private fun publicar() {
        val jardin = _jardinSeleccionado.value
        if (jardin == null) {
            _state.value = PortafolioClienteUiState.SinJardines
            return
        }
        // Por fecha, sin poner primero los destacados (decisión de la tarea 60).
        _state.value = PortafolioClienteUiState.Success(
            trabajos.filter { it.jardinId == jardin.id }.sortedByDescending { it.fecha }
        )
    }
}
