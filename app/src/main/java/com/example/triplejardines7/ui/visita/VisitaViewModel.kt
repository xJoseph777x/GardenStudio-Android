package com.example.triplejardines7.ui.visita

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.Visita
import com.example.triplejardines7.domain.mismaZona
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

// Fila de la agenda: la visita con los nombres de su jardín, cliente y jardinero, y la zona del jardín.
// atrasada y registrable se calculan con la fecha de hoy (módulo 8).
data class FilaVisita(
    val visita: Visita,
    val nombreJardin: String,
    val nombreCliente: String,
    val zona: String,
    val nombreJardinero: String,
    val atrasada: Boolean,
    val registrable: Boolean
)

sealed interface VisitaUiState {
    object Loading : VisitaUiState
    data class Success(val filas: List<FilaVisita>) : VisitaUiState
    object Empty : VisitaUiState
    object Error : VisitaUiState
}

sealed interface VisitaNavegacion {
    object Nueva : VisitaNavegacion
    data class Reasignar(val visitaId: Long) : VisitaNavegacion
    data class Registrar(val visitaId: Long) : VisitaNavegacion
}

enum class VisitaMensaje {
    CANCELADA,
    ERROR_CANCELAR
}

// Agenda (módulo 7): todas las visitas programadas, por fecha y hora; las atrasadas sin registrar
// salen primero y marcadas (decisión del 23/10/2026, módulo 8). Con soloPorRegistrar (tarjeta
// "Registro de visitas" del menú) solo se ven las de hoy y las atrasadas. Con jardineroId (usuario
// con rol Jardinero, fase 4) solo las suyas.
class VisitaViewModel(
    private val visitaRepository: VisitaRepository,
    private val jardinRepository: JardinRepository,
    private val clienteRepository: ClienteRepository,
    private val jardineroRepository: JardineroRepository,
    val soloPorRegistrar: Boolean,
    private val jardineroId: Long? = null
) : ViewModel() {

    private val _state = MutableLiveData<VisitaUiState>(VisitaUiState.Loading)
    val state: LiveData<VisitaUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is VisitaUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is VisitaUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is VisitaUiState.Empty }

    // Zonas de las visitas que se muestran, para el filtro; null en el filtro = todas.
    private val _zonas = MutableLiveData<List<String>>(emptyList())
    val zonas: LiveData<List<String>> get() = _zonas

    private val _filtroZona = MutableLiveData<String?>(null)
    val filtroZona: LiveData<String?> get() = _filtroZona

    private val _navigationEvent = MutableLiveData<Event<VisitaNavegacion>>()
    val navigationEvent: LiveData<Event<VisitaNavegacion>> get() = _navigationEvent

    private val _mensajeEvent = MutableLiveData<Event<VisitaMensaje>>()
    val mensajeEvent: LiveData<Event<VisitaMensaje>> get() = _mensajeEvent

    private var filas: List<FilaVisita> = emptyList()
    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola al programar, reasignar o cancelar (Flow de los repositorios).
    fun cargar() {
        observacion?.cancel()
        _state.value = VisitaUiState.Loading
        observacion = viewModelScope.launch {
            combine(
                visitaRepository.observarVisitas(),
                jardinRepository.observarTodosLosJardines(),
                clienteRepository.observarClientes(),
                jardineroRepository.observarJardineros()
            ) { visitas, jardines, clientes, jardineros ->
                val hoy = LocalDate.now()
                val jardinPorId = jardines.associateBy { it.id }
                val clientePorId = clientes.associateBy { it.id }
                val jardineroPorId = jardineros.associateBy { it.id }
                visitas
                    .filter { it.estado == EstadoVisita.PROGRAMADA }
                    .filter { !soloPorRegistrar || it.sePuedeRegistrar(hoy) }
                    .filter { jardineroId == null || it.jardineroId == jardineroId }
                    .map { visita ->
                        val jardin = jardinPorId[visita.jardinId]
                        FilaVisita(
                            visita = visita,
                            nombreJardin = jardin?.nombre.orEmpty(),
                            nombreCliente = jardin?.let { clientePorId[it.clienteId] }
                                ?.nombres?.nombreCompleto.orEmpty(),
                            zona = jardin?.zona.orEmpty(),
                            nombreJardinero = jardineroPorId[visita.jardineroId]?.nombre.orEmpty(),
                            atrasada = visita.estaAtrasada(hoy),
                            registrable = visita.sePuedeRegistrar(hoy)
                        )
                    }
            }
                .catch { _state.value = VisitaUiState.Error }
                .collect {
                    filas = it
                    _zonas.value = it.map { fila -> fila.zona.trim() }
                        .filter { zona -> zona.isNotEmpty() }
                        .distinctBy { zona -> zona.lowercase() }
                        .sortedBy { zona -> zona.lowercase() }
                    publicar()
                }
        }
    }

    fun onZonaSeleccionada(zona: String?) {
        _filtroZona.value = zona
        val actual = _state.value
        if (actual is VisitaUiState.Success || actual is VisitaUiState.Empty) publicar()
    }

    fun onNuevaVisita() {
        _navigationEvent.value = Event(VisitaNavegacion.Nueva)
    }

    fun onReasignar(visitaId: Long) {
        _navigationEvent.value = Event(VisitaNavegacion.Reasignar(visitaId))
    }

    fun onRegistrar(visitaId: Long) {
        _navigationEvent.value = Event(VisitaNavegacion.Registrar(visitaId))
    }

    // El Fragment pide confirmación antes de llamar aquí.
    fun onCancelarVisita(visitaId: Long) {
        viewModelScope.launch {
            llamadaSegura { visitaRepository.cancelarVisita(visitaId) }.fold(
                onSuccess = { _mensajeEvent.value = Event(VisitaMensaje.CANCELADA) },
                onFailure = { _mensajeEvent.value = Event(VisitaMensaje.ERROR_CANCELAR) }
            )
        }
    }

    private fun publicar() {
        val zona = _filtroZona.value
        val visibles = if (zona == null) filas else filas.filter { mismaZona(it.zona, zona) }
        _state.value = if (visibles.isEmpty()) VisitaUiState.Empty else VisitaUiState.Success(visibles)
    }
}
