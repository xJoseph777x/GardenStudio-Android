package com.example.triplejardines7.modelo.planta

// Temporada de la planta (decisión del 23/10/2026): las estaciones del año o todo el año.
enum class Temporada {
    PRIMAVERA,
    VERANO,
    OTONO,
    INVIERNO,
    TODO_EL_ANIO
}

// Planta del catálogo (módulo 5). El precio se guarda en centavos (regla de datos).
// La disponibilidad no se guarda aquí: se calculará con el stock del inventario (módulo 6).
data class Planta(
    val id: Int = 0,
    val nombre: String,
    val precioCentavos: Int,
    val temporada: Temporada = Temporada.TODO_EL_ANIO,
    val cuidados: String? = null,
    val riego: String? = null,
    val poda: String? = null,
    val fertilizacion: String? = null,
    // Nombre de su documento en "fotos" (tarea 95); null si no tiene foto.
    val foto: String? = null
)
