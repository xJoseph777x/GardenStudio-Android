package com.example.triplejardines7.ui.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.CalificacionRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.ResumenJardinero
import com.example.triplejardines7.domain.rankingJardineros
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Fila del ranking: posición solo para los que tienen calificaciones (null = sin posición).
data class FilaRanking(
    val resumen: ResumenJardinero,
    val posicion: Int?
)

sealed interface CalificacionUiState {
    object Loading : CalificacionUiState
    data class Success(val filas: List<FilaRanking>) : CalificacionUiState
    object Empty : CalificacionUiState
    object Error : CalificacionUiState
}

sealed interface CalificacionNavegacion {
    object PorCalificar : CalificacionNavegacion
    data class Historial(val jardineroId: Long) : CalificacionNavegacion
}

// Ranking de jardineros (módulo 11): mayor promedio primero (decisión del 23/10/2026).
// También cuenta las visitas realizadas sin calificar, para el botón "Por calificar".
class CalificacionViewModel(
    private val calificacionRepository: CalificacionRepository,
    private val jardineroRepository: JardineroRepository,
    private val visitaRepository: VisitaRepository
) : ViewModel() {

    private val _state = MutableLiveData<CalificacionUiState>(CalificacionUiState.Loading)
    val state: LiveData<CalificacionUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is CalificacionUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is CalificacionUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is CalificacionUiState.Empty }

    private val _porCalificar = MutableLiveData(0)
    val porCalificar: LiveData<Int> get() = _porCalificar

    private val _navigationEvent = MutableLiveData<Event<CalificacionNavegacion>>()
    val navigationEvent: LiveData<Event<CalificacionNavegacion>> get() = _navigationEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada calificación o visita realizada (Flow de los repositorios).
    fun cargar() {
        observacion?.cancel()
        _state.value = CalificacionUiState.Loading
        observacion = viewModelScope.launch {
            combine(
                jardineroRepository.observarJardineros(),
                calificacionRepository.observarCalificaciones(),
                visitaRepository.observarVisitas()
            ) { jardineros, calificaciones, visitas ->
                val calificadas = calificaciones.map { it.visitaId }.toSet()
                val pendientes = visitas.count { it.estado == EstadoVisita.REALIZADA && it.id !in calificadas }
                var posicion = 0
                val filas = rankingJardineros(jardineros, calificaciones).map { resumen ->
                    FilaRanking(resumen, if (resumen.promedio != null) ++posicion else null)
                }
                filas to pendientes
            }
                .catch { _state.value = CalificacionUiState.Error }
                .collect { (filas, pendientes) ->
                    _porCalificar.value = pendientes
                    _state.value = if (filas.isEmpty()) CalificacionUiState.Empty else CalificacionUiState.Success(filas)
                }
        }
    }

    fun onPorCalificar() {
        _navigationEvent.value = Event(CalificacionNavegacion.PorCalificar)
    }

    fun onJardineroSeleccionado(jardineroId: Long) {
        _navigationEvent.value = Event(CalificacionNavegacion.Historial(jardineroId))
    }
}
