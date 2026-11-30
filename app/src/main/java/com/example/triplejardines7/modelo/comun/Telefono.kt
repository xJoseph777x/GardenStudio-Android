package com.example.triplejardines7.modelo.comun

// Una persona puede tener varios teléfonos.
data class Telefono(
    val id: Int = 0,
    val personaId: Int = 0,
    val numeroTelefono: String
) {
    companion object {
        private const val DIGITOS = 10

        fun normalizar(telefono: String): String = telefono.filter { it.isDigit() }

        fun esValido(telefono: String): Boolean =
            telefono.all { it.isDigit() || it == ' ' || it == '-' } &&
                normalizar(telefono).length == DIGITOS
    }
}
