package com.example.triplejardines7.ui.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.PagoRepository
import com.example.triplejardines7.domain.CampoPago
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.DatosPago
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Pago
import com.example.triplejardines7.domain.TipoPago
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import com.example.triplejardines7.ui.visita.SelectorFecha
import com.example.triplejardines7.ui.visita.formatearFecha
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface PagoFormUiState {
    object Idle : PagoFormUiState
    data class Invalido(val errores: Map<CampoPago, ErrorCampo>) : PagoFormUiState
    object Guardando : PagoFormUiState
    object Guardado : PagoFormUiState
    object ErrorGuardar : PagoFormUiState
}

// Registrar un pago (módulo 10). Mensualidad o compra: se liquida un cargo sin pagar del cliente.
// Servicio adicional: se escriben concepto y monto, y queda como un cargo ya pagado.
// Puede abrirse con un cliente (desde el estado de cuenta) o con un cargo ya elegido.
class PagoFormViewModel(
    private val repository: PagoRepository,
    private val clienteRepository: ClienteRepository,
    private val clienteIdInicial: Long?,
    private val pagoIdInicial: Long?
) : ViewModel() {

    private val _state = MutableLiveData<PagoFormUiState>(PagoFormUiState.Idle)
    val state: LiveData<PagoFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is PagoFormUiState.Guardando }

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> get() = _clientes

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    private val _tipo = MutableLiveData<TipoPago?>(null)
    val tipo: LiveData<TipoPago?> get() = _tipo
    val esServicioAdicional: LiveData<Boolean> = _tipo.map { it == TipoPago.SERVICIO_ADICIONAL }
    val usaCargo: LiveData<Boolean> = _tipo.map { it != null && it != TipoPago.SERVICIO_ADICIONAL }

    // Cargos sin pagar del cliente y del tipo elegidos, del que vence primero al último.
    private var pagos: List<Pago> = emptyList()
    private val _cargos = MutableLiveData<List<Pago>>(emptyList())
    val cargos: LiveData<List<Pago>> get() = _cargos

    private val _cargo = MutableLiveData<Pago?>(null)
    val cargo: LiveData<Pago?> get() = _cargo

    // Solo para servicio adicional (doble vía).
    val concepto = MutableLiveData("")
    val monto = MutableLiveData("")

    // Fecha de pago: hoy por defecto; se cambia con el selector.
    private val _fecha = MutableLiveData<LocalDate?>(LocalDate.now())
    val fechaTexto: LiveData<String> = _fecha.map { it?.let(::formatearFecha).orEmpty() }

    private val _elegirFechaEvent = MutableLiveData<Event<SelectorFecha>>()
    val elegirFechaEvent: LiveData<Event<SelectorFecha>> get() = _elegirFechaEvent

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    private var inicialAplicado = false

    init {
        viewModelScope.launch {
            repository.observarPagos()
                .combine(clienteRepository.observarClientes()) { pagos, clientes -> pagos to clientes }
                .catch { emit(emptyList<Pago>() to emptyList()) }
                .collect { (todos, clientes) ->
                    pagos = todos
                    _clientes.value = clientes
                    if (!inicialAplicado) aplicarInicial(clientes)
                    publicarCargos()
                }
        }
    }

    // Cliente o cargo con los que se abrió la pantalla.
    private fun aplicarInicial(clientes: List<Cliente>) {
        if (clientes.isEmpty()) return
        inicialAplicado = true
        val cargoInicial = pagoIdInicial?.let { id -> pagos.find { it.id == id && !it.pagado } }
        val clienteId = cargoInicial?.clienteId ?: clienteIdInicial
        _cliente.value = clientes.find { it.id == clienteId }
        if (cargoInicial != null) {
            _tipo.value = cargoInicial.tipo
            _cargo.value = cargoInicial
        }
    }

    fun onClienteSeleccionado(cliente: Cliente) {
        if (_cliente.value?.id == cliente.id) return
        _cliente.value = cliente
        _cargo.value = null
        publicarCargos()
        limpiarErrores()
    }

    fun onTipoSeleccionado(tipo: TipoPago) {
        if (_tipo.value == tipo) return
        _tipo.value = tipo
        _cargo.value = null
        publicarCargos()
        limpiarErrores()
    }

    fun onCargoSeleccionado(cargo: Pago) {
        _cargo.value = cargo
        limpiarErrores()
    }

    fun onElegirFecha() {
        _elegirFechaEvent.value = Event(SelectorFecha(_fecha.value))
    }

    fun onFechaElegida(fecha: LocalDate) {
        _fecha.value = fecha
    }

    fun guardar() {
        if (_state.value is PagoFormUiState.Guardando) return

        val datos = DatosPago(
            clienteId = _cliente.value?.id,
            tipo = _tipo.value,
            cargoId = _cargo.value?.id,
            concepto = concepto.value.orEmpty(),
            monto = monto.value.orEmpty(),
            fechaPago = _fecha.value
        )
        val errores = datos.validar(LocalDate.now())
        if (errores.isNotEmpty()) {
            _state.value = PagoFormUiState.Invalido(errores)
            return
        }

        _state.value = PagoFormUiState.Guardando
        viewModelScope.launch {
            val resultado = llamadaSegura {
                val cargoId = datos.cargoId
                val fecha = datos.fechaPago ?: LocalDate.now()
                if (datos.esServicioAdicional || cargoId == null) {
                    repository.agregarCargos(listOf(datos.aServicioPagado())).map { }
                } else {
                    repository.registrarPago(cargoId, fecha).map { }
                }
            }
            resultado.fold(
                onSuccess = {
                    _state.value = PagoFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = PagoFormUiState.ErrorGuardar }
            )
        }
    }

    private fun publicarCargos() {
        val clienteId = _cliente.value?.id
        val tipo = _tipo.value
        _cargos.value = if (clienteId == null || tipo == null || tipo == TipoPago.SERVICIO_ADICIONAL) {
            emptyList()
        } else {
            pagos.filter { it.clienteId == clienteId && it.tipo == tipo && !it.pagado }
                .sortedBy { it.fechaLimite }
        }
    }

    private fun limpiarErrores() {
        if (_state.value is PagoFormUiState.Invalido) _state.value = PagoFormUiState.Idle
    }
}
