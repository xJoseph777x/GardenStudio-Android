package com.example.triplejardines7.ui.pedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.PedidoRepository
import com.example.triplejardines7.domain.DetallePedido
import com.example.triplejardines7.domain.EstadoPedido
import com.example.triplejardines7.domain.Pedido
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Fila de la lista: el pedido con el nombre de su cliente.
data class FilaPedido(
    val pedido: Pedido,
    val nombreCliente: String
)

// Línea del pedido para mostrar (alta y detalle). existencia solo en el alta, para el aviso.
data class FilaDetallePedido(
    val detalle: DetallePedido,
    val nombrePlanta: String,
    val existencia: Int? = null
) {
    val superaExistencia: Boolean get() = existencia != null && detalle.cantidad > existencia
}

sealed interface PedidoUiState {
    object Loading : PedidoUiState
    data class Success(val filas: List<FilaPedido>) : PedidoUiState
    object Empty : PedidoUiState
    object Error : PedidoUiState
}

sealed interface PedidoNavegacion {
    data class Detalle(val pedidoId: Long) : PedidoNavegacion
    object Nuevo : PedidoNavegacion
}

// Pedidos de plantas (módulo 9), del más reciente al más antiguo, con filtro por estado.
// Con clienteId ("Mis pedidos" del perfil del cliente, fase 4) solo los de ese cliente y sin alta.
class PedidoViewModel(
    private val repository: PedidoRepository,
    private val clienteRepository: ClienteRepository,
    private val clienteId: Long? = null
) : ViewModel() {

    val soloCliente: Boolean = clienteId != null

    private val _state = MutableLiveData<PedidoUiState>(PedidoUiState.Loading)
    val state: LiveData<PedidoUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PedidoUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PedidoUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is PedidoUiState.Empty }

    // Estado elegido en el filtro; null muestra todos.
    private val _filtro = MutableLiveData<EstadoPedido?>(null)
    val filtro: LiveData<EstadoPedido?> get() = _filtro

    private val _navigationEvent = MutableLiveData<Event<PedidoNavegacion>>()
    val navigationEvent: LiveData<Event<PedidoNavegacion>> get() = _navigationEvent

    private var filas: List<FilaPedido> = emptyList()
    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada alta o cambio de estado (Flow del repositorio).
    fun cargar() {
        observacion?.cancel()
        _state.value = PedidoUiState.Loading
        observacion = viewModelScope.launch {
            repository.observarPedidos()
                .combine(clienteRepository.observarClientes()) { pedidos, clientes ->
                    val clientePorId = clientes.associateBy { it.id }
                    pedidos
                        .filter { clienteId == null || it.clienteId == clienteId }
                        .map { FilaPedido(it, clientePorId[it.clienteId]?.nombres?.nombreCompleto.orEmpty()) }
                }
                .catch { _state.value = PedidoUiState.Error }
                .collect {
                    filas = it
                    publicar()
                }
        }
    }

    fun onFiltroSeleccionado(estado: EstadoPedido?) {
        _filtro.value = estado
        val actual = _state.value
        if (actual is PedidoUiState.Success || actual is PedidoUiState.Empty) publicar()
    }

    fun onPedidoSeleccionado(pedidoId: Long) {
        _navigationEvent.value = Event(PedidoNavegacion.Detalle(pedidoId))
    }

    fun onNuevoPedido() {
        if (soloCliente) return
        _navigationEvent.value = Event(PedidoNavegacion.Nuevo)
    }

    private fun publicar() {
        val estado = _filtro.value
        val visibles = if (estado == null) filas else filas.filter { it.pedido.estado == estado }
        _state.value = if (visibles.isEmpty()) PedidoUiState.Empty else PedidoUiState.Success(visibles)
    }
}
