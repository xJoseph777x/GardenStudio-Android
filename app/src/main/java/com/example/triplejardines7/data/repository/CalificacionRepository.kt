package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Calificacion
import kotlinx.coroutines.flow.Flow

interface CalificacionRepository {
    // Todas las calificaciones, de la más reciente a la más antigua; se actualiza sola con cada una.
    fun observarCalificaciones(): Flow<List<Calificacion>>

    suspend fun estaCalificada(visitaId: Long): Result<Boolean>

    // Solo visitas realizadas y sin calificación (VisitaYaCalificadaException si ya tiene una).
    // El jardinero se toma de la visita.
    suspend fun calificarVisita(calificacion: Calificacion): Result<Calificacion>
}
