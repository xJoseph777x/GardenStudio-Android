package com.example.triplejardines7.modelo.planta

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.FotoRepository
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot

// Las plantas del catálogo se guardan en la colección "plantas" de Firestore
class PlantaRepository(
    private val fotoRepository: FotoRepository,
    private val esAdministrador: () -> Boolean
) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("plantas")

    private val listaPlantas = MutableLiveData<List<Planta>>()
    val plantas: LiveData<List<Planta>> get() = listaPlantas

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += coleccion.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("PlantaRepository", "No se pudieron leer las plantas", error)
                falloAlCargar.value = true
            } else {
                recibirPlantas(resultado)
            }
        }
    }

    fun buscarPlanta(id: Int): Planta? = plantas.value.orEmpty().find { it.id == id }

    fun agregarPlanta(planta: Planta, foto: ByteArray?): Planta {
        require(planta.nombre.isNotBlank() && planta.precioCentavos > 0) { "Faltan datos obligatorios" }

        val id = (plantas.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1
        val nombreFoto = if (foto != null) "planta-$id" else null
        val nueva = planta.copy(id = id, foto = nombreFoto)
        val lote = baseDeDatos.batch()
        if (foto != null && nombreFoto != null) fotoRepository.guardarFoto(nombreFoto, foto, lote)
        lote.set(coleccion.document(nueva.id.toString()), aDocumento(nueva))
        lote.commit().addOnFailureListener { Log.e("PlantaRepository", "No se pudo guardar la planta", it) }
        listaPlantas.value = (plantas.value.orEmpty() + nueva).ordenadas()
        return nueva
    }

    fun cambiarFoto(plantaId: Int, foto: ByteArray, alTerminar: (Boolean) -> Unit) {
        val planta = buscarPlanta(plantaId)
        if (planta == null || !esAdministrador()) {
            alTerminar(false)
            return
        }
        val version = planta.foto?.substringAfter("planta-$plantaId-", "1")?.toIntOrNull() ?: 0
        val nombreFoto = "planta-$plantaId-${version + 1}"
        val lote = baseDeDatos.batch()
        fotoRepository.guardarFoto(nombreFoto, foto, lote)
        planta.foto?.let { fotoRepository.borrarFoto(it, lote) }
        lote.update(coleccion.document(plantaId.toString()), "foto", nombreFoto)
        lote.commit()
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener {
                Log.e("PlantaRepository", "No se pudo cambiar la foto", it)
                alTerminar(false)
            }
    }

    private fun recibirPlantas(resultado: QuerySnapshot) {
        if (resultado.isEmpty) {
            if (!resultado.metadata.isFromCache) escribirDatosDeEjemplo()
            return
        }
        listaPlantas.value = resultado.documents.map { desdeDocumento(it) }.ordenadas()
    }

    private fun aDocumento(planta: Planta): Map<String, Any?> = mapOf(
        "id" to planta.id,
        "nombre" to planta.nombre,
        "precioCentavos" to planta.precioCentavos,
        "temporada" to planta.temporada.name,
        "cuidados" to planta.cuidados,
        "riego" to planta.riego,
        "poda" to planta.poda,
        "fertilizacion" to planta.fertilizacion,
        "foto" to planta.foto
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Planta = Planta(
        id = entero(documento.get("id")),
        nombre = documento.getString("nombre").orEmpty(),
        precioCentavos = entero(documento.get("precioCentavos")),
        temporada = documento.getString("temporada")?.let { Temporada.valueOf(it) } ?: Temporada.TODO_EL_ANIO,
        cuidados = documento.getString("cuidados"),
        riego = documento.getString("riego"),
        poda = documento.getString("poda"),
        fertilizacion = documento.getString("fertilizacion"),
        foto = documento.getString("foto")
    )

    private fun escribirDatosDeEjemplo() {
        val ejemplos = listOf(
            Planta(
                id = 1,
                nombre = "Bugambilia",
                precioCentavos = 18000,
                temporada = Temporada.PRIMAVERA,
                cuidados = "Sol directo; suelo con buen drenaje",
                riego = "Dos veces por semana; menos en invierno",
                poda = "Después de cada floración",
                fertilizacion = "Fertilizante rico en potasio cada mes"
            ),
            Planta(
                id = 2,
                nombre = "Lavanda",
                precioCentavos = 9550,
                temporada = Temporada.VERANO,
                cuidados = "Sol directo y poca humedad",
                riego = "Una vez por semana"
            ),
            Planta(
                id = 3,
                nombre = "Crisantemo",
                precioCentavos = 7500,
                temporada = Temporada.OTONO,
                riego = "Mantener el sustrato húmedo, sin encharcar"
            ),
            Planta(
                id = 4,
                nombre = "Helecho",
                precioCentavos = 12000,
                temporada = Temporada.TODO_EL_ANIO,
                cuidados = "Sombra o luz indirecta",
                riego = "Tres veces por semana"
            )
        )
        val lote = baseDeDatos.batch()
        for (planta in ejemplos) {
            lote.set(coleccion.document(planta.id.toString()), aDocumento(planta))
        }
        lote.commit()
    }

    private fun List<Planta>.ordenadas(): List<Planta> = sortedBy { it.nombre.lowercase() }
}
