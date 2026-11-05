package com.example.triplejardines7.modelo.comun

// Una persona puede tener varios correos (referencia, sección 1.4).
// id y personaId valen 0 mientras no se guarden; el repositorio los asigna.
data class Correo(
    val id: Int = 0,
    val personaId: Int = 0,
    val correoElectronico: String
) {
    companion object {
        // Formato usuario@dominio.ext. Sin android.util.Patterns para que domain/ no dependa de Android.
        private val FORMATO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        fun esValido(correo: String): Boolean = FORMATO.matches(correo.trim())
    }
}
