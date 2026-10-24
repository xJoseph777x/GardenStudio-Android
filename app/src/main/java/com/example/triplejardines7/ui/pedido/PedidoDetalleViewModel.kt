package com.example.triplejardines7.ui.pedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.PedidoRepository
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.EstadoPedido
import com.example.triplejardines7.domain.Pedido
import com.example.triplejardines7.domain.PlantaInsuficienteException
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import com.example.triplejardines7.ui.visita.formatearFecha
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

sealed interface PedidoDetalleUiState {
    object Loading : PedidoDetalleUiState
    data class Success(
        val pedido: Pedido,
        val nombreCliente: String,
        val filas: List<FilaDetallePedido>
    ) : PedidoDetalleUiState
    object Error : PedidoDetalleUiState
}

// Lo que el Fragment debe confirmar antes de que el ViewModel cambie el pedido.
enum class ConfirmacionPedido {
    DESPACHAR,
    ENTREGAR,
    CANCELAR
}

sealed interface PedidoMensaje {
    object EstadoCambiado : PedidoMensaje
    object Cancelado : PedidoMensaje
    object ErrorCambiar : PedidoMensaje
    data class SinExistencia(val nombrePlanta: String) : PedidoMensaje
}

// Detalle del pedido (módulo 9) y su seguimiento: Pendiente → Despachado → Entregado, o Cancelado.
class PedidoDetalleViewModel(
    private val repository: PedidoRepository,
    private val clienteRepository: ClienteRepository,
    private val plantaRepository: PlantaRepository,
    private val pedidoId: Long
) : ViewModel() {

    private val _state = MutableLiveData<PedidoDetalleUiState>(PedidoDetalleUiState.Loading)
    val state: LiveData<PedidoDetalleUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PedidoDetalleUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PedidoDetalleUiState.Error }
    val hasPedido: LiveData<Boolean> = _state.map { it is PedidoDetalleUiState.Success }

    private val exito: LiveData<PedidoDetalleUiState.Success?> = _state.map { it as? PedidoDetalleUiState.Success }

    val numero: LiveData<String> = exito.map { it?.pedido?.id?.let(::numeroPedido).orEmpty() }
    val estado: LiveData<EstadoPedido?> = exito.map { it?.pedido?.estado }
    val nombreCliente: LiveData<String> = exito.map { it?.nombreCliente.orEmpty() }
    val fecha: LiveData<String> = exito.map { it?.pedido?.fecha?.let(::formatearFecha).orEmpty() }
    val total: LiveData<String> = exito.map { it?.pedido?.let { p -> Dinero.formatear(p.totalCentavos) }.orEmpty() }
    val filas: LiveData<List<FilaDetallePedido>> = exito.map { it?.filas.orEmpty() }

    // Botones de seguimiento: el siguiente paso (oculto si no hay) y cancelar (solo Pendiente).
    val tieneSiguiente: LiveData<Boolean> = estado.map { it?.siguiente() != null }
    val siguienteEsEntregado: LiveData<Boolean> = estado.map { it?.siguiente() == EstadoPedido.ENTREGADO }
    val sePuedeCancelar: LiveData<Boolean> = estado.map { it?.sePuedeCancelar == true }

    private val _isSaving = MutableLiveData(false)
    val isSaving: LiveData<Boolean> get() = _isSaving

    private val _confirmarEvent = MutableLiveData<Event<ConfirmacionPedido>>()
    val confirmarEvent: LiveData<Event<ConfirmacionPedido>> get() = _confirmarEvent

    private val _mensajeEvent = MutableLiveData<Event<PedidoMensaje>>()
    val mensajeEvent: LiveData<Event<PedidoMensaje>> get() = _mensajeEvent

    init {
        cargar()
    }

    // Se actualiza solo al cambiar de estado (Flow de los repositorios).
    fun cargar() {
        _state.value = PedidoDetalleUiState.Loading
        viewModelScope.launch {
            combine(
                repository.observarPedidos(),
                clienteRepository.observarClientes(),
                plantaRepository.observarPlantas()
            ) { pedidos, clientes, plantas ->
                val pedido = pedidos.find { it.id == pedidoId } ?: return@combine PedidoDetalleUiState.Error
                val plantaPorId = plantas.associateBy { it.id }
                PedidoDetalleUiState.Success(
                    pedido = pedido,
                    nombreCliente = clientes.find { it.id == pedido.clienteId }?.nombres?.nombreCompleto.orEmpty(),
                    filas = pedido.detalle.map { FilaDetallePedido(it, plantaPorId[it.plantaId]?.nombre.orEmpty()) }
                )
            }
                .catch { emit(PedidoDetalleUiState.Error) }
                .collect { _state.value = it }
        }
    }

    fun onCambiarEstado() {
        val siguiente = estado.value?.siguiente() ?: return
        _confirmarEvent.value = Event(
            if (siguiente == EstadoPedido.DESPACHADO) ConfirmacionPedido.DESPACHAR else ConfirmacionPedido.ENTREGAR
        )
    }

    fun onCancelar() {
        if (estado.value?.sePuedeCancelar == true) _confirmarEvent.value = Event(ConfirmacionPedido.CANCELAR)
    }

    // Lo llama el Fragment después de la confirmación.
    fun confirmar(accion: ConfirmacionPedido) {
        if (_isSaving.value == true) return
        _isSaving.value = true
        viewModelScope.launch {
            val resultado = llamadaSegura {
                if (accion == ConfirmacionPedido.CANCELAR) {
                    repository.cancelarPedido(pedidoId)
                } else {
                    repository.avanzarEstado(pedidoId)
                }
            }
            _isSaving.value = false
            resultado.fold(
                onSuccess = {
                    _mensajeEvent.value = Event(
                        if (accion == ConfirmacionPedido.CANCELAR) PedidoMensaje.Cancelado else PedidoMensaje.EstadoCambiado
                    )
                },
                onFailure = { error ->
                    _mensajeEvent.value = Event(
                        if (error is PlantaInsuficienteException) {
                            PedidoMensaje.SinExistencia(nombrePlanta(error.plantaId))
                        } else {
                            PedidoMensaje.ErrorCambiar
                        }
                    )
                }
            )
        }
    }

    private fun nombrePlanta(plantaId: Long): String =
        filas.value.orEmpty().find { it.detalle.plantaId == plantaId }?.nombrePlanta.orEmpty()
}
