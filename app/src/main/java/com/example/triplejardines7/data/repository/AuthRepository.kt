package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Usuario
import kotlinx.coroutines.flow.StateFlow

// GestorAutenticacion del UML: credenciales y usuario con sesión.
interface AuthRepository {
    // Usuario con sesión; null sin sesión. StateFlow para leerlo también sin esperar.
    fun observarSesion(): StateFlow<Usuario?>

    // Devuelve el usuario y abre su sesión. Falla con CredencialesInvalidasException.
    suspend fun login(nombreUsuario: String, contrasena: String): Result<Usuario>

    fun cerrarSesion()
}
