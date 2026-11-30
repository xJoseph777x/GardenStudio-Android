package com.example.triplejardines7.modelo.jardin

// Jardín de un cliente.
data class Jardin(
    val id: Int = 0,
    val clienteId: Int,
    val nombre: String,
    val direccion: String,
    val zona: String,
    val superficieCentesimasM2: Int? = null,
    val descripcion: String? = null
)
