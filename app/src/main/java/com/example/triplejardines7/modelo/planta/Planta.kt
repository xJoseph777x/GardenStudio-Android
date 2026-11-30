package com.example.triplejardines7.modelo.planta

// Temporada de la planta
enum class Temporada {
    PRIMAVERA,
    VERANO,
    OTONO,
    INVIERNO,
    TODO_EL_ANIO
}

// Planta del catálogo.
data class Planta(
    val id: Int = 0,
    val nombre: String,
    val precioCentavos: Int,
    val temporada: Temporada = Temporada.TODO_EL_ANIO,
    val cuidados: String? = null,
    val riego: String? = null,
    val poda: String? = null,
    val fertilizacion: String? = null,
    val foto: String? = null
)
