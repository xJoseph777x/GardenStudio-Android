package com.example.triplejardines7.modelo.comun

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch

class FotoRepository {

    private val coleccion = FirebaseFirestore.getInstance().collection("fotos")

    private val fotosLeidas = MutableLiveData<Map<String, ByteArray>>(emptyMap())
    val fotos: LiveData<Map<String, ByteArray>> get() = fotosLeidas

    private val pedidas = mutableSetOf<String>()

    fun buscarFoto(nombre: String?): ByteArray? {
        if (nombre == null) return null
        val foto = fotos.value.orEmpty()[nombre]
        if (foto == null) pedirFoto(nombre)
        return foto
    }

    fun guardarFoto(nombre: String, bytes: ByteArray, lote: WriteBatch) {
        lote.set(coleccion.document(nombre), mapOf("bytes" to Blob.fromBytes(bytes)))
        fotosLeidas.value = fotos.value.orEmpty() + (nombre to bytes)
    }

    fun borrarFoto(nombre: String, lote: WriteBatch) {
        lote.delete(coleccion.document(nombre))
    }

    private fun pedirFoto(nombre: String) {
        if (nombre.contains("/") || !pedidas.add(nombre)) return
        coleccion.document(nombre).get()
            .addOnSuccessListener { documento ->
                val bytes = documento.getBlob("bytes")?.toBytes() ?: return@addOnSuccessListener
                fotosLeidas.value = fotos.value.orEmpty() + (nombre to bytes)
            }
            .addOnFailureListener {
                Log.e("FotoRepository", "No se pudo leer la foto $nombre", it)
                pedidas.remove(nombre)
            }
    }
}
