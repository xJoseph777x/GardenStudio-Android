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

// Mensaje de la conversación
data class FilaMensaje(
    val mensaje: Mensaje,
    val esMio: Boolean
)

class MensajesViewModel : ViewModel() {

    private val repositorio = AppModule.provideMensajeRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private var clienteId = 0
    private var vendedorId = 0

    val esPersonal: Boolean = AppModule.provideAuthRepository().esPersonal

    private val clienteActual = MutableLiveData<Int>()
    private val vendedorActual = MutableLiveData<Int>()
    val filas: LiveData<List<FilaMensaje>> = vendedorActual.switchMap { vendedor ->
        repositorio.mensajes.map { lista ->
            lista.filter { it.clienteId == clienteId && it.vendedorId == vendedor }
                .map { FilaMensaje(it, esMio = it.delCliente != esPersonal) }
        }
    }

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

    val nombreVendedor: LiveData<String> = vendedorActual.switchMap { id ->
        usuarioRepositorio.usuarios.map { lista -> lista.find { it.id == id }?.nombres?.nombreCompleto.orEmpty() }
    }

    val texto = MutableLiveData("")

    val puedeEnviar: LiveData<Boolean> = texto.map { it.isNotBlank() }

    private val _errorTexto = MutableLiveData<ErrorCampo?>(null)
    val errorTexto: LiveData<ErrorCampo?> get() = _errorTexto

    private val _errorAlEnviar = MutableLiveData<Event<Unit>>()
    val errorAlEnviar: LiveData<Event<Unit>> get() = _errorAlEnviar

    fun mostrarConversacion(cliente: Int, vendedor: Int) {
        if (cliente == clienteId && vendedor == vendedorId) return
        clienteId = cliente
        vendedorId = vendedor
        clienteActual.value = cliente
        vendedorActual.value = vendedor
    }

    fun enviar() {
        val escrito = texto.value.orEmpty()
        val error = validarMensaje(escrito)
        _errorTexto.value = error
        if (error != null) return

        try {
            repositorio.enviarMensaje(clienteId, vendedorId, escrito)
            texto.value = ""
        } catch (e: Exception) {
            _errorAlEnviar.value = Event(Unit)
        }
    }
}
