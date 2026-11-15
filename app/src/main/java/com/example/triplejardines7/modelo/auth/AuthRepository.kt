package com.example.triplejardines7.modelo.auth

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.cliente.clienteADocumento
import com.example.triplejardines7.modelo.cliente.clienteConIds
import com.example.triplejardines7.modelo.cliente.contadorDeClientes
import com.example.triplejardines7.modelo.comun.clienteConSesion
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.usuario.NombreUsuarioRepetidoException
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.modelo.usuario.Usuario
import com.example.triplejardines7.modelo.usuario.correoDeUsuario
import com.example.triplejardines7.modelo.usuario.usuarioADocumento
import com.example.triplejardines7.modelo.usuario.usuarioDesdeDocumento
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

// La sesión la lleva Firebase Authentication y la recuerda al cerrar la app (tarea 92): al abrirla
// se vuelve a leer el usuario que tenía la sesión. alCerrarSesion avisa a AppModule para que los
// repositorios se creen de nuevo en el siguiente inicio de sesión.
class AuthRepository(private val alCerrarSesion: () -> Unit) {

    private val autenticacion = FirebaseAuth.getInstance()
    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val usuarios = baseDeDatos.collection("usuarios")
    private val clientes = baseDeDatos.collection("clientes")
    private val contadores = baseDeDatos.collection("contadores")

    private val usuarioConSesion = MutableLiveData<Usuario?>(null)
    val sesion: LiveData<Usuario?> get() = usuarioConSesion

    // El personal (todos los roles menos Cliente) ve los botones que crean o cambian datos (tarea 94).
    val esPersonal: Boolean get() = sesion.value.let { it != null && it.rol != Rol.CLIENTE }

    // true mientras Firebase revisa la contraseña o se lee el usuario.
    private val revisando = MutableLiveData(false)
    val entrando: LiveData<Boolean> get() = revisando

    init {
        val cuenta = autenticacion.currentUser
        if (cuenta != null) leerUsuario(cuenta.uid) {}
    }

    // Si el usuario o la contraseña no coinciden (o no hay internet), llama alFallar.
    fun iniciarSesion(nombreUsuario: String, contrasena: String, alFallar: () -> Unit) {
        revisando.value = true
        autenticacion.signInWithEmailAndPassword(correoDeUsuario(nombreUsuario), contrasena)
            .addOnSuccessListener { resultado -> leerUsuario(resultado.user?.uid.orEmpty(), alFallar) }
            .addOnFailureListener {
                Log.e("AuthRepository", "No se pudo iniciar sesión", it)
                revisando.value = false
                alFallar()
            }
    }

    // Registro desde el Login (tarea 93): crea la cuenta de Authentication y, en un solo lote, el
    // cliente nuevo y su usuario con rol Cliente. Al terminar llama alTerminar con null (ya hay
    // sesión) o con el error (NombreUsuarioRepetidoException u otro).
    fun crearCuenta(cliente: Cliente, usuario: Usuario, contrasena: String, alTerminar: (Exception?) -> Unit) {
        autenticacion.createUserWithEmailAndPassword(correoDeUsuario(usuario.nombreUsuario), contrasena)
            .addOnSuccessListener { resultado ->
                leerIdsNuevos(resultado.user?.uid.orEmpty(), cliente, usuario, alTerminar)
            }
            .addOnFailureListener { error ->
                Log.e("AuthRepository", "No se pudo crear la cuenta", error)
                // La cuenta ya existe en Authentication: el nombre de usuario está ocupado.
                if (error is FirebaseAuthUserCollisionException) {
                    alTerminar(NombreUsuarioRepetidoException(usuario.nombreUsuario))
                } else {
                    alTerminar(error)
                }
            }
    }

    // Primero AppModule quita las escuchas; después se cierra la sesión de Firebase.
    fun cerrarSesion() {
        alCerrarSesion()
        autenticacion.signOut()
        clienteConSesion = null
        usuarioConSesion.value = null
    }

