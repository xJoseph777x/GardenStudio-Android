package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardin

interface JardinRepository {
    suspend fun obtenerJardines(): Result<List<Jardin>>
}
