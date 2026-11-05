package com.example.triplejardines7.vistamodelo.visita

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.usuario.Jardinero
import com.example.triplejardines7.modelo.visita.CampoVisita
import com.example.triplejardines7.modelo.visita.DatosVisita
import com.example.triplejardines7.modelo.visita.HorarioOcupadoException
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Jardín del menú desplegable, con el nombre de su cliente.
data class OpcionJardin(
    val jardin: Jardin,
    val nombreCliente: String
)

// Pedidos al Fragment para abrir los selectores, con el valor actual (null si aún no se elige).
data class SelectorFecha(val fecha: LocalDate?)
data class SelectorHora(val hora: LocalTime?)

// Alta de visita. Si se abre desde el detalle de un jardín, ese jardín ya viene elegido.
class VisitaFormViewModel : ViewModel() {

    private val repositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private var jardinInicialAplicado = false

    // Opciones de los menús desplegables; el Fragment las convierte en texto.
    val jardines: LiveData<List<OpcionJardin>> = MediatorLiveData<List<OpcionJardin>>().also { opciones ->
        opciones.addSource(jardinRepositorio.jardines) { opciones.value = armarOpciones() }
        opciones.addSource(clienteRepositorio.clientes) { opciones.value = armarOpciones() }
    }

    val jardineros: LiveData<List<Jardinero>> = AppModule.provideUsuarioRepository().jardineros

    private val _jardin = MutableLiveData<OpcionJardin?>(null)
    val jardin: LiveData<OpcionJardin?> get() = _jardin

    // La zona de la visita es la de su jardín; se muestra sin editarse.
    val zona: LiveData<String> = _jardin.map { it?.jardin?.zona.orEmpty() }

    private val _jardinero = MutableLiveData<Jardinero?>(null)
    val jardinero: LiveData<Jardinero?> get() = _jardinero

    // Fecha y hora se eligen con los selectores de Material (los abre el Fragment).
    private val _fecha = MutableLiveData<LocalDate?>(null)
    val fechaTexto: LiveData<String> = _fecha.map { it?.let(::formatearFecha).orEmpty() }

    private val _hora = MutableLiveData<LocalTime?>(null)
    val horaTexto: LiveData<String> = _hora.map { it?.let(::formatearHora).orEmpty() }

    private val _elegirFecha = MutableLiveData<Event<SelectorFecha>>()
    val elegirFechaEvent: LiveData<Event<SelectorFecha>> get() = _elegirFecha

    private val _elegirHora = MutableLiveData<Event<SelectorHora>>()
    val elegirHoraEvent: LiveData<Event<SelectorHora>> get() = _elegirHora

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoVisita, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoVisita, ErrorCampo>> get() = _errores

    private val _horarioOcupado = MutableLiveData(false)
    val horarioOcupado: LiveData<Boolean> get() = _horarioOcupado

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    // jardinId es el jardín que viene elegido, o null si se abrió desde la Agenda.
    fun prepararAlta(jardinId: Int?) {
        if (jardinInicialAplicado) return
        jardinInicialAplicado = true
        jardinId?.let { jardinRepositorio.buscarJardin(it) }?.let { _jardin.value = opcionDe(it) }
    }

    fun onJardinSeleccionado(opcion: OpcionJardin) {
        _jardin.value = opcion
    }

    fun onJardineroSeleccionado(jardinero: Jardinero) {
        _jardinero.value = jardinero
    }

    fun onElegirFecha() {
        _elegirFecha.value = Event(SelectorFecha(_fecha.value))
    }

    fun onFechaElegida(fecha: LocalDate) {
        _fecha.value = fecha
    }

    fun onElegirHora() {
        _elegirHora.value = Event(SelectorHora(_hora.value))
    }

    fun onHoraElegida(hora: LocalTime) {
        _hora.value = hora
    }

    fun guardar() {
        val datos = DatosVisita(
            jardinId = _jardin.value?.jardin?.id,
            jardineroId = _jardinero.value?.id,
            fecha = _fecha.value,
            hora = _hora.value
        )

        val erroresEncontrados = datos.validar(LocalDateTime.now())
        _horarioOcupado.value = false
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarVisita(datos.aVisita())
            _guardado.value = Event(Unit)
        } catch (e: HorarioOcupadoException) {
            _horarioOcupado.value = true
        } catch (e: Exception) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun armarOpciones() = jardinRepositorio.jardines.value.orEmpty().map { opcionDe(it) }

    private fun opcionDe(jardin: Jardin) =
        OpcionJardin(jardin, clienteRepositorio.buscarCliente(jardin.clienteId)?.nombres?.nombreCompleto.orEmpty())
}
