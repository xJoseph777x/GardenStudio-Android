package com.example.triplejardines7.vistamodelo.registro

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.insumo.Insumo
import com.example.triplejardines7.modelo.insumo.leerCantidad
import com.example.triplejardines7.modelo.registro.Actividad
import com.example.triplejardines7.modelo.registro.CampoRegistro
import com.example.triplejardines7.modelo.registro.DatosRegistro
import com.example.triplejardines7.modelo.registro.ExistenciaInsuficienteException
import com.example.triplejardines7.modelo.registro.InsumoUtilizado
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.registro.actividades
import com.example.triplejardines7.modelo.registro.unidos
import com.example.triplejardines7.modelo.visita.Visita
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import com.example.triplejardines7.vistamodelo.visita.formatearFechaHora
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

// Error al agregar un insumo (antes de finalizar).
enum class ErrorAgregarInsumo {
    SIN_INSUMO,
    CANTIDAD,
    EXISTENCIA
}

enum class FotoRegistro {
    ANTES,
    DESPUES
}

enum class ErrorFinalizar {
    INVENTARIO,
    GUARDAR
}

// Registro de una visita programada de hoy o atrasada: servicio con su checklist, insumos
// (se descuentan del inventario), observaciones y fotos. Al finalizar queda Realizada.
class RegistroVisitaViewModel : ViewModel() {

    private val registroRepositorio = AppModule.provideRegistroVisitaRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val insumoRepositorio = AppModule.provideInsumoRepository()
    private var visitaId = 0
    private var visitaElegida = false

