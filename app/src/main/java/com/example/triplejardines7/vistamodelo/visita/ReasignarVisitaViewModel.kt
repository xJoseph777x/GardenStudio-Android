package com.example.triplejardines7.vistamodelo.visita

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.usuario.Jardinero
import com.example.triplejardines7.modelo.usuario.mismaZona
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.HorarioOcupadoException
import com.example.triplejardines7.modelo.visita.Visita
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

data class DetalleReasignacion(
    val visita: Visita,
    val nombreJardin: String,
    val zona: String,
    val jardineroActual: String,
    val opciones: List<Jardinero>,
    val soloZona: Boolean
)

enum class ErrorReasignar {
    SIN_JARDINERO,
    HORARIO_OCUPADO
}

// Reasignar el jardinero de una visita programada.
class ReasignarVisitaViewModel : ViewModel() {

    private val repositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private var visitaId = 0
    private var detalleArmado = false

    private val _detalle = MediatorLiveData<DetalleReasignacion?>().also { datos ->
        datos.addSource(repositorio.visitas) { armarDetalle() }
        datos.addSource(jardinRepositorio.jardines) { armarDetalle() }
        datos.addSource(usuarioRepositorio.jardineros) { armarDetalle() }
    }
    val detalle: LiveData<DetalleReasignacion?> get() = _detalle

    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(_detalle) { detalle -> datos.value = if (detalle == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasVisita: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    val fechaHora: LiveData<String> = _detalle.map { d ->
        d?.let { formatearFechaHora(it.visita.fecha, it.visita.hora) }.orEmpty()
    }
    val nombreJardin: LiveData<String> = _detalle.map { it?.nombreJardin.orEmpty() }
    val zona: LiveData<String> = _detalle.map { it?.zona.orEmpty() }
    val jardineroActual: LiveData<String> = _detalle.map { it?.jardineroActual.orEmpty() }
    val soloZona: LiveData<Boolean> = _detalle.map { it?.soloZona ?: true }

    private val _seleccionado = MutableLiveData<Jardinero?>(null)
    val seleccionado: LiveData<Jardinero?> get() = _seleccionado

    private val _error = MutableLiveData<ErrorReasignar?>(null)
    val error: LiveData<ErrorReasignar?> get() = _error

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    fun mostrarVisita(id: Int) {
        if (id == visitaId) return
        visitaId = id
        armarDetalle()
    }

    private fun armarDetalle() {
        if (visitaId == 0 || detalleArmado) return
        val visitas = repositorio.visitas.value ?: return
        val jardines = jardinRepositorio.jardines.value ?: return
        val jardineros = usuarioRepositorio.jardineros.value ?: return
        detalleArmado = true

        val visita = visitas.find { it.id == visitaId }
        if (visita == null || visita.estado != EstadoVisita.PROGRAMADA) {
            _detalle.value = null
            return
        }

        val jardin = jardines.find { it.id == visita.jardinId }
        val zona = jardin?.zona.orEmpty()
        val otros = jardineros.filter { it.id != visita.jardineroId }
        val deLaZona = otros.filter { mismaZona(it.zona, zona) }
        _detalle.value = DetalleReasignacion(
            visita = visita,
            nombreJardin = jardin?.nombre.orEmpty(),
            zona = zona,
            jardineroActual = jardineros.find { it.id == visita.jardineroId }?.nombre.orEmpty(),
            opciones = deLaZona.ifEmpty { otros },
            soloZona = deLaZona.isNotEmpty()
        )
    }

    fun onJardineroSeleccionado(jardinero: Jardinero) {
        _seleccionado.value = jardinero
        _error.value = null
    }

    fun confirmar() {
        if (_detalle.value == null) return
        val jardinero = _seleccionado.value
        if (jardinero == null) {
            _error.value = ErrorReasignar.SIN_JARDINERO
            return
        }

        try {
            repositorio.reasignarVisita(visitaId, jardinero.id)
            _guardado.value = Event(Unit)
        } catch (e: HorarioOcupadoException) {
            _error.value = ErrorReasignar.HORARIO_OCUPADO
        } catch (e: Exception) {
            _errorAlGuardar.value = Event(Unit)
        }
    }
}
