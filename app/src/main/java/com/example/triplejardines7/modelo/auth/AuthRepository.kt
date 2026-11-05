package com.example.triplejardines7.modelo.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.usuario.CredencialesInvalidasException
import com.example.triplejardines7.modelo.usuario.Usuario
import com.example.triplejardines7.modelo.usuario.UsuarioRepository

// La sesión vive en memoria y se pierde al cerrar la app, como los datos.
class AuthRepository(private val usuarioRepository: UsuarioRepository) {

    private val usuarioConSesion = MutableLiveData<Usuario?>(null)
    val sesion: LiveData<Usuario?> get() = usuarioConSesion

    fun iniciarSesion(nombreUsuario: String, contrasena: String): Usuario {
        val usuario = usuarioRepository.buscarPorNombreUsuario(nombreUsuario)
        // Mismo error si no existe o si la contraseña no coincide.
        if (usuario == null || !usuario.contrasenaCorrecta(contrasena)) throw CredencialesInvalidasException()
        usuarioConSesion.value = usuario
        return usuario
    }

    fun cerrarSesion() {
        usuarioConSesion.value = null
    }
}
