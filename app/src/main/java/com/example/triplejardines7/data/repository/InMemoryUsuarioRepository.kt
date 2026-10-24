package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.ClienteConCuentaException
import com.example.triplejardines7.domain.Contrasena
import com.example.triplejardines7.domain.DatosUsuario
import com.example.triplejardines7.domain.NombreUsuarioRepetidoException
import com.example.triplejardines7.domain.Nombres
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.domain.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Lógica v1: los usuarios viven en memoria mientras la app está abierta (tarea 46).
// Consulta los clientes para ligar las cuentas del rol Cliente.
class InMemoryUsuarioRepository(
    private val clienteRepository: ClienteRepository
) : UsuarioRepository {

    private val mutex = Mutex()
    private val usuarios = MutableStateFlow<List<Usuario>>(emptyList())

    private var siguienteUsuarioId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // Los jardineros conservan los ids 1 a 4 de la tarea 55 (las visitas de ejemplo los usan).
        // Contraseñas: CONTRASEÑA_EJEMPLO (jardineros), CONTRASEÑA_EJEMPLO, CONTRASEÑA_EJEMPLO y CONTRASEÑA_EJEMPLO.
        // clienteId 1 = María López, de InMemoryClienteRepository.
        usuarios.value = listOf(
            ejemplo(Nombres("Carlos", "Ramírez"), "carlos", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Centro"),
            ejemplo(Nombres("Ana", "Torres"), "ana", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Norte"),
            ejemplo(Nombres("Luis", "Méndez"), "luis", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Sur"),
            ejemplo(Nombres("Sofía", "Herrera"), "sofia", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Centro"),
            ejemplo(Nombres("Laura", "Castillo"), "admin", "CONTRASEÑA_EJEMPLO", Rol.ADMINISTRADOR),
            ejemplo(Nombres("Jorge", "Navarro"), "vendedor", "CONTRASEÑA_EJEMPLO", Rol.VENDEDOR),
            ejemplo(Nombres("María", "López", "Hernández"), "maria", "CONTRASEÑA_EJEMPLO", Rol.CLIENTE, clienteId = 1L)
        ).ordenados()
    }

    override fun observarUsuarios(): Flow<List<Usuario>> = usuarios.asStateFlow()

    override suspend fun obtenerUsuario(id: Long): Result<Usuario> {
        val usuario = usuarios.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el usuario $id"))
        return Result.success(usuario)
    }

    override suspend fun buscarPorNombreUsuario(nombreUsuario: String): Result<Usuario?> {
        val buscado = DatosUsuario.normalizarNombreUsuario(nombreUsuario)
        return Result.success(usuarios.value.find { it.nombreUsuario == buscado })
    }

    override suspend fun agregarUsuario(usuario: Usuario): Result<Usuario> = mutex.withLock {
        val nombreUsuario = DatosUsuario.normalizarNombreUsuario(usuario.nombreUsuario)
        if (usuarios.value.any { it.nombreUsuario == nombreUsuario }) {
            return@withLock Result.failure(NombreUsuarioRepetidoException(nombreUsuario))
        }
        // Se vuelve a revisar por si el alta llega sin pasar por la validación.
        if (usuario.rol == Rol.JARDINERO && usuario.zona.isNullOrBlank()) {
            return@withLock Result.failure(IllegalArgumentException("Falta la zona del jardinero"))
        }
        if (usuario.rol == Rol.CLIENTE) {
            val clienteId = usuario.clienteId
                ?: return@withLock Result.failure(IllegalArgumentException("Falta el cliente ligado"))
            if (clienteRepository.obtenerCliente(clienteId).isFailure) {
                return@withLock Result.failure(NoSuchElementException("No existe el cliente $clienteId"))
            }
            if (usuarios.value.any { it.clienteId == clienteId }) {
                return@withLock Result.failure(ClienteConCuentaException(clienteId))
            }
        }
        val nuevo = usuario.copy(
            id = siguienteUsuarioId++,
            nombreUsuario = nombreUsuario,
            clienteId = usuario.clienteId.takeIf { usuario.rol == Rol.CLIENTE },
            zona = usuario.zona.takeIf { usuario.rol == Rol.JARDINERO }
        )
        usuarios.value = (usuarios.value + nuevo).ordenados()
        Result.success(nuevo)
    }

    private fun ejemplo(
        nombres: Nombres,
        nombreUsuario: String,
        contrasena: String,
        rol: Rol,
        zona: String? = null,
        clienteId: Long? = null
    ): Usuario {
        val sal = Contrasena.nuevaSal()
        return Usuario(
            id = siguienteUsuarioId++,
            nombres = nombres,
            nombreUsuario = nombreUsuario,
            contrasenaHash = Contrasena.hash(contrasena, sal),
            sal = sal,
            rol = rol,
            clienteId = clienteId,
            zona = zona
        )
    }

    private fun List<Usuario>.ordenados(): List<Usuario> = sortedBy { it.nombres.nombreCompleto.lowercase() }
}
