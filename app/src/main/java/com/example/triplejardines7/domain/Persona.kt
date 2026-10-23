package com.example.triplejardines7.domain

import java.time.LocalDate

enum class TipoPersona {
    CLIENTE,
    USUARIO
}

enum class Sexo {
    MASCULINO,
    FEMENINO
}

// Base compartida de Cliente y Usuario (referencia, sección 1.4). Es sealed porque una persona
// es Cliente o Usuario, nunca las dos: solo esas clases, dentro de domain/, pueden implementarla.
sealed interface Persona {
    val id: Long
    val tipoPersona: TipoPersona
    val nombres: Nombres
    val curp: String?
    val rfc: String?
    val fechaNacimiento: LocalDate?
    val sexo: Sexo?
    val direccion: String
    val codigoPostal: String?
    val correos: List<Correo>
    val telefonos: List<Telefono>

    companion object {
        // 4 letras, fecha AAMMDD, sexo (H/M), estado (2 letras), 3 consonantes, homoclave y dígito.
        private val FORMATO_CURP = Regex("^[A-Z]{4}\\d{6}[HM][A-Z]{2}[B-DF-HJ-NP-TV-Z]{3}[A-Z\\d]\\d$")

        // Persona moral: 3 letras; persona física: 4 letras. Después, fecha AAMMDD y homoclave de 3.
        private val FORMATO_RFC = Regex("^[A-ZÑ&]{3,4}\\d{6}[A-Z\\d]{3}$")

        private val FORMATO_CODIGO_POSTAL = Regex("^\\d{5}$")

        fun curpValida(curp: String): Boolean = FORMATO_CURP.matches(curp.trim().uppercase())

        fun rfcValido(rfc: String): Boolean = FORMATO_RFC.matches(rfc.trim().uppercase())

        fun codigoPostalValido(codigoPostal: String): Boolean =
            FORMATO_CODIGO_POSTAL.matches(codigoPostal.trim())
    }
}
