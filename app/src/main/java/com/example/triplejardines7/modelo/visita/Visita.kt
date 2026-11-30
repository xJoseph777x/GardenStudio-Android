package com.example.triplejardines7.modelo.visita

import java.time.LocalDate
import java.time.LocalTime

// Estados de una visita.
enum class EstadoVisita {
    PROGRAMADA,
    REALIZADA,
    CANCELADA
}

data class Visita(
    val id: Int = 0,
    val jardinId: Int,
    val jardineroId: Int,
    val fecha: LocalDate,
    val hora: LocalTime,
    val estado: EstadoVisita = EstadoVisita.PROGRAMADA
) {
    fun sePuedeRegistrar(hoy: LocalDate): Boolean =
        estado == EstadoVisita.PROGRAMADA && !fecha.isAfter(hoy)

    fun estaAtrasada(hoy: LocalDate): Boolean =
        estado == EstadoVisita.PROGRAMADA && fecha.isBefore(hoy)
}

// El jardinero ya tiene otra visita programada a la misma fecha y hora.
class HorarioOcupadoException(jardineroId: Int) :
    IllegalStateException("El jardinero $jardineroId ya tiene una visita a esa fecha y hora")
