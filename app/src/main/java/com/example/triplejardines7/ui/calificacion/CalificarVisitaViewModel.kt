package com.example.triplejardines7.ui.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.CalificacionRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.CampoCalificacion
import com.example.triplejardines7.domain.DatosCalificacion
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.Visita
import com.example.triplejardines7.domain.VisitaYaCalificadaException
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import com.example.triplejardines7.ui.visita.formatearFechaHora
import kotlinx.coroutines.launch
import java.time.LocalDateTime

sealed interface CalificarVisitaUiState {
    object Loading : CalificarVisitaUiState
    object Idle : CalificarVisitaUiState
    data class Invalido(val errores: Map<CampoCalificacion, ErrorCampo>) : CalificarVisitaUiState
    object Guardando : CalificarVisitaUiState
    object Guardado : CalificarVisitaUiState
    object YaCalificada : CalificarVisitaUiState
    object ErrorGuardar : CalificarVisitaUiState
    object Error : CalificarVisitaUiState
}

// Cómo se cierra la pantalla: con la calificación guardada o sin calificar.
enum class CierreCalificacion {
    GUARDADA,
    OMITIDA
}

// Calificar una visita realizada (módulo 11): de 1 a 5 estrellas y comentario opcional.
// Solo visitas realizadas y sin calificación; una por visita (decisión del 23/10/2026).
class CalificarVisitaViewModel(
    private val calificacionRepository: CalificacionRepository,
    private val visitaRepository: VisitaRepository,
    private val jardinRepository: JardinRepository,
    private val jardineroRepository: JardineroRepository,
    private val visitaId: Long
) : ViewModel() {

    private val _state = MutableLiveData<CalificarVisitaUiState>(CalificarVisitaUiState.Loading)
    val state: LiveData<CalificarVisitaUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is CalificarVisitaUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is CalificarVisitaUiState.Error }
    val hasVisita: LiveData<Boolean> = _state.map {
        it !is CalificarVisitaUiState.Loading && it !is CalificarVisitaUiState.Error
    }
    val isSaving: LiveData<Boolean> = _state.map { it is CalificarVisitaUiState.Guardando }

    // Tarjeta de la visita.
    private val _fechaHora = MutableLiveData("")
    val fechaHora: LiveData<String> get() = _fechaHora
    private val _nombreJardin = MutableLiveData("")
    val nombreJardin: LiveData<String> get() = _nombreJardin
    private val _nombreJardinero = MutableLiveData("")
    val nombreJardinero: LiveData<String> get() = _nombreJardinero

    // Doble vía: estrellas de la RatingBar (0 = sin elegir) y comentario.
    val estrellas = MutableLiveData(0f)
    val comentario = MutableLiveData("")

    // El aviso de estrellas se ve después de intentar enviar sin ellas y se quita al elegirlas.
    val errorEstrellas: LiveData<Boolean> = MediatorLiveData<Boolean>().apply {
        val actualizar = {
            val invalido = _state.value as? CalificarVisitaUiState.Invalido
            value = invalido?.errores?.containsKey(CampoCalificacion.ESTRELLAS) == true &&
                (estrellas.value ?: 0f) < 1f
        }
        addSource(_state) { actualizar() }
        addSource(estrellas) { actualizar() }
    }

    private val _cerrarEvent = MutableLiveData<Event<CierreCalificacion>>()
    val cerrarEvent: LiveData<Event<CierreCalificacion>> get() = _cerrarEvent

    init {
        cargar()
    }

    fun cargar() {
        _state.value = CalificarVisitaUiState.Loading
        viewModelScope.launch {
            val visita: Visita? = llamadaSegura { visitaRepository.obtenerVisita(visitaId) }.getOrNull()
            val calificada = llamadaSegura { calificacionRepository.estaCalificada(visitaId) }.getOrNull()
            if (visita == null || visita.estado != EstadoVisita.REALIZADA || calificada != false) {
                _state.value = CalificarVisitaUiState.Error
                return@launch
            }
            val jardin = llamadaSegura { jardinRepository.obtenerJardin(visita.jardinId) }.getOrNull()
            val jardinero = llamadaSegura { jardineroRepository.obtenerJardinero(visita.jardineroId) }.getOrNull()
            _fechaHora.value = formatearFechaHora(visita.fecha, visita.hora)
            _nombreJardin.value = jardin?.nombre.orEmpty()
            _nombreJardinero.value = jardinero?.nombre.orEmpty()
            _state.value = CalificarVisitaUiState.Idle
        }
    }

    fun enviar() {
        val actual = _state.value
        if (actual is CalificarVisitaUiState.Guardando || actual is CalificarVisitaUiState.Loading ||
            actual is CalificarVisitaUiState.Error || actual is CalificarVisitaUiState.Guardado
        ) return

        val datos = DatosCalificacion(
            visitaId = visitaId,
            estrellas = (estrellas.value ?: 0f).toInt(),
            comentario = comentario.value.orEmpty()
        )
        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = CalificarVisitaUiState.Invalido(errores)
            return
        }

        _state.value = CalificarVisitaUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { calificacionRepository.calificarVisita(datos.aCalificacion(LocalDateTime.now())) }.fold(
                onSuccess = {
                    _state.value = CalificarVisitaUiState.Guardado
                    _cerrarEvent.value = Event(CierreCalificacion.GUARDADA)
                },
                onFailure = {
                    _state.value = if (it is VisitaYaCalificadaException) {
                        CalificarVisitaUiState.YaCalificada
                    } else {
                        CalificarVisitaUiState.ErrorGuardar
                    }
                }
            )
        }
    }

    // Sin guardar: la visita queda en "Por calificar".
    fun omitir() {
        if (_state.value is CalificarVisitaUiState.Guardando) return
        _cerrarEvent.value = Event(CierreCalificacion.OMITIDA)
    }
}
