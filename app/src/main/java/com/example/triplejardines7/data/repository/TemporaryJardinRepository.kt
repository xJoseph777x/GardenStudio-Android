package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardin

// TEMPORAL: reemplazar por repositorio con Room
class TemporaryJardinRepository : JardinRepository {
    override suspend fun obtenerJardines(): Result<List<Jardin>> {
        return Result.success(
            listOf(
                Jardin(id = 1, nombre = "Jardín Central", direccion = "Av. Reforma 123"),
                Jardin(id = 2, nombre = "Jardín Norte", direccion = "Calle Roble 45")
            )
        )
    }
}
