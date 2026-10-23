package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Cliente
import kotlinx.coroutines.flow.Flow

interface ClienteRepository {
    // La lista se actualiza sola cuando se agrega un cliente.
    fun observarClientes(): Flow<List<Cliente>>

    suspend fun obtenerCliente(id: Long): Result<Cliente>

    // Devuelve el cliente con sus ids asignados.
    suspend fun agregarCliente(cliente: Cliente): Result<Cliente>
}
