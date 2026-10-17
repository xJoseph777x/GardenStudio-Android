package com.example.triplejardines7.data.repository

// TEMPORAL: reemplazar por repositorio con Room
class TemporaryAuthRepository : AuthRepository {
    override suspend fun login(usuario: String, contrasena: String): Result<Unit> {
        return Result.success(Unit)
    }
}
