package com.example.triplejardines7.modelo.portafolio

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.registro.RegistroVisitaRepository
import com.example.triplejardines7.modelo.visita.VisitaRepository
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges

// Los trabajos salen de los registros de visita y sus visitas; aquí solo se guarda qué registros
// están destacados, en la colección "destacados" de Firestore (un documento por registro, con su id
// como nombre). Sin datos de ejemplo: sus fotos se eligen en el teléfono al registrar la visita.
class PortafolioRepository(
    private val registroVisitaRepository: RegistroVisitaRepository,
    private val visitaRepository: VisitaRepository
) {

    private val coleccion = FirebaseFirestore.getInstance().collection("destacados")

    private val destacados = MutableLiveData<Set<Int>>()

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    // Registros con fotos, destacados primero; se arma de nuevo con cada registro, visita o destacado.
    val trabajos: LiveData<List<TrabajoPortafolio>> = MediatorLiveData<List<TrabajoPortafolio>>().also { lista ->
        lista.addSource(registroVisitaRepository.registros) { armarTrabajos(lista) }
        lista.addSource(visitaRepository.visitas) { armarTrabajos(lista) }
        lista.addSource(destacados) { armarTrabajos(lista) }
    }

    init {
        // Sin destacados es lo normal: la lista vacía se acepta también desde la caché.
        escuchasAbiertas += coleccion.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("PortafolioRepository", "No se pudieron leer los destacados", error)
                falloAlCargar.value = true
            } else {
                destacados.value = resultado.documents.map { entero(it.get("registroId")) }.toSet()
            }
        }
    }

    // Solo registros que existen y tienen fotos.
    fun cambiarDestacado(registroId: Int, destacado: Boolean) {
        val registro = registroVisitaRepository.registros.value.orEmpty().find { it.id == registroId }
            ?: throw NoSuchElementException("No existe el registro $registroId")
        check(registro.tieneFotos()) { "El registro $registroId no tiene fotos" }

        val documento = coleccion.document(registroId.toString())
        val guardado = if (destacado) documento.set(mapOf("registroId" to registroId)) else documento.delete()
        guardado.addOnFailureListener { Log.e("PortafolioRepository", "No se pudo cambiar el destacado", it) }

        // Se muestra enseguida; Firestore lo sube cuando hay internet.
        val actuales = destacados.value.orEmpty()
        destacados.value = if (destacado) actuales + registroId else actuales - registroId
    }

    // Espera a que lleguen de Firestore los registros, las visitas y los destacados.
    private fun armarTrabajos(lista: MediatorLiveData<List<TrabajoPortafolio>>) {
        val registros = registroVisitaRepository.registros.value ?: return
        val visitas = visitaRepository.visitas.value ?: return
        val marcados = destacados.value ?: return
        lista.value = armarPortafolio(registros, visitas, marcados)
    }
}
