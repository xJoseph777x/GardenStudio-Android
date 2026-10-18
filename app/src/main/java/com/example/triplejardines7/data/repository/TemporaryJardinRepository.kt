package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardin

// TEMPORAL: reemplazar por repositorio con Room
class TemporaryJardinRepository : JardinRepository {
    override suspend fun obtenerJardines(clienteId: Int): Result<List<Jardin>> {
        val jardines = listOf(
            Jardin(id = 1, clienteId = 1, nombre = "Jardín Central", direccion = "Av. Reforma 123"),
            Jardin(id = 2, clienteId = 1, nombre = "Jardín Norte", direccion = "Calle Roble 45"),
            Jardin(id = 3, clienteId = 2, nombre = "Jardín Sur", direccion = "Calle Pino 78")
        )
        return Result.success(jardines.filter { it.clienteId == clienteId })
    }
}
