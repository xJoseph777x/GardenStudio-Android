package com.example.triplejardines7.vistamodelo.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.pago.CampoPago
import com.example.triplejardines7.modelo.pago.DatosPago
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.vistamodelo.Event
import com.example.triplejardines7.vistamodelo.visita.SelectorFecha
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import java.time.LocalDate

// Registrar un pago. Mensualidad o compra: se liquida un cargo sin pagar del cliente.
// Servicio adicional: se escriben concepto y monto, y queda como un cargo ya pagado.
// Puede abrirse con un cliente (desde el estado de cuenta) o con un cargo ya elegido.
class PagoFormViewModel : ViewModel() {

    private val repositorio = AppModule.providePagoRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private var inicialAplicado = false

    val clientes: LiveData<List<Cliente>> = clienteRepositorio.clientes

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    private val _tipo = MutableLiveData<TipoPago?>(null)
    val tipo: LiveData<TipoPago?> get() = _tipo
    val esServicioAdicional: LiveData<Boolean> = _tipo.map { it == TipoPago.SERVICIO_ADICIONAL }
    val usaCargo: LiveData<Boolean> = _tipo.map { it != null && it != TipoPago.SERVICIO_ADICIONAL }

    // Cargos sin pagar del cliente y del tipo elegidos, del que vence primero al último.
    val cargos: LiveData<List<Pago>> = MediatorLiveData<List<Pago>>().also { lista ->
        lista.addSource(repositorio.pagos) { lista.value = armarCargos() }
        lista.addSource(_cliente) { lista.value = armarCargos() }
        lista.addSource(_tipo) { lista.value = armarCargos() }
    }

    private val _cargo = MutableLiveData<Pago?>(null)
    val cargo: LiveData<Pago?> get() = _cargo

    // Solo para servicio adicional.
    val concepto = MutableLiveData("")
    val monto = MutableLiveData("")

    // Fecha de pago: hoy por defecto; se cambia con el selector.
    private val _fecha = MutableLiveData<LocalDate?>(LocalDate.now())
    val fechaTexto: LiveData<String> = _fecha.map { it?.let(::formatearFecha).orEmpty() }

    private val _elegirFecha = MutableLiveData<Event<SelectorFecha>>()
    val elegirFechaEvent: LiveData<Event<SelectorFecha>> get() = _elegirFecha

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoPago, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoPago, ErrorCampo>> get() = _errores

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    // Cliente o cargo con los que se abrió la pantalla (null si no vino ninguno).
    fun prepararPago(clienteId: Int?, pagoId: Int?) {
        if (inicialAplicado) return
        inicialAplicado = true

        val cargoInicial = pagoId?.let { repositorio.buscarPago(it) }?.takeIf { !it.pagado }
        val idDelCliente = cargoInicial?.clienteId ?: clienteId
        _cliente.value = idDelCliente?.let { clienteRepositorio.buscarCliente(it) }
        if (cargoInicial != null) {
            _tipo.value = cargoInicial.tipo
            _cargo.value = cargoInicial
        }
    }

    fun onClienteSeleccionado(cliente: Cliente) {
        if (_cliente.value?.id == cliente.id) return
        _cliente.value = cliente
        _cargo.value = null
        _errores.value = emptyMap()
    }

    fun onTipoSeleccionado(tipo: TipoPago) {
        if (_tipo.value == tipo) return
        _tipo.value = tipo
        _cargo.value = null
        _errores.value = emptyMap()
    }

    fun onCargoSeleccionado(cargo: Pago) {
        _cargo.value = cargo
        _errores.value = emptyMap()
    }

    fun onElegirFecha() {
        _elegirFecha.value = Event(SelectorFecha(_fecha.value))
    }

    fun onFechaElegida(fecha: LocalDate) {
        _fecha.value = fecha
    }

    fun guardar() {
        val datos = DatosPago(
            clienteId = _cliente.value?.id,
            tipo = _tipo.value,
            cargoId = _cargo.value?.id,
            concepto = concepto.value.orEmpty(),
            monto = monto.value.orEmpty(),
            fechaPago = _fecha.value
        )
        val erroresEncontrados = datos.validar(LocalDate.now())
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            val cargoId = datos.cargoId
            if (datos.esServicioAdicional || cargoId == null) {
                repositorio.crearCargos(listOf(datos.aServicioPagado()))
            } else {
                repositorio.registrarPago(cargoId, datos.fechaPago ?: LocalDate.now())
            }
            _guardado.value = Event(Unit)
        } catch (e: Exception) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun armarCargos(): List<Pago> {
        val clienteId = _cliente.value?.id
        val tipo = _tipo.value
        if (clienteId == null || tipo == null || tipo == TipoPago.SERVICIO_ADICIONAL) return emptyList()

        return repositorio.pagos.value.orEmpty()
            .filter { it.clienteId == clienteId && it.tipo == tipo && !it.pagado }
            .sortedBy { it.fechaLimite }
    }
}
