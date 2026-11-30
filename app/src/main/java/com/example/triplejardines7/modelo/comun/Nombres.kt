package com.example.triplejardines7.modelo.comun

// Nombre de una Persona.
data class Nombres(
    val nombre: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String = ""
) {
    val nombreCompleto: String
        get() = listOf(nombre, apellidoPaterno, apellidoMaterno)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
}
