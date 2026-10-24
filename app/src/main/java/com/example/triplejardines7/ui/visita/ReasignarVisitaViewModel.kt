package com.example.triplejardines7.ui.visita

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.HorarioOcupadoException
import com.example.triplejardines7.domain.Jardinero
import com.example.triplejardines7.domain.Visita
import com.example.triplejardines7.domain.mismaZona
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Visita a reasignar con su jardín, su jardinero actual y los jardineros que se proponen.
data class DetalleReasignacion(
    val visita: Visita,
    val nombreJardin: String,
    val zona: String,
    val jardineroActual: String,
    val opciones: List<Jardinero>,
    // true: las opciones son de la zona de la visita; false: no hay otros en la zona y se muestran todos.
    val soloZona: Boolean
)

sealed interface ReasignarVisitaUiState {
    object Loading : ReasignarVisitaUiState
    object Idle : ReasignarVisitaUiState
    object SinJardinero : ReasignarVisitaUiState
    object HorarioOcupado : ReasignarVisitaUiState
    object Guardando : ReasignarVisitaUiState
    object Guardado : ReasignarVisitaUiState
    object ErrorGuardar : ReasignarVisitaUiState
    object Error : ReasignarVisitaUiState
}

// Reasignar el jardinero de una visita programada (módulo 7). Se proponen los jardineros de la zona
// del jardín; si no hay otros, todos (decisión del 23/10/2026).
class ReasignarVisitaViewModel(
    private val visitaRepository: VisitaRepository,
    private val jardinRepository: JardinRepository,
    private val jardineroRepository: JardineroRepository,
    private val visitaId: Long
) : ViewModel() {

    private val _state = MutableLiveData<ReasignarVisitaUiState>(ReasignarVisitaUiState.Loading)
    val state: LiveData<ReasignarVisitaUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is ReasignarVisitaUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is ReasignarVisitaUiState.Error }
    val hasVisita: LiveData<Boolean> = _state.map {
        it !is ReasignarVisitaUiState.Loading && it !is ReasignarVisitaUiState.Error
    }
    val isSaving: LiveData<Boolean> = _state.map { it is ReasignarVisitaUiState.Guardando }

    private val _detalle = MutableLiveData<DetalleReasignacion?>(null)
    val detalle: LiveData<DetalleReasignacion?> get() = _detalle

    val fechaHora: LiveData<String> = _detalle.map { d ->
        d?.let { formatearFechaHora(it.visita.fecha, it.visita.hora) }.orEmpty()
    }
    val nombreJardin: LiveData<String> = _detalle.map { it?.nombreJardin.orEmpty() }
    val zona: LiveData<String> = _detalle.map { it?.zona.orEmpty() }
    val jardineroActual: LiveData<String> = _detalle.map { it?.jardineroActual.orEmpty() }
    val soloZona: LiveData<Boolean> = _detalle.map { it?.soloZona ?: true }

    private val _seleccionado = MutableLiveData<Jardinero?>(null)
    val seleccionado: LiveData<Jardinero?> get() = _seleccionado

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    init {
        cargar()
    }

    fun cargar() {
        _state.value = ReasignarVisitaUiState.Loading
        viewModelScope.launch {
            val visita = llamadaSegura { visitaRepository.obtenerVisita(visitaId) }.getOrNull()
            val jardineros = llamadaSegura {
                Result.success(jardineroRepository.observarJardineros().first())
            }.getOrNull()
            // Solo se reasignan visitas programadas.
            if (visita == null || jardineros == null || visita.estado != EstadoVisita.PROGRAMADA) {
                _state.value = ReasignarVisitaUiState.Error
                return@launch
            }
            val jardin = llamadaSegura { jardinRepository.obtenerJardin(visita.jardinId) }.getOrNull()
            val zona = jardin?.zona.orEmpty()
            val otros = jardineros.filter { it.id != visita.jardineroId }
            val deLaZona = otros.filter { mismaZona(it.zona, zona) }
            _detalle.value = DetalleReasignacion(
                visita = visita,
                nombreJardin = jardin?.nombre.orEmpty(),
                zona = zona,
                jardineroActual = jardineros.find { it.id == visita.jardineroId }?.nombre.orEmpty(),
                opciones = deLaZona.ifEmpty { otros },
                soloZona = deLaZona.isNotEmpty()
            )
            _state.value = ReasignarVisitaUiState.Idle
        }
    }

    fun onJardineroSeleccionado(jardinero: Jardinero) {
        _seleccionado.value = jardinero
        if (_state.value != ReasignarVisitaUiState.Guardando) _state.value = ReasignarVisitaUiState.Idle
    }

    fun confirmar() {
        if (_state.value is ReasignarVisitaUiState.Guardando || _detalle.value == null) return
        val jardinero = _seleccionado.value
        if (jardinero == null) {
            _state.value = ReasignarVisitaUiState.SinJardinero
            return
        }

        _state.value = ReasignarVisitaUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { visitaRepository.reasignarVisita(visitaId, jardinero.id) }.fold(
                onSuccess = {
                    _state.value = ReasignarVisitaUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = {
                    _state.value = if (it is HorarioOcupadoException) {
                        ReasignarVisitaUiState.HorarioOcupado
                    } else {
                        ReasignarVisitaUiState.ErrorGuardar
                    }
                }
            )
        }
    }
}
