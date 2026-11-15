package com.example.triplejardines7.vistamodelo.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.contrato.EstadoContrato
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

// Contrato no vencido del cliente, para la tarjeta del estado de cuenta.
data class ContratoActivo(
    val tipoServicio: TipoServicio,
    val nombreJardin: String
)

// Datos del estado de cuenta de un cliente.
data class EstadoCuenta(
    val nombreCliente: String,
    val contratos: List<ContratoActivo>,
    val cargadoCentavos: Int,
    val pagadoCentavos: Int,
    val filas: List<FilaPago>
)

// Estado de cuenta de un cliente: cargos exigibles, lo pagado y el adeudo.
class EstadoCuentaViewModel : ViewModel() {

    // El Cliente no ve los botones del personal (tarea 94).
    val esPersonal: Boolean = AppModule.provideAuthRepository().esPersonal

    private val repositorio = AppModule.providePagoRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val contratoRepositorio = AppModule.provideContratoRepository()
    private var clienteId = 0

    // Null si el cliente no existe. Se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val cuenta = MediatorLiveData<EstadoCuenta?>().also { datos ->
        datos.addSource(repositorio.pagos) { armarCuenta() }
        datos.addSource(clienteRepositorio.clientes) { armarCuenta() }
        datos.addSource(jardinRepositorio.jardines) { armarCuenta() }
        datos.addSource(contratoRepositorio.contratos) { armarCuenta() }
    }

    // Empieza cargando hasta que Firestore entrega todos sus datos.
    private val pantalla = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(cuenta) { estado -> datos.value = if (estado == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = pantalla.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = pantalla.map { it == Estado.ERROR }
    val hasCuenta: LiveData<Boolean> = pantalla.map { it == Estado.CON_DATOS }
    val muestraRegistrarPago: LiveData<Boolean> = hasCuenta.map { it && esPersonal }

    val nombreCliente: LiveData<String> = cuenta.map { it?.nombreCliente.orEmpty() }
    val contratos: LiveData<List<ContratoActivo>> = cuenta.map { it?.contratos.orEmpty() }
    val cargado: LiveData<String> = cuenta.map { Dinero.formatear(it?.cargadoCentavos ?: 0) }
    val pagado: LiveData<String> = cuenta.map { Dinero.formatear(it?.pagadoCentavos ?: 0) }
    val adeudo: LiveData<String> = cuenta.map {
        Dinero.formatear((it?.cargadoCentavos ?: 0) - (it?.pagadoCentavos ?: 0))
    }
    val filas: LiveData<List<FilaPago>> = cuenta.map { it?.filas.orEmpty() }
    val sinCargos: LiveData<Boolean> = cuenta.map { it != null && it.filas.isEmpty() }

    private val _irAPagarCargo = MutableLiveData<Event<Int>>()
    val irAPagarCargo: LiveData<Event<Int>> get() = _irAPagarCargo

    private val _irARegistrarPago = MutableLiveData<Event<Int>>()
    val irARegistrarPago: LiveData<Event<Int>> get() = _irARegistrarPago

    fun mostrarEstadoCuenta(id: Int) {
        if (id == clienteId) return
        clienteId = id
        armarCuenta()
    }

    // Solo los cargos sin pagar abren el alta de pago.
    fun onCargoSeleccionado(fila: FilaPago) {
        if (!fila.pago.pagado) _irAPagarCargo.value = Event(fila.pago.id)
    }

    fun onRegistrarPago() {
        _irARegistrarPago.value = Event(clienteId)
    }

    private fun armarCuenta() {
        if (clienteId == 0) return
        // Todavía no llegan de Firestore.
        val clientes = clienteRepositorio.clientes.value ?: return
        val pagos = repositorio.pagos.value ?: return
        val jardines = jardinRepositorio.jardines.value ?: return
        val contratos = contratoRepositorio.contratos.value ?: return

        val cliente = clientes.find { it.id == clienteId }
        if (cliente == null) {
            cuenta.value = null
            return
        }

        val hoy = LocalDate.now()
        val jardinPorId = jardines.associateBy { it.id }
        val exigibles = pagos.filter { it.clienteId == clienteId && it.esExigible(hoy) }
        cuenta.value = EstadoCuenta(
            nombreCliente = cliente.nombres.nombreCompleto,
            contratos = contratos
                .filter { it.clienteId == clienteId && it.estado(hoy) != EstadoContrato.VENCIDO }
                .map { ContratoActivo(it.tipoServicio, jardinPorId[it.jardinId]?.nombre.orEmpty()) },
            cargadoCentavos = exigibles.sumOf { it.montoCentavos },
            pagadoCentavos = exigibles.filter { it.pagado }.sumOf { it.montoCentavos },
            filas = exigibles.map { FilaPago(it, cliente.nombres.nombreCompleto, it.estado(hoy)) }
        )
    }
}
