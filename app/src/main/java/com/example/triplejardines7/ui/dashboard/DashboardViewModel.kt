package com.example.triplejardines7.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.DashboardRepository
import com.example.triplejardines7.domain.ResumenDia
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    object Loading : DashboardUiState
    data class Success(val resumen: ResumenDia) : DashboardUiState
    object Error : DashboardUiState
}

// Acceso directo de cada tarjeta a su módulo (mejora aprobada de la referencia).
enum class DashboardDestino {
    AGENDA,
    POR_REGISTRAR,
    PAGOS,
    INVENTARIO,
    PEDIDOS
}

// Resumen del día (módulo 2): seis indicadores de hoy que se actualizan solos.
class DashboardViewModel(private val repository: DashboardRepository) : ViewModel() {

    private val _state = MutableLiveData<DashboardUiState>(DashboardUiState.Loading)
    val state: LiveData<DashboardUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is DashboardUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is DashboardUiState.Error }
    val hasResumen: LiveData<Boolean> = _state.map { it is DashboardUiState.Success }

    private val resumen: LiveData<ResumenDia?> = _state.map { (it as? DashboardUiState.Success)?.resumen }
    val visitasHoy: LiveData<String> = resumen.map { it?.visitasHoy?.toString().orEmpty() }
    val jardinesPendientes: LiveData<String> = resumen.map { it?.jardinesPendientes?.toString().orEmpty() }
    val pagosVencidos: LiveData<String> = resumen.map { it?.pagosVencidos?.toString().orEmpty() }
    val insumosBajos: LiveData<String> = resumen.map { it?.insumosBajos?.toString().orEmpty() }
    val serviciosProximos: LiveData<String> = resumen.map { it?.serviciosProximos?.toString().orEmpty() }
    val actividadesPendientes: LiveData<String> = resumen.map { it?.actividadesPendientes?.toString().orEmpty() }
    // Detalle de "Actividades pendientes".
    val pedidosPendientes: LiveData<Int> = resumen.map { it?.pedidosPendientes ?: 0 }
    val visitasPorCalificar: LiveData<Int> = resumen.map { it?.visitasPorCalificar ?: 0 }

    private val _navigationEvent = MutableLiveData<Event<DashboardDestino>>()
    val navigationEvent: LiveData<Event<DashboardDestino>> get() = _navigationEvent

    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada cambio de los otros módulos (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = DashboardUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarResumen()
                .catch { _state.value = DashboardUiState.Error }
                .collect { _state.value = DashboardUiState.Success(it) }
        }
    }

    // Visitas de hoy y servicios próximos: la Agenda.
    fun onVisitasHoy() = navegar(DashboardDestino.AGENDA)

    fun onServiciosProximos() = navegar(DashboardDestino.AGENDA)

    // Jardines con visitas atrasadas: "Visitas por registrar" (decisión del 23/10/2026).
    fun onJardinesPendientes() = navegar(DashboardDestino.POR_REGISTRAR)

    fun onPagosVencidos() = navegar(DashboardDestino.PAGOS)

    fun onInsumosBajos() = navegar(DashboardDestino.INVENTARIO)

    fun onActividadesPendientes() = navegar(DashboardDestino.PEDIDOS)

    private fun navegar(destino: DashboardDestino) {
        _navigationEvent.value = Event(destino)
    }
}
