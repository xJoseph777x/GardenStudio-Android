package com.example.triplejardines7.vistamodelo.contrato

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.contrato.CampoContrato
import com.example.triplejardines7.modelo.contrato.Contrato
import com.example.triplejardines7.modelo.contrato.DatosContrato
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.vistamodelo.Event
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import java.time.LocalDate

enum class FechaContrato {
    INICIO,
    FIN
}

// Pedido al Fragment para abrir el selector de una de las dos fechas, con su valor actual.
data class SelectorFechaContrato(val campo: FechaContrato, val fecha: LocalDate?)

// Alta de contrato. Al guardarlo se generan sus mensualidades.
class ContratoFormViewModel : ViewModel() {

    private val repositorio = AppModule.provideContratoRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()

    val clientes: LiveData<List<Cliente>> = AppModule.provideClienteRepository().clientes

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    // Solo los jardines del cliente elegido.
    val jardines: LiveData<List<Jardin>> = MediatorLiveData<List<Jardin>>().also { lista ->
        lista.addSource(jardinRepositorio.jardines) { lista.value = armarJardines() }
        lista.addSource(_cliente) { lista.value = armarJardines() }
    }

    private val _jardin = MutableLiveData<Jardin?>(null)
    val jardin: LiveData<Jardin?> get() = _jardin

    private val _servicio = MutableLiveData<TipoServicio?>(null)
    val servicio: LiveData<TipoServicio?> get() = _servicio

    val visitas = MutableLiveData("")
    val mensualidad = MutableLiveData("")

    private val _fechaInicio = MutableLiveData<LocalDate?>(null)
    val fechaInicioTexto: LiveData<String> = _fechaInicio.map { it?.let(::formatearFecha).orEmpty() }
    private val _fechaFin = MutableLiveData<LocalDate?>(null)
    val fechaFinTexto: LiveData<String> = _fechaFin.map { it?.let(::formatearFecha).orEmpty() }

    // Cuántas mensualidades se generarán con la vigencia elegida (0 si aún no es válida).
    val numeroMensualidades: LiveData<Int> = MediatorLiveData<Int>().also { numero ->
        numero.addSource(_fechaInicio) { numero.value = contarMensualidades() }
        numero.addSource(_fechaFin) { numero.value = contarMensualidades() }
    }
    val tieneMensualidades: LiveData<Boolean> = numeroMensualidades.map { it > 0 }

    private val _elegirFecha = MutableLiveData<Event<SelectorFechaContrato>>()
    val elegirFechaEvent: LiveData<Event<SelectorFechaContrato>> get() = _elegirFecha

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoContrato, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoContrato, ErrorCampo>> get() = _errores

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    // Al cambiar de cliente se quita el jardín, que era del anterior.
    fun onClienteSeleccionado(cliente: Cliente) {
        if (_cliente.value?.id == cliente.id) return
        _cliente.value = cliente
        _jardin.value = null
        _errores.value = emptyMap()
    }

    fun onJardinSeleccionado(jardin: Jardin) {
        _jardin.value = jardin
        _errores.value = emptyMap()
    }

    fun onServicioSeleccionado(servicio: TipoServicio) {
        _servicio.value = servicio
        _errores.value = emptyMap()
    }

    fun onElegirFechaInicio() {
        _elegirFecha.value = Event(SelectorFechaContrato(FechaContrato.INICIO, _fechaInicio.value))
    }

    fun onElegirFechaFin() {
        _elegirFecha.value = Event(SelectorFechaContrato(FechaContrato.FIN, _fechaFin.value))
    }

    fun onFechaElegida(campo: FechaContrato, fecha: LocalDate) {
        when (campo) {
            FechaContrato.INICIO -> _fechaInicio.value = fecha
            FechaContrato.FIN -> _fechaFin.value = fecha
        }
        _errores.value = emptyMap()
    }

    fun guardar() {
        val datos = DatosContrato(
            clienteId = _cliente.value?.id,
            jardinId = _jardin.value?.id,
            tipoServicio = _servicio.value,
            visitas = visitas.value.orEmpty(),
            fechaInicio = _fechaInicio.value,
            fechaFin = _fechaFin.value,
            mensualidad = mensualidad.value.orEmpty()
        )
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarContrato(datos.aContrato())
            _guardado.value = Event(Unit)
        } catch (e: IllegalArgumentException) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun armarJardines(): List<Jardin> {
        val clienteId = _cliente.value?.id ?: return emptyList()
        return jardinRepositorio.jardines.value.orEmpty().filter { it.clienteId == clienteId }
    }

    private fun contarMensualidades(): Int {
        val inicio = _fechaInicio.value
        val fin = _fechaFin.value
        if (inicio == null || fin == null || !fin.isAfter(inicio)) return 0

        val contratoDePrueba = Contrato(
            clienteId = 0, jardinId = 0, tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL,
            visitasPorMes = 1, fechaInicio = inicio, fechaFin = fin, mensualidadCentavos = 0
        )
        return contratoDePrueba.fechasMensualidad().size
    }
}
