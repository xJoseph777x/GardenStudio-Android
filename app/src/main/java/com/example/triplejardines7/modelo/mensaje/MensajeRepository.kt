package com.example.triplejardines7.modelo.mensaje

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.consultaDelCliente
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.modelo.usuario.Usuario
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import java.time.LocalDateTime

// Los mensajes se guardan en la colección "mensajes" de Firestore (tarea 97). El nombre de cada
// documento lo pone Firestore: el Cliente y el personal escriben sin ver todos los mensajes, así que
// "mayor id + 1" podría repetirse. El Cliente solo escucha su conversación (tarea 94).
class MensajeRepository(private val usuarioConSesion: () -> Usuario?) {

    private val coleccion = FirebaseFirestore.getInstance().collection("mensajes")

    // Todos los mensajes que puede leer quien tiene la sesión, del más antiguo al más reciente.
    private val listaMensajes = MutableLiveData<List<Mensaje>>()
    val mensajes: LiveData<List<Mensaje>> get() = listaMensajes

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += consultaDelCliente(coleccion, "clienteId").addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("MensajeRepository", "No se pudieron leer los mensajes", error)
                falloAlCargar.value = true
            } else {
                recibirMensajes(resultado)
            }
        }
    }

    // Lo escribe el usuario con sesión. El Cliente solo escribe en su propia conversación.
    fun enviarMensaje(clienteId: Int, texto: String): Mensaje {
        val autor = checkNotNull(usuarioConSesion()) { "No hay sesión" }
        val delCliente = autor.rol == Rol.CLIENTE
        require(!delCliente || autor.clienteId == clienteId) { "No es la conversación de este cliente" }
        require(validarMensaje(texto) == null) { "El mensaje no es válido" }

        val documento = coleccion.document()
        val nuevo = Mensaje(
            id = documento.id,
            clienteId = clienteId,
            texto = texto.trim(),
            fechaHora = LocalDateTime.now().withNano(0),
            autorId = autor.id,
            autorNombre = autor.nombres.nombreCompleto,
            delCliente = delCliente
        )
        documento.set(aDocumento(nuevo))
            .addOnFailureListener { Log.e("MensajeRepository", "No se pudo enviar el mensaje", it) }
        // Se muestra enseguida; Firestore lo sube cuando hay internet.
        listaMensajes.value = (mensajes.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    // Vacía en la caché: se espera al servidor (una caché nueva todavía no tiene los mensajes viejos, y
    // los avisos de la tarea 98 los tomarían como nuevos). Vacía en el servidor: no hay mensajes.
    private fun recibirMensajes(resultado: QuerySnapshot) {
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        listaMensajes.value = resultado.documents.map { desdeDocumento(it) }.ordenados()
    }

    private fun aDocumento(mensaje: Mensaje): Map<String, Any?> = mapOf(
        "clienteId" to mensaje.clienteId,
        "texto" to mensaje.texto,
        "fechaHora" to mensaje.fechaHora.toString(),
        "autorId" to mensaje.autorId,
        "autorNombre" to mensaje.autorNombre,
        "delCliente" to mensaje.delCliente
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Mensaje = Mensaje(
        id = documento.id,
        clienteId = entero(documento.get("clienteId")),
        texto = documento.getString("texto").orEmpty(),
        fechaHora = LocalDateTime.parse(documento.getString("fechaHora")),
        autorId = entero(documento.get("autorId")),
        autorNombre = documento.getString("autorNombre").orEmpty(),
        delCliente = documento.getBoolean("delCliente") == true
    )

    private fun List<Mensaje>.ordenados(): List<Mensaje> = sortedBy { it.fechaHora }
}
