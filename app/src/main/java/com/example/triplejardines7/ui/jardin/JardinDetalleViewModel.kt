package com.example.triplejardines7.ui.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.RegistroVisitaRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.domain.RegistroVisita
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

sealed interface JardinDetalleUiState {
    object Loading : JardinDetalleUiState
    data class Success(val jardin: Jardin, val nombreCliente: String) : JardinDetalleUiState
    object Error : JardinDetalleUiState
}

// Fila del historial de mantenimiento: un registro de visita del jardín con el nombre del jardinero.
data class FilaHistorialJardin(
    val registro: RegistroVisita,
    val nombreJardinero: String
)

// Datos y características del jardín (módulo 4), con su historial de mantenimiento (módulo 8).
class JardinDetalleViewModel(
    private val jardinRepository: JardinRepository,
    private val clienteRepository: ClienteRepository,
    private val registroRepository: RegistroVisitaRepository,
    private val visitaRepository: VisitaRepository,
    private val jardineroRepository: JardineroRepository,
    private val jardinId: Long
) : ViewModel() {

    private val _state = MutableLiveData<JardinDetalleUiState>(JardinDetalleUiState.Loading)
    val state: LiveData<JardinDetalleUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is JardinDetalleUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is JardinDetalleUiState.Error }
    val hasJardin: LiveData<Boolean> = _state.map { it is JardinDetalleUiState.Success }

    private val exito: LiveData<JardinDetalleUiState.Success?> =
        _state.map { it as? JardinDetalleUiState.Success }

    val nombre: LiveData<String> = exito.map { it?.jardin?.nombre.orEmpty() }
    val direccion: LiveData<String> = exito.map { it?.jardin?.direccion.orEmpty() }
    val nombreCliente: LiveData<String> = exito.map { it?.nombreCliente.orEmpty() }
    val zona: LiveData<String> = exito.map { it?.jardin?.zona.orEmpty() }
    val superficie: LiveData<String> = exito.map { it?.jardin?.superficieM2?.let(::formatearSuperficie).orEmpty() }
    val descripcion: LiveData<String> = exito.map { it?.jardin?.descripcion.orEmpty() }

    // Los datos opcionales que faltan se ocultan.
    val tieneCliente: LiveData<Boolean> = nombreCliente.map { it.isNotEmpty() }
    val tieneSuperficie: LiveData<Boolean> = superficie.map { it.isNotEmpty() }
    val tieneDescripcion: LiveData<Boolean> = descripcion.map { it.isNotEmpty() }

    // Abre el alta de visita (módulo 7) con este jardín ya elegido; lleva el id del jardín.
    private val _programarVisitaEvent = MutableLiveData<Event<Long>>()
    val programarVisitaEvent: LiveData<Event<Long>> get() = _programarVisitaEvent

    // Registros de las visitas de este jardín, del más reciente al más antiguo; se actualiza solo.
    private val _historial = MutableLiveData<List<FilaHistorialJardin>>(emptyList())
    val historial: LiveData<List<FilaHistorialJardin>> get() = _historial
    val sinHistorial: LiveData<Boolean> = _historial.map { it.isEmpty() }

    init {
        cargar()
        viewModelScope.launch {
            combine(
                registroRepository.observarRegistros(),
                visitaRepository.observarVisitas(),
                jardineroRepository.observarJardineros()
            ) { registros, visitas, jardineros ->
                val visitaPorId = visitas.associateBy { it.id }
                val jardineroPorId = jardineros.associateBy { it.id }
                registros.mapNotNull { registro ->
                    visitaPorId[registro.visitaId]
                        ?.takeIf { it.jardinId == jardinId }
                        ?.let { FilaHistorialJardin(registro, jardineroPorId[it.jardineroId]?.nombre.orEmpty()) }
                }.sortedByDescending { it.registro.fechaHora }
            }
                .catch { emit(emptyList()) }
                .collect { _historial.value = it }
        }
    }

    fun onProgramarVisita() {
        _programarVisitaEvent.value = Event(jardinId)
    }

    fun cargar() {
        _state.value = JardinDetalleUiState.Loading
        viewModelScope.launch {
            llamadaSegura { jardinRepository.obtenerJardin(jardinId) }.fold(
                onSuccess = { jardin ->
                    // Si el cliente no se encuentra, el jardín se muestra igual, sin su nombre.
                    val nombreCliente = llamadaSegura { clienteRepository.obtenerCliente(jardin.clienteId) }
                        .getOrNull()?.nombres?.nombreCompleto.orEmpty()
                    _state.value = JardinDetalleUiState.Success(jardin, nombreCliente)
                },
                onFailure = { _state.value = JardinDetalleUiState.Error }
            )
        }
    }

    // 250.0 se muestra como "250" y 80.5 como "80.5".
    private fun formatearSuperficie(metros: Double): String =
        if (metros % 1.0 == 0.0) metros.toLong().toString() else metros.toString()
}
