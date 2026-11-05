package com.example.triplejardines7.modelo.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.VisitaRepository
import java.time.LocalDate
import java.time.LocalTime

// Consulta las visitas para calificar solo las realizadas y guardar su jardinero.
// usuarioActual da el id del usuario con sesión, que queda en la calificación.
class CalificacionRepository(
    private val visitaRepository: VisitaRepository,
    private val usuarioActual: () -> Int?
) {

    // De la más reciente a la más antigua.
    private val listaCalificaciones = MutableLiveData<List<Calificacion>>()
    val calificaciones: LiveData<List<Calificacion>> get() = listaCalificaciones

    private var siguienteCalificacionId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // visitaId 5 = visita realizada de ejemplo de VisitaRepository (Jardín Norte, Ana Torres, hace 3 días).
        val fecha = LocalDate.now().minusDays(3)
        listaCalificaciones.value = listOf(
            Calificacion(
                id = siguienteCalificacionId++,
                visitaId = 5,
                jardineroId = 2,
                estrellas = 5,
                comentario = "Muy puntual y dejó todo limpio",
                fechaHora = fecha.atTime(LocalTime.of(18, 0))
            )
        )
    }

    fun estaCalificada(visitaId: Int): Boolean = calificaciones.value.orEmpty().any { it.visitaId == visitaId }

    // Solo visitas realizadas y sin calificación (lanza VisitaYaCalificadaException si ya tiene una).
    // El jardinero se toma de la visita.
    fun calificarVisita(calificacion: Calificacion): Calificacion {
        require(calificacion.estrellas in ESTRELLAS_MINIMO..ESTRELLAS_MAXIMO) { "Las estrellas van de 1 a 5" }
        if (estaCalificada(calificacion.visitaId)) throw VisitaYaCalificadaException(calificacion.visitaId)

        val visita = visitaRepository.buscarVisita(calificacion.visitaId)
            ?: throw NoSuchElementException("No existe la visita ${calificacion.visitaId}")
        check(visita.estado == EstadoVisita.REALIZADA) { "La visita ${visita.id} no está realizada" }

        val nueva = calificacion.copy(
            id = siguienteCalificacionId++,
            jardineroId = visita.jardineroId,
            usuarioId = usuarioActual()
        )
        listaCalificaciones.value = (calificaciones.value.orEmpty() + nueva).sortedByDescending { it.fechaHora }
        return nueva
    }
}
