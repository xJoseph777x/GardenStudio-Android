package com.example.triplejardines7.modelo.mensaje

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.consultaDelCliente
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.modelo.usuario.Usuario
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class MensajeRepository(private val usuarioConSesion: () -> Usuario?) {

    private val coleccion = FirebaseFirestore.getInstance().collection("mensajes")

    private val listaMensajes = MutableLiveData<List<Mensaje>>()
    val mensajes: LiveData<List<Mensaje>> get() = listaMensajes

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += consulta().addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("MensajeRepository", "No se pudieron leer los mensajes", error)
                falloAlCargar.value = true
            } else {
                recibirMensajes(resultado)
            }
        }
    }

    private fun consulta(): Query {
        val usuario = usuarioConSesion()
        if (usuario?.rol == Rol.VENDEDOR) return coleccion.whereEqualTo("vendedorId", usuario.id)
        return consultaDelCliente(coleccion, "clienteId")
    }

    fun enviarMensaje(clienteId: Int, vendedorId: Int, texto: String): Mensaje {
        val autor = checkNotNull(usuarioConSesion()) { "No hay sesión" }
        val delCliente = autor.rol == Rol.CLIENTE
        require(vendedorId > 0) { "Falta el vendedor" }
        require(autor.rol != Rol.JARDINERO) { "El jardinero no escribe mensajes" }
        require(!delCliente || autor.clienteId == clienteId) { "No es la conversación de este cliente" }
        require(autor.rol != Rol.VENDEDOR || autor.id == vendedorId) { "No es la conversación de este vendedor" }
        require(validarMensaje(texto) == null) { "El mensaje no es válido" }

        val documento = coleccion.document()
        val nuevo = Mensaje(
            id = documento.id,
            clienteId = clienteId,
            vendedorId = vendedorId,
            texto = texto.trim(),
            fechaHora = Instant.now(),
            autorId = autor.id,
            autorNombre = autor.nombres.nombreCompleto,
            delCliente = delCliente
        )
        documento.set(aDocumento(nuevo))
            .addOnFailureListener { Log.e("MensajeRepository", "No se pudo enviar el mensaje", it) }
        listaMensajes.value = (mensajes.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    private fun recibirMensajes(resultado: QuerySnapshot) {
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        listaMensajes.value = resultado.documents.map { desdeDocumento(it) }.filter { it.vendedorId > 0 }.ordenados()
    }

    private fun aDocumento(mensaje: Mensaje): Map<String, Any?> = mapOf(
        "clienteId" to mensaje.clienteId,
        "vendedorId" to mensaje.vendedorId,
        "texto" to mensaje.texto,
        "fechaHora" to FieldValue.serverTimestamp(),
        "autorId" to mensaje.autorId,
        "autorNombre" to mensaje.autorNombre,
        "delCliente" to mensaje.delCliente
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Mensaje = Mensaje(
        id = documento.id,
        clienteId = entero(documento.get("clienteId")),
        vendedorId = entero(documento.get("vendedorId")),
        texto = documento.getString("texto").orEmpty(),
        fechaHora = leerFechaHora(documento.get("fechaHora", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)),
        autorId = entero(documento.get("autorId")),
        autorNombre = documento.getString("autorNombre").orEmpty(),
        delCliente = documento.getBoolean("delCliente") == true
    )

    private fun leerFechaHora(valor: Any?): Instant = when (valor) {
        is Timestamp -> valor.toDate().toInstant()
        is String -> LocalDateTime.parse(valor).atZone(ZoneId.systemDefault()).toInstant()
        else -> Instant.EPOCH
    }

    private fun List<Mensaje>.ordenados(): List<Mensaje> =
        sortedWith(compareBy<Mensaje> { it.fechaHora }.thenBy { it.id })
}
