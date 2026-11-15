package com.example.triplejardines7.modelo.calificacion

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.VisitaRepository
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Las calificaciones se guardan en la colección "calificaciones" de Firestore; cada documento se llama
// como su id. Consulta las visitas para calificar solo las realizadas y guardar su jardinero.
// usuarioActual da el id del usuario con sesión, que queda en la calificación.
class CalificacionRepository(
    private val visitaRepository: VisitaRepository,
    private val usuarioActual: () -> Int?
) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("calificaciones")

    // De la más reciente a la más antigua.
    private val listaCalificaciones = MutableLiveData<List<Calificacion>>()
    val calificaciones: LiveData<List<Calificacion>> get() = listaCalificaciones

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += coleccion.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("CalificacionRepository", "No se pudieron leer las calificaciones", error)
                falloAlCargar.value = true
            } else {
                recibirCalificaciones(resultado)
            }
        }
    }

    fun estaCalificada(visitaId: Int): Boolean = calificaciones.value.orEmpty().any { it.visitaId == visitaId }

    // Solo visitas realizadas y sin calificación (lanza VisitaYaCalificadaException si ya tiene una).
    // El jardinero se toma de la visita.
    fun calificarVisita(calificacion: Calificacion): Calificacion {
        require(calificacion.estrellas in ESTRELLAS_MINIMO..ESTRELLAS_MAXIMO) { "Las estrellas van de 1 a 5" }
        if (estaCalificada(calificacion.visitaId)) throw VisitaYaCalificadaException(calificacion.visitaId)

        val visita = visitaRepository.buscarVisita(calificacion.visitaId)
            ?: throw NoSuchElementException("No existe la visita ${calificacion.visitaId}")
        check(visita.estado == EstadoVisita.REALIZADA) { "La visita ${visita.id} no está realizada" }

        val nueva = calificacion.copy(
            // Id nuevo: el mayor que ya existe + 1.
            id = (calificaciones.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1,
            jardineroId = visita.jardineroId,
            usuarioId = usuarioActual()
        )
        coleccion.document(nueva.id.toString()).set(aDocumento(nueva))
            .addOnFailureListener { Log.e("CalificacionRepository", "No se pudo guardar la calificación", it) }
        listaCalificaciones.value = (calificaciones.value.orEmpty() + nueva).ordenadas()
        return nueva
    }

    // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez.
    private fun recibirCalificaciones(resultado: QuerySnapshot) {
        if (resultado.isEmpty) {
            if (!resultado.metadata.isFromCache) escribirDatosDeEjemplo()
            return
        }
        listaCalificaciones.value = resultado.documents.map { desdeDocumento(it) }.ordenadas()
    }

    private fun aDocumento(calificacion: Calificacion): Map<String, Any?> = mapOf(
        "id" to calificacion.id,
        "visitaId" to calificacion.visitaId,
        "jardineroId" to calificacion.jardineroId,
        "estrellas" to calificacion.estrellas,
        "comentario" to calificacion.comentario,
        "fechaHora" to calificacion.fechaHora.toString(),
        "usuarioId" to calificacion.usuarioId
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Calificacion = Calificacion(
        id = entero(documento.get("id")),
        visitaId = entero(documento.get("visitaId")),
        jardineroId = entero(documento.get("jardineroId")),
        estrellas = entero(documento.get("estrellas")),
        comentario = documento.getString("comentario"),
        fechaHora = LocalDateTime.parse(documento.getString("fechaHora")),
        usuarioId = documento.get("usuarioId")?.let { entero(it) }
    )

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        // visitaId 5 = visita realizada de ejemplo de VisitaRepository (Jardín Norte, Ana Torres, hace 3 días).
        val ejemplo = Calificacion(
            id = 1,
            visitaId = 5,
            jardineroId = 2,
            estrellas = 5,
            comentario = "Muy puntual y dejó todo limpio",
            fechaHora = LocalDate.now().minusDays(3).atTime(LocalTime.of(18, 0))
        )
        coleccion.document(ejemplo.id.toString()).set(aDocumento(ejemplo))
    }

    private fun List<Calificacion>.ordenadas(): List<Calificacion> = sortedByDescending { it.fechaHora }
}
