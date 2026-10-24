package com.example.triplejardines7.ui.registro

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.RegistroVisitaRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.domain.Actividad
import com.example.triplejardines7.domain.CampoRegistro
import com.example.triplejardines7.domain.DatosRegistro
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.ExistenciaInsuficienteException
import com.example.triplejardines7.domain.Insumo
import com.example.triplejardines7.domain.InsumoUtilizado
import com.example.triplejardines7.domain.TipoServicio
import com.example.triplejardines7.domain.Visita
import com.example.triplejardines7.domain.actividades
import com.example.triplejardines7.domain.leerCantidad
import com.example.triplejardines7.domain.unidos
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import com.example.triplejardines7.ui.visita.formatearFechaHora
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

// Casilla del checklist.
data class FilaActividad(
    val actividad: Actividad,
    val marcada: Boolean
)

// Insumo agregado al registro, con sus datos para mostrar nombre y unidad.
data class FilaInsumoUtilizado(
    val insumo: Insumo,
    val cantidad: Int
)

// Error al agregar un insumo (antes de finalizar). Existencia lleva lo que aún se puede usar.
sealed interface ErrorAgregarInsumo {
    object SinInsumo : ErrorAgregarInsumo
    object Cantidad : ErrorAgregarInsumo
    data class Existencia(val insumo: Insumo, val disponible: Int) : ErrorAgregarInsumo
}

enum class FotoRegistro {
    ANTES,
    DESPUES
}

sealed interface RegistroVisitaUiState {
    object Loading : RegistroVisitaUiState
    object Idle : RegistroVisitaUiState
    data class Invalido(val errores: Map<CampoRegistro, ErrorCampo>) : RegistroVisitaUiState
    object Guardando : RegistroVisitaUiState
    object Guardado : RegistroVisitaUiState
    object ErrorInventario : RegistroVisitaUiState
    object ErrorGuardar : RegistroVisitaUiState
    object Error : RegistroVisitaUiState
}

