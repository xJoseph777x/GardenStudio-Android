package com.example.triplejardines7.modelo.usuario

// Jardinero que atiende las visitas.
data class Jardinero(
    val id: Int = 0,
    val nombre: String,
    val zona: String
)

fun mismaZona(a: String, b: String): Boolean = a.trim().equals(b.trim(), ignoreCase = true)
