package com.example.triplejardines7.vistamodelo.portafolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.vistamodelo.Estado

// Lo que muestra "Mi jardín": los jardines del cliente, el elegido (null si no tiene) y sus trabajos.
data class PortafolioDelCliente(
    val jardines: List<Jardin>,
    val jardin: Jardin?,
    val trabajos: List<FilaTrabajo>
)

// Portafolio del cliente, "Mi jardín": los trabajos de uno de sus jardines, por fecha.
// Se abre desde el detalle del cliente y desde el perfil del cliente con sesión.
class PortafolioClienteViewModel : ViewModel() {

    private val repositorio = AppModule.providePortafolioRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val fotoRepositorio = AppModule.provideFotoRepository()
    private var clienteId = 0

    // Jardín elegido en el menú; null al abrir (se toma el primero).
    private val jardinElegido = MutableLiveData<Int?>(null)

    // Null si el cliente no existe. Se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val portafolio = MediatorLiveData<PortafolioDelCliente?>().also { datos ->
        datos.addSource(repositorio.trabajos) { armarPortafolio() }
        datos.addSource(jardinRepositorio.jardines) { armarPortafolio() }
        datos.addSource(clienteRepositorio.clientes) { armarPortafolio() }
        datos.addSource(jardinElegido) { armarPortafolio() }
        datos.addSource(fotoRepositorio.fotos) { armarPortafolio() }
    }

    // Empieza cargando hasta que Firestore entrega los trabajos, los jardines y los clientes.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(portafolio) { suyo ->
            datos.value = when {
                suyo == null -> Estado.ERROR
                suyo.jardin == null -> Estado.VACIO
                else -> Estado.CON_DATOS
            }
        }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val sinJardines: LiveData<Boolean> = estado.map { it == Estado.VACIO }
    val hasJardin: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    val jardines: LiveData<List<Jardin>> = portafolio.map { it?.jardines.orEmpty() }
    val jardinSeleccionado: LiveData<Jardin?> = portafolio.map { it?.jardin }
    val nombreJardin: LiveData<String> = jardinSeleccionado.map { it?.nombre.orEmpty() }
    val direccion: LiveData<String> = jardinSeleccionado.map { it?.direccion.orEmpty() }

    val trabajos: LiveData<List<FilaTrabajo>> = portafolio.map { it?.trabajos.orEmpty() }
    val sinTrabajos: LiveData<Boolean> = portafolio.map { it != null && it.jardin != null && it.trabajos.isEmpty() }

    fun mostrarPortafolio(id: Int) {
        if (id == clienteId) return
        clienteId = id
        armarPortafolio()
    }

    fun onJardinSeleccionado(jardin: Jardin) {
        jardinElegido.value = jardin.id
    }

    private fun armarPortafolio() {
        if (clienteId == 0) return
        // Todavía no llegan de Firestore.
        val trabajos = repositorio.trabajos.value ?: return
        val jardines = jardinRepositorio.jardines.value ?: return
        val clientes = clienteRepositorio.clientes.value ?: return

        if (clientes.none { it.id == clienteId }) {
            portafolio.value = null
            return
        }

        val delCliente = jardines.filter { it.clienteId == clienteId }
        // Al abrir se elige el primer jardín; si el elegido ya no está, también.
        val jardin = delCliente.find { it.id == jardinElegido.value } ?: delCliente.firstOrNull()
        // Por fecha, sin poner primero los destacados.
        val delJardin = trabajos.filter { it.jardinId == jardin?.id }
            .sortedByDescending { it.fecha }
            .map { filaTrabajo(it, jardin?.nombre.orEmpty(), fotoRepositorio) }
        portafolio.value = PortafolioDelCliente(delCliente, jardin, delJardin)
    }
}
