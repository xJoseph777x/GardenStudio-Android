package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardin
import kotlinx.coroutines.flow.Flow

interface JardinRepository {
    // Jardines de un cliente; la lista se actualiza sola cuando se agrega uno.
    fun observarJardines(clienteId: Long): Flow<List<Jardin>>

    // Jardines de todos los clientes (Agenda, módulo 7).
    fun observarTodosLosJardines(): Flow<List<Jardin>>

    suspend fun obtenerJardin(id: Long): Result<Jardin>

    // Devuelve el jardín con su id asignado. Falla si el cliente no existe.
    suspend fun agregarJardin(jardin: Jardin): Result<Jardin>
}
