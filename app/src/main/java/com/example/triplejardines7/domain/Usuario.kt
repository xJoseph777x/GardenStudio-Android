package com.example.triplejardines7.domain

import java.time.LocalDate

// Los 4 roles de la referencia (sección 1.3). No se crean roles nuevos.
enum class Rol {
    ADMINISTRADOR,
    JARDINERO,
    VENDEDOR,
    CLIENTE
}

// Usuario de la app (módulo 1). Es una Persona; no es un Cliente (decisión del 23/10/2026).
// La contraseña nunca se guarda: solo su hash con sal (Contrasena). clienteId solo en el rol Cliente
// (cuenta ligada); zona solo en el rol Jardinero (la Agenda propone los jardineros de la zona).
data class Usuario(
    override val id: Long = 0,
    override val nombres: Nombres,
    override val curp: String? = null,
    override val rfc: String? = null,
    override val fechaNacimiento: LocalDate? = null,
    override val sexo: Sexo? = null,
    override val direccion: String = "",
    override val codigoPostal: String? = null,
    override val correos: List<Correo> = emptyList(),
    override val telefonos: List<Telefono> = emptyList(),
    val nombreUsuario: String,
    val contrasenaHash: String,
    val sal: String,
    val rol: Rol,
    val clienteId: Long? = null,
    val zona: String? = null
) : Persona {
    override val tipoPersona: TipoPersona
        get() = TipoPersona.USUARIO

    fun contrasenaCorrecta(contrasena: String): Boolean = Contrasena.coincide(contrasena, sal, contrasenaHash)
}

// Otro usuario ya tiene ese nombre de usuario.
class NombreUsuarioRepetidoException(nombreUsuario: String) :
    IllegalStateException("El usuario $nombreUsuario ya existe")

// El cliente ya tiene una cuenta ligada.
class ClienteConCuentaException(clienteId: Long) :
    IllegalStateException("El cliente $clienteId ya tiene cuenta")

// Usuario o contraseña incorrectos (no se dice cuál, para no dar pistas).
class CredencialesInvalidasException : IllegalArgumentException("Usuario o contraseña incorrectos")