    // La visita se elige una sola vez, cuando ya llegaron las visitas, los jardines y los clientes.
    // Si se volviera a elegir después de finalizar, la visita ya estaría Realizada y se vería el error.
    private val visita = MediatorLiveData<Visita?>().also { datos ->
        datos.addSource(visitaRepositorio.visitas) { elegirVisita() }
        datos.addSource(jardinRepositorio.jardines) { elegirVisita() }
        datos.addSource(clienteRepositorio.clientes) { elegirVisita() }
    }

    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(visita) { elegida -> datos.value = if (elegida == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasVisita: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    // Firestore guarda primero en el teléfono: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    // Tarjeta de la visita.
    val fechaHora: LiveData<String> = visita.map { v -> v?.let { formatearFechaHora(it.fecha, it.hora) }.orEmpty() }
    val nombreJardin: LiveData<String> = visita.map { v ->
        v?.let { jardinRepositorio.buscarJardin(it.jardinId) }?.nombre.orEmpty()
    }
    val nombreCliente: LiveData<String> = visita.map { v ->
        val jardin = v?.let { jardinRepositorio.buscarJardin(it.jardinId) }
        jardin?.let { clienteRepositorio.buscarCliente(it.clienteId) }?.nombres?.nombreCompleto.orEmpty()
    }

    // Servicio y checklist.
    private val _tipo = MutableLiveData<TipoServicio?>(null)
    val tipo: LiveData<TipoServicio?> get() = _tipo
    val hasTipo: LiveData<Boolean> = _tipo.map { it != null }

    private val marcadas = mutableSetOf<Actividad>()
    private val _actividades = MutableLiveData<List<FilaActividad>>(emptyList())
    val actividades: LiveData<List<FilaActividad>> get() = _actividades

    // Insumos: los que se pueden elegir (con existencia) y los agregados.
    val insumosDisponibles: LiveData<List<Insumo>> = insumoRepositorio.insumos.map { lista ->
        lista.filter { it.existencia > 0 }
    }

    private val _insumoSeleccionado = MutableLiveData<Insumo?>(null)
    val insumoSeleccionado: LiveData<Insumo?> get() = _insumoSeleccionado
    val cantidadInsumo = MutableLiveData("")

    private val usados = mutableListOf<InsumoUtilizado>()
    private val _insumosUtilizados = MutableLiveData<List<FilaInsumoUtilizado>>(emptyList())
    val insumosUtilizados: LiveData<List<FilaInsumoUtilizado>> get() = _insumosUtilizados
    val sinInsumos: LiveData<Boolean> = _insumosUtilizados.map { it.isEmpty() }

    // Lo que aún se puede usar del insumo elegido, para el error EXISTENCIA.
    var disponibleDelInsumo = 0
        private set

    private val _errorInsumo = MutableLiveData<ErrorAgregarInsumo?>(null)
    val errorInsumo: LiveData<ErrorAgregarInsumo?> get() = _errorInsumo

    // Observaciones (doble vía) y fotos de la galería.
    val observaciones = MutableLiveData("")

    // Fotos elegidas, ya reducidas a JPEG por la vista.
    private val _fotoAntes = MutableLiveData<ByteArray?>(null)
    val fotoAntes: LiveData<ByteArray?> get() = _fotoAntes
    private val _fotoDespues = MutableLiveData<ByteArray?>(null)
    val fotoDespues: LiveData<ByteArray?> get() = _fotoDespues

    // El ViewModel no abre el selector de fotos: se lo pide al Fragment.
    private val _elegirFoto = MutableLiveData<Event<FotoRegistro>>()
    val elegirFotoEvent: LiveData<Event<FotoRegistro>> get() = _elegirFoto

    private val _errores = MutableLiveData<Map<CampoRegistro, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoRegistro, ErrorCampo>> get() = _errores

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlFinalizar = MutableLiveData<Event<ErrorFinalizar>>()
    val errorAlFinalizar: LiveData<Event<ErrorFinalizar>> get() = _errorAlFinalizar

    fun mostrarVisita(id: Int) {
        if (id == visitaId) return
        visitaId = id
        elegirVisita()
    }

    private fun elegirVisita() {
        if (visitaId == 0 || visitaElegida) return
        // Todavía no llegan de Firestore.
        val visitas = visitaRepositorio.visitas.value ?: return
        if (jardinRepositorio.jardines.value == null || clienteRepositorio.clientes.value == null) return
        visitaElegida = true
        visita.value = visitas.find { it.id == visitaId }?.takeIf { it.sePuedeRegistrar(LocalDate.now()) }
    }

    // Al cambiar de tipo se quitan las actividades del anterior.
    fun onTipoSeleccionado(tipo: TipoServicio) {
        _tipo.value = tipo
        marcadas.retainAll { it.tipo == tipo }
        mostrarActividades()
        _errores.value = emptyMap()
    }

    fun onActividadCambiada(actividad: Actividad, marcada: Boolean) {
        if (marcada) marcadas.add(actividad) else marcadas.remove(actividad)
        mostrarActividades()
        _errores.value = emptyMap()
    }

    fun onInsumoSeleccionado(insumo: Insumo) {
        _insumoSeleccionado.value = insumo
        _errorInsumo.value = null
    }

    // La cantidad no puede pasar la existencia menos lo que ya se agregó de ese insumo.
    fun onAgregarInsumo() {
        val insumo = _insumoSeleccionado.value
        if (insumo == null) {
            _errorInsumo.value = ErrorAgregarInsumo.SIN_INSUMO
            return
        }
        val cantidad = leerCantidad(cantidadInsumo.value.orEmpty())
        if (cantidad == null || cantidad <= 0) {
            _errorInsumo.value = ErrorAgregarInsumo.CANTIDAD
            return
        }
        val existencia = insumoRepositorio.buscarInsumo(insumo.id)?.existencia ?: 0
        val disponible = existencia - usados.filter { it.insumoId == insumo.id }.sumOf { it.cantidad }
        if (cantidad > disponible) {
            disponibleDelInsumo = disponible.coerceAtLeast(0)
            _errorInsumo.value = ErrorAgregarInsumo.EXISTENCIA
            return
        }

        usados.add(InsumoUtilizado(insumo.id, cantidad))
        val unidos = usados.unidos()
        usados.clear()
        usados.addAll(unidos)
        _errorInsumo.value = null
        _insumoSeleccionado.value = null
        cantidadInsumo.value = ""
        mostrarInsumosUsados()
    }

    fun onQuitarInsumo(insumoId: Int) {
        usados.removeAll { it.insumoId == insumoId }
        mostrarInsumosUsados()
    }

    fun onElegirFoto(foto: FotoRegistro) {
        _elegirFoto.value = Event(foto)
    }

    fun onFotoElegida(foto: FotoRegistro, bytes: ByteArray) {
        when (foto) {
            FotoRegistro.ANTES -> _fotoAntes.value = bytes
            FotoRegistro.DESPUES -> _fotoDespues.value = bytes
        }
    }

    fun finalizar() {
        if (estado.value != Estado.CON_DATOS) return

        val datos = DatosRegistro(
            visitaId = visitaId,
            tipoServicio = _tipo.value,
            actividades = marcadas.toSet(),
            observaciones = observaciones.value.orEmpty(),
            insumos = usados.toList()
        )
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            val registro = datos.aRegistro(LocalDateTime.now())
            registroRepositorio.registrarVisita(registro, _fotoAntes.value, _fotoDespues.value)
            _guardado.value = Event(Unit)
        } catch (e: ExistenciaInsuficienteException) {
            _errorAlFinalizar.value = Event(ErrorFinalizar.INVENTARIO)
        } catch (e: Exception) {
            _errorAlFinalizar.value = Event(ErrorFinalizar.GUARDAR)
        }
    }

    private fun mostrarActividades() {
        _actividades.value = _tipo.value?.actividades().orEmpty().map { FilaActividad(it, it in marcadas) }
    }

    private fun mostrarInsumosUsados() {
        val inventario = insumoRepositorio.insumos.value.orEmpty().associateBy { it.id }
        _insumosUtilizados.value = usados.mapNotNull { uso ->
            inventario[uso.insumoId]?.let { FilaInsumoUtilizado(it, uso.cantidad) }
        }
    }
}
