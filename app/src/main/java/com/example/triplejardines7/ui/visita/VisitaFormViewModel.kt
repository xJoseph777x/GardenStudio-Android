package com.example.triplejardines7.ui.visita

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.CampoVisita
import com.example.triplejardines7.domain.DatosVisita
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.HorarioOcupadoException
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.domain.Jardinero
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Jardín del menú desplegable, con el nombre de su cliente.
data class OpcionJardin(
    val jardin: Jardin,
    val nombreCliente: String
)

// Pedidos al Fragment para abrir los selectores, con el valor actual (null si aún no se elige).
data class SelectorFecha(val fecha: LocalDate?)
data class SelectorHora(val hora: LocalTime?)

sealed interface VisitaFormUiState {
    object Idle : VisitaFormUiState
    data class Invalido(val errores: Map<CampoVisita, ErrorCampo>) : VisitaFormUiState
    object HorarioOcupado : VisitaFormUiState
    object Guardando : VisitaFormUiState
    object Guardado : VisitaFormUiState
    object ErrorGuardar : VisitaFormUiState
}

// Alta de visita (módulo 7). Si se abre desde el detalle de un jardín, ese jardín ya viene elegido.
class VisitaFormViewModel(
    private val visitaRepository: VisitaRepository,
    private val jardinRepository: JardinRepository,
    private val clienteRepository: ClienteRepository,
    private val jardineroRepository: JardineroRepository,
    private val jardinIdInicial: Long?
) : ViewModel() {

    private val _state = MutableLiveData<VisitaFormUiState>(VisitaFormUiState.Idle)
    val state: LiveData<VisitaFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is VisitaFormUiState.Guardando }

    // Opciones de los menús desplegables; el Fragment las convierte en texto.
    private val _jardines = MutableLiveData<List<OpcionJardin>>(emptyList())
    val jardines: LiveData<List<OpcionJardin>> get() = _jardines

    private val _jardineros = MutableLiveData<List<Jardinero>>(emptyList())
    val jardineros: LiveData<List<Jardinero>> get() = _jardineros

    private val _jardin = MutableLiveData<OpcionJardin?>(null)
    val jardin: LiveData<OpcionJardin?> get() = _jardin

    // La zona de la visita es la de su jardín (tarea 52); se muestra sin editarse.
    val zona: LiveData<String> = _jardin.map { it?.jardin?.zona.orEmpty() }

    private val _jardinero = MutableLiveData<Jardinero?>(null)
    val jardinero: LiveData<Jardinero?> get() = _jardinero

    // Fecha y hora se eligen con los selectores de Material (los abre el Fragment).
    private val _fecha = MutableLiveData<LocalDate?>(null)
    val fechaTexto: LiveData<String> = _fecha.map { it?.let(::formatearFecha).orEmpty() }

    private val _hora = MutableLiveData<LocalTime?>(null)
    val horaTexto: LiveData<String> = _hora.map { it?.let(::formatearHora).orEmpty() }

    // Llevan el valor actual para que el selector abra en él (null si aún no se elige).
    private val _elegirFechaEvent = MutableLiveData<Event<SelectorFecha>>()
    val elegirFechaEvent: LiveData<Event<SelectorFecha>> get() = _elegirFechaEvent

    private val _elegirHoraEvent = MutableLiveData<Event<SelectorHora>>()
    val elegirHoraEvent: LiveData<Event<SelectorHora>> get() = _elegirHoraEvent

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    private var jardinInicialAplicado = false

    init {
        viewModelScope.launch {
            jardinRepository.observarTodosLosJardines()
                .combine(clienteRepository.observarClientes()) { jardines, clientes ->
                    val clientePorId = clientes.associateBy { it.id }
                    jardines.map {
                        OpcionJardin(it, clientePorId[it.clienteId]?.nombres?.nombreCompleto.orEmpty())
                    }
                }
                .catch { _jardines.value = emptyList() }
                .collect { opciones ->
                    _jardines.value = opciones
                    if (!jardinInicialAplicado) {
                        jardinInicialAplicado = true
                        opciones.find { it.jardin.id == jardinIdInicial }?.let { _jardin.value = it }
                    }
                }
        }
        viewModelScope.launch {
            jardineroRepository.observarJardineros()
                .catch { _jardineros.value = emptyList() }
                .collect { _jardineros.value = it }
        }
    }

    fun onJardinSeleccionado(opcion: OpcionJardin) {
        _jardin.value = opcion
    }

    fun onJardineroSeleccionado(jardinero: Jardinero) {
        _jardinero.value = jardinero
    }

    fun onElegirFecha() {
        _elegirFechaEvent.value = Event(SelectorFecha(_fecha.value))
    }

    fun onFechaElegida(fecha: LocalDate) {
        _fecha.value = fecha
    }

    fun onElegirHora() {
        _elegirHoraEvent.value = Event(SelectorHora(_hora.value))
    }

    fun onHoraElegida(hora: LocalTime) {
        _hora.value = hora
    }

    fun guardar() {
        if (_state.value is VisitaFormUiState.Guardando) return

        val datos = DatosVisita(
            jardinId = _jardin.value?.jardin?.id,
            jardineroId = _jardinero.value?.id,
            fecha = _fecha.value,
            hora = _hora.value
        )

        val errores = datos.validar(LocalDateTime.now())
        if (errores.isNotEmpty()) {
            _state.value = VisitaFormUiState.Invalido(errores)
            return
        }

        _state.value = VisitaFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { visitaRepository.agregarVisita(datos.aVisita()) }.fold(
                onSuccess = {
                    _state.value = VisitaFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = {
                    _state.value = if (it is HorarioOcupadoException) {
                        VisitaFormUiState.HorarioOcupado
                    } else {
                        VisitaFormUiState.ErrorGuardar
                    }
                }
            )
        }
    }
}
