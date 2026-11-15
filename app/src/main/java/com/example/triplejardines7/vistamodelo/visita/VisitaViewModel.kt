package com.example.triplejardines7.vistamodelo.visita

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.modelo.usuario.mismaZona
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.Visita
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

// Fila de la agenda: la visita con los nombres de su jardín, cliente y jardinero, y la zona del jardín.
data class FilaVisita(
    val visita: Visita,
    val nombreJardin: String,
    val nombreCliente: String,
    val zona: String,
    val nombreJardinero: String,
    val atrasada: Boolean,
    val registrable: Boolean
)

enum class VisitaMensaje {
    CANCELADA,
    ERROR_CANCELAR
}

// Agenda: todas las visitas programadas, por fecha y hora; las atrasadas sin registrar salen marcadas.
// Con soloPorRegistrar (tarjeta "Registro de visitas" del menú) solo se ven las de hoy y las atrasadas.
// Un jardinero con sesión solo ve las suyas.
class VisitaViewModel : ViewModel() {

    private val repositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private var jardineroId: Int? = null

    private val _soloPorRegistrar = MutableLiveData(false)
    val soloPorRegistrar: LiveData<Boolean> get() = _soloPorRegistrar

    private val _filtroZona = MutableLiveData<String?>(null)
    val filtroZona: LiveData<String?> get() = _filtroZona

    // Zonas de las visitas que se muestran, para el filtro; null en el filtro = todas.
    private val _zonas = MutableLiveData<List<String>>(emptyList())
    val zonas: LiveData<List<String>> get() = _zonas

    // La lista se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _filas = MediatorLiveData<List<FilaVisita>>().also { filas ->
        filas.addSource(repositorio.visitas) { armarFilas() }
        filas.addSource(jardinRepositorio.jardines) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
        filas.addSource(usuarioRepositorio.jardineros) { armarFilas() }
        filas.addSource(_soloPorRegistrar) { armarFilas() }
        filas.addSource(_filtroZona) { armarFilas() }
    }
    val filas: LiveData<List<FilaVisita>> get() = _filas

    // Empieza cargando hasta que Firestore entrega los datos.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irANueva = MutableLiveData<Event<Unit>>()
    val irANueva: LiveData<Event<Unit>> get() = _irANueva

    private val _irAReasignar = MutableLiveData<Event<Int>>()
    val irAReasignar: LiveData<Event<Int>> get() = _irAReasignar

    private val _irARegistrar = MutableLiveData<Event<Int>>()
    val irARegistrar: LiveData<Event<Int>> get() = _irARegistrar

    private val _mensaje = MutableLiveData<Event<VisitaMensaje>>()
    val mensaje: LiveData<Event<VisitaMensaje>> get() = _mensaje

    fun mostrarAgenda(soloPorRegistrar: Boolean) {
        jardineroId = AppModule.provideAuthRepository().sesion.value?.takeIf { it.rol == Rol.JARDINERO }?.id
        _soloPorRegistrar.value = soloPorRegistrar
    }

    fun onZonaSeleccionada(zona: String?) {
        _filtroZona.value = zona
    }

    fun onNuevaVisita() {
        _irANueva.value = Event(Unit)
    }

    fun onReasignar(visitaId: Int) {
        _irAReasignar.value = Event(visitaId)
    }

    fun onRegistrar(visitaId: Int) {
        _irARegistrar.value = Event(visitaId)
    }

    // El Fragment pide confirmación antes de llamar aquí.
    fun onCancelarVisita(visitaId: Int) {
        try {
            repositorio.cancelarVisita(visitaId)
            _mensaje.value = Event(VisitaMensaje.CANCELADA)
        } catch (e: Exception) {
            _mensaje.value = Event(VisitaMensaje.ERROR_CANCELAR)
        }
    }

    private fun armarFilas() {
        val visitas = repositorio.visitas.value ?: return
        val hoy = LocalDate.now()
        val jardinPorId = jardinRepositorio.jardines.value.orEmpty().associateBy { it.id }
        val clientePorId = clienteRepositorio.clientes.value.orEmpty().associateBy { it.id }
        val jardineroPorId = usuarioRepositorio.jardineros.value.orEmpty().associateBy { it.id }
        val soloRegistrables = _soloPorRegistrar.value == true

        val todas = visitas
            .filter { it.estado == EstadoVisita.PROGRAMADA }
            .filter { !soloRegistrables || it.sePuedeRegistrar(hoy) }
            .filter { jardineroId == null || it.jardineroId == jardineroId }
            .map { visita ->
                val jardin = jardinPorId[visita.jardinId]
                FilaVisita(
                    visita = visita,
                    nombreJardin = jardin?.nombre.orEmpty(),
                    nombreCliente = jardin?.let { clientePorId[it.clienteId] }?.nombres?.nombreCompleto.orEmpty(),
                    zona = jardin?.zona.orEmpty(),
                    nombreJardinero = jardineroPorId[visita.jardineroId]?.nombre.orEmpty(),
                    atrasada = visita.estaAtrasada(hoy),
                    registrable = visita.sePuedeRegistrar(hoy)
                )
            }

        _zonas.value = todas.map { it.zona.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

        val zona = _filtroZona.value
        _filas.value = if (zona == null) todas else todas.filter { mismaZona(it.zona, zona) }
    }
}
