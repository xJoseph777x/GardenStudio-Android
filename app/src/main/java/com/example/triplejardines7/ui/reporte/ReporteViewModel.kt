package com.example.triplejardines7.ui.reporte

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ReporteRepository
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.PeriodoReporte
import com.example.triplejardines7.domain.Reporte
import com.example.triplejardines7.ui.visita.formatearFecha
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface ReporteUiState {
    object Loading : ReporteUiState
    data class Success(val reporte: Reporte) : ReporteUiState
    object Error : ReporteUiState
}

// Reportes (módulo 13): seis indicadores del periodo de calendario elegido; al abrir, "Este mes"
// (decisión del 23/10/2026).
class ReporteViewModel(
    private val reporteRepository: ReporteRepository
) : ViewModel() {

    private val _state = MutableLiveData<ReporteUiState>(ReporteUiState.Loading)
    val state: LiveData<ReporteUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is ReporteUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is ReporteUiState.Error }
    val hasReporte: LiveData<Boolean> = _state.map { it is ReporteUiState.Success }

    private val _periodo = MutableLiveData(PeriodoReporte.MES)
    val periodo: LiveData<PeriodoReporte> get() = _periodo

    // Fechas del periodo, para "Del ... al ...".
    val inicio: LiveData<String> = _periodo.map { formatearFecha(it.rango(LocalDate.now()).first) }
    val fin: LiveData<String> = _periodo.map { formatearFecha(it.rango(LocalDate.now()).second) }

    private val reporte: LiveData<Reporte?> = _state.map { (it as? ReporteUiState.Success)?.reporte }
    val jardinesAtendidos: LiveData<String> = reporte.map { it?.jardinesAtendidos?.toString().orEmpty() }
    val visitasRealizadas: LiveData<String> = reporte.map { it?.visitasRealizadas?.toString().orEmpty() }
    val ingresos: LiveData<String> = reporte.map { it?.let { r -> Dinero.formatear(r.ingresosCentavos) }.orEmpty() }
    val insumosConsumidos: LiveData<String> = reporte.map { it?.insumosConsumidos?.toString().orEmpty() }
    val jardinerosActivos: LiveData<String> = reporte.map { it?.jardinerosActivos?.toString().orEmpty() }
    val serviciosPendientes: LiveData<String> = reporte.map { it?.serviciosPendientes?.toString().orEmpty() }

    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se recalcula sola con cada registro, pago, consumo o visita (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = ReporteUiState.Loading
        val periodo = _periodo.value ?: PeriodoReporte.MES
        observacion = viewModelScope.launch {
            reporteRepository.observarReporte(periodo)
                .catch { _state.value = ReporteUiState.Error }
                .collect { _state.value = ReporteUiState.Success(it) }
        }
    }

    fun onPeriodoSeleccionado(periodo: PeriodoReporte) {
        if (_periodo.value == periodo) return
        _periodo.value = periodo
        cargar()
    }
}
