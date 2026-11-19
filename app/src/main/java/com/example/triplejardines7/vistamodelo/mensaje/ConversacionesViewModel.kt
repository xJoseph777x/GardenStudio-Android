package com.example.triplejardines7.vistamodelo.mensaje

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.mensaje.Mensaje
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Conversación de un cliente, con su último mensaje. porResponder = el último lo escribió el Cliente.
data class FilaConversacion(
    val clienteId: Int,
    val nombreCliente: String,
    val ultimo: Mensaje,
    val porResponder: Boolean
)

// Mensajes del personal (tarea 97): un renglón por cliente que escribió; primero los que esperan
// respuesta y luego del más reciente al más antiguo.
class ConversacionesViewModel : ViewModel() {

    private val repositorio = AppModule.provideMensajeRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()

    // La lista se vuelve a armar cuando cambian los mensajes o los clientes.
    private val _filas = MediatorLiveData<List<FilaConversacion>>().also { filas ->
        filas.addSource(repositorio.mensajes) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
    }
    val filas: LiveData<List<FilaConversacion>> get() = _filas

    // Empieza cargando hasta que Firestore entrega los mensajes y los clientes.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irAConversacion = MutableLiveData<Event<Int>>()
    val irAConversacion: LiveData<Event<Int>> get() = _irAConversacion

    fun onConversacionSeleccionada(clienteId: Int) {
        _irAConversacion.value = Event(clienteId)
    }

    private fun armarFilas() {
        // Todavía no llegan de Firestore.
        val mensajes = repositorio.mensajes.value ?: return
        val clientes = clienteRepositorio.clientes.value ?: return
        val nombrePorId = clientes.associate { it.id to it.nombres.nombreCompleto }

        // Los mensajes ya vienen por fecha: el último de cada cliente es el más reciente.
        _filas.value = mensajes.groupBy { it.clienteId }
            .map { (clienteId, suyos) ->
                val ultimo = suyos.last()
                FilaConversacion(clienteId, nombrePorId[clienteId].orEmpty(), ultimo, porResponder = ultimo.delCliente)
            }
            .sortedWith(compareByDescending<FilaConversacion> { it.porResponder }.thenByDescending { it.ultimo.fechaHora })
    }
}
