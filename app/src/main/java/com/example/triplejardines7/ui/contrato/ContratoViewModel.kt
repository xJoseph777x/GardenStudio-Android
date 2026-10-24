package com.example.triplejardines7.ui.contrato

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.ContratoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.domain.Contrato
import com.example.triplejardines7.domain.EstadoContrato
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

// Fila de un contrato con los nombres de su cliente y jardín, y su estado con la fecha de hoy.
// También la usa el detalle del cliente (módulo 3).
data class FilaContrato(
    val contrato: Contrato,
    val nombreCliente: String,
    val nombreJardin: String,
    val estado: EstadoContrato
)

sealed interface ContratoUiState {
    object Loading : ContratoUiState
    data class Success(val filas: List<FilaContrato>) : ContratoUiState
    object Empty : ContratoUiState
    object Error : ContratoUiState
}

sealed interface ContratoNavegacion {
    data class EstadoCuenta(val clienteId: Long) : ContratoNavegacion
    object Nuevo : ContratoNavegacion
}

// Contratos de servicio (módulo 10), del más reciente al más antiguo, con filtro por estado.
class ContratoViewModel(
    private val repository: ContratoRepository,
    private val clienteRepository: ClienteRepository,
    private val jardinRepository: JardinRepository
) : ViewModel() {

    private val _state = MutableLiveData<ContratoUiState>(ContratoUiState.Loading)
    val state: LiveData<ContratoUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is ContratoUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is ContratoUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is ContratoUiState.Empty }

    // Estado elegido en el filtro; null muestra todos.
    private val _filtro = MutableLiveData<EstadoContrato?>(null)
    val filtro: LiveData<EstadoContrato?> get() = _filtro

    private val _navigationEvent = MutableLiveData<Event<ContratoNavegacion>>()
    val navigationEvent: LiveData<Event<ContratoNavegacion>> get() = _navigationEvent

    private var filas: List<FilaContrato> = emptyList()
    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada alta (Flow de los repositorios).
    fun cargar() {
        observacion?.cancel()
        _state.value = ContratoUiState.Loading
        observacion = viewModelScope.launch {
            combine(
                repository.observarContratos(),
                clienteRepository.observarClientes(),
                jardinRepository.observarTodosLosJardines()
            ) { contratos, clientes, jardines ->
                val hoy = LocalDate.now()
                val clientePorId = clientes.associateBy { it.id }
                val jardinPorId = jardines.associateBy { it.id }
                contratos.map {
                    FilaContrato(
                        contrato = it,
                        nombreCliente = clientePorId[it.clienteId]?.nombres?.nombreCompleto.orEmpty(),
                        nombreJardin = jardinPorId[it.jardinId]?.nombre.orEmpty(),
                        estado = it.estado(hoy)
                    )
                }
            }
                .catch { _state.value = ContratoUiState.Error }
                .collect {
                    filas = it
                    publicar()
                }
        }
    }

    fun onFiltroSeleccionado(estado: EstadoContrato?) {
        _filtro.value = estado
        val actual = _state.value
        if (actual is ContratoUiState.Success || actual is ContratoUiState.Empty) publicar()
    }

    fun onContratoSeleccionado(clienteId: Long) {
        _navigationEvent.value = Event(ContratoNavegacion.EstadoCuenta(clienteId))
    }

    fun onNuevoContrato() {
        _navigationEvent.value = Event(ContratoNavegacion.Nuevo)
    }

    private fun publicar() {
        val estado = _filtro.value
        val visibles = if (estado == null) filas else filas.filter { it.estado == estado }
        _state.value = if (visibles.isEmpty()) ContratoUiState.Empty else ContratoUiState.Success(visibles)
    }
}
