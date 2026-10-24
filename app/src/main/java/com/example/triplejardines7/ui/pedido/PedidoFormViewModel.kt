package com.example.triplejardines7.ui.pedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.data.repository.PedidoRepository
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.domain.CampoPedido
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.DatosPedido
import com.example.triplejardines7.domain.DetallePedido
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Planta
import com.example.triplejardines7.domain.leerCantidad
import com.example.triplejardines7.domain.unidas
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

// Planta del menú con su existencia en el inventario (aviso; el bloqueo es al despachar).
data class OpcionPlanta(
    val planta: Planta,
    val existencia: Int
)

enum class ErrorLineaPedido {
    SIN_PLANTA,
    CANTIDAD
}

sealed interface PedidoFormUiState {
    object Idle : PedidoFormUiState
    data class Invalido(val errores: Map<CampoPedido, ErrorCampo>) : PedidoFormUiState
    object Guardando : PedidoFormUiState
    object Guardado : PedidoFormUiState
    object ErrorGuardar : PedidoFormUiState
}

// Alta de pedido (módulo 9): cliente y plantas del catálogo con su cantidad. Se puede pedir más de la
// existencia (decisión del 23/10/2026): solo se avisa.
class PedidoFormViewModel(
    private val repository: PedidoRepository,
    private val clienteRepository: ClienteRepository,
    private val plantaRepository: PlantaRepository,
    private val insumoRepository: InsumoRepository
) : ViewModel() {

    private val _state = MutableLiveData<PedidoFormUiState>(PedidoFormUiState.Idle)
    val state: LiveData<PedidoFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is PedidoFormUiState.Guardando }

    // Opciones de los menús; el Fragment las convierte en texto.
    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> get() = _clientes

    private val _plantas = MutableLiveData<List<OpcionPlanta>>(emptyList())
    val plantas: LiveData<List<OpcionPlanta>> get() = _plantas

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    private val _plantaSeleccionada = MutableLiveData<OpcionPlanta?>(null)
    val plantaSeleccionada: LiveData<OpcionPlanta?> get() = _plantaSeleccionada
    val cantidad = MutableLiveData("")

    private val _errorLinea = MutableLiveData<ErrorLineaPedido?>(null)
    val errorLinea: LiveData<ErrorLineaPedido?> get() = _errorLinea

    // Líneas agregadas, con el precio de la planta al agregarla.
    private val lineas = mutableListOf<DetallePedido>()
    private val _filas = MutableLiveData<List<FilaDetallePedido>>(emptyList())
    val filas: LiveData<List<FilaDetallePedido>> get() = _filas
    val sinPlantas: LiveData<Boolean> = _filas.map { it.isEmpty() }
    val total: LiveData<String> = _filas.map { lista -> Dinero.formatear(lista.sumOf { it.detalle.subtotalCentavos }) }

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    init {
        viewModelScope.launch {
            clienteRepository.observarClientes()
                .catch { emit(emptyList()) }
                .collect { _clientes.value = it }
        }
        viewModelScope.launch {
            plantaRepository.observarPlantas()
                .combine(insumoRepository.observarExistenciaPorPlanta()) { plantas, existencias ->
                    plantas.map { OpcionPlanta(it, existencias[it.id] ?: 0) }
                }
                .catch { emit(emptyList()) }
                .collect {
                    _plantas.value = it
                    publicarLineas()
                }
        }
    }

    fun onClienteSeleccionado(cliente: Cliente) {
        _cliente.value = cliente
        limpiarErrores()
    }

    fun onPlantaSeleccionada(opcion: OpcionPlanta) {
        _plantaSeleccionada.value = opcion
        _errorLinea.value = null
    }

    fun onAgregarPlanta() {
        val opcion = _plantaSeleccionada.value
        if (opcion == null) {
            _errorLinea.value = ErrorLineaPedido.SIN_PLANTA
            return
        }
        val valor = leerCantidad(cantidad.value.orEmpty())
        if (valor == null || valor <= 0) {
            _errorLinea.value = ErrorLineaPedido.CANTIDAD
            return
        }
        lineas.add(DetallePedido(opcion.planta.id, valor, opcion.planta.precioCentavos))
        val unidas = lineas.unidas()
        lineas.clear()
        lineas.addAll(unidas)
        _errorLinea.value = null
        _plantaSeleccionada.value = null
        cantidad.value = ""
        publicarLineas()
        limpiarErrores()
    }

    fun onQuitarPlanta(plantaId: Long) {
        lineas.removeAll { it.plantaId == plantaId }
        publicarLineas()
    }

    fun guardar() {
        if (_state.value is PedidoFormUiState.Guardando) return

        val datos = DatosPedido(clienteId = _cliente.value?.id, detalle = lineas.toList())
        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = PedidoFormUiState.Invalido(errores)
            return
        }

        _state.value = PedidoFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { repository.agregarPedido(datos.aPedido(LocalDate.now())) }.fold(
                onSuccess = {
                    _state.value = PedidoFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = PedidoFormUiState.ErrorGuardar }
            )
        }
    }

    private fun publicarLineas() {
        val porId = _plantas.value.orEmpty().associateBy { it.planta.id }
        _filas.value = lineas.map { linea ->
            val opcion = porId[linea.plantaId]
            FilaDetallePedido(linea, opcion?.planta?.nombre.orEmpty(), opcion?.existencia ?: 0)
        }
    }

    private fun limpiarErrores() {
        if (_state.value is PedidoFormUiState.Invalido) _state.value = PedidoFormUiState.Idle
    }
}
