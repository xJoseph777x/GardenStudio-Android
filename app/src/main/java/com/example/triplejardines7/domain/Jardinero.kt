package com.example.triplejardines7.domain

// Jardinero que atiende las visitas (módulo 7). Lista de ejemplo en memoria hasta la fase 4
// (decisión del 23/10/2026): entonces pasa a ser un Usuario con rol Jardinero y conserva su id.
// Cada jardinero cubre una zona; al reasignar se proponen los de la zona del jardín.
data class Jardinero(
    val id: Long = 0,
    val nombre: String,
    val zona: String
)

// Las zonas son texto libre (tarea 52): se comparan sin mayúsculas ni espacios de los extremos.
fun mismaZona(a: String, b: String): Boolean = a.trim().equals(b.trim(), ignoreCase = true)
