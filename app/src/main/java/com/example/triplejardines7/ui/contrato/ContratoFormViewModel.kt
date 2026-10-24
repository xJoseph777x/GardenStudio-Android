package com.example.triplejardines7.ui.contrato

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.ContratoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.domain.CampoContrato
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.Contrato
import com.example.triplejardines7.domain.DatosContrato
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.domain.TipoServicio
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import com.example.triplejardines7.ui.visita.formatearFecha
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class FechaContrato {
    INICIO,
    FIN
}

// Pedido al Fragment para abrir el selector de una de las dos fechas, con su valor actual.
data class SelectorFechaContrato(val campo: FechaContrato, val fecha: LocalDate?)

sealed interface ContratoFormUiState {
    object Idle : ContratoFormUiState
    data class Invalido(val errores: Map<CampoContrato, ErrorCampo>) : ContratoFormUiState
    object Guardando : ContratoFormUiState
    object Guardado : ContratoFormUiState
    object ErrorGuardar : ContratoFormUiState
}

// Alta de contrato (módulo 10). Al guardarlo se generan sus mensualidades (decisión del 23/10/2026).
class ContratoFormViewModel(
    private val repository: ContratoRepository,
    private val clienteRepository: ClienteRepository,
    private val jardinRepository: JardinRepository
) : ViewModel() {

    private val _state = MutableLiveData<ContratoFormUiState>(ContratoFormUiState.Idle)
    val state: LiveData<ContratoFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is ContratoFormUiState.Guardando }

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> get() = _clientes

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    // Solo los jardines del cliente elegido.
    private var todosLosJardines: List<Jardin> = emptyList()
    private val _jardines = MutableLiveData<List<Jardin>>(emptyList())
    val jardines: LiveData<List<Jardin>> get() = _jardines

    private val _jardin = MutableLiveData<Jardin?>(null)
    val jardin: LiveData<Jardin?> get() = _jardin

    private val _servicio = MutableLiveData<TipoServicio?>(null)
    val servicio: LiveData<TipoServicio?> get() = _servicio

    // Campos escritos (doble vía).
    val visitas = MutableLiveData("")
    val mensualidad = MutableLiveData("")

    private val _fechaInicio = MutableLiveData<LocalDate?>(null)
    val fechaInicioTexto: LiveData<String> = _fechaInicio.map { it?.let(::formatearFecha).orEmpty() }
    private val _fechaFin = MutableLiveData<LocalDate?>(null)
    val fechaFinTexto: LiveData<String> = _fechaFin.map { it?.let(::formatearFecha).orEmpty() }

    // Cuántas mensualidades se generarán con la vigencia elegida (0 si aún no es válida).
    val numeroMensualidades: LiveData<Int> = MediatorLiveData<Int>().apply {
        val calcular = {
            val inicio = _fechaInicio.value
            val fin = _fechaFin.value
            value = if (inicio != null && fin != null && fin.isAfter(inicio)) {
                Contrato(
                    clienteId = 0, jardinId = 0, tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL,
                    visitasPorMes = 1, fechaInicio = inicio, fechaFin = fin, mensualidadCentavos = 0
                ).fechasMensualidad().size
            } else {
                0
            }
        }
        addSource(_fechaInicio) { calcular() }
        addSource(_fechaFin) { calcular() }
    }
    val tieneMensualidades: LiveData<Boolean> = numeroMensualidades.map { it > 0 }

    private val _elegirFechaEvent = MutableLiveData<Event<SelectorFechaContrato>>()
    val elegirFechaEvent: LiveData<Event<SelectorFechaContrato>> get() = _elegirFechaEvent

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    init {
        viewModelScope.launch {
            clienteRepository.observarClientes()
                .catch { emit(emptyList()) }
                .collect { _clientes.value = it }
        }
        viewModelScope.launch {
            jardinRepository.observarTodosLosJardines()
                .catch { emit(emptyList()) }
                .collect {
                    todosLosJardines = it
                    publicarJardines()
                }
        }
    }

    // Al cambiar de cliente se quita el jardín, que era del anterior.
    fun onClienteSeleccionado(cliente: Cliente) {
        if (_cliente.value?.id == cliente.id) return
        _cliente.value = cliente
        _jardin.value = null
        publicarJardines()
        limpiarErrores()
    }

    fun onJardinSeleccionado(jardin: Jardin) {
        _jardin.value = jardin
        limpiarErrores()
    }

    fun onServicioSeleccionado(servicio: TipoServicio) {
        _servicio.value = servicio
        limpiarErrores()
    }

    fun onElegirFechaInicio() {
        _elegirFechaEvent.value = Event(SelectorFechaContrato(FechaContrato.INICIO, _fechaInicio.value))
    }

    fun onElegirFechaFin() {
        _elegirFechaEvent.value = Event(SelectorFechaContrato(FechaContrato.FIN, _fechaFin.value))
    }

    fun onFechaElegida(campo: FechaContrato, fecha: LocalDate) {
        when (campo) {
            FechaContrato.INICIO -> _fechaInicio.value = fecha
            FechaContrato.FIN -> _fechaFin.value = fecha
        }
        limpiarErrores()
    }

    fun guardar() {
        if (_state.value is ContratoFormUiState.Guardando) return

        val datos = DatosContrato(
            clienteId = _cliente.value?.id,
            jardinId = _jardin.value?.id,
            tipoServicio = _servicio.value,
            visitas = visitas.value.orEmpty(),
            fechaInicio = _fechaInicio.value,
            fechaFin = _fechaFin.value,
            mensualidad = mensualidad.value.orEmpty()
        )
        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = ContratoFormUiState.Invalido(errores)
            return
        }

        _state.value = ContratoFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { repository.agregarContrato(datos.aContrato()) }.fold(
                onSuccess = {
                    _state.value = ContratoFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = ContratoFormUiState.ErrorGuardar }
            )
        }
    }

    private fun publicarJardines() {
        val clienteId = _cliente.value?.id
        _jardines.value = if (clienteId == null) emptyList() else todosLosJardines.filter { it.clienteId == clienteId }
    }

    private fun limpiarErrores() {
        if (_state.value is ContratoFormUiState.Invalido) _state.value = ContratoFormUiState.Idle
    }
}
