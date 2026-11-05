package com.example.triplejardines7.modelo.usuario

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.comun.Contrasena
import com.example.triplejardines7.modelo.comun.Nombres

class UsuarioRepository(private val clienteRepository: ClienteRepository) {

    private val listaUsuarios = MutableLiveData<List<Usuario>>()
    val usuarios: LiveData<List<Usuario>> get() = listaUsuarios

    // Los jardineros son los usuarios con rol Jardinero, con el mismo id.
    private val listaJardineros = MutableLiveData<List<Jardinero>>()
    val jardineros: LiveData<List<Jardinero>> get() = listaJardineros

    private var siguienteUsuarioId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // Los jardineros tienen los ids 1 a 4 (las visitas de ejemplo los usan).
        // Contraseñas: CONTRASEÑA_EJEMPLO (jardineros), CONTRASEÑA_EJEMPLO, CONTRASEÑA_EJEMPLO y CONTRASEÑA_EJEMPLO.
        // clienteId 1 = María López, de ClienteRepository.
        guardarLista(
            listOf(
                ejemplo(Nombres("Carlos", "Ramírez"), "carlos", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Centro"),
                ejemplo(Nombres("Ana", "Torres"), "ana", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Norte"),
                ejemplo(Nombres("Luis", "Méndez"), "luis", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Sur"),
                ejemplo(Nombres("Sofía", "Herrera"), "sofia", "CONTRASEÑA_EJEMPLO", Rol.JARDINERO, zona = "Centro"),
                ejemplo(Nombres("Laura", "Castillo"), "admin", "CONTRASEÑA_EJEMPLO", Rol.ADMINISTRADOR),
                ejemplo(Nombres("Jorge", "Navarro"), "vendedor", "CONTRASEÑA_EJEMPLO", Rol.VENDEDOR),
                ejemplo(Nombres("María", "López", "Hernández"), "maria", "CONTRASEÑA_EJEMPLO", Rol.CLIENTE, clienteId = 1)
            )
        )
    }

    fun buscarPorNombreUsuario(nombreUsuario: String): Usuario? {
        val buscado = DatosUsuario.normalizarNombreUsuario(nombreUsuario)
        return usuarios.value.orEmpty().find { it.nombreUsuario == buscado }
    }

    // null si no existe o no es jardinero.
    fun buscarJardinero(id: Int): Jardinero? = jardineros.value.orEmpty().find { it.id == id }

    fun agregarUsuario(usuario: Usuario): Usuario {
        val nombreUsuario = DatosUsuario.normalizarNombreUsuario(usuario.nombreUsuario)
        if (buscarPorNombreUsuario(nombreUsuario) != null) throw NombreUsuarioRepetidoException(nombreUsuario)

        require(usuario.rol != Rol.JARDINERO || !usuario.zona.isNullOrBlank()) { "Falta la zona del jardinero" }
        if (usuario.rol == Rol.CLIENTE) revisarCliente(usuario.clienteId)

        val nuevo = usuario.copy(
            id = siguienteUsuarioId++,
            nombreUsuario = nombreUsuario,
            clienteId = usuario.clienteId.takeIf { usuario.rol == Rol.CLIENTE },
            zona = usuario.zona.takeIf { usuario.rol == Rol.JARDINERO }
        )
        guardarLista(usuarios.value.orEmpty() + nuevo)
        return nuevo
    }

    private fun revisarCliente(clienteId: Int?) {
        requireNotNull(clienteId) { "Falta el cliente ligado" }
        if (clienteRepository.buscarCliente(clienteId) == null) {
            throw NoSuchElementException("No existe el cliente $clienteId")
        }
        if (usuarios.value.orEmpty().any { it.clienteId == clienteId }) throw ClienteConCuentaException(clienteId)
    }

    private fun guardarLista(lista: List<Usuario>) {
        val ordenada = lista.sortedBy { it.nombres.nombreCompleto.lowercase() }
        listaUsuarios.value = ordenada
        listaJardineros.value = ordenada.filter { it.rol == Rol.JARDINERO }
            .map { Jardinero(id = it.id, nombre = it.nombres.nombreCompleto, zona = it.zona.orEmpty()) }
    }

    private fun ejemplo(
        nombres: Nombres,
        nombreUsuario: String,
        contrasena: String,
        rol: Rol,
        zona: String? = null,
        clienteId: Int? = null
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
}
