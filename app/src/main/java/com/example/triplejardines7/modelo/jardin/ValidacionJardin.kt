package com.example.triplejardines7.modelo.jardin

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.math.BigDecimal

enum class CampoJardin {
    NOMBRE,
    DIRECCION,
    ZONA,
    SUPERFICIE
}

// Datos del alta de jardín tal como se escriben en el formulario.
data class DatosJardin(
    val clienteId: Int,
    val nombre: String,
    val direccion: String,
    val zona: String,
    val superficie: String,
    val descripcion: String
) {

    fun validar(): Map<CampoJardin, ErrorCampo> {
        val errores = mutableMapOf<CampoJardin, ErrorCampo>()

        if (nombre.isBlank()) errores[CampoJardin.NOMBRE] = ErrorCampo.OBLIGATORIO
        if (direccion.isBlank()) errores[CampoJardin.DIRECCION] = ErrorCampo.OBLIGATORIO
        if (zona.isBlank()) errores[CampoJardin.ZONA] = ErrorCampo.OBLIGATORIO

        if (superficie.isNotBlank()) {
            val valor = leerSuperficie(superficie)
            if (valor == null || valor <= 0) {
                errores[CampoJardin.SUPERFICIE] = ErrorCampo.FORMATO_INVALIDO
            }
        }

        return errores
    }

    fun aJardin(): Jardin = Jardin(
        clienteId = clienteId,
        nombre = nombre.trim(),
        direccion = direccion.trim(),
        zona = zona.trim(),
        superficieCentesimasM2 = leerSuperficie(superficie),
        descripcion = descripcion.trim().ifEmpty { null }
    )

    private companion object {
        private val FORMATO_SUPERFICIE = Regex("^\\d+([.,]\\d{1,2})?$")

        fun leerSuperficie(texto: String): Int? {
            val limpio = texto.trim()
            if (!FORMATO_SUPERFICIE.matches(limpio)) return null
            return try {
                BigDecimal(limpio.replace(',', '.')).movePointRight(2).intValueExact()
            } catch (e: ArithmeticException) {
                null
            }
        }
    }
}
