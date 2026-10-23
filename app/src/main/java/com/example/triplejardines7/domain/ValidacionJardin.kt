package com.example.triplejardines7.domain

enum class CampoJardin {
    NOMBRE,
    DIRECCION,
    ZONA,
    SUPERFICIE
}

// Datos del alta de jardín tal como se escriben en el formulario.
// Obligatorios: nombre, dirección y zona. Opcionales: superficie (m², mayor que 0) y descripción.
data class DatosJardin(
    val clienteId: Long,
    val nombre: String,
    val direccion: String,
    val zona: String,
    val superficie: String,
    val descripcion: String
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(): Map<CampoJardin, ErrorCampo> {
        val errores = mutableMapOf<CampoJardin, ErrorCampo>()

        if (nombre.isBlank()) errores[CampoJardin.NOMBRE] = ErrorCampo.OBLIGATORIO
        if (direccion.isBlank()) errores[CampoJardin.DIRECCION] = ErrorCampo.OBLIGATORIO
        if (zona.isBlank()) errores[CampoJardin.ZONA] = ErrorCampo.OBLIGATORIO

        if (superficie.isNotBlank()) {
            val valor = leerSuperficie(superficie)
            if (valor == null || valor <= 0.0) {
                errores[CampoJardin.SUPERFICIE] = ErrorCampo.FORMATO_INVALIDO
            }
        }

        return errores
    }

    // Llamar solo con datos válidos (validar() vacío).
    fun aJardin(): Jardin = Jardin(
        clienteId = clienteId,
        nombre = nombre.trim(),
        direccion = direccion.trim(),
        zona = zona.trim(),
        superficieM2 = leerSuperficie(superficie),
        descripcion = descripcion.trim().ifEmpty { null }
    )

    private companion object {
        // Acepta punto o coma decimal: "120", "120.5" o "120,5".
        fun leerSuperficie(texto: String): Double? = texto.trim().replace(',', '.').toDoubleOrNull()
    }
}
