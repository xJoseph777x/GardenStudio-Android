package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Cliente

interface ClienteRepository {
    suspend fun obtenerClientes(): Result<List<Cliente>>
}
