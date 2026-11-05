package com.example.triplejardines7.modelo.usuario

import com.example.triplejardines7.modelo.comun.Contrasena
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.comun.Nombres

enum class CampoUsuario {
    NOMBRE,
    APELLIDO_PATERNO,
    NOMBRE_USUARIO,
    CONTRASENA,
    ROL,
    ZONA,
    CLIENTE
}

// Datos del alta de usuario tal como se llenan en la pantalla.
// Obligatorios: nombre, apellido paterno, usuario, contraseña (mínimo 6) y rol; la zona si es
// Jardinero y el cliente ligado si es Cliente. El apellido materno es opcional.
data class DatosUsuario(
    val nombre: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val nombreUsuario: String,
    val contrasena: String,
    val rol: Rol?,
    val zona: String,
    val clienteId: Int?
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(): Map<CampoUsuario, ErrorCampo> {
        val errores = mutableMapOf<CampoUsuario, ErrorCampo>()
        if (nombre.isBlank()) errores[CampoUsuario.NOMBRE] = ErrorCampo.OBLIGATORIO
        if (apellidoPaterno.isBlank()) errores[CampoUsuario.APELLIDO_PATERNO] = ErrorCampo.OBLIGATORIO
        when {
            nombreUsuario.isBlank() -> errores[CampoUsuario.NOMBRE_USUARIO] = ErrorCampo.OBLIGATORIO
            !nombreUsuarioValido(nombreUsuario) -> errores[CampoUsuario.NOMBRE_USUARIO] = ErrorCampo.FORMATO_INVALIDO
        }
        when {
            contrasena.isEmpty() -> errores[CampoUsuario.CONTRASENA] = ErrorCampo.OBLIGATORIO
            contrasena.length < Contrasena.LONGITUD_MINIMA ->
                errores[CampoUsuario.CONTRASENA] = ErrorCampo.FORMATO_INVALIDO
        }
        if (rol == null) errores[CampoUsuario.ROL] = ErrorCampo.OBLIGATORIO
        if (rol == Rol.JARDINERO && zona.isBlank()) errores[CampoUsuario.ZONA] = ErrorCampo.OBLIGATORIO
        if (rol == Rol.CLIENTE && clienteId == null) errores[CampoUsuario.CLIENTE] = ErrorCampo.OBLIGATORIO
        return errores
    }

    // Llamar solo con datos válidos (validar() vacío). Genera la sal y guarda solo el hash.
    fun aUsuario(): Usuario {
        val sal = Contrasena.nuevaSal()
        val elegido = rol ?: Rol.VENDEDOR
        return Usuario(
            nombres = Nombres(nombre.trim(), apellidoPaterno.trim(), apellidoMaterno.trim()),
            nombreUsuario = normalizarNombreUsuario(nombreUsuario),
            contrasenaHash = Contrasena.hash(contrasena, sal),
            sal = sal,
            rol = elegido,
            clienteId = clienteId.takeIf { elegido == Rol.CLIENTE },
            zona = zona.trim().takeIf { elegido == Rol.JARDINERO }
        )
    }

    companion object {
        // De 3 a 20 letras minúsculas, números, punto o guion bajo.
        private val FORMATO_NOMBRE_USUARIO = Regex("^[a-z0-9._]{3,20}$")

        fun normalizarNombreUsuario(nombreUsuario: String): String = nombreUsuario.trim().lowercase()

        fun nombreUsuarioValido(nombreUsuario: String): Boolean =
            FORMATO_NOMBRE_USUARIO.matches(normalizarNombreUsuario(nombreUsuario))
    }
}
