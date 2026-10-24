package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Usuario
import kotlinx.coroutines.flow.Flow

interface UsuarioRepository {
    // Todos los usuarios, por nombre; se actualiza sola con cada alta.
    fun observarUsuarios(): Flow<List<Usuario>>

    suspend fun obtenerUsuario(id: Long): Result<Usuario>

    // Sin importar mayúsculas; null si no existe.
    suspend fun buscarPorNombreUsuario(nombreUsuario: String): Result<Usuario?>

    // Devuelve el usuario con su id. Falla con NombreUsuarioRepetidoException o, en el rol Cliente,
    // con ClienteConCuentaException o si el cliente no existe.
    suspend fun agregarUsuario(usuario: Usuario): Result<Usuario>
}
