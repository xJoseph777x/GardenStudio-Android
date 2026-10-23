package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Planta
import kotlinx.coroutines.flow.Flow

interface PlantaRepository {
    // El catálogo se actualiza solo cuando se agrega una planta.
    fun observarPlantas(): Flow<List<Planta>>

    suspend fun obtenerPlanta(id: Long): Result<Planta>

    // Devuelve la planta con su id asignado.
    suspend fun agregarPlanta(planta: Planta): Result<Planta>
}
