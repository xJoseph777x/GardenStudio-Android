package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.TrabajoPortafolio
import kotlinx.coroutines.flow.Flow

interface PortafolioRepository {
    // Registros con fotos, destacados primero; se actualiza sola con cada registro o destacado.
    fun observarTrabajos(): Flow<List<TrabajoPortafolio>>

    // Solo registros que existen y tienen fotos.
    suspend fun cambiarDestacado(registroId: Long, destacado: Boolean): Result<Unit>
}
