package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Cliente

// TEMPORAL: reemplazar por repositorio con Room
class TemporaryClienteRepository : ClienteRepository {
    override suspend fun obtenerClientes(): Result<List<Cliente>> {
        return Result.success(
            listOf(
                Cliente(id = 1, nombre = "María López", telefono = "555-0101"),
                Cliente(id = 2, nombre = "Juan Pérez", telefono = "555-0102"),
                Cliente(id = 3, nombre = "Ana Gómez", telefono = "555-0103")
            )
        )
    }
}
