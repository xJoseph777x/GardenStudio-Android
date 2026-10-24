package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.CredencialesInvalidasException
import com.example.triplejardines7.domain.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Lógica v1: la sesión vive en memoria y se pierde al cerrar la app, como los datos (tarea 46).
class InMemoryAuthRepository(
    private val usuarioRepository: UsuarioRepository
) : AuthRepository {

    private val sesion = MutableStateFlow<Usuario?>(null)

    override fun observarSesion(): StateFlow<Usuario?> = sesion.asStateFlow()

    override suspend fun login(nombreUsuario: String, contrasena: String): Result<Usuario> {
        val usuario = usuarioRepository.buscarPorNombreUsuario(nombreUsuario).getOrElse { return Result.failure(it) }
        // Mismo error si no existe o si la contraseña no coincide.
        if (usuario == null || !usuario.contrasenaCorrecta(contrasena)) {
            return Result.failure(CredencialesInvalidasException())
        }
        sesion.value = usuario
        return Result.success(usuario)
    }

    override fun cerrarSesion() {
        sesion.value = null
    }
}
