package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardin

interface JardinRepository {
    suspend fun obtenerJardines(clienteId: Int): Result<List<Jardin>>
}
