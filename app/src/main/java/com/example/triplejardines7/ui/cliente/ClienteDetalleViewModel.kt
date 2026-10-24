package com.example.triplejardines7.ui.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.ContratoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.PagoRepository
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.EstadoContrato
import com.example.triplejardines7.domain.adeudoCentavos
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.contrato.FilaContrato
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface ClienteDetalleUiState {
    object Loading : ClienteDetalleUiState
    data class Success(val cliente: Cliente) : ClienteDetalleUiState
    object Error : ClienteDetalleUiState
}

// Datos del cliente (módulo 3), con sus contratos activos y su adeudo (módulo 10).
class ClienteDetalleViewModel(
    private val repository: ClienteRepository,
    private val contratoRepository: ContratoRepository,
    private val pagoRepository: PagoRepository,
    private val jardinRepository: JardinRepository,
    private val clienteId: Long
) : ViewModel() {

    private val _state = MutableLiveData<ClienteDetalleUiState>(ClienteDetalleUiState.Loading)
    val state: LiveData<ClienteDetalleUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is ClienteDetalleUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is ClienteDetalleUiState.Error }
    val hasCliente: LiveData<Boolean> = _state.map { it is ClienteDetalleUiState.Success }

    private val cliente: LiveData<Cliente?> = _state.map { (it as? ClienteDetalleUiState.Success)?.cliente }

    val nombre: LiveData<String> = cliente.map { it?.nombres?.nombreCompleto.orEmpty() }
    val curp: LiveData<String> = cliente.map { it?.curp.orEmpty() }
    val rfc: LiveData<String> = cliente.map { it?.rfc.orEmpty() }
    val telefonos: LiveData<String> =
        cliente.map { c -> c?.telefonos?.joinToString(", ") { it.numeroTelefono }.orEmpty() }
    val correos: LiveData<String> =
        cliente.map { c -> c?.correos?.joinToString(", ") { it.correoElectronico }.orEmpty() }
    val direccion: LiveData<String> = cliente.map { it?.direccion.orEmpty() }
    val codigoPostal: LiveData<String> = cliente.map { it?.codigoPostal.orEmpty() }

    // Los datos opcionales que faltan se ocultan.
    val tieneCurp: LiveData<Boolean> = curp.map { it.isNotEmpty() }
    val tieneRfc: LiveData<Boolean> = rfc.map { it.isNotEmpty() }
    val tieneCorreos: LiveData<Boolean> = correos.map { it.isNotEmpty() }
    val tieneCodigoPostal: LiveData<Boolean> = codigoPostal.map { it.isNotEmpty() }

    private val _verJardinesEvent = MutableLiveData<Event<Long>>()
    val verJardinesEvent: LiveData<Event<Long>> get() = _verJardinesEvent

    // Portafolio del cliente (módulo 12); el cliente con sesión lo abre también desde su perfil.
    private val _verPortafolioEvent = MutableLiveData<Event<Long>>()
    val verPortafolioEvent: LiveData<Event<Long>> get() = _verPortafolioEvent

    private val _verEstadoCuentaEvent = MutableLiveData<Event<Long>>()
    val verEstadoCuentaEvent: LiveData<Event<Long>> get() = _verEstadoCuentaEvent

    // Contratos no vencidos y adeudo; se actualizan solos (Flow de los repositorios del módulo 10).
    private val _contratosActivos = MutableLiveData<List<FilaContrato>>(emptyList())
    val contratosActivos: LiveData<List<FilaContrato>> get() = _contratosActivos
    val sinContratos: LiveData<Boolean> = _contratosActivos.map { it.isEmpty() }

    private val _adeudo = MutableLiveData(Dinero.formatear(0))
    val adeudo: LiveData<String> get() = _adeudo

    init {
        cargar()
        viewModelScope.launch {
            combine(
                contratoRepository.observarContratos(),
                pagoRepository.observarPagos(),
                jardinRepository.observarJardines(clienteId)
            ) { contratos, pagos, jardines ->
                val hoy = LocalDate.now()
                val jardinPorId = jardines.associateBy { it.id }
                val activos = contratos
                    .filter { it.clienteId == clienteId && it.estado(hoy) != EstadoContrato.VENCIDO }
                    .map { FilaContrato(it, "", jardinPorId[it.jardinId]?.nombre.orEmpty(), it.estado(hoy)) }
                activos to pagos.filter { it.clienteId == clienteId }.adeudoCentavos(hoy)
            }
                .catch { emit(emptyList<FilaContrato>() to 0L) }
                .collect { (activos, adeudoCentavos) ->
                    _contratosActivos.value = activos
                    _adeudo.value = Dinero.formatear(adeudoCentavos)
                }
        }
    }

    fun onVerEstadoCuenta() {
        _verEstadoCuentaEvent.value = Event(clienteId)
    }

    fun cargar() {
        _state.value = ClienteDetalleUiState.Loading
        viewModelScope.launch {
            llamadaSegura { repository.obtenerCliente(clienteId) }.fold(
                onSuccess = { _state.value = ClienteDetalleUiState.Success(it) },
                onFailure = { _state.value = ClienteDetalleUiState.Error }
            )
        }
    }

    fun onVerJardines() {
        _verJardinesEvent.value = Event(clienteId)
    }

    fun onVerPortafolio() {
        _verPortafolioEvent.value = Event(clienteId)
    }
}
