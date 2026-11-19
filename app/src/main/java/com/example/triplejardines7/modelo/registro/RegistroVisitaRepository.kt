package com.example.triplejardines7.modelo.registro

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.FotoRepository
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.listaDeMapas
import com.example.triplejardines7.modelo.insumo.InsumoRepository
import com.example.triplejardines7.modelo.visita.VisitaRepository
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Los registros de visita se guardan en la colección "registros" de Firestore; cada documento se llama como su id.
class RegistroVisitaRepository(
    private val visitaRepository: VisitaRepository,
    private val insumoRepository: InsumoRepository,
    private val fotoRepository: FotoRepository
) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("registros")

    // Todos los registros, del más reciente al más antiguo.
    private val listaRegistros = MutableLiveData<List<RegistroVisita>>()
    val registros: LiveData<List<RegistroVisita>> get() = listaRegistros

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += coleccion.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("RegistroVisitaRepository", "No se pudieron leer los registros", error)
                falloAlCargar.value = true
            } else {
                recibirRegistros(resultado)
            }
        }
    }

    // Descuenta los insumos, marca la visita como Realizada y guarda el registro con sus fotos (JPEG,
    // opcionales), todo en un solo lote. Si un insumo no alcanza lanza ExistenciaInsuficienteException
    // y no cambia nada.
    fun registrarVisita(registro: RegistroVisita, fotoAntes: ByteArray?, fotoDespues: ByteArray?): RegistroVisita {
        check(registros.value.orEmpty().none { it.visitaId == registro.visitaId }) {
            "La visita ${registro.visitaId} ya tiene registro"
        }
        require(registro.actividades.any { it.tipo == registro.tipoServicio }) { "Falta al menos una actividad" }

        val visita = visitaRepository.buscarVisita(registro.visitaId)
            ?: throw NoSuchElementException("No existe la visita ${registro.visitaId}")
        check(visita.sePuedeRegistrar(LocalDate.now())) { "La visita ${visita.id} no se puede registrar" }

        val lote = baseDeDatos.batch()
        if (registro.insumos.isNotEmpty()) insumoRepository.gastarInsumos(registro.insumos, visita.id, lote)
        visitaRepository.marcarComoRealizada(visita.id, lote)

        // Id nuevo: el mayor que ya existe + 1.
        val id = (registros.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1
        val nuevo = registro.copy(
            id = id,
            fotoAntes = if (fotoAntes != null) "registro-$id-antes" else null,
            fotoDespues = if (fotoDespues != null) "registro-$id-despues" else null
        )
        if (fotoAntes != null && nuevo.fotoAntes != null) fotoRepository.guardarFoto(nuevo.fotoAntes, fotoAntes, lote)
        if (fotoDespues != null && nuevo.fotoDespues != null) {
            fotoRepository.guardarFoto(nuevo.fotoDespues, fotoDespues, lote)
        }
        lote.set(coleccion.document(nuevo.id.toString()), aDocumento(nuevo))
        lote.commit().addOnFailureListener { Log.e("RegistroVisitaRepository", "No se pudo guardar el registro", it) }
        // Se muestra enseguida; Firestore lo sube cuando hay internet.
        listaRegistros.value = (registros.value.orEmpty() + nuevo).masRecientesPrimero()
        return nuevo
    }

    // Sin registros en el servidor: primera vez.
    private fun recibirRegistros(resultado: QuerySnapshot) {
        if (resultado.isEmpty) {
            if (!resultado.metadata.isFromCache) escribirDatosDeEjemplo()
            return
        }
        listaRegistros.value = resultado.documents.map { desdeDocumento(it) }.masRecientesPrimero()
    }

    private fun aDocumento(registro: RegistroVisita): Map<String, Any?> = mapOf(
        "id" to registro.id,
        "visitaId" to registro.visitaId,
        "tipoServicio" to registro.tipoServicio.name,
        "actividades" to registro.actividades.map { it.name },
        "observaciones" to registro.observaciones,
        "fotoAntes" to registro.fotoAntes,
        "fotoDespues" to registro.fotoDespues,
        "fechaHora" to registro.fechaHora.toString(),
        "insumos" to registro.insumos.map { mapOf("insumoId" to it.insumoId, "cantidad" to it.cantidad) }
    )

    private fun desdeDocumento(documento: DocumentSnapshot): RegistroVisita {
        val actividades = (documento.get("actividades") as? List<*>).orEmpty()
        return RegistroVisita(
            id = entero(documento.get("id")),
            visitaId = entero(documento.get("visitaId")),
            tipoServicio = TipoServicio.valueOf(documento.getString("tipoServicio") ?: TipoServicio.PODA.name),
            actividades = actividades.map { Actividad.valueOf(it.toString()) }.toSet(),
            observaciones = documento.getString("observaciones"),
            // Un registro de antes de la tarea 95 tiene la URI del teléfono: sigue en el portafolio, con el logo.
            fotoAntes = documento.getString("fotoAntes") ?: documento.getString("fotoAntesUri"),
            fotoDespues = documento.getString("fotoDespues") ?: documento.getString("fotoDespuesUri"),
            fechaHora = LocalDateTime.parse(documento.getString("fechaHora")),
            insumos = listaDeMapas(documento.get("insumos")).map {
                InsumoUtilizado(entero(it["insumoId"]), entero(it["cantidad"]))
            }
        )
    }

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        // visitaId 5 = visita realizada de ejemplo de VisitaRepository (Jardín Norte, hace 3 días).
        val fecha = LocalDate.now().minusDays(3)
        val ejemplo = RegistroVisita(
            id = 1,
            visitaId = 5,
            tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL,
            actividades = setOf(Actividad.CORTE_PASTO, Actividad.DESHIERBE),
            observaciones = "Pasto cortado y jardineras limpias; falta revisar el riego",
            fechaHora = fecha.atTime(LocalTime.of(10, 15))
        )
        coleccion.document(ejemplo.id.toString()).set(aDocumento(ejemplo))
    }

    private fun List<RegistroVisita>.masRecientesPrimero(): List<RegistroVisita> = sortedByDescending { it.fechaHora }
}
