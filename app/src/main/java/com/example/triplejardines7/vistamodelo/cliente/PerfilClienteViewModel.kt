package com.example.triplejardines7.vistamodelo.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

enum class PerfilDestino {
    MI_JARDIN,
    MIS_PEDIDOS,
    ESTADO_CUENTA,
    HISTORIAL,
    CALIFICAR,
    CATALOGO,
    MENSAJES
}

// Perfil del cliente con sesión: muestra el Cliente ligado a su cuenta.
class PerfilClienteViewModel : ViewModel() {

    private val authRepositorio = AppModule.provideAuthRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()

    private val _sinSesion = MutableLiveData<Event<Unit>>()
    val sinSesionEvent: LiveData<Event<Unit>> get() = _sinSesion

    // Muestra el cliente ligado a la sesión; sin sesión manda al Login.
    // También escucha la lista, porque Firestore puede entregar los clientes después del Login.
    private val cliente = MediatorLiveData<Cliente?>().also { datos ->
        datos.addSource(authRepositorio.sesion) { usuario ->
            if (usuario == null) _sinSesion.value = Event(Unit) else mostrarCliente()
        }
        datos.addSource(clienteRepositorio.clientes) { mostrarCliente() }
    }
    // El estado sale del cliente: así la pantalla lo recibe en la misma suscripción que el cliente.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(cliente) { encontrado -> datos.value = if (encontrado == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasCliente: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    val nombre: LiveData<String> = cliente.map { it?.nombres?.nombreCompleto.orEmpty() }
    val correo: LiveData<String> =
        cliente.map { c -> c?.correos?.joinToString(", ") { it.correoElectronico }.orEmpty() }
    val telefono: LiveData<String> =
        cliente.map { c -> c?.telefonos?.joinToString(", ") { it.numeroTelefono }.orEmpty() }
    val direccion: LiveData<String> = cliente.map { it?.direccion.orEmpty() }
    val tieneCorreo: LiveData<Boolean> = correo.map { it.isNotEmpty() }

    private val _irA = MutableLiveData<Event<Pair<PerfilDestino, Int>>>()
    val navigationEvent: LiveData<Event<Pair<PerfilDestino, Int>>> get() = _irA

    fun onAcceso(destino: PerfilDestino) {
        val actual = cliente.value ?: return
        _irA.value = Event(destino to actual.id)
    }

    fun cerrarSesion() {
        authRepositorio.cerrarSesion()
    }

    private fun mostrarCliente() {
        val usuario = authRepositorio.sesion.value ?: return
        val lista = clienteRepositorio.clientes.value ?: return // todavía no llegan de Firestore
        cliente.value = lista.find { it.id == usuario.clienteId }
    }
}
