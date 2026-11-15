package com.example.triplejardines7.vistamodelo.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.calificacion.ResumenJardinero
import com.example.triplejardines7.modelo.calificacion.rankingJardineros
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Fila del ranking: posición solo para los que tienen calificaciones (null = sin posición).
data class FilaRanking(
    val resumen: ResumenJardinero,
    val posicion: Int?
)

// Ranking de jardineros: mayor promedio primero. También cuenta las visitas realizadas sin calificar,
// para el botón "Por calificar".
class CalificacionViewModel : ViewModel() {

    private val calificacionRepositorio = AppModule.provideCalificacionRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()

    private val _porCalificar = MutableLiveData(0)
    val porCalificar: LiveData<Int> get() = _porCalificar

    // El ranking se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _filas = MediatorLiveData<List<FilaRanking>>().also { filas ->
        filas.addSource(calificacionRepositorio.calificaciones) { armarRanking() }
        filas.addSource(visitaRepositorio.visitas) { armarRanking() }
        filas.addSource(usuarioRepositorio.jardineros) { armarRanking() }
    }
    val filas: LiveData<List<FilaRanking>> get() = _filas

    // Empieza cargando hasta que Firestore entrega los datos.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(calificacionRepositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irAPorCalificar = MutableLiveData<Event<Unit>>()
    val irAPorCalificar: LiveData<Event<Unit>> get() = _irAPorCalificar

    private val _irAHistorial = MutableLiveData<Event<Int>>()
    val irAHistorial: LiveData<Event<Int>> get() = _irAHistorial

    fun onPorCalificar() {
        _irAPorCalificar.value = Event(Unit)
    }

    fun onJardineroSeleccionado(jardineroId: Int) {
        _irAHistorial.value = Event(jardineroId)
    }

    private fun armarRanking() {
        // Todavía no llegan de Firestore.
        val calificaciones = calificacionRepositorio.calificaciones.value ?: return
        val visitas = visitaRepositorio.visitas.value ?: return

        val calificadas = calificaciones.map { it.visitaId }.toSet()
        _porCalificar.value = visitas.count { it.estado == EstadoVisita.REALIZADA && it.id !in calificadas }

        var posicion = 0
        _filas.value = rankingJardineros(usuarioRepositorio.jardineros.value.orEmpty(), calificaciones).map { resumen ->
            FilaRanking(resumen, if (resumen.promedioCentesimas != null) ++posicion else null)
        }
    }
}