    // Antes de avisar a las pantallas se anota el cliente: sus repositorios solo pedirán lo suyo.
    private fun abrirSesion(usuario: Usuario) {
        clienteConSesion = usuario.clienteId.takeIf { usuario.rol == Rol.CLIENTE }
        usuarioConSesion.value = usuario
    }

    // Una cuenta sin documento en "usuarios" no es usuario de la app: se cierra su sesión.
    private fun leerUsuario(uid: String, alFallar: () -> Unit) {
        revisando.value = true
        usuarios.document(uid).get()
            .addOnSuccessListener { documento ->
                revisando.value = false
                if (documento.exists()) {
                    abrirSesion(usuarioDesdeDocumento(documento))
                } else {
                    autenticacion.signOut()
                    alFallar()
                }
            }
            .addOnFailureListener {
                Log.e("AuthRepository", "No se pudo leer el usuario", it)
                revisando.value = false
                alFallar()
            }
    }

    // Quien se registra no puede leer los clientes ni los usuarios de los demás: los ids nuevos
    // (último + 1) salen de los contadores (tarea 94).
    private fun leerIdsNuevos(uid: String, cliente: Cliente, usuario: Usuario, alTerminar: (Exception?) -> Unit) {
        contadores.document("clientes").get(Source.SERVER).addOnSuccessListener { lecturaClientes ->
            contadores.document("usuarios").get(Source.SERVER).addOnSuccessListener { lecturaUsuarios ->
                val contadorAnterior = listOf("ultimoId", "ultimoCorreoId", "ultimoTelefonoId")
                    .associateWith { entero(lecturaClientes.get(it)) }
                val nuevoCliente = clienteConIds(cliente, contadorAnterior)
                val nuevoUsuario = usuario.copy(
                    id = entero(lecturaUsuarios.get("ultimoId")) + 1,
                    rol = Rol.CLIENTE,
                    clienteId = nuevoCliente.id,
                    zona = null
                )
                guardarCuentaNueva(uid, nuevoCliente, nuevoUsuario, contadorAnterior, alTerminar)
            }.addOnFailureListener { deshacerCuenta(it, alTerminar) }
        }.addOnFailureListener { deshacerCuenta(it, alTerminar) }
    }

    // Todo o nada: el cliente, su usuario y los dos contadores se guardan juntos.
    private fun guardarCuentaNueva(
        uid: String,
        cliente: Cliente,
        usuario: Usuario,
        contadorAnterior: Map<String, Int>,
        alTerminar: (Exception?) -> Unit
    ) {
        // Los ids del cliente nuevo son los últimos; si no tiene correo, el último correo queda igual.
        val contadorNuevo = contadorDeClientes(listOf(cliente))
            .mapValues { (campo, ultimo) -> maxOf(ultimo, contadorAnterior[campo] ?: 0) }
        val lote = baseDeDatos.batch()
        lote.set(clientes.document(cliente.id.toString()), clienteADocumento(cliente))
        lote.set(usuarios.document(uid), usuarioADocumento(usuario))
        lote.set(contadores.document("clientes"), contadorNuevo)
        lote.set(contadores.document("usuarios"), mapOf("ultimoId" to usuario.id))
        lote.commit()
            .addOnSuccessListener {
                abrirSesion(usuario)
                alTerminar(null)
            }
            .addOnFailureListener { deshacerCuenta(it, alTerminar) }
    }

    // Una cuenta de Authentication sin su documento no sirve y dejaría ocupado el nombre de usuario.
    private fun deshacerCuenta(error: Exception, alTerminar: (Exception?) -> Unit) {
        Log.e("AuthRepository", "No se pudo guardar la cuenta nueva", error)
        val cuenta = autenticacion.currentUser
        if (cuenta == null) {
            alTerminar(error)
            return
        }
        cuenta.delete().addOnCompleteListener {
            autenticacion.signOut()
            alTerminar(error)
        }
    }
}
