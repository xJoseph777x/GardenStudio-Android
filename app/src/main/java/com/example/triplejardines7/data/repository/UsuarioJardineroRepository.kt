package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardinero
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.domain.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Fase 4 (tarea 63): los jardineros son los usuarios con rol Jardinero, con el mismo id.
// Las pantallas de Agenda y Valoración siguen usando Jardinero sin cambios.
class UsuarioJardineroRepository(
    private val usuarioRepository: UsuarioRepository
) : JardineroRepository {

    override fun observarJardineros(): Flow<List<Jardinero>> = usuarioRepository.observarUsuarios().map { usuarios ->
        usuarios.filter { it.rol == Rol.JARDINERO }
            .map { it.aJardinero() }
            .sortedBy { it.nombre.lowercase() }
    }

    override suspend fun obtenerJardinero(id: Long): Result<Jardinero> {
        val usuario = usuarioRepository.obtenerUsuario(id).getOrElse { return Result.failure(it) }
        if (usuario.rol != Rol.JARDINERO) {
            return Result.failure(NoSuchElementException("El usuario $id no es jardinero"))
        }
        return Result.success(usuario.aJardinero())
    }

    private fun Usuario.aJardinero(): Jardinero = Jardinero(id = id, nombre = nombres.nombreCompleto, zona = zona.orEmpty())
}
