package com.example.triplejardines7.domain

// Jardinero que atiende las visitas (módulo 7). Desde la tarea 63 sale de un Usuario con rol
// Jardinero, con el mismo id (UsuarioJardineroRepository).
// Cada jardinero cubre una zona; al reasignar se proponen los de la zona del jardín.
data class Jardinero(
    val id: Long = 0,
    val nombre: String,
    val zona: String
)

// Las zonas son texto libre (tarea 52): se comparan sin mayúsculas ni espacios de los extremos.
fun mismaZona(a: String, b: String): Boolean = a.trim().equals(b.trim(), ignoreCase = true)
