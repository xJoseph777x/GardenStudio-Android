package com.example.triplejardines7.modelo.jardin

// Jardín de un cliente (módulo 4). La zona es dato del jardín (decisión del 23/10/2026):
// la Agenda filtra las visitas por la zona de su jardín.
// La superficie va en centésimas de m²: 25000 es 250 m².
data class Jardin(
    val id: Int = 0,
    val clienteId: Int,
    val nombre: String,
    val direccion: String,
    val zona: String,
    val superficieCentesimasM2: Int? = null,
    val descripcion: String? = null
)
