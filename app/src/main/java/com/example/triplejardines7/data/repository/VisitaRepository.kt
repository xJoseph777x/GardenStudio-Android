package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Visita
import kotlinx.coroutines.flow.Flow

interface VisitaRepository {
    // Todas las visitas, por fecha y hora; la lista se actualiza sola con cada cambio.
    fun observarVisitas(): Flow<List<Visita>>

    suspend fun obtenerVisita(id: Long): Result<Visita>

    // Devuelve la visita programada con su id. Falla con HorarioOcupadoException si el jardinero
    // ya tiene otra visita a esa fecha y hora.
    suspend fun agregarVisita(visita: Visita): Result<Visita>

    // Solo visitas programadas. Mismo control de horario que el alta.
    suspend fun reasignarVisita(visitaId: Long, jardineroId: Long): Result<Visita>

    // Solo visitas programadas; la visita se conserva con estado Cancelada.
    suspend fun cancelarVisita(visitaId: Long): Result<Visita>

    // Al finalizar su registro (módulo 8). Solo visitas que se pueden registrar (hoy o atrasadas).
    suspend fun marcarRealizada(visitaId: Long): Result<Visita>
}
