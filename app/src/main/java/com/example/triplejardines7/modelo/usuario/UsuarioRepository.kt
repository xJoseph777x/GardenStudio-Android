package com.example.triplejardines7.modelo.usuario

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.comun.Correo
import com.example.triplejardines7.modelo.comun.Nombres
import com.example.triplejardines7.modelo.comun.Sexo
import com.example.triplejardines7.modelo.comun.Telefono
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.listaDeMapas
import com.example.triplejardines7.modelo.comun.clienteConSesion
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import java.time.LocalDate

class UsuarioRepository(private val clienteRepository: ClienteRepository) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("usuarios")
    private val contador = baseDeDatos.collection("contadores").document("usuarios")

    private val autenticacionAlta: FirebaseAuth by lazy {
        val principal = FirebaseApp.getInstance()
        val alta = FirebaseApp.getApps(principal.applicationContext).find { it.name == "alta" }
            ?: FirebaseApp.initializeApp(principal.applicationContext, principal.options, "alta")
        FirebaseAuth.getInstance(alta)
    }

    private val listaUsuarios = MutableLiveData<List<Usuario>>()
    val usuarios: LiveData<List<Usuario>> get() = listaUsuarios

    private val listaJardineros = MutableLiveData<List<Jardinero>>()
    val jardineros: LiveData<List<Jardinero>> get() = listaJardineros

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    private val usuariosPorRol = mutableMapOf<Rol, List<Usuario>>()

    init {
        if (clienteConSesion == null) {
            escuchar(coleccion) { guardarLista(it) }
        } else {
            escucharRolesDelCliente()
        }
    }

    private fun escucharRolesDelCliente() {
        val roles = listOf(Rol.JARDINERO, Rol.VENDEDOR)
        for (rol in roles) {
            escuchar(coleccion.whereEqualTo("rol", rol.name)) { lista ->
                usuariosPorRol[rol] = lista
                if (usuariosPorRol.size == roles.size) guardarLista(usuariosPorRol.values.flatten())
            }
        }
    }

    private fun escuchar(consulta: Query, alLlegar: (List<Usuario>) -> Unit) {
        escuchasAbiertas += consulta.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("UsuarioRepository", "No se pudieron leer los usuarios", error)
                falloAlCargar.value = true
            } else {
                alLlegar(resultado.documents.map { usuarioDesdeDocumento(it) })
            }
        }
    }

    fun buscarPorNombreUsuario(nombreUsuario: String): Usuario? {
        val buscado = DatosUsuario.normalizarNombreUsuario(nombreUsuario)
        return usuarios.value.orEmpty().find { it.nombreUsuario == buscado }
    }

    fun buscarJardinero(id: Int): Jardinero? = jardineros.value.orEmpty().find { it.id == id }

    fun agregarUsuario(usuario: Usuario, contrasena: String, alTerminar: (Exception?) -> Unit) {
        val nuevo: Usuario
        try {
            nuevo = revisarUsuario(usuario)
        } catch (e: Exception) {
            alTerminar(e)
            return
        }

        autenticacionAlta.createUserWithEmailAndPassword(correoDeUsuario(nuevo.nombreUsuario), contrasena)
            .addOnSuccessListener { resultado ->
                val uid = resultado.user?.uid.orEmpty()
                autenticacionAlta.signOut()
                val lote = baseDeDatos.batch()
                lote.set(coleccion.document(uid), usuarioADocumento(nuevo))
                lote.set(contador, mapOf("ultimoId" to nuevo.id))
                lote.commit()
                    .addOnFailureListener { Log.e("UsuarioRepository", "No se pudo guardar el usuario", it) }
                guardarLista(usuarios.value.orEmpty() + nuevo)
                alTerminar(null)
            }
            .addOnFailureListener { error ->
                Log.e("UsuarioRepository", "No se pudo crear la cuenta", error)
                if (error is FirebaseAuthUserCollisionException) {
                    alTerminar(NombreUsuarioRepetidoException(nuevo.nombreUsuario))
                } else {
                    alTerminar(error)
                }
            }
    }

    private fun revisarUsuario(usuario: Usuario): Usuario {
        val nombreUsuario = DatosUsuario.normalizarNombreUsuario(usuario.nombreUsuario)
        if (buscarPorNombreUsuario(nombreUsuario) != null) throw NombreUsuarioRepetidoException(nombreUsuario)

        require(usuario.rol != Rol.JARDINERO || !usuario.zona.isNullOrBlank()) { "Falta la zona del jardinero" }
        if (usuario.rol == Rol.CLIENTE) revisarCliente(usuario.clienteId)

        return usuario.copy(
            id = (usuarios.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1,
            nombreUsuario = nombreUsuario,
            clienteId = usuario.clienteId.takeIf { usuario.rol == Rol.CLIENTE },
            zona = usuario.zona.takeIf { usuario.rol == Rol.JARDINERO }
        )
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
}

fun usuarioADocumento(usuario: Usuario): Map<String, Any?> = mapOf(
    "id" to usuario.id,
    "nombre" to usuario.nombres.nombre,
    "apellidoPaterno" to usuario.nombres.apellidoPaterno,
    "apellidoMaterno" to usuario.nombres.apellidoMaterno,
    "curp" to usuario.curp,
    "rfc" to usuario.rfc,
    "fechaNacimiento" to usuario.fechaNacimiento?.toString(),
    "sexo" to usuario.sexo?.name,
    "direccion" to usuario.direccion,
    "codigoPostal" to usuario.codigoPostal,
    "correos" to usuario.correos.map { mapOf("id" to it.id, "correoElectronico" to it.correoElectronico) },
    "telefonos" to usuario.telefonos.map { mapOf("id" to it.id, "numeroTelefono" to it.numeroTelefono) },
    "nombreUsuario" to usuario.nombreUsuario,
    "rol" to usuario.rol.name,
    "clienteId" to usuario.clienteId,
    "zona" to usuario.zona
)

fun usuarioDesdeDocumento(documento: DocumentSnapshot): Usuario {
    val id = entero(documento.get("id"))
    return Usuario(
        id = id,
        nombres = Nombres(
            documento.getString("nombre").orEmpty(),
            documento.getString("apellidoPaterno").orEmpty(),
            documento.getString("apellidoMaterno").orEmpty()
        ),
        curp = documento.getString("curp"),
        rfc = documento.getString("rfc"),
        fechaNacimiento = documento.getString("fechaNacimiento")?.let { LocalDate.parse(it) },
        sexo = documento.getString("sexo")?.let { Sexo.valueOf(it) },
        direccion = documento.getString("direccion").orEmpty(),
        codigoPostal = documento.getString("codigoPostal"),
        correos = listaDeMapas(documento.get("correos")).map {
            Correo(entero(it["id"]), id, (it["correoElectronico"] as? String).orEmpty())
        },
        telefonos = listaDeMapas(documento.get("telefonos")).map {
            Telefono(entero(it["id"]), id, (it["numeroTelefono"] as? String).orEmpty())
        },
        nombreUsuario = documento.getString("nombreUsuario").orEmpty(),
        rol = Rol.valueOf(documento.getString("rol") ?: Rol.CLIENTE.name),
        clienteId = documento.get("clienteId")?.let { entero(it) },
        zona = documento.getString("zona")
    )
}
