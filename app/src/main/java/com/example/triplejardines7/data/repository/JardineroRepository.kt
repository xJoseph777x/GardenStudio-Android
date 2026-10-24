package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardinero
import kotlinx.coroutines.flow.Flow

// Desde la fase 4 (tarea 63) lo implementa UsuarioJardineroRepository: los usuarios con rol Jardinero.
interface JardineroRepository {
    fun observarJardineros(): Flow<List<Jardinero>>

    suspend fun obtenerJardinero(id: Long): Result<Jardinero>
}
