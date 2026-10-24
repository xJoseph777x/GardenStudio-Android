package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.TrabajoPortafolio
import com.example.triplejardines7.domain.armarPortafolio
import com.example.triplejardines7.domain.tieneFotos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Lógica v1: los destacados viven en memoria mientras la app está abierta (tarea 46).
// Los trabajos salen de los registros de visita (módulo 8) y sus visitas; aquí solo se guarda
// qué registros están destacados. Sin datos de ejemplo: las fotos son URIs del teléfono (tarea 60).
class InMemoryPortafolioRepository(
    private val registroVisitaRepository: RegistroVisitaRepository,
    private val visitaRepository: VisitaRepository
) : PortafolioRepository {

    private val mutex = Mutex()
    private val destacados = MutableStateFlow<Set<Long>>(emptySet())

    override fun observarTrabajos(): Flow<List<TrabajoPortafolio>> = combine(
        registroVisitaRepository.observarRegistros(),
        visitaRepository.observarVisitas(),
        destacados
    ) { registros, visitas, ids -> armarPortafolio(registros, visitas, ids) }

    override suspend fun cambiarDestacado(registroId: Long, destacado: Boolean): Result<Unit> =
        mutex.withLock {
            val registro = registroVisitaRepository.observarRegistros().first().find { it.id == registroId }
                ?: return@withLock Result.failure(NoSuchElementException("No existe el registro $registroId"))
            if (!registro.tieneFotos()) {
                return@withLock Result.failure(IllegalStateException("El registro $registroId no tiene fotos"))
            }
            destacados.value = if (destacado) destacados.value + registroId else destacados.value - registroId
            Result.success(Unit)
        }
}
