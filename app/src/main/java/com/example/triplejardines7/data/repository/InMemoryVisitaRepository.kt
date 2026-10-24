package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.EstadoVisita
import com.example.triplejardines7.domain.HorarioOcupadoException
import com.example.triplejardines7.domain.Visita
import com.example.triplejardines7.domain.yaPaso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Lógica v1: las visitas viven en memoria mientras la app está abierta (tarea 46).
// Consulta jardines y jardineros para no guardar visitas de algo que no existe.
class InMemoryVisitaRepository(
    private val jardinRepository: JardinRepository,
    private val jardineroRepository: JardineroRepository
) : VisitaRepository {

    private val mutex = Mutex()
    private val visitas = MutableStateFlow<List<Visita>>(emptyList())

    private var siguienteVisitaId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // jardinId 1 a 3 = Jardín Central (Centro), Jardín Norte (Norte) y Jardín Sur (Sur), de InMemoryJardinRepository.
        // jardineroId 1 a 4 = Carlos Ramírez (Centro), Ana Torres (Norte), Luis Méndez (Sur) y Sofía Herrera (Centro).
        val hoy = LocalDate.now()
        visitas.value = listOf(
            Visita(jardinId = 1L, jardineroId = 1L, fecha = hoy, hora = LocalTime.of(9, 0)),
            Visita(jardinId = 2L, jardineroId = 2L, fecha = hoy.plusDays(1), hora = LocalTime.of(10, 30)),
            Visita(jardinId = 3L, jardineroId = 3L, fecha = hoy.plusDays(2), hora = LocalTime.of(8, 0)),
            Visita(jardinId = 1L, jardineroId = 4L, fecha = hoy.plusDays(3), hora = LocalTime.of(12, 0)),
            Visita(
                jardinId = 2L, jardineroId = 2L, fecha = hoy.minusDays(3), hora = LocalTime.of(9, 0),
                estado = EstadoVisita.REALIZADA
            ),
            // Atrasada: programada ayer y sin registrar (módulo 8).
            Visita(jardinId = 3L, jardineroId = 3L, fecha = hoy.minusDays(1), hora = LocalTime.of(11, 0))
        ).map { it.copy(id = siguienteVisitaId++) }.ordenadas()
    }

    override fun observarVisitas(): Flow<List<Visita>> = visitas.asStateFlow()

    override suspend fun obtenerVisita(id: Long): Result<Visita> {
        val visita = visitas.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe la visita $id"))
        return Result.success(visita)
    }

    override suspend fun agregarVisita(visita: Visita): Result<Visita> = mutex.withLock {
        // Se vuelve a revisar por si el alta llega sin pasar por la validación.
        if (yaPaso(visita.fecha, visita.hora, LocalDateTime.now())) {
            return@withLock Result.failure(IllegalArgumentException("La fecha y hora ya pasaron"))
        }
        if (jardinRepository.obtenerJardin(visita.jardinId).isFailure) {
            return@withLock Result.failure(NoSuchElementException("No existe el jardín ${visita.jardinId}"))
        }
        if (jardineroRepository.obtenerJardinero(visita.jardineroId).isFailure) {
            return@withLock Result.failure(NoSuchElementException("No existe el jardinero ${visita.jardineroId}"))
        }
        // Sin id todavía (0): no coincide con ninguna visita guardada.
        val programada = visita.copy(id = 0L, estado = EstadoVisita.PROGRAMADA)
        if (horarioOcupado(programada)) {
            return@withLock Result.failure(HorarioOcupadoException(programada.jardineroId))
        }
        val nueva = programada.copy(id = siguienteVisitaId++)
        visitas.value = (visitas.value + nueva).ordenadas()
        Result.success(nueva)
    }

    override suspend fun reasignarVisita(visitaId: Long, jardineroId: Long): Result<Visita> =
        mutex.withLock {
            val actual = programada(visitaId).getOrElse { return@withLock Result.failure(it) }
            if (actual.jardineroId == jardineroId) {
                return@withLock Result.failure(IllegalArgumentException("Es el mismo jardinero"))
            }
            if (jardineroRepository.obtenerJardinero(jardineroId).isFailure) {
                return@withLock Result.failure(NoSuchElementException("No existe el jardinero $jardineroId"))
            }
            val reasignada = actual.copy(jardineroId = jardineroId)
            if (horarioOcupado(reasignada)) {
                return@withLock Result.failure(HorarioOcupadoException(jardineroId))
            }
            reemplazar(reasignada)
            Result.success(reasignada)
        }

    override suspend fun cancelarVisita(visitaId: Long): Result<Visita> = mutex.withLock {
        val actual = programada(visitaId).getOrElse { return@withLock Result.failure(it) }
        val cancelada = actual.copy(estado = EstadoVisita.CANCELADA)
        reemplazar(cancelada)
        Result.success(cancelada)
    }

    override suspend fun marcarRealizada(visitaId: Long): Result<Visita> = mutex.withLock {
        val actual = programada(visitaId).getOrElse { return@withLock Result.failure(it) }
        if (!actual.sePuedeRegistrar(LocalDate.now())) {
            return@withLock Result.failure(IllegalStateException("La visita $visitaId todavía no se puede registrar"))
        }
        val realizada = actual.copy(estado = EstadoVisita.REALIZADA)
        reemplazar(realizada)
        Result.success(realizada)
    }

    // Llamar dentro del mutex. La visita debe existir y seguir programada.
    private fun programada(visitaId: Long): Result<Visita> {
        val visita = visitas.value.find { it.id == visitaId }
            ?: return Result.failure(NoSuchElementException("No existe la visita $visitaId"))
        if (visita.estado != EstadoVisita.PROGRAMADA) {
            return Result.failure(IllegalStateException("La visita $visitaId no está programada"))
        }
        return Result.success(visita)
    }

    // Otra visita programada del mismo jardinero a la misma fecha y hora.
    private fun horarioOcupado(visita: Visita): Boolean = visitas.value.any {
        it.id != visita.id &&
            it.estado == EstadoVisita.PROGRAMADA &&
            it.jardineroId == visita.jardineroId &&
            it.fecha == visita.fecha &&
            it.hora == visita.hora
    }

    private fun reemplazar(visita: Visita) {
        visitas.value = visitas.value.map { if (it.id == visita.id) visita else it }.ordenadas()
    }

    private fun List<Visita>.ordenadas(): List<Visita> = sortedWith(compareBy({ it.fecha }, { it.hora }))
}
