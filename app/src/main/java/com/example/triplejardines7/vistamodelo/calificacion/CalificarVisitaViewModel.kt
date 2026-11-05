package com.example.triplejardines7.vistamodelo.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.calificacion.CampoCalificacion
import com.example.triplejardines7.modelo.calificacion.DatosCalificacion
import com.example.triplejardines7.modelo.calificacion.VisitaYaCalificadaException
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import com.example.triplejardines7.vistamodelo.visita.formatearFechaHora
import java.time.LocalDateTime

// Cómo se cierra la pantalla: con la calificación guardada o sin calificar.
enum class CierreCalificacion {
    GUARDADA,
    OMITIDA
}

enum class ErrorCalificar {
    YA_CALIFICADA,
    GUARDAR
}

// Calificar una visita realizada: de 1 a 5 estrellas y comentario opcional.
// Solo visitas realizadas y sin calificación; una por visita.
class CalificarVisitaViewModel : ViewModel() {

    private val repositorio = AppModule.provideCalificacionRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private var visitaId = 0

    private val estado = MutableLiveData(Estado.CARGANDO)
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasVisita: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    // Tarjeta de la visita.
    private val _fechaHora = MutableLiveData("")
    val fechaHora: LiveData<String> get() = _fechaHora
    private val _nombreJardin = MutableLiveData("")
    val nombreJardin: LiveData<String> get() = _nombreJardin
    private val _nombreJardinero = MutableLiveData("")
    val nombreJardinero: LiveData<String> get() = _nombreJardinero

    // Estrellas de la RatingBar (0 = sin elegir) y comentario.
    val estrellas = MutableLiveData(0f)
    val comentario = MutableLiveData("")

    private val _errores = MutableLiveData<Map<CampoCalificacion, ErrorCampo>>(emptyMap())

    // El aviso de estrellas se ve después de intentar enviar sin ellas y se quita al elegirlas.
    val errorEstrellas: LiveData<Boolean> = MediatorLiveData<Boolean>().also { aviso ->
        val actualizar = {
            aviso.value = _errores.value?.containsKey(CampoCalificacion.ESTRELLAS) == true &&
                (estrellas.value ?: 0f) < 1f
        }
        aviso.addSource(_errores) { actualizar() }
        aviso.addSource(estrellas) { actualizar() }
    }

    private val _cerrar = MutableLiveData<Event<CierreCalificacion>>()
    val cerrarEvent: LiveData<Event<CierreCalificacion>> get() = _cerrar

    private val _errorAlEnviar = MutableLiveData<Event<ErrorCalificar>>()
    val errorAlEnviar: LiveData<Event<ErrorCalificar>> get() = _errorAlEnviar

    fun mostrarVisita(id: Int) {
        if (id == visitaId) return
        visitaId = id

        val visita = visitaRepositorio.buscarVisita(id)
        if (visita == null || visita.estado != EstadoVisita.REALIZADA || repositorio.estaCalificada(id)) {
            estado.value = Estado.ERROR
            return
        }

        _fechaHora.value = formatearFechaHora(visita.fecha, visita.hora)
        _nombreJardin.value = jardinRepositorio.buscarJardin(visita.jardinId)?.nombre.orEmpty()
        _nombreJardinero.value = usuarioRepositorio.buscarJardinero(visita.jardineroId)?.nombre.orEmpty()
        estado.value = Estado.CON_DATOS
    }

    fun enviar() {
        if (estado.value != Estado.CON_DATOS) return

        val datos = DatosCalificacion(
            visitaId = visitaId,
            estrellas = (estrellas.value ?: 0f).toInt(),
            comentario = comentario.value.orEmpty()
        )
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.calificarVisita(datos.aCalificacion(LocalDateTime.now()))
            _cerrar.value = Event(CierreCalificacion.GUARDADA)
        } catch (e: VisitaYaCalificadaException) {
            _errorAlEnviar.value = Event(ErrorCalificar.YA_CALIFICADA)
        } catch (e: Exception) {
            _errorAlEnviar.value = Event(ErrorCalificar.GUARDAR)
        }
    }

    // Sin guardar: la visita queda en "Por calificar".
    fun omitir() {
        _cerrar.value = Event(CierreCalificacion.OMITIDA)
    }
}
