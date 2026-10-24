package com.example.triplejardines7.ui.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.MovimientoInsumo
import com.example.triplejardines7.domain.TipoMovimiento
import com.example.triplejardines7.domain.UnidadInsumo
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Fila del historial: el movimiento con el nombre y la unidad de su insumo, y el jardín de su
// visita si es un consumo (módulo 8).
data class FilaMovimiento(
    val movimiento: MovimientoInsumo,
    val nombreInsumo: String,
    val unidad: UnidadInsumo,
    val jardinVisita: String? = null
)

sealed interface HistorialInsumoUiState {
    object Loading : HistorialInsumoUiState
    data class Success(val filas: List<FilaMovimiento>) : HistorialInsumoUiState
    object Empty : HistorialInsumoUiState
    object Error : HistorialInsumoUiState
}

// Historial de movimientos de todos los insumos, del más reciente al más antiguo (mejora aprobada del módulo 6).
class HistorialInsumoViewModel(
    private val repository: InsumoRepository,
    private val visitaRepository: VisitaRepository,
    private val jardinRepository: JardinRepository
) : ViewModel() {

    private val _state = MutableLiveData<HistorialInsumoUiState>(HistorialInsumoUiState.Loading)
    val state: LiveData<HistorialInsumoUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is HistorialInsumoUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is HistorialInsumoUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is HistorialInsumoUiState.Empty }

    // Tipo de movimiento elegido en el filtro; null muestra todos.
    private val _filtro = MutableLiveData<TipoMovimiento?>(null)
    val filtro: LiveData<TipoMovimiento?> get() = _filtro

    private var filas: List<FilaMovimiento> = emptyList()
    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza solo con cada alta o movimiento (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = HistorialInsumoUiState.Loading
        observacion = viewModelScope.launch {
            combine(
                repository.observarMovimientos(),
                repository.observarInsumos(),
                visitaRepository.observarVisitas(),
                jardinRepository.observarTodosLosJardines()
            ) { movimientos, insumos, visitas, jardines ->
                val porId = insumos.associateBy { it.id }
                val visitaPorId = visitas.associateBy { it.id }
                val jardinPorId = jardines.associateBy { it.id }
                movimientos.mapNotNull { movimiento ->
                    porId[movimiento.insumoId]?.let {
                        val jardin = movimiento.visitaId
                            ?.let { id -> visitaPorId[id] }
                            ?.let { visita -> jardinPorId[visita.jardinId] }
                        FilaMovimiento(movimiento, it.nombre, it.unidad, jardin?.nombre)
                    }
                }
            }
                .catch { _state.value = HistorialInsumoUiState.Error }
                .collect {
                    filas = it
                    publicar()
                }
        }
    }

    fun onFiltroSeleccionado(tipo: TipoMovimiento?) {
        _filtro.value = tipo
        val actual = _state.value
        if (actual is HistorialInsumoUiState.Success || actual is HistorialInsumoUiState.Empty) publicar()
    }

    private fun publicar() {
        val tipo = _filtro.value
        val visibles = if (tipo == null) filas else filas.filter { it.movimiento.tipo == tipo }
        _state.value = if (visibles.isEmpty()) {
            HistorialInsumoUiState.Empty
        } else {
            HistorialInsumoUiState.Success(visibles)
        }
    }
}
