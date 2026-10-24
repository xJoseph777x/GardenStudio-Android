package com.example.triplejardines7.ui.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.PagoRepository
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.EstadoPago
import com.example.triplejardines7.domain.Pago
import com.example.triplejardines7.domain.TipoPago
import com.example.triplejardines7.domain.adeudoCentavos
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

// Fila de un cargo: con el nombre del cliente y su estado calculado con la fecha de hoy.
data class FilaPago(
    val pago: Pago,
    val nombreCliente: String,
    val estado: EstadoPago
)

sealed interface PagoUiState {
    object Loading : PagoUiState
    data class Success(val filas: List<FilaPago>) : PagoUiState
    object Empty : PagoUiState
    object Error : PagoUiState
}

sealed interface PagoNavegacion {
    data class EstadoCuenta(val clienteId: Long) : PagoNavegacion
    object Nuevo : PagoNavegacion
}

// Cargos exigibles de todos los clientes (fecha límite hasta el fin de este mes), con el adeudo total
// y filtro por tipo (módulo 10).
class PagoViewModel(
    private val repository: PagoRepository,
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    private val _state = MutableLiveData<PagoUiState>(PagoUiState.Loading)
    val state: LiveData<PagoUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PagoUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PagoUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is PagoUiState.Empty }

    // Adeudo de todos los clientes; no depende del filtro.
    private val _adeudo = MutableLiveData(Dinero.formatear(0))
    val adeudo: LiveData<String> get() = _adeudo

    // Tipo elegido en el filtro; null muestra todos.
    private val _filtro = MutableLiveData<TipoPago?>(null)
    val filtro: LiveData<TipoPago?> get() = _filtro

    private val _navigationEvent = MutableLiveData<Event<PagoNavegacion>>()
    val navigationEvent: LiveData<Event<PagoNavegacion>> get() = _navigationEvent

    private var filas: List<FilaPago> = emptyList()
    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada cargo nuevo o pago (Flow de los repositorios).
    fun cargar() {
        observacion?.cancel()
        _state.value = PagoUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarPagos()
                .combine(clienteRepository.observarClientes()) { pagos, clientes ->
                    val hoy = LocalDate.now()
                    val clientePorId = clientes.associateBy { it.id }
                    val exigibles = pagos.filter { it.esExigible(hoy) }.map {
                        FilaPago(it, clientePorId[it.clienteId]?.nombres?.nombreCompleto.orEmpty(), it.estado(hoy))
                    }
                    pagos.adeudoCentavos(hoy) to exigibles
                }
                .catch { _state.value = PagoUiState.Error }
                .collect { (adeudoCentavos, exigibles) ->
                    _adeudo.value = Dinero.formatear(adeudoCentavos)
                    filas = exigibles
                    publicar()
                }
        }
    }

    fun onFiltroSeleccionado(tipo: TipoPago?) {
        _filtro.value = tipo
        val actual = _state.value
        if (actual is PagoUiState.Success || actual is PagoUiState.Empty) publicar()
    }

    fun onPagoSeleccionado(clienteId: Long) {
        _navigationEvent.value = Event(PagoNavegacion.EstadoCuenta(clienteId))
    }

    fun onNuevoPago() {
        _navigationEvent.value = Event(PagoNavegacion.Nuevo)
    }

    private fun publicar() {
        val tipo = _filtro.value
        val visibles = if (tipo == null) filas else filas.filter { it.pago.tipo == tipo }
        _state.value = if (visibles.isEmpty()) PagoUiState.Empty else PagoUiState.Success(visibles)
    }
}
