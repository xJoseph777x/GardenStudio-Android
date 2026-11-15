package com.example.triplejardines7.vistamodelo.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.calificacion.Calificacion
import com.example.triplejardines7.modelo.calificacion.promedioCentesimas
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.vistamodelo.Estado
import java.time.LocalDate

// Calificación recibida, con la fecha y el jardín de su visita.
data class FilaCalificacionJardinero(
    val calificacion: Calificacion,
    val fechaVisita: LocalDate?,
    val nombreJardin: String
)

// Datos del historial de un jardinero; promedio null si no tiene calificaciones.
data class HistorialJardinero(
    val nombreJardinero: String,
    val promedioCentesimas: Int?,
    val visitasRealizadas: Int,
    val filas: List<FilaCalificacionJardinero>
)

// Historial de un jardinero: promedio, cantidad de calificaciones, visitas realizadas y sus
// calificaciones por fecha de la visita, de la más reciente a la más antigua.
class HistorialJardineroViewModel : ViewModel() {

    private val calificacionRepositorio = AppModule.provideCalificacionRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private var jardineroId = 0

    // Null si el jardinero no existe. Se vuelve a armar cuando cambia cualquiera de sus fuentes
    // (por ejemplo, una calificación nueva).
    private val historial = MediatorLiveData<HistorialJardinero?>().also { datos ->
        datos.addSource(calificacionRepositorio.calificaciones) { armarHistorial() }
        datos.addSource(visitaRepositorio.visitas) { armarHistorial() }
        datos.addSource(jardinRepositorio.jardines) { armarHistorial() }
        datos.addSource(usuarioRepositorio.jardineros) { armarHistorial() }
    }

    // Empieza cargando hasta que Firestore entrega las calificaciones, las visitas, los jardines y los jardineros.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(historial) { suyo -> datos.value = if (suyo == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasJardinero: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    // Resumen.
    val nombreJardinero: LiveData<String> = historial.map { it?.nombreJardinero.orEmpty() }
    val tienePromedio: LiveData<Boolean> = historial.map { it?.promedioCentesimas != null }
    val promedioTexto: LiveData<String> = historial.map { h ->
        h?.promedioCentesimas?.let { formatearPromedio(it) }.orEmpty()
    }
    val promedioEstrellas: LiveData<Float> = historial.map { (it?.promedioCentesimas ?: 0) / 100f }
    val cantidad: LiveData<Int> = historial.map { it?.filas?.size ?: 0 }
    val visitasRealizadas: LiveData<Int> = historial.map { it?.visitasRealizadas ?: 0 }

    val filas: LiveData<List<FilaCalificacionJardinero>> = historial.map { it?.filas.orEmpty() }
    val sinCalificaciones: LiveData<Boolean> = filas.map { it.isEmpty() }

    fun mostrarJardinero(id: Int) {
        if (id == jardineroId) return
        jardineroId = id
        armarHistorial()
    }

    private fun armarHistorial() {
        if (jardineroId == 0) return
        // Todavía no llegan de Firestore.
        val calificaciones = calificacionRepositorio.calificaciones.value ?: return
        val visitas = visitaRepositorio.visitas.value ?: return
        val jardines = jardinRepositorio.jardines.value ?: return
        val jardineros = usuarioRepositorio.jardineros.value ?: return

        val jardinero = jardineros.find { it.id == jardineroId }
        if (jardinero == null) {
            historial.value = null
            return
        }

        val suyas = calificaciones.filter { it.jardineroId == jardineroId }
        val visitaPorId = visitas.associateBy { it.id }
        val jardinPorId = jardines.associateBy { it.id }

        val filas = suyas
            .map { calificacion ->
                val visita = visitaPorId[calificacion.visitaId]
                FilaCalificacionJardinero(
                    calificacion = calificacion,
                    fechaVisita = visita?.fecha,
                    nombreJardin = visita?.let { jardinPorId[it.jardinId] }?.nombre.orEmpty()
                )
            }
            .sortedWith(
                compareByDescending<FilaCalificacionJardinero> { it.fechaVisita }
                    .thenByDescending { it.calificacion.fechaHora }
            )

        historial.value = HistorialJardinero(
            nombreJardinero = jardinero.nombre,
            promedioCentesimas = suyas.promedioCentesimas(),
            visitasRealizadas = visitas.count { it.jardineroId == jardineroId && it.estado == EstadoVisita.REALIZADA },
            filas = filas
        )
    }
}
