package com.example.triplejardines7.modelo.comun

// Una persona puede tener varios correos.
data class Correo(
    val id: Int = 0,
    val personaId: Int = 0,
    val correoElectronico: String
) {
    companion object {
        private val FORMATO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        fun esValido(correo: String): Boolean = FORMATO.matches(correo.trim())
    }
}
