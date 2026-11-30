package com.example.triplejardines7.vistamodelo.pedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.pedido.DetallePedido
import com.example.triplejardines7.modelo.pedido.EstadoPedido
import com.example.triplejardines7.modelo.pedido.Pedido
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Fila de la lista
data class FilaPedido(
    val pedido: Pedido,
    val nombreCliente: String
)

// Línea del pedido para mostrar (alta y detalle).
data class FilaDetallePedido(
    val detalle: DetallePedido,
    val nombrePlanta: String,
    val existencia: Int? = null
) {
    val superaExistencia: Boolean get() = existencia != null && detalle.cantidad > existencia
}

// Pedidos de plantas, del más reciente al más antiguo, con filtro por estado.
class PedidoViewModel : ViewModel() {

    private val repositorio = AppModule.providePedidoRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()

    private val clienteId = MutableLiveData<Int?>(null)
    val soloCliente: LiveData<Boolean> = clienteId.map { it != null }

    private val _filtro = MutableLiveData<EstadoPedido?>(null)
    val filtro: LiveData<EstadoPedido?> get() = _filtro

    private val _filas = MediatorLiveData<List<FilaPedido>>().also { filas ->
        filas.addSource(repositorio.pedidos) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
        filas.addSource(clienteId) { armarFilas() }
        filas.addSource(_filtro) { armarFilas() }
    }
    val filas: LiveData<List<FilaPedido>> get() = _filas

    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irADetalle = MutableLiveData<Event<Int>>()
    val irADetalle: LiveData<Event<Int>> get() = _irADetalle

    private val _irANuevo = MutableLiveData<Event<Unit>>()
    val irANuevo: LiveData<Event<Unit>> get() = _irANuevo

    fun mostrarPedidos(id: Int?) {
        if (clienteId.value != id) clienteId.value = id
    }

    fun onFiltroSeleccionado(estado: EstadoPedido?) {
        _filtro.value = estado
    }

    fun onPedidoSeleccionado(pedidoId: Int) {
        _irADetalle.value = Event(pedidoId)
    }

    fun onNuevoPedido() {
        if (clienteId.value != null) return
        _irANuevo.value = Event(Unit)
    }

    private fun armarFilas() {
        val pedidos = repositorio.pedidos.value ?: return
        val clientePorId = clienteRepositorio.clientes.value.orEmpty().associateBy { it.id }
        val soloDeUnCliente = clienteId.value
        val estadoElegido = _filtro.value

        _filas.value = pedidos
            .filter { soloDeUnCliente == null || it.clienteId == soloDeUnCliente }
            .filter { estadoElegido == null || it.estado == estadoElegido }
            .map { FilaPedido(it, clientePorId[it.clienteId]?.nombres?.nombreCompleto.orEmpty()) }
    }
}
