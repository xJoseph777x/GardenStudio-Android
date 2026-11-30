package com.example.triplejardines7.modelo.usuario

import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.comun.Nombres

// Firebase Authentication también pide al menos 6 caracteres.
const val CONTRASENA_MINIMA = 6
const val CONTRASENA_MAXIMA = 27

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
            contrasena.length < CONTRASENA_MINIMA || contrasena.length > CONTRASENA_MAXIMA ->
                errores[CampoUsuario.CONTRASENA] = ErrorCampo.FORMATO_INVALIDO
        }
        if (rol == null) errores[CampoUsuario.ROL] = ErrorCampo.OBLIGATORIO
        if (rol == Rol.JARDINERO && zona.isBlank()) errores[CampoUsuario.ZONA] = ErrorCampo.OBLIGATORIO
        if (rol == Rol.CLIENTE && clienteId == null) errores[CampoUsuario.CLIENTE] = ErrorCampo.OBLIGATORIO
        return errores
    }

    fun aUsuario(): Usuario {
        val elegido = rol ?: Rol.VENDEDOR
        return Usuario(
            nombres = Nombres(nombre.trim(), apellidoPaterno.trim(), apellidoMaterno.trim()),
            nombreUsuario = normalizarNombreUsuario(nombreUsuario),
            rol = elegido,
            clienteId = clienteId.takeIf { elegido == Rol.CLIENTE },
            zona = zona.trim().takeIf { elegido == Rol.JARDINERO }
        )
    }

    companion object {
        private val FORMATO_NOMBRE_USUARIO = Regex("^[a-z0-9._]{3,20}$")

        fun normalizarNombreUsuario(nombreUsuario: String): String = nombreUsuario.trim().lowercase()

        fun nombreUsuarioValido(nombreUsuario: String): Boolean =
            FORMATO_NOMBRE_USUARIO.matches(normalizarNombreUsuario(nombreUsuario))
    }
}
