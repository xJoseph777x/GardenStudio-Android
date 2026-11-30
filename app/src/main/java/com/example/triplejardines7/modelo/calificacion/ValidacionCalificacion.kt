package com.example.triplejardines7.modelo.calificacion

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.LocalDateTime

enum class CampoCalificacion {
    ESTRELLAS
}

// Datos de la calificación tal como se llenan en la pantalla.
data class DatosCalificacion(
    val visitaId: Int,
    val estrellas: Int,
    val comentario: String
) {

    fun validar(): Map<CampoCalificacion, ErrorCampo> {
        val errores = mutableMapOf<CampoCalificacion, ErrorCampo>()
        if (estrellas !in ESTRELLAS_MINIMO..ESTRELLAS_MAXIMO) {
            errores[CampoCalificacion.ESTRELLAS] = ErrorCampo.OBLIGATORIO
        }
        return errores
    }

    fun aCalificacion(fechaHora: LocalDateTime): Calificacion = Calificacion(
        visitaId = visitaId,
        jardineroId = 0,
        estrellas = estrellas,
        comentario = comentario.trim().ifEmpty { null },
        fechaHora = fechaHora
    )
}
