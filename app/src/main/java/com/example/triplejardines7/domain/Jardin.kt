package com.example.triplejardines7.domain

// Jardín de un cliente (módulo 4). La zona es dato del jardín (decisión del 23/10/2026):
// la Agenda filtra las visitas por la zona de su jardín.
data class Jardin(
    val id: Long = 0,
    val clienteId: Long,
    val nombre: String,
    val direccion: String,
    val zona: String,
    val superficieM2: Double? = null,
    val descripcion: String? = null
)
