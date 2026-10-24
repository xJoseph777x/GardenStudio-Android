package com.example.triplejardines7.ui.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.ContratoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.PagoRepository
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.EstadoContrato
import com.example.triplejardines7.domain.TipoServicio
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

// Contrato no vencido del cliente, para la tarjeta del estado de cuenta.
data class ContratoActivo(
    val tipoServicio: TipoServicio,
    val nombreJardin: String
)

sealed interface EstadoCuentaUiState {
    object Loading : EstadoCuentaUiState
    data class Success(
        val nombreCliente: String,
        val contratos: List<ContratoActivo>,
        val cargadoCentavos: Long,
        val pagadoCentavos: Long,
        val filas: List<FilaPago>
    ) : EstadoCuentaUiState
    object Error : EstadoCuentaUiState
}

sealed interface EstadoCuentaNavegacion {
    data class PagarCargo(val pagoId: Long) : EstadoCuentaNavegacion
    data class RegistrarPago(val clienteId: Long) : EstadoCuentaNavegacion
}

// Estado de cuenta de un cliente (módulo 10): cargos exigibles, lo pagado y el adeudo.
class EstadoCuentaViewModel(
    private val pagoRepository: PagoRepository,
    private val clienteRepository: ClienteRepository,
    private val contratoRepository: ContratoRepository,
    private val jardinRepository: JardinRepository,
    private val clienteId: Long
) : ViewModel() {

    private val _state = MutableLiveData<EstadoCuentaUiState>(EstadoCuentaUiState.Loading)
    val state: LiveData<EstadoCuentaUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is EstadoCuentaUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is EstadoCuentaUiState.Error }
    val hasCuenta: LiveData<Boolean> = _state.map { it is EstadoCuentaUiState.Success }

    private val exito: LiveData<EstadoCuentaUiState.Success?> = _state.map { it as? EstadoCuentaUiState.Success }

    val nombreCliente: LiveData<String> = exito.map { it?.nombreCliente.orEmpty() }
    val contratos: LiveData<List<ContratoActivo>> = exito.map { it?.contratos.orEmpty() }
    val cargado: LiveData<String> = exito.map { Dinero.formatear(it?.cargadoCentavos ?: 0) }
    val pagado: LiveData<String> = exito.map { Dinero.formatear(it?.pagadoCentavos ?: 0) }
    val adeudo: LiveData<String> = exito.map { Dinero.formatear((it?.cargadoCentavos ?: 0) - (it?.pagadoCentavos ?: 0)) }
    val filas: LiveData<List<FilaPago>> = exito.map { it?.filas.orEmpty() }
    val sinCargos: LiveData<Boolean> = exito.map { it != null && it.filas.isEmpty() }

    private val _navigationEvent = MutableLiveData<Event<EstadoCuentaNavegacion>>()
    val navigationEvent: LiveData<Event<EstadoCuentaNavegacion>> get() = _navigationEvent

    init {
        cargar()
    }

    // Se actualiza sola al registrar un pago o crear un contrato (Flow de los repositorios).
    fun cargar() {
        _state.value = EstadoCuentaUiState.Loading
        viewModelScope.launch {
            combine(
                pagoRepository.observarPagos(),
                clienteRepository.observarClientes(),
                contratoRepository.observarContratos(),
                jardinRepository.observarTodosLosJardines()
            ) { pagos, clientes, contratos, jardines ->
                val cliente = clientes.find { it.id == clienteId } ?: return@combine EstadoCuentaUiState.Error
                val hoy = LocalDate.now()
                val jardinPorId = jardines.associateBy { it.id }
                val exigibles = pagos.filter { it.clienteId == clienteId && it.esExigible(hoy) }
                EstadoCuentaUiState.Success(
                    nombreCliente = cliente.nombres.nombreCompleto,
                    contratos = contratos
                        .filter { it.clienteId == clienteId && it.estado(hoy) != EstadoContrato.VENCIDO }
                        .map { ContratoActivo(it.tipoServicio, jardinPorId[it.jardinId]?.nombre.orEmpty()) },
                    cargadoCentavos = exigibles.sumOf { it.montoCentavos },
                    pagadoCentavos = exigibles.filter { it.pagado }.sumOf { it.montoCentavos },
                    filas = exigibles.map { FilaPago(it, cliente.nombres.nombreCompleto, it.estado(hoy)) }
                )
            }
                .catch { emit(EstadoCuentaUiState.Error) }
                .collect { _state.value = it }
        }
    }

    // Solo los cargos sin pagar abren el alta de pago.
    fun onCargoSeleccionado(fila: FilaPago) {
        if (!fila.pago.pagado) _navigationEvent.value = Event(EstadoCuentaNavegacion.PagarCargo(fila.pago.id))
    }

    fun onRegistrarPago() {
        _navigationEvent.value = Event(EstadoCuentaNavegacion.RegistrarPago(clienteId))
    }
}
