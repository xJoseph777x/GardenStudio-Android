package com.example.triplejardines7.vistamodelo.mensaje

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.mensaje.Mensaje
import com.example.triplejardines7.modelo.mensaje.validarMensaje
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Mensaje de la conversación; esMio = lo escribió este lado (el Cliente o el personal), va a la derecha.
data class FilaMensaje(
    val mensaje: Mensaje,
    val esMio: Boolean
)

// Conversación de un cliente con Garden Studio (tarea 97). La abren el Cliente (desde Mi perfil) y el
// personal (desde Mensajes).
class MensajesViewModel : ViewModel() {

    private val repositorio = AppModule.provideMensajeRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private var clienteId = 0

    // El personal ve el nombre del cliente; el Cliente, la ayuda de qué puede pedir.
    val esPersonal: Boolean = AppModule.provideAuthRepository().esPersonal

    // La conversación se busca en la lista cada vez que cambia: así llegan los mensajes nuevos.
    private val clienteActual = MutableLiveData<Int>()
    val filas: LiveData<List<FilaMensaje>> = clienteActual.switchMap { id ->
        repositorio.mensajes.map { lista ->
            lista.filter { it.clienteId == id }.map { FilaMensaje(it, esMio = it.delCliente != esPersonal) }
        }
    }

    // Empieza cargando hasta que Firestore entrega los mensajes.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    val nombreCliente: LiveData<String> = clienteActual.switchMap { id ->
        clienteRepositorio.clientes.map { lista -> lista.find { it.id == id }?.nombres?.nombreCompleto.orEmpty() }
    }

    // Texto que se escribe (doble vía).
    val texto = MutableLiveData("")

    private val _errorTexto = MutableLiveData<ErrorCampo?>(null)
    val errorTexto: LiveData<ErrorCampo?> get() = _errorTexto

    private val _errorAlEnviar = MutableLiveData<Event<Unit>>()
    val errorAlEnviar: LiveData<Event<Unit>> get() = _errorAlEnviar

    fun mostrarConversacion(id: Int) {
        if (id == clienteId) return
        clienteId = id
        clienteActual.value = id
    }

    fun enviar() {
        val escrito = texto.value.orEmpty()
        val error = validarMensaje(escrito)
        _errorTexto.value = error
        if (error != null) return

        try {
            repositorio.enviarMensaje(clienteId, escrito)
            texto.value = ""
        } catch (e: Exception) {
            _errorAlEnviar.value = Event(Unit)
        }
    }
}
