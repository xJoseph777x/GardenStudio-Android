package com.example.triplejardines7.vistamodelo.portafolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.portafolio.TrabajoPortafolio
import com.example.triplejardines7.vistamodelo.Estado

// Portafolio del cliente, "Mi jardín": los trabajos de uno de sus jardines, por fecha.
// Se abre desde el detalle del cliente y desde el perfil del cliente con sesión.
class PortafolioClienteViewModel : ViewModel() {

    private val repositorio = AppModule.providePortafolioRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private var clienteId = 0

    private val estado = MutableLiveData(Estado.CARGANDO)
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val sinJardines: LiveData<Boolean> = estado.map { it == Estado.VACIO }
    val hasJardin: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    // Jardín elegido en el menú; null al abrir (se toma el primero).
    private val jardinElegido = MutableLiveData<Int?>(null)

    private val _jardines = MutableLiveData<List<Jardin>>(emptyList())
    val jardines: LiveData<List<Jardin>> get() = _jardines

    private val _jardinSeleccionado = MutableLiveData<Jardin?>(null)
    val jardinSeleccionado: LiveData<Jardin?> get() = _jardinSeleccionado
    val nombreJardin: LiveData<String> = _jardinSeleccionado.map { it?.nombre.orEmpty() }
    val direccion: LiveData<String> = _jardinSeleccionado.map { it?.direccion.orEmpty() }

    private val _sinTrabajos = MutableLiveData(false)
    val sinTrabajos: LiveData<Boolean> get() = _sinTrabajos

    // Se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _trabajos = MediatorLiveData<List<TrabajoPortafolio>>().also { trabajos ->
        trabajos.addSource(repositorio.trabajos) { armarPortafolio() }
        trabajos.addSource(jardinRepositorio.jardines) { armarPortafolio() }
        trabajos.addSource(jardinElegido) { armarPortafolio() }
    }
    val trabajos: LiveData<List<TrabajoPortafolio>> get() = _trabajos

    fun mostrarPortafolio(id: Int) {
        if (id == clienteId) return
        clienteId = id

        if (clienteRepositorio.buscarCliente(id) == null) {
            estado.value = Estado.ERROR
            return
        }
        armarPortafolio()
    }

    fun onJardinSeleccionado(jardin: Jardin) {
        jardinElegido.value = jardin.id
    }

    private fun armarPortafolio() {
        if (clienteId == 0 || estado.value == Estado.ERROR) return
        val delCliente = jardinRepositorio.jardines.value.orEmpty().filter { it.clienteId == clienteId }
        // Al abrir se elige el primer jardín; si el elegido ya no está, también.
        val jardin = delCliente.find { it.id == jardinElegido.value } ?: delCliente.firstOrNull()

        _jardines.value = delCliente
        _jardinSeleccionado.value = jardin
        if (jardin == null) {
            estado.value = Estado.VACIO
            _sinTrabajos.value = false
            _trabajos.value = emptyList()
            return
        }

        // Por fecha, sin poner primero los destacados.
        val delJardin = repositorio.trabajos.value.orEmpty()
            .filter { it.jardinId == jardin.id }
            .sortedByDescending { it.fecha }
        estado.value = Estado.CON_DATOS
        _sinTrabajos.value = delJardin.isEmpty()
        _trabajos.value = delJardin
    }
}
