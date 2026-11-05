package com.example.triplejardines7.modelo.comun

// Una persona puede tener varios teléfonos (referencia, sección 1.4).
// id y personaId valen 0 mientras no se guarden; el repositorio los asigna.
data class Telefono(
    val id: Int = 0,
    val personaId: Int = 0,
    val numeroTelefono: String
) {
    companion object {
        private const val DIGITOS = 10

        // Deja solo los dígitos: "443 123-4567" pasa a "4431234567".
        fun normalizar(telefono: String): String = telefono.filter { it.isDigit() }

        // 10 dígitos (México). Se aceptan espacios y guiones al escribirlo, nada más.
        fun esValido(telefono: String): Boolean =
            telefono.all { it.isDigit() || it == ' ' || it == '-' } &&
                normalizar(telefono).length == DIGITOS
    }
}
