package com.example.triplejardines7.vistamodelo.mensaje

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.mensaje.Mensaje
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.modelo.usuario.Usuario
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Con quién es cada renglón
enum class ConQuien { VENDEDOR, CLIENTE, LOS_DOS }

data class FilaConversacion(
    val clienteId: Int,
    val vendedorId: Int,
    val nombreCliente: String,
    val nombreVendedor: String,
    val ultimo: Mensaje?,
    val porResponder: Boolean
)

class ConversacionesViewModel : ViewModel() {

    private val repositorio = AppModule.provideMensajeRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private val usuario: Usuario? = AppModule.provideAuthRepository().sesion.value

    val conQuien: ConQuien = when (usuario?.rol) {
        Rol.CLIENTE -> ConQuien.VENDEDOR
        Rol.VENDEDOR -> ConQuien.CLIENTE
        else -> ConQuien.LOS_DOS
    }

    val esCliente: Boolean = conQuien == ConQuien.VENDEDOR

    private val _filas = MediatorLiveData<List<FilaConversacion>>().also { filas ->
        filas.addSource(repositorio.mensajes) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
        filas.addSource(usuarioRepositorio.usuarios) { armarFilas() }
    }
    val filas: LiveData<List<FilaConversacion>> get() = _filas

    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
        datos.addSource(usuarioRepositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irAConversacion = MutableLiveData<Event<FilaConversacion>>()
    val irAConversacion: LiveData<Event<FilaConversacion>> get() = _irAConversacion

    fun onConversacionSeleccionada(fila: FilaConversacion) {
        _irAConversacion.value = Event(fila)
    }

    private fun armarFilas() {
        val mensajes = repositorio.mensajes.value ?: return
        val clientes = clienteRepositorio.clientes.value ?: return
        val usuarios = usuarioRepositorio.usuarios.value ?: return
        val nombreCliente = clientes.associate { it.id to it.nombres.nombreCompleto }
        val vendedores = usuarios.filter { it.rol == Rol.VENDEDOR }

        _filas.value = if (esCliente) {
            filasDelCliente(mensajes, vendedores, nombreCliente)
        } else {
            filasDelPersonal(mensajes, vendedores, nombreCliente)
        }
    }

    private fun filasDelCliente(
        mensajes: List<Mensaje>,
        vendedores: List<Usuario>,
        nombreCliente: Map<Int, String>
    ): List<FilaConversacion> {
        val clienteId = usuario?.clienteId ?: 0
        return vendedores.map { vendedor ->
            val ultimo = mensajes.lastOrNull { it.vendedorId == vendedor.id }
            FilaConversacion(
                clienteId, vendedor.id, nombreCliente[clienteId].orEmpty(), vendedor.nombres.nombreCompleto,
                ultimo, porResponder = false
            )
        }
    }

    private fun filasDelPersonal(
        mensajes: List<Mensaje>,
        vendedores: List<Usuario>,
        nombreCliente: Map<Int, String>
    ): List<FilaConversacion> {
        val nombreVendedor = vendedores.associate { it.id to it.nombres.nombreCompleto }
        return mensajes.groupBy { it.clienteId to it.vendedorId }
            .map { (ids, suyos) ->
                val ultimo = suyos.last()
                FilaConversacion(
                    ids.first, ids.second, nombreCliente[ids.first].orEmpty(), nombreVendedor[ids.second].orEmpty(),
                    ultimo, porResponder = ultimo.delCliente
                )
            }
            .sortedWith(compareByDescending<FilaConversacion> { it.porResponder }.thenByDescending { it.ultimo?.fechaHora })
    }
}
