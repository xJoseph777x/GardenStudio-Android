package com.example.triplejardines7.ui.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.CalificacionRepository
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.Visita
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Visita realizada sin calificación, con los nombres de su jardín, cliente y jardinero.
data class FilaPorCalificar(
    val visita: Visita,
    val nombreJardin: String,
    val nombreCliente: String,
    val nombreJardinero: String
)

sealed interface PorCalificarUiState {
    object Loading : PorCalificarUiState
    data class Success(val filas: List<FilaPorCalificar>) : PorCalificarUiState
    object Empty : PorCalificarUiState
    object Error : PorCalificarUiState
}

// Visitas por calificar (módulo 11): las realizadas sin calificación, de la más reciente a la más
// antigua (decisión del 23/10/2026). Con clienteId ("Calificar servicios" del perfil del cliente,
// fase 4) solo las de sus jardines.
class PorCalificarViewModel(
    private val visitaRepository: VisitaRepository,
    private val calificacionRepository: CalificacionRepository,
    private val jardinRepository: JardinRepository,
    private val clienteRepository: ClienteRepository,
    private val jardineroRepository: JardineroRepository,
    private val clienteId: Long? = null
) : ViewModel() {

    private val _state = MutableLiveData<PorCalificarUiState>(PorCalificarUiState.Loading)
    val state: LiveData<PorCalificarUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PorCalificarUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PorCalificarUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is PorCalificarUiState.Empty }

    // Id de la visita a calificar.
    private val _navigationEvent = MutableLiveData<Event<Long>>()
    val navigationEvent: LiveData<Event<Long>> get() = _navigationEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola: al calificar, la visita sale de la lista.
    fun cargar() {
        observacion?.cancel()
        _state.value = PorCalificarUiState.Loading
        observacion = viewModelScope.launch {
            combine(
                visitaRepository.observarVisitas(),
                calificacionRepository.observarCalificaciones(),
                jardinRepository.observarTodosLosJardines(),
                clienteRepository.observarClientes(),
                jardineroRepository.observarJardineros()
            ) { visitas, calificaciones, jardines, clientes, jardineros ->
                val calificadas = calificaciones.map { it.visitaId }.toSet()
                val jardinPorId = jardines.associateBy { it.id }
                val clientePorId = clientes.associateBy { it.id }
                val jardineroPorId = jardineros.associateBy { it.id }
                visitas
                    .filter { it.estado == EstadoVisita.REALIZADA && it.id !in calificadas }
                    .filter { clienteId == null || jardinPorId[it.jardinId]?.clienteId == clienteId }
                    .sortedWith(compareByDescending<Visita> { it.fecha }.thenByDescending { it.hora })
                    .map { visita ->
                        val jardin = jardinPorId[visita.jardinId]
                        FilaPorCalificar(
                            visita = visita,
                            nombreJardin = jardin?.nombre.orEmpty(),
                            nombreCliente = jardin?.let { clientePorId[it.clienteId] }
                                ?.nombres?.nombreCompleto.orEmpty(),
                            nombreJardinero = jardineroPorId[visita.jardineroId]?.nombre.orEmpty()
                        )
                    }
            }
                .catch { _state.value = PorCalificarUiState.Error }
                .collect {
                    _state.value = if (it.isEmpty()) PorCalificarUiState.Empty else PorCalificarUiState.Success(it)
                }
        }
    }

    fun onCalificar(visitaId: Long) {
        _navigationEvent.value = Event(visitaId)
    }
}
