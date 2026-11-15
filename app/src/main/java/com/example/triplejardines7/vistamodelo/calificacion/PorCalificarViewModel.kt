package com.example.triplejardines7.vistamodelo.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.Visita
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Visita realizada sin calificación, con los nombres de su jardín, cliente y jardinero.
data class FilaPorCalificar(
    val visita: Visita,
    val nombreJardin: String,
    val nombreCliente: String,
    val nombreJardinero: String
)

// Visitas por calificar: las realizadas sin calificación, de la más reciente a la más antigua.
// Con clienteId ("Calificar servicios" del perfil del cliente) solo las de sus jardines.
class PorCalificarViewModel : ViewModel() {

    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val calificacionRepositorio = AppModule.provideCalificacionRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private val clienteId = MutableLiveData<Int?>(null)

    // La lista se vuelve a armar cuando cambia cualquiera de sus fuentes: al calificar, la visita sale.
    private val _filas = MediatorLiveData<List<FilaPorCalificar>>().also { filas ->
        filas.addSource(visitaRepositorio.visitas) { armarFilas() }
        filas.addSource(calificacionRepositorio.calificaciones) { armarFilas() }
        filas.addSource(jardinRepositorio.jardines) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
        filas.addSource(usuarioRepositorio.jardineros) { armarFilas() }
        filas.addSource(clienteId) { armarFilas() }
    }
    val filas: LiveData<List<FilaPorCalificar>> get() = _filas

    // Empieza cargando hasta que Firestore entrega los datos.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(calificacionRepositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    // Id de la visita a calificar.
    private val _irACalificar = MutableLiveData<Event<Int>>()
    val irACalificar: LiveData<Event<Int>> get() = _irACalificar

    // id es el cliente de "Calificar servicios", o null para ver las de todos.
    fun mostrarVisitas(id: Int?) {
        if (clienteId.value != id) clienteId.value = id
    }

    fun onCalificar(visitaId: Int) {
        _irACalificar.value = Event(visitaId)
    }

    private fun armarFilas() {
        // Todavía no llegan de Firestore.
        val visitas = visitaRepositorio.visitas.value ?: return
        val calificaciones = calificacionRepositorio.calificaciones.value ?: return
        val jardines = jardinRepositorio.jardines.value ?: return
        val clientes = clienteRepositorio.clientes.value ?: return
        val calificadas = calificaciones.map { it.visitaId }.toSet()
        val jardinPorId = jardines.associateBy { it.id }
        val clientePorId = clientes.associateBy { it.id }
        val jardineroPorId = usuarioRepositorio.jardineros.value.orEmpty().associateBy { it.id }
        val soloDeUnCliente = clienteId.value

        _filas.value = visitas
            .filter { it.estado == EstadoVisita.REALIZADA && it.id !in calificadas }
            .filter { soloDeUnCliente == null || jardinPorId[it.jardinId]?.clienteId == soloDeUnCliente }
            .sortedWith(compareByDescending<Visita> { it.fecha }.thenByDescending { it.hora })
            .map { visita ->
                val jardin = jardinPorId[visita.jardinId]
                FilaPorCalificar(
                    visita = visita,
                    nombreJardin = jardin?.nombre.orEmpty(),
                    nombreCliente = jardin?.let { clientePorId[it.clienteId] }?.nombres?.nombreCompleto.orEmpty(),
                    nombreJardinero = jardineroPorId[visita.jardineroId]?.nombre.orEmpty()
                )
            }
    }
}
