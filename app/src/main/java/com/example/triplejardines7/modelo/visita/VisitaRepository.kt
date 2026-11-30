package com.example.triplejardines7.modelo.visita

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.jardin.JardinRepository
import com.example.triplejardines7.modelo.usuario.UsuarioRepository
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.WriteBatch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Las visitas se guardan en la colección "visitas" de Firestore
class VisitaRepository(
    private val jardinRepository: JardinRepository,
    private val usuarioRepository: UsuarioRepository
) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("visitas")

    private val listaVisitas = MutableLiveData<List<Visita>>()
    val visitas: LiveData<List<Visita>> get() = listaVisitas

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += coleccion.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("VisitaRepository", "No se pudieron leer las visitas", error)
                falloAlCargar.value = true
            } else {
                recibirVisitas(resultado)
            }
        }
    }

    fun buscarVisita(id: Int): Visita? = visitas.value.orEmpty().find { it.id == id }

    fun agregarVisita(visita: Visita): Visita {
        require(!yaPaso(visita.fecha, visita.hora, LocalDateTime.now())) { "La fecha y hora ya pasaron" }
        require(jardinRepository.buscarJardin(visita.jardinId) != null) { "No existe el jardín ${visita.jardinId}" }
        require(usuarioRepository.buscarJardinero(visita.jardineroId) != null) {
            "No existe el jardinero ${visita.jardineroId}"
        }

        val programada = visita.copy(id = 0, estado = EstadoVisita.PROGRAMADA)
        if (horarioOcupado(programada)) throw HorarioOcupadoException(programada.jardineroId)

        val nueva = programada.copy(id = (visitas.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1)
        guardar(nueva)
        return nueva
    }

    fun programarVisitas(nuevas: List<Visita>, lote: WriteBatch): List<Visita> {
        val ahora = LocalDateTime.now()
        for (visita in nuevas) {
            require(!yaPaso(visita.fecha, visita.hora, ahora)) { "La fecha y hora ya pasaron" }
            require(jardinRepository.buscarJardin(visita.jardinId) != null) { "No existe el jardín ${visita.jardinId}" }
            require(usuarioRepository.buscarJardinero(visita.jardineroId) != null) {
                "No existe el jardinero ${visita.jardineroId}"
            }
            if (horarioOcupado(visita.copy(id = 0))) throw HorarioOcupadoException(visita.jardineroId)
        }

        val primerId = (visitas.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1
        val programadas = nuevas.mapIndexed { i, visita ->
            visita.copy(id = primerId + i, estado = EstadoVisita.PROGRAMADA)
        }
        for (visita in programadas) {
            lote.set(coleccion.document(visita.id.toString()), aDocumento(visita))
        }
        listaVisitas.value = (visitas.value.orEmpty() + programadas).ordenadas()
        return programadas
    }

    fun reasignarVisita(visitaId: Int, jardineroId: Int): Visita {
        val actual = buscarProgramada(visitaId)
        require(actual.jardineroId != jardineroId) { "Es el mismo jardinero" }
        require(usuarioRepository.buscarJardinero(jardineroId) != null) { "No existe el jardinero $jardineroId" }

        val reasignada = actual.copy(jardineroId = jardineroId)
        if (horarioOcupado(reasignada)) throw HorarioOcupadoException(jardineroId)

        guardar(reasignada)
        return reasignada
    }

    fun cancelarVisita(visitaId: Int): Visita {
        val cancelada = buscarProgramada(visitaId).copy(estado = EstadoVisita.CANCELADA)
        guardar(cancelada)
        return cancelada
    }

    fun marcarComoRealizada(visitaId: Int, lote: WriteBatch): Visita {
        val actual = buscarProgramada(visitaId)
        check(actual.sePuedeRegistrar(LocalDate.now())) { "La visita $visitaId todavía no se puede registrar" }

        val realizada = actual.copy(estado = EstadoVisita.REALIZADA)
        lote.set(coleccion.document(realizada.id.toString()), aDocumento(realizada))
        mostrar(realizada)
        return realizada
    }

    private fun recibirVisitas(resultado: QuerySnapshot) {
        if (resultado.isEmpty) {
            if (!resultado.metadata.isFromCache) escribirDatosDeEjemplo()
            return
        }
        listaVisitas.value = resultado.documents.map { desdeDocumento(it) }.ordenadas()
    }

    private fun buscarProgramada(visitaId: Int): Visita {
        val visita = buscarVisita(visitaId) ?: throw NoSuchElementException("No existe la visita $visitaId")
        check(visita.estado == EstadoVisita.PROGRAMADA) { "La visita $visitaId no está programada" }
        return visita
    }

    private fun horarioOcupado(visita: Visita): Boolean = visitas.value.orEmpty().any {
        it.id != visita.id &&
            it.estado == EstadoVisita.PROGRAMADA &&
            it.jardineroId == visita.jardineroId &&
            it.fecha == visita.fecha &&
            it.hora == visita.hora
    }

    private fun guardar(visita: Visita) {
        coleccion.document(visita.id.toString()).set(aDocumento(visita))
            .addOnFailureListener { Log.e("VisitaRepository", "No se pudo guardar la visita", it) }
        mostrar(visita)
    }

    private fun mostrar(visita: Visita) {
        listaVisitas.value = (visitas.value.orEmpty().filter { it.id != visita.id } + visita).ordenadas()
    }

    private fun aDocumento(visita: Visita): Map<String, Any?> = mapOf(
        "id" to visita.id,
        "jardinId" to visita.jardinId,
        "jardineroId" to visita.jardineroId,
        "fecha" to visita.fecha.toString(),
        "hora" to visita.hora.toString(),
        "estado" to visita.estado.name
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Visita = Visita(
        id = entero(documento.get("id")),
        jardinId = entero(documento.get("jardinId")),
        jardineroId = entero(documento.get("jardineroId")),
        fecha = LocalDate.parse(documento.getString("fecha")),
        hora = LocalTime.parse(documento.getString("hora")),
        estado = EstadoVisita.valueOf(documento.getString("estado") ?: EstadoVisita.PROGRAMADA.name)
    )

    private fun escribirDatosDeEjemplo() {
        val hoy = LocalDate.now()
        val ejemplos = listOf(
            Visita(id = 1, jardinId = 1, jardineroId = 1, fecha = hoy, hora = LocalTime.of(9, 0)),
            Visita(id = 2, jardinId = 2, jardineroId = 2, fecha = hoy.plusDays(1), hora = LocalTime.of(10, 30)),
            Visita(id = 3, jardinId = 3, jardineroId = 3, fecha = hoy.plusDays(2), hora = LocalTime.of(8, 0)),
            Visita(id = 4, jardinId = 1, jardineroId = 4, fecha = hoy.plusDays(3), hora = LocalTime.of(12, 0)),
            Visita(
                id = 5, jardinId = 2, jardineroId = 2, fecha = hoy.minusDays(3), hora = LocalTime.of(9, 0),
                estado = EstadoVisita.REALIZADA
            ),
            Visita(id = 6, jardinId = 3, jardineroId = 3, fecha = hoy.minusDays(1), hora = LocalTime.of(11, 0))
        )
        val lote = baseDeDatos.batch()
        for (visita in ejemplos) {
            lote.set(coleccion.document(visita.id.toString()), aDocumento(visita))
        }
        lote.commit()
    }

    private fun List<Visita>.ordenadas(): List<Visita> = sortedWith(compareBy({ it.fecha }, { it.hora }))
}
