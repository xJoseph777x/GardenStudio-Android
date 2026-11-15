package com.example.triplejardines7.vistamodelo.pedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.pedido.EstadoPedido
import com.example.triplejardines7.modelo.pedido.Pedido
import com.example.triplejardines7.modelo.pedido.PlantaInsuficienteException
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import com.example.triplejardines7.vistamodelo.visita.formatearFecha

// El pedido con el nombre de su cliente y sus líneas.
data class PedidoCompleto(
    val pedido: Pedido,
    val nombreCliente: String,
    val filas: List<FilaDetallePedido>
)

// Lo que el Fragment debe confirmar antes de que el ViewModel cambie el pedido.
enum class ConfirmacionPedido {
    DESPACHAR,
    ENTREGAR,
    CANCELAR
}

enum class PedidoMensaje {
    ESTADO_CAMBIADO,
    CANCELADO,
    ERROR_CAMBIAR,
    SIN_EXISTENCIA
}

// Detalle del pedido y su seguimiento: Pendiente → Despachado → Entregado, o Cancelado.
class PedidoDetalleViewModel : ViewModel() {

    // El Cliente no ve los botones del personal (tarea 94).
    val esPersonal: Boolean = AppModule.provideAuthRepository().esPersonal

    private val repositorio = AppModule.providePedidoRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val plantaRepositorio = AppModule.providePlantaRepository()
    private var pedidoId = 0

    // Null si el pedido no existe. Se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val completo = MediatorLiveData<PedidoCompleto?>().also { datos ->
        datos.addSource(repositorio.pedidos) { armarPedido() }
        datos.addSource(clienteRepositorio.clientes) { armarPedido() }
        datos.addSource(plantaRepositorio.plantas) { armarPedido() }
    }

    // Empieza cargando hasta que Firestore entrega los pedidos, los clientes y las plantas.
    private val pantalla = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(completo) { pedido -> datos.value = if (pedido == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = pantalla.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = pantalla.map { it == Estado.ERROR }
    val hasPedido: LiveData<Boolean> = pantalla.map { it == Estado.CON_DATOS }

    val numero: LiveData<String> = completo.map { it?.pedido?.id?.let(::numeroPedido).orEmpty() }
    val estado: LiveData<EstadoPedido?> = completo.map { it?.pedido?.estado }
    val nombreCliente: LiveData<String> = completo.map { it?.nombreCliente.orEmpty() }
    val fecha: LiveData<String> = completo.map { it?.pedido?.fecha?.let(::formatearFecha).orEmpty() }
    val total: LiveData<String> = completo.map { it?.pedido?.let { p -> Dinero.formatear(p.totalCentavos) }.orEmpty() }
    val filas: LiveData<List<FilaDetallePedido>> = completo.map { it?.filas.orEmpty() }

    // Botones de seguimiento: el siguiente paso (oculto si no hay) y cancelar (solo Pendiente).
    val tieneSiguiente: LiveData<Boolean> = estado.map { esPersonal && it?.siguiente() != null }
    val siguienteEsEntregado: LiveData<Boolean> = estado.map { it?.siguiente() == EstadoPedido.ENTREGADO }
    val sePuedeCancelar: LiveData<Boolean> = estado.map { esPersonal && it?.sePuedeCancelar == true }

    // En memoria el cambio es inmediato: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _confirmar = MutableLiveData<Event<ConfirmacionPedido>>()
    val confirmarEvent: LiveData<Event<ConfirmacionPedido>> get() = _confirmar

    // Planta que falta en el inventario, para el mensaje SIN_EXISTENCIA.
    var plantaSinExistencia = ""
        private set

    private val _mensaje = MutableLiveData<Event<PedidoMensaje>>()
    val mensajeEvent: LiveData<Event<PedidoMensaje>> get() = _mensaje

    fun mostrarPedido(id: Int) {
        if (id == pedidoId) return
        pedidoId = id
        armarPedido()
    }

    fun onCambiarEstado() {
        val siguiente = estado.value?.siguiente() ?: return
        _confirmar.value = Event(
            if (siguiente == EstadoPedido.DESPACHADO) ConfirmacionPedido.DESPACHAR else ConfirmacionPedido.ENTREGAR
        )
    }

    fun onCancelar() {
        if (estado.value?.sePuedeCancelar == true) _confirmar.value = Event(ConfirmacionPedido.CANCELAR)
    }

    // Lo llama el Fragment después de la confirmación.
    fun confirmar(accion: ConfirmacionPedido) {
        try {
            if (accion == ConfirmacionPedido.CANCELAR) {
                repositorio.cancelarPedido(pedidoId)
                _mensaje.value = Event(PedidoMensaje.CANCELADO)
            } else {
                repositorio.avanzarEstado(pedidoId)
                _mensaje.value = Event(PedidoMensaje.ESTADO_CAMBIADO)
            }
        } catch (e: PlantaInsuficienteException) {
            plantaSinExistencia = nombrePlanta(e.plantaId)
            _mensaje.value = Event(PedidoMensaje.SIN_EXISTENCIA)
        } catch (e: Exception) {
            _mensaje.value = Event(PedidoMensaje.ERROR_CAMBIAR)
        }
    }

    private fun armarPedido() {
        if (pedidoId == 0) return
        // Todavía no llegan de Firestore.
        val pedidos = repositorio.pedidos.value ?: return
        val clientes = clienteRepositorio.clientes.value ?: return
        val plantas = plantaRepositorio.plantas.value ?: return

        val pedido = pedidos.find { it.id == pedidoId }
        if (pedido == null) {
            completo.value = null
            return
        }

        val cliente = clientes.find { it.id == pedido.clienteId }
        val plantaPorId = plantas.associateBy { it.id }
        completo.value = PedidoCompleto(
            pedido = pedido,
            nombreCliente = cliente?.nombres?.nombreCompleto.orEmpty(),
            filas = pedido.detalle.map { FilaDetallePedido(it, plantaPorId[it.plantaId]?.nombre.orEmpty()) }
        )
    }

    private fun nombrePlanta(plantaId: Int): String =
        filas.value.orEmpty().find { it.detalle.plantaId == plantaId }?.nombrePlanta.orEmpty()
}
