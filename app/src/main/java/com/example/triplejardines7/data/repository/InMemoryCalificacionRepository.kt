package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Calificacion
import com.example.triplejardines7.domain.ESTRELLAS_MAXIMO
import com.example.triplejardines7.domain.ESTRELLAS_MINIMO
import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.VisitaYaCalificadaException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.LocalTime

// Lógica v1: las calificaciones viven en memoria mientras la app está abierta (tarea 46).
// Consulta las visitas para calificar solo las realizadas y guardar su jardinero.
// usuarioActual da el id del usuario con sesión, que queda en la calificación (fase 4).
class InMemoryCalificacionRepository(
    private val visitaRepository: VisitaRepository,
    private val usuarioActual: () -> Long?
) : CalificacionRepository {

    private val mutex = Mutex()
    private val calificaciones = MutableStateFlow<List<Calificacion>>(emptyList())

    private var siguienteCalificacionId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // visitaId 5 = visita realizada de ejemplo de InMemoryVisitaRepository (Jardín Norte, Ana Torres, hace 3 días).
        val fecha = LocalDate.now().minusDays(3)
        calificaciones.value = listOf(
            Calificacion(
                id = siguienteCalificacionId++,
                visitaId = 5L,
                jardineroId = 2L,
                estrellas = 5,
                comentario = "Muy puntual y dejó todo limpio",
                fechaHora = fecha.atTime(LocalTime.of(18, 0))
            )
        )
    }

    override fun observarCalificaciones(): Flow<List<Calificacion>> = calificaciones.asStateFlow()

    override suspend fun estaCalificada(visitaId: Long): Result<Boolean> =
        Result.success(calificaciones.value.any { it.visitaId == visitaId })

    override suspend fun calificarVisita(calificacion: Calificacion): Result<Calificacion> =
        mutex.withLock {
            // Se vuelve a revisar por si llega sin pasar por la validación.
            if (calificacion.estrellas !in ESTRELLAS_MINIMO..ESTRELLAS_MAXIMO) {
                return@withLock Result.failure(IllegalArgumentException("Las estrellas van de 1 a 5"))
            }
            if (calificaciones.value.any { it.visitaId == calificacion.visitaId }) {
                return@withLock Result.failure(VisitaYaCalificadaException(calificacion.visitaId))
            }
            val visita = visitaRepository.obtenerVisita(calificacion.visitaId)
                .getOrElse { return@withLock Result.failure(it) }
            if (visita.estado != EstadoVisita.REALIZADA) {
                return@withLock Result.failure(IllegalStateException("La visita ${visita.id} no está realizada"))
            }
            val nueva = calificacion.copy(
                id = siguienteCalificacionId++,
                jardineroId = visita.jardineroId,
                usuarioId = usuarioActual()
            )
            calificaciones.value = (calificaciones.value + nueva).sortedByDescending { it.fechaHora }
            Result.success(nueva)
        }
}
