package com.example.triplejardines7.modelo.jardin

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.clienteConSesion
import com.example.triplejardines7.modelo.comun.consultaDelCliente
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot

// Los jardines se guardan en la colección "jardines" de Firestore; cada documento se llama como su id.
class JardinRepository(private val clienteRepository: ClienteRepository) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("jardines")

    private val listaJardines = MutableLiveData<List<Jardin>>()
    val jardines: LiveData<List<Jardin>> get() = listaJardines

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += consultaDelCliente(coleccion, "clienteId").addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("JardinRepository", "No se pudieron leer los jardines", error)
                falloAlCargar.value = true
            } else {
                recibirJardines(resultado)
            }
        }
    }

    fun jardinesDelCliente(clienteId: Int): LiveData<List<Jardin>> =
        jardines.map { lista -> lista.filter { it.clienteId == clienteId } }

    fun buscarJardin(id: Int): Jardin? = jardines.value.orEmpty().find { it.id == id }

    fun agregarJardin(jardin: Jardin): Jardin {
        require(jardin.nombre.isNotBlank() && jardin.direccion.isNotBlank() && jardin.zona.isNotBlank()) {
            "Faltan datos obligatorios"
        }
        require(clienteRepository.buscarCliente(jardin.clienteId) != null) {
            "No existe el cliente ${jardin.clienteId}"
        }

        // Id nuevo: el mayor que ya existe + 1.
        val nuevo = jardin.copy(id = (jardines.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1)
        coleccion.document(nuevo.id.toString()).set(aDocumento(nuevo))
            .addOnFailureListener { Log.e("JardinRepository", "No se pudo guardar el jardín", it) }
        listaJardines.value = (jardines.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    private fun recibirJardines(resultado: QuerySnapshot) {
        // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez (datos de ejemplo),
        // o el Cliente con sesión todavía no tiene (lista vacía; el Cliente nunca escribe ejemplos).
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        if (resultado.isEmpty && clienteConSesion == null) {
            escribirDatosDeEjemplo()
            return
        }
        listaJardines.value = resultado.documents.map { desdeDocumento(it) }.ordenados()
    }

    private fun aDocumento(jardin: Jardin): Map<String, Any?> = mapOf(
        "id" to jardin.id,
        "clienteId" to jardin.clienteId,
        "nombre" to jardin.nombre,
        "direccion" to jardin.direccion,
        "zona" to jardin.zona,
        "superficieCentesimasM2" to jardin.superficieCentesimasM2,
        "descripcion" to jardin.descripcion
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Jardin = Jardin(
        id = entero(documento.get("id")),
        clienteId = entero(documento.get("clienteId")),
        nombre = documento.getString("nombre").orEmpty(),
        direccion = documento.getString("direccion").orEmpty(),
        zona = documento.getString("zona").orEmpty(),
        superficieCentesimasM2 = documento.get("superficieCentesimasM2")?.let { entero(it) },
        descripcion = documento.getString("descripcion")
    )

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        // clienteId 1 = María López y 2 = Juan Pérez (datos de ejemplo de ClienteRepository).
        val ejemplos = listOf(
            Jardin(
                id = 1,
                clienteId = 1,
                nombre = "Jardín Central",
                direccion = "Av. Madero 120, Centro",
                zona = "Centro",
                superficieCentesimasM2 = 25000,
                descripcion = "Pasto, dos jardineras y riego por aspersión"
            ),
            Jardin(
                id = 2,
                clienteId = 1,
                nombre = "Jardín Norte",
                direccion = "Calle Roble 45, Chapultepec",
                zona = "Norte",
                superficieCentesimasM2 = 8050
            ),
            Jardin(id = 3, clienteId = 2, nombre = "Jardín Sur", direccion = "Calle Pino 78, Las Américas", zona = "Sur")
        )
        val lote = baseDeDatos.batch()
        for (jardin in ejemplos) {
            lote.set(coleccion.document(jardin.id.toString()), aDocumento(jardin))
        }
        lote.commit()
    }

    private fun List<Jardin>.ordenados(): List<Jardin> = sortedBy { it.nombre.lowercase() }
}
