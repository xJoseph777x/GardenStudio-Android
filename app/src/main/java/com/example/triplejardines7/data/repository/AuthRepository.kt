package com.example.triplejardines7.data.repository

interface AuthRepository {
    suspend fun login(usuario: String, contrasena: String): Result<Unit>
}
