package com.example.triplejardines7.ui.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.CalificacionRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.Calificacion
import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.promedio
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

// Calificación recibida, con la fecha y el jardín de su visita.
data class FilaCalificacionJardinero(
    val calificacion: Calificacion,
    val fechaVisita: LocalDate?,
    val nombreJardin: String
)

sealed interface HistorialJardineroUiState {
    object Loading : HistorialJardineroUiState
    data class Success(val filas: List<FilaCalificacionJardinero>) : HistorialJardineroUiState
    object Error : HistorialJardineroUiState
}

// Historial de un jardinero (módulo 11): promedio, cantidad de calificaciones, visitas realizadas
// y sus calificaciones por fecha de la visita, de la más reciente a la más antigua.
class HistorialJardineroViewModel(
    private val calificacionRepository: CalificacionRepository,
    private val jardineroRepository: JardineroRepository,
    private val visitaRepository: VisitaRepository,
    private val jardinRepository: JardinRepository,
    private val jardineroId: Long
) : ViewModel() {

    private val _state = MutableLiveData<HistorialJardineroUiState>(HistorialJardineroUiState.Loading)
    val state: LiveData<HistorialJardineroUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is HistorialJardineroUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is HistorialJardineroUiState.Error }
    val hasJardinero: LiveData<Boolean> = _state.map { it is HistorialJardineroUiState.Success }
    val sinCalificaciones: LiveData<Boolean> = _state.map {
        it is HistorialJardineroUiState.Success && it.filas.isEmpty()
    }

    // Resumen.
    private val _nombreJardinero = MutableLiveData("")
    val nombreJardinero: LiveData<String> get() = _nombreJardinero
    private val _promedio = MutableLiveData<Double?>(null)
    val tienePromedio: LiveData<Boolean> = _promedio.map { it != null }
    val promedioTexto: LiveData<String> = _promedio.map { it?.let { promedio -> formatearPromedio(promedio) }.orEmpty() }
    val promedioEstrellas: LiveData<Float> = _promedio.map { it?.toFloat() ?: 0f }
    private val _cantidad = MutableLiveData(0)
    val cantidad: LiveData<Int> get() = _cantidad
    private val _visitasRealizadas = MutableLiveData(0)
    val visitasRealizadas: LiveData<Int> get() = _visitasRealizadas

    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada calificación nueva.
    fun cargar() {
        observacion?.cancel()
        _state.value = HistorialJardineroUiState.Loading
        observacion = viewModelScope.launch {
            val jardinero = llamadaSegura { jardineroRepository.obtenerJardinero(jardineroId) }.getOrNull()
            if (jardinero == null) {
                _state.value = HistorialJardineroUiState.Error
                return@launch
            }
            _nombreJardinero.value = jardinero.nombre
            combine(
                calificacionRepository.observarCalificaciones(),
                visitaRepository.observarVisitas(),
                jardinRepository.observarTodosLosJardines()
            ) { calificaciones, visitas, jardines ->
                val suyas = calificaciones.filter { it.jardineroId == jardineroId }
                val visitaPorId = visitas.associateBy { it.id }
                val jardinPorId = jardines.associateBy { it.id }
                val filas = suyas
                    .map { calificacion ->
                        val visita = visitaPorId[calificacion.visitaId]
                        FilaCalificacionJardinero(
                            calificacion = calificacion,
                            fechaVisita = visita?.fecha,
                            nombreJardin = visita?.let { jardinPorId[it.jardinId] }?.nombre.orEmpty()
                        )
                    }
                    .sortedWith(
                        compareByDescending<FilaCalificacionJardinero> { it.fechaVisita }
                            .thenByDescending { it.calificacion.fechaHora }
                    )
                val realizadas = visitas.count { it.jardineroId == jardineroId && it.estado == EstadoVisita.REALIZADA }
                Triple(filas, suyas.promedio(), realizadas)
            }
                .catch { _state.value = HistorialJardineroUiState.Error }
                .collect { (filas, promedio, realizadas) ->
                    _promedio.value = promedio
                    _cantidad.value = filas.size
                    _visitasRealizadas.value = realizadas
                    _state.value = HistorialJardineroUiState.Success(filas)
                }
        }
    }
}
