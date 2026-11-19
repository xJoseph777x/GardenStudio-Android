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
import com.example.triplejardines7.modelo.contrato.DemasiadasVisitasException
import com.example.triplejardines7.modelo.insumo.leerCantidad
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.usuario.Jardinero
import com.example.triplejardines7.modelo.usuario.mismaZona
import com.example.triplejardines7.modelo.visita.HorarioOcupadoException
import com.example.triplejardines7.vistamodelo.Event
import com.example.triplejardines7.vistamodelo.visita.SelectorHora
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import com.example.triplejardines7.vistamodelo.visita.formatearHora
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class FechaContrato {
    INICIO,
    FIN
}

// Pedido al Fragment para abrir el selector de una de las dos fechas, con su valor actual.
data class SelectorFechaContrato(val campo: FechaContrato, val fecha: LocalDate?)

// Por qué no se pudieron programar las visitas del contrato (tarea 96).
enum class ErrorVisitasContrato {
    HORARIO_OCUPADO,
    DEMASIADAS
}

// Alta de contrato. Al guardarlo se generan sus mensualidades y se programan sus visitas.
class ContratoFormViewModel : ViewModel() {

    private val repositorio = AppModule.provideContratoRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val todosLosJardineros = AppModule.provideUsuarioRepository().jardineros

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

    // Se proponen los jardineros de la zona del jardín elegido; si no hay ninguno, todos (tarea 96).
    val jardineros: LiveData<List<Jardinero>> = MediatorLiveData<List<Jardinero>>().also { lista ->
        lista.addSource(todosLosJardineros) { lista.value = armarJardineros() }
        lista.addSource(_jardin) { lista.value = armarJardineros() }
    }

    private val _jardinero = MutableLiveData<Jardinero?>(null)
    val jardinero: LiveData<Jardinero?> get() = _jardinero

    private val _hora = MutableLiveData<LocalTime?>(null)
    val horaTexto: LiveData<String> = _hora.map { it?.let(::formatearHora).orEmpty() }

    private val _elegirHora = MutableLiveData<Event<SelectorHora>>()
    val elegirHoraEvent: LiveData<Event<SelectorHora>> get() = _elegirHora

    // null si no hubo error al programar las visitas.
    private val _errorVisitas = MutableLiveData<ErrorVisitasContrato?>(null)
    val errorVisitas: LiveData<ErrorVisitasContrato?> get() = _errorVisitas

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

    // Cuántas visitas se programarán en la Agenda (0 si aún faltan datos).
    val numeroVisitas: LiveData<Int> = MediatorLiveData<Int>().also { numero ->
        numero.addSource(_fechaInicio) { numero.value = contarVisitas() }
        numero.addSource(_fechaFin) { numero.value = contarVisitas() }
        numero.addSource(visitas) { numero.value = contarVisitas() }
        numero.addSource(_hora) { numero.value = contarVisitas() }
    }
    val tieneVisitas: LiveData<Boolean> = numeroVisitas.map { it > 0 }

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

    // Al cambiar de cliente se quita el jardín, que era del anterior (y con él, el jardinero).
    fun onClienteSeleccionado(cliente: Cliente) {
        if (_cliente.value?.id == cliente.id) return
        _cliente.value = cliente
        _jardin.value = null
        _jardinero.value = null
        limpiarErrores()
    }

    // Al cambiar de jardín se quita el jardinero: puede ser de otra zona.
    fun onJardinSeleccionado(jardin: Jardin) {
        if (_jardin.value?.id != jardin.id) _jardinero.value = null
        _jardin.value = jardin
        limpiarErrores()
    }

    fun onJardineroSeleccionado(jardinero: Jardinero) {
        _jardinero.value = jardinero
        limpiarErrores()
    }

    fun onElegirHora() {
        _elegirHora.value = Event(SelectorHora(_hora.value))
    }

    fun onHoraElegida(hora: LocalTime) {
        _hora.value = hora
        limpiarErrores()
    }

    fun onServicioSeleccionado(servicio: TipoServicio) {
        _servicio.value = servicio
        limpiarErrores()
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
        limpiarErrores()
    }

    fun guardar() {
        val datos = DatosContrato(
            clienteId = _cliente.value?.id,
            jardinId = _jardin.value?.id,
            tipoServicio = _servicio.value,
            visitas = visitas.value.orEmpty(),
            jardineroId = _jardinero.value?.id,
            hora = _hora.value,
            fechaInicio = _fechaInicio.value,
            fechaFin = _fechaFin.value,
            mensualidad = mensualidad.value.orEmpty()
        )
        val erroresEncontrados = datos.validar()
        _errorVisitas.value = null
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarContrato(datos.aContrato(), datos.jardineroId ?: 0, datos.hora ?: LocalTime.MIDNIGHT)
            _guardado.value = Event(Unit)
        } catch (e: HorarioOcupadoException) {
            _errorVisitas.value = ErrorVisitasContrato.HORARIO_OCUPADO
        } catch (e: DemasiadasVisitasException) {
            _errorVisitas.value = ErrorVisitasContrato.DEMASIADAS
        } catch (e: IllegalArgumentException) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun limpiarErrores() {
        _errores.value = emptyMap()
        _errorVisitas.value = null
    }

    private fun armarJardineros(): List<Jardinero> {
        val todos = todosLosJardineros.value.orEmpty()
        val zona = _jardin.value?.zona ?: return todos
        return todos.filter { mismaZona(it.zona, zona) }.ifEmpty { todos }
    }

    private fun armarJardines(): List<Jardin> {
        val clienteId = _cliente.value?.id ?: return emptyList()
        return jardinRepositorio.jardines.value.orEmpty().filter { it.clienteId == clienteId }
    }

    private fun contarMensualidades(): Int = contratoDePrueba(1)?.fechasMensualidad()?.size ?: 0

    // Sin hora todavía, se cuentan también las de hoy.
    private fun contarVisitas(): Int {
        val visitasPorMes = leerCantidad(visitas.value.orEmpty())?.takeIf { it in 1..31 } ?: return 0
        val contrato = contratoDePrueba(visitasPorMes) ?: return 0
        return contrato.visitas(0, _hora.value ?: LocalTime.MAX, LocalDateTime.now()).size
    }

    // Contrato con la vigencia elegida, solo para contar; null si la vigencia aún no es válida.
    private fun contratoDePrueba(visitasPorMes: Int): Contrato? {
        val inicio = _fechaInicio.value
        val fin = _fechaFin.value
        if (inicio == null || fin == null || !fin.isAfter(inicio)) return null

        return Contrato(
            clienteId = 0, jardinId = 0, tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL,
            visitasPorMes = visitasPorMes, fechaInicio = inicio, fechaFin = fin, mensualidadCentavos = 0
        )
    }
}
