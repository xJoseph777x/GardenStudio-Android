package com.example.triplejardines7.vistamodelo.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.contrato.EstadoContrato
import com.example.triplejardines7.modelo.pago.adeudoCentavos
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import com.example.triplejardines7.vistamodelo.contrato.FilaContrato
import java.time.LocalDate

class ClienteDetalleViewModel : ViewModel() {

    private val repositorio = AppModule.provideClienteRepository()
    private val contratoRepositorio = AppModule.provideContratoRepository()
    private val pagoRepositorio = AppModule.providePagoRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private var clienteId = 0

    // El cliente se busca en la lista cada vez que cambia: así aparece aunque Firestore tarde en entregarla.
    private val idElegido = MutableLiveData<Int>()
    private val cliente: LiveData<Cliente?> =
        idElegido.switchMap { id -> repositorio.clientes.map { lista -> lista.find { it.id == id } } }
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(cliente) { encontrado -> datos.value = if (encontrado == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasCliente: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    val nombre: LiveData<String> = cliente.map { it?.nombres?.nombreCompleto.orEmpty() }
    val curp: LiveData<String> = cliente.map { it?.curp.orEmpty() }
    val rfc: LiveData<String> = cliente.map { it?.rfc.orEmpty() }
    val telefonos: LiveData<String> =
        cliente.map { c -> c?.telefonos?.joinToString(", ") { it.numeroTelefono }.orEmpty() }
    val correos: LiveData<String> =
        cliente.map { c -> c?.correos?.joinToString(", ") { it.correoElectronico }.orEmpty() }
    val direccion: LiveData<String> = cliente.map { it?.direccion.orEmpty() }
    val codigoPostal: LiveData<String> = cliente.map { it?.codigoPostal.orEmpty() }

    val tieneCurp: LiveData<Boolean> = curp.map { it.isNotEmpty() }
    val tieneRfc: LiveData<Boolean> = rfc.map { it.isNotEmpty() }
    val tieneCorreos: LiveData<Boolean> = correos.map { it.isNotEmpty() }
    val tieneCodigoPostal: LiveData<Boolean> = codigoPostal.map { it.isNotEmpty() }

    private val _verJardines = MutableLiveData<Event<Int>>()
    val verJardinesEvent: LiveData<Event<Int>> get() = _verJardines

    private val _verPortafolio = MutableLiveData<Event<Int>>()
    val verPortafolioEvent: LiveData<Event<Int>> get() = _verPortafolio

    private val _verEstadoCuenta = MutableLiveData<Event<Int>>()
    val verEstadoCuentaEvent: LiveData<Event<Int>> get() = _verEstadoCuenta

    // Contratos no vencidos del cliente y su adeudo; se vuelven a armar cuando cambia cualquier fuente.
    private val _adeudo = MutableLiveData(Dinero.formatear(0))
    val adeudo: LiveData<String> get() = _adeudo

    private val _contratosActivos = MediatorLiveData<List<FilaContrato>>().also { lista ->
        lista.addSource(contratoRepositorio.contratos) { armarContratosYAdeudo() }
        lista.addSource(pagoRepositorio.pagos) { armarContratosYAdeudo() }
        lista.addSource(jardinRepositorio.jardines) { armarContratosYAdeudo() }
    }
    val contratosActivos: LiveData<List<FilaContrato>> get() = _contratosActivos
    val sinContratos: LiveData<Boolean> = _contratosActivos.map { it.isEmpty() }

    fun mostrarCliente(id: Int) {
        if (id == clienteId) return
        clienteId = id
        idElegido.value = id
        armarContratosYAdeudo()
    }

    fun onVerJardines() {
        _verJardines.value = Event(clienteId)
    }

    fun onVerPortafolio() {
        _verPortafolio.value = Event(clienteId)
    }

    fun onVerEstadoCuenta() {
        _verEstadoCuenta.value = Event(clienteId)
    }

    private fun armarContratosYAdeudo() {
        if (clienteId == 0) return
        val hoy = LocalDate.now()
        val jardinPorId = jardinRepositorio.jardines.value.orEmpty().associateBy { it.id }

        _contratosActivos.value = contratoRepositorio.contratos.value.orEmpty()
            .filter { it.clienteId == clienteId && it.estado(hoy) != EstadoContrato.VENCIDO }
            .map { FilaContrato(it, "", jardinPorId[it.jardinId]?.nombre.orEmpty(), it.estado(hoy)) }
        _adeudo.value = Dinero.formatear(
            pagoRepositorio.pagos.value.orEmpty().filter { it.clienteId == clienteId }.adeudoCentavos(hoy)
        )
    }
}
