package com.example.triplejardines7.modelo.cliente

import com.example.triplejardines7.modelo.comun.Correo
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.comun.Nombres
import com.example.triplejardines7.modelo.comun.Persona
import com.example.triplejardines7.modelo.comun.Sexo
import com.example.triplejardines7.modelo.comun.Telefono
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

enum class CampoCliente {
    NOMBRE,
    APELLIDO_PATERNO,
    CURP,
    RFC,
    FECHA_NACIMIENTO,
    CORREO,
    TELEFONO,
    DIRECCION,
    CODIGO_POSTAL
}

// Datos del alta de cliente tal como se escriben en el formulario.
// Obligatorios (decisión del 23/10/2026): nombre, apellido paterno, un teléfono y la dirección.
data class DatosCliente(
    val nombre: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val curp: String,
    val rfc: String,
    val fechaNacimiento: String,
    val sexo: Sexo?,
    val correo: String,
    val telefono: String,
    val direccion: String,
    val codigoPostal: String
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(hoy: LocalDate): Map<CampoCliente, ErrorCampo> {
        val errores = mutableMapOf<CampoCliente, ErrorCampo>()

        if (nombre.isBlank()) errores[CampoCliente.NOMBRE] = ErrorCampo.OBLIGATORIO
        if (apellidoPaterno.isBlank()) errores[CampoCliente.APELLIDO_PATERNO] = ErrorCampo.OBLIGATORIO
        if (direccion.isBlank()) errores[CampoCliente.DIRECCION] = ErrorCampo.OBLIGATORIO

        when {
            telefono.isBlank() -> errores[CampoCliente.TELEFONO] = ErrorCampo.OBLIGATORIO
            !Telefono.esValido(telefono) -> errores[CampoCliente.TELEFONO] = ErrorCampo.FORMATO_INVALIDO
        }

        if (curp.isNotBlank() && !Persona.curpValida(curp)) {
            errores[CampoCliente.CURP] = ErrorCampo.FORMATO_INVALIDO
        }
        if (rfc.isNotBlank() && !Persona.rfcValido(rfc)) {
            errores[CampoCliente.RFC] = ErrorCampo.FORMATO_INVALIDO
        }
        if (correo.isNotBlank() && !Correo.esValido(correo)) {
            errores[CampoCliente.CORREO] = ErrorCampo.FORMATO_INVALIDO
        }
        if (codigoPostal.isNotBlank() && !Persona.codigoPostalValido(codigoPostal)) {
            errores[CampoCliente.CODIGO_POSTAL] = ErrorCampo.FORMATO_INVALIDO
        }

        if (fechaNacimiento.isNotBlank()) {
            val fecha = leerFecha(fechaNacimiento)
            when {
                fecha == null -> errores[CampoCliente.FECHA_NACIMIENTO] = ErrorCampo.FORMATO_INVALIDO
                fecha.isAfter(hoy) -> errores[CampoCliente.FECHA_NACIMIENTO] = ErrorCampo.FECHA_FUTURA
            }
        }

        return errores
    }

    // Llamar solo con datos válidos (validar() vacío).
    fun aCliente(): Cliente = Cliente(
        nombres = Nombres(
            nombre = nombre.trim(),
            apellidoPaterno = apellidoPaterno.trim(),
            apellidoMaterno = apellidoMaterno.trim()
        ),
        curp = curp.trim().uppercase().ifEmpty { null },
        rfc = rfc.trim().uppercase().ifEmpty { null },
        fechaNacimiento = leerFecha(fechaNacimiento),
        sexo = sexo,
        direccion = direccion.trim(),
        codigoPostal = codigoPostal.trim().ifEmpty { null },
        correos = listOfNotNull(
            correo.trim().ifEmpty { null }?.let { Correo(correoElectronico = it) }
        ),
        telefonos = listOf(Telefono(numeroTelefono = Telefono.normalizar(telefono)))
    )

    companion object {
        // dd/mm/aaaa. STRICT rechaza fechas que no existen, como 31/02.
        val FORMATO_FECHA: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)

        private fun leerFecha(texto: String): LocalDate? =
            try {
                LocalDate.parse(texto.trim(), FORMATO_FECHA)
            } catch (e: DateTimeParseException) {
                null
            }
    }
}