// Registro de una visita programada de hoy o atrasada (módulo 8): servicio con su checklist,
// insumos (se descuentan del inventario), observaciones y fotos. Al finalizar queda Realizada.
class RegistroVisitaViewModel(
    private val registroRepository: RegistroVisitaRepository,
    private val visitaRepository: VisitaRepository,
    private val jardinRepository: JardinRepository,
    private val clienteRepository: ClienteRepository,
    private val insumoRepository: InsumoRepository,
    private val visitaId: Long
) : ViewModel() {

    private val _state = MutableLiveData<RegistroVisitaUiState>(RegistroVisitaUiState.Loading)
    val state: LiveData<RegistroVisitaUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is RegistroVisitaUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is RegistroVisitaUiState.Error }
    val hasVisita: LiveData<Boolean> = _state.map {
        it !is RegistroVisitaUiState.Loading && it !is RegistroVisitaUiState.Error
    }
    val isSaving: LiveData<Boolean> = _state.map { it is RegistroVisitaUiState.Guardando }

    // Tarjeta de la visita.
    private val _fechaHora = MutableLiveData("")
    val fechaHora: LiveData<String> get() = _fechaHora
    private val _nombreJardin = MutableLiveData("")
    val nombreJardin: LiveData<String> get() = _nombreJardin
    private val _nombreCliente = MutableLiveData("")
    val nombreCliente: LiveData<String> get() = _nombreCliente

    // Servicio y checklist.
    private val _tipo = MutableLiveData<TipoServicio?>(null)
    val tipo: LiveData<TipoServicio?> get() = _tipo
    val hasTipo: LiveData<Boolean> = _tipo.map { it != null }

    private val marcadas = mutableSetOf<Actividad>()
    private val _actividades = MutableLiveData<List<FilaActividad>>(emptyList())
    val actividades: LiveData<List<FilaActividad>> get() = _actividades

    // Insumos: los que se pueden elegir (con existencia) y los agregados.
    private var inventario: List<Insumo> = emptyList()
    private val _insumosDisponibles = MutableLiveData<List<Insumo>>(emptyList())
    val insumosDisponibles: LiveData<List<Insumo>> get() = _insumosDisponibles

    private val _insumoSeleccionado = MutableLiveData<Insumo?>(null)
    val insumoSeleccionado: LiveData<Insumo?> get() = _insumoSeleccionado
    val cantidadInsumo = MutableLiveData("")

    private val usados = mutableListOf<InsumoUtilizado>()
    private val _insumosUtilizados = MutableLiveData<List<FilaInsumoUtilizado>>(emptyList())
    val insumosUtilizados: LiveData<List<FilaInsumoUtilizado>> get() = _insumosUtilizados
    val sinInsumos: LiveData<Boolean> = _insumosUtilizados.map { it.isEmpty() }

    private val _errorInsumo = MutableLiveData<ErrorAgregarInsumo?>(null)
    val errorInsumo: LiveData<ErrorAgregarInsumo?> get() = _errorInsumo

    // Observaciones (doble vía) y fotos de la galería.
    val observaciones = MutableLiveData("")

    private val _fotoAntes = MutableLiveData<String?>(null)
    val fotoAntes: LiveData<String?> get() = _fotoAntes
    private val _fotoDespues = MutableLiveData<String?>(null)
    val fotoDespues: LiveData<String?> get() = _fotoDespues

    // El ViewModel no abre el selector de fotos: lo pide al Fragment.
    private val _elegirFotoEvent = MutableLiveData<Event<FotoRegistro>>()
    val elegirFotoEvent: LiveData<Event<FotoRegistro>> get() = _elegirFotoEvent

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    init {
        cargar()
        viewModelScope.launch {
            insumoRepository.observarInsumos()
                .catch { emit(emptyList()) }
                .collect {
                    inventario = it
                    _insumosDisponibles.value = it.filter { insumo -> insumo.existencia > 0 }
                    publicarInsumos()
                }
        }
    }

    fun cargar() {
        _state.value = RegistroVisitaUiState.Loading
        viewModelScope.launch {
            val visita: Visita? = llamadaSegura { visitaRepository.obtenerVisita(visitaId) }.getOrNull()
            if (visita == null || !visita.sePuedeRegistrar(LocalDate.now())) {
                _state.value = RegistroVisitaUiState.Error
                return@launch
            }
            val jardin = llamadaSegura { jardinRepository.obtenerJardin(visita.jardinId) }.getOrNull()
            val cliente = jardin?.let { llamadaSegura { clienteRepository.obtenerCliente(it.clienteId) }.getOrNull() }
            _fechaHora.value = formatearFechaHora(visita.fecha, visita.hora)
            _nombreJardin.value = jardin?.nombre.orEmpty()
            _nombreCliente.value = cliente?.nombres?.nombreCompleto.orEmpty()
            _state.value = RegistroVisitaUiState.Idle
        }
    }

    // Al cambiar de tipo se quitan las actividades del anterior.
    fun onTipoSeleccionado(tipo: TipoServicio) {
        _tipo.value = tipo
        marcadas.retainAll { it.tipo == tipo }
        publicarActividades()
        limpiarErrores()
    }

    fun onActividadCambiada(actividad: Actividad, marcada: Boolean) {
        if (marcada) marcadas.add(actividad) else marcadas.remove(actividad)
        publicarActividades()
        limpiarErrores()
    }

    fun onInsumoSeleccionado(insumo: Insumo) {
        _insumoSeleccionado.value = insumo
        _errorInsumo.value = null
    }

    // La cantidad no puede pasar la existencia menos lo que ya se agregó de ese insumo.
    fun onAgregarInsumo() {
        val insumo = _insumoSeleccionado.value
        if (insumo == null) {
            _errorInsumo.value = ErrorAgregarInsumo.SinInsumo
            return
        }
        val cantidad = leerCantidad(cantidadInsumo.value.orEmpty())
        if (cantidad == null || cantidad <= 0) {
            _errorInsumo.value = ErrorAgregarInsumo.Cantidad
            return
        }
        val existencia = inventario.find { it.id == insumo.id }?.existencia ?: 0
        val disponible = existencia - usados.filter { it.insumoId == insumo.id }.sumOf { it.cantidad }
        if (cantidad > disponible) {
            _errorInsumo.value = ErrorAgregarInsumo.Existencia(insumo, disponible.coerceAtLeast(0))
            return
        }
        usados.add(InsumoUtilizado(insumo.id, cantidad))
        val unidos = usados.unidos()
        usados.clear()
        usados.addAll(unidos)
        _errorInsumo.value = null
        _insumoSeleccionado.value = null
        cantidadInsumo.value = ""
        publicarInsumos()
    }

    fun onQuitarInsumo(insumoId: Long) {
        usados.removeAll { it.insumoId == insumoId }
        publicarInsumos()
    }

    fun onElegirFoto(foto: FotoRegistro) {
        _elegirFotoEvent.value = Event(foto)
    }

    fun onFotoElegida(foto: FotoRegistro, uri: String) {
        when (foto) {
            FotoRegistro.ANTES -> _fotoAntes.value = uri
            FotoRegistro.DESPUES -> _fotoDespues.value = uri
        }
    }

    fun finalizar() {
        val actual = _state.value
        if (actual is RegistroVisitaUiState.Guardando || actual is RegistroVisitaUiState.Loading ||
            actual is RegistroVisitaUiState.Error
        ) return

        val datos = DatosRegistro(
            visitaId = visitaId,
            tipoServicio = _tipo.value,
            actividades = marcadas.toSet(),
            observaciones = observaciones.value.orEmpty(),
            fotoAntesUri = _fotoAntes.value,
            fotoDespuesUri = _fotoDespues.value,
            insumos = usados.toList()
        )
        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = RegistroVisitaUiState.Invalido(errores)
            return
        }

        _state.value = RegistroVisitaUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { registroRepository.registrarVisita(datos.aRegistro(LocalDateTime.now())) }.fold(
                onSuccess = {
                    _state.value = RegistroVisitaUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = {
                    _state.value = if (it is ExistenciaInsuficienteException) {
                        RegistroVisitaUiState.ErrorInventario
                    } else {
                        RegistroVisitaUiState.ErrorGuardar
                    }
                }
            )
        }
    }

    private fun publicarActividades() {
        _actividades.value = _tipo.value?.actividades().orEmpty()
            .map { FilaActividad(it, it in marcadas) }
    }

    private fun publicarInsumos() {
        val porId = inventario.associateBy { it.id }
        _insumosUtilizados.value = usados.mapNotNull { uso ->
            porId[uso.insumoId]?.let { FilaInsumoUtilizado(it, uso.cantidad) }
        }
    }

    private fun limpiarErrores() {
        if (_state.value is RegistroVisitaUiState.Invalido) _state.value = RegistroVisitaUiState.Idle
    }
}
