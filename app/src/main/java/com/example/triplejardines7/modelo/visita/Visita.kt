package com.example.triplejardines7.modelo.visita

import java.time.LocalDate
import java.time.LocalTime

// Estados de una visita (decisión del 23/10/2026). La Agenda crea visitas programadas y puede
// cancelarlas; el Registro de visitas (módulo 8) las marca como realizadas.
enum class EstadoVisita {
    PROGRAMADA,
    REALIZADA,
    CANCELADA
}

// Visita de mantenimiento (módulo 7). La zona no se guarda: es la de su jardín (tarea 52).
data class Visita(
    val id: Int = 0,
    val jardinId: Int,
    val jardineroId: Int,
    val fecha: LocalDate,
    val hora: LocalTime,
    val estado: EstadoVisita = EstadoVisita.PROGRAMADA
) {
    // Se registran las programadas de hoy o atrasadas, no las futuras (decisión del 23/10/2026).
    fun sePuedeRegistrar(hoy: LocalDate): Boolean =
        estado == EstadoVisita.PROGRAMADA && !fecha.isAfter(hoy)

    // Programada con fecha anterior a hoy: la Agenda la marca como atrasada.
    fun estaAtrasada(hoy: LocalDate): Boolean =
        estado == EstadoVisita.PROGRAMADA && fecha.isBefore(hoy)
}

// El jardinero ya tiene otra visita programada a la misma fecha y hora.
class HorarioOcupadoException(jardineroId: Int) :
    IllegalStateException("El jardinero $jardineroId ya tiene una visita a esa fecha y hora")
