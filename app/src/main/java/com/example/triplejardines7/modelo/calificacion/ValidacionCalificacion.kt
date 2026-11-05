package com.example.triplejardines7.modelo.calificacion

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.LocalDateTime

enum class CampoCalificacion {
    ESTRELLAS
}

// Datos de la calificación tal como se llenan en la pantalla.
// Obligatorias: las estrellas (de 1 a 5). El comentario es opcional.
data class DatosCalificacion(
    val visitaId: Int,
    val estrellas: Int,
    val comentario: String
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(): Map<CampoCalificacion, ErrorCampo> {
        val errores = mutableMapOf<CampoCalificacion, ErrorCampo>()
        if (estrellas !in ESTRELLAS_MINIMO..ESTRELLAS_MAXIMO) {
            errores[CampoCalificacion.ESTRELLAS] = ErrorCampo.OBLIGATORIO
        }
        return errores
    }

    // Llamar solo con datos válidos (validar() vacío). El jardinero lo pone el repositorio.
    fun aCalificacion(fechaHora: LocalDateTime): Calificacion = Calificacion(
        visitaId = visitaId,
        jardineroId = 0,
        estrellas = estrellas,
        comentario = comentario.trim().ifEmpty { null },
        fechaHora = fechaHora
    )
}
