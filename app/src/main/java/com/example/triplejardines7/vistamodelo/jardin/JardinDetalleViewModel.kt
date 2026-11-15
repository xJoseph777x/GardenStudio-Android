package com.example.triplejardines7.vistamodelo.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.registro.RegistroVisita
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import java.math.BigDecimal

// Fila del historial de mantenimiento: un registro de visita del jardín con el nombre del jardinero.
data class FilaHistorialJardin(
    val registro: RegistroVisita,
    val nombreJardinero: String
)

class JardinDetalleViewModel : ViewModel() {

    // El Cliente no ve los botones del personal (tarea 94).
    val esPersonal: Boolean = AppModule.provideAuthRepository().esPersonal

    private val repositorio = AppModule.provideJardinRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val registroRepositorio = AppModule.provideRegistroVisitaRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private var jardinId = 0

    // El jardín se busca en la lista cada vez que cambia: así aparece aunque Firestore tarde en entregarla.
    private val idElegido = MutableLiveData<Int>()
    private val jardin: LiveData<Jardin?> =
        idElegido.switchMap { id -> repositorio.jardines.map { lista -> lista.find { it.id == id } } }
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(jardin) { encontrado -> datos.value = if (encontrado == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasJardin: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    // El nombre del cliente se vuelve a buscar cuando cambia el jardín o llegan los clientes.
    private val _nombreCliente = MediatorLiveData("").also { nombre ->
        nombre.addSource(jardin) { nombre.value = buscarNombreCliente() }
        nombre.addSource(clienteRepositorio.clientes) { nombre.value = buscarNombreCliente() }
    }
    val nombreCliente: LiveData<String> get() = _nombreCliente

    val nombre: LiveData<String> = jardin.map { it?.nombre.orEmpty() }
    val direccion: LiveData<String> = jardin.map { it?.direccion.orEmpty() }
    val zona: LiveData<String> = jardin.map { it?.zona.orEmpty() }
    val superficie: LiveData<String> =
        jardin.map { it?.superficieCentesimasM2?.let(::formatearSuperficie).orEmpty() }
    val descripcion: LiveData<String> = jardin.map { it?.descripcion.orEmpty() }

    val tieneCliente: LiveData<Boolean> = nombreCliente.map { it.isNotEmpty() }
    val tieneSuperficie: LiveData<Boolean> = superficie.map { it.isNotEmpty() }
    val tieneDescripcion: LiveData<Boolean> = descripcion.map { it.isNotEmpty() }

    private val _programarVisita = MutableLiveData<Event<Int>>()
    val programarVisitaEvent: LiveData<Event<Int>> get() = _programarVisita

    // El historial se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _historial = MediatorLiveData<List<FilaHistorialJardin>>().also { historial ->
        historial.addSource(registroRepositorio.registros) { armarHistorial() }
        historial.addSource(visitaRepositorio.visitas) { armarHistorial() }
        historial.addSource(usuarioRepositorio.jardineros) { armarHistorial() }
    }
    val historial: LiveData<List<FilaHistorialJardin>> get() = _historial
    val sinHistorial: LiveData<Boolean> = _historial.map { it.isEmpty() }

    fun mostrarJardin(id: Int) {
        if (id == jardinId) return
        jardinId = id
        idElegido.value = id
        armarHistorial()
    }

    fun onProgramarVisita() {
        _programarVisita.value = Event(jardinId)
    }

    private fun armarHistorial() {
        val registros = registroRepositorio.registros.value ?: return
        val visitas = visitaRepositorio.visitas.value ?: return
        val visitaPorId = visitas.associateBy { it.id }
        val jardineroPorId = usuarioRepositorio.jardineros.value.orEmpty().associateBy { it.id }

        _historial.value = registros.mapNotNull { registro ->
            visitaPorId[registro.visitaId]
                ?.takeIf { it.jardinId == jardinId }
                ?.let { FilaHistorialJardin(registro, jardineroPorId[it.jardineroId]?.nombre.orEmpty()) }
        }.sortedByDescending { it.registro.fechaHora }
    }

    private fun buscarNombreCliente(): String {
        val clienteId = jardin.value?.clienteId ?: return ""
        return clienteRepositorio.buscarCliente(clienteId)?.nombres?.nombreCompleto.orEmpty()
    }

    // 25000 centésimas se muestran como "250" y 8050 como "80.5".
    private fun formatearSuperficie(centesimas: Int): String =
        BigDecimal(centesimas).movePointLeft(2).stripTrailingZeros().toPlainString()
}
