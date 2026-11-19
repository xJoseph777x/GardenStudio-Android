package com.example.triplejardines7.modelo.comun

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch

// Fotos del catálogo y del registro de visitas (tarea 95): cada una es un documento de la colección
// "fotos" con la foto en JPEG. No se escucha la colección completa: cada foto se lee la primera vez
// que una pantalla la pide.
class FotoRepository {

    private val coleccion = FirebaseFirestore.getInstance().collection("fotos")

    // Fotos que ya llegaron: nombre del documento a bytes.
    private val fotosLeidas = MutableLiveData<Map<String, ByteArray>>(emptyMap())
    val fotos: LiveData<Map<String, ByteArray>> get() = fotosLeidas

    // Fotos que ya se pidieron, para no pedirlas otra vez.
    private val pedidas = mutableSetOf<String>()

    // Devuelve la foto si ya llegó; si no, la pide y avisa por "fotos" cuando llegue.
    fun buscarFoto(nombre: String?): ByteArray? {
        if (nombre == null) return null
        val foto = fotos.value.orEmpty()[nombre]
        if (foto == null) pedirFoto(nombre)
        return foto
    }

    // Se anota en el lote de su planta o su registro, para guardarse juntos.
    fun guardarFoto(nombre: String, bytes: ByteArray, lote: WriteBatch) {
        lote.set(coleccion.document(nombre), mapOf("bytes" to Blob.fromBytes(bytes)))
        // Se muestra enseguida; Firestore la sube cuando hay internet.
        fotosLeidas.value = fotos.value.orEmpty() + (nombre to bytes)
    }

    private fun pedirFoto(nombre: String) {
        // Las fotos de antes de la tarea 95 eran una URI del teléfono: no están en Firestore.
        if (nombre.contains("/") || !pedidas.add(nombre)) return
        coleccion.document(nombre).get()
            .addOnSuccessListener { documento ->
                val bytes = documento.getBlob("bytes")?.toBytes() ?: return@addOnSuccessListener
                fotosLeidas.value = fotos.value.orEmpty() + (nombre to bytes)
            }
            .addOnFailureListener {
                // Sin internet y sin caché: se vuelve a pedir la próxima vez.
                Log.e("FotoRepository", "No se pudo leer la foto $nombre", it)
                pedidas.remove(nombre)
            }
    }
}
