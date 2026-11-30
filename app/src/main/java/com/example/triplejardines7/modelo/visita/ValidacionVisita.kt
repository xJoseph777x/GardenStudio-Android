package com.example.triplejardines7.modelo.visita

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// La fecha y hora ya pasaron (se compara al minuto
fun yaPaso(fecha: LocalDate, hora: LocalTime, ahora: LocalDateTime): Boolean =
    LocalDateTime.of(fecha, hora).isBefore(ahora.withSecond(0).withNano(0))

enum class CampoVisita {
    JARDIN,
    FECHA,
    HORA,
    JARDINERO
}

// Datos del alta de visita tal como se eligen en el formulario.
data class DatosVisita(
    val jardinId: Int?,
    val jardineroId: Int?,
    val fecha: LocalDate?,
    val hora: LocalTime?
) {

    fun validar(ahora: LocalDateTime): Map<CampoVisita, ErrorCampo> {
        val errores = mutableMapOf<CampoVisita, ErrorCampo>()

        if (jardinId == null) errores[CampoVisita.JARDIN] = ErrorCampo.OBLIGATORIO
        if (jardineroId == null) errores[CampoVisita.JARDINERO] = ErrorCampo.OBLIGATORIO

        if (fecha == null) {
            errores[CampoVisita.FECHA] = ErrorCampo.OBLIGATORIO
        } else if (fecha.isBefore(ahora.toLocalDate())) {
            errores[CampoVisita.FECHA] = ErrorCampo.FORMATO_INVALIDO
        }

        if (hora == null) {
            errores[CampoVisita.HORA] = ErrorCampo.OBLIGATORIO
        } else if (fecha != null && fecha == ahora.toLocalDate() && yaPaso(fecha, hora, ahora)) {
            errores[CampoVisita.HORA] = ErrorCampo.FORMATO_INVALIDO
        }

        return errores
    }

    fun aVisita(): Visita = Visita(
        jardinId = jardinId ?: 0,
        jardineroId = jardineroId ?: 0,
        fecha = fecha ?: LocalDate.MIN,
        hora = hora ?: LocalTime.MIDNIGHT
    )
}
