package com.example.triplejardines7.modelo.portafolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.registro.RegistroVisitaRepository
import com.example.triplejardines7.modelo.visita.VisitaRepository

// Los trabajos salen de los registros de visita y sus visitas; aquí solo se guarda qué registros
// están destacados. Sin datos de ejemplo: las fotos son URIs del teléfono.
class PortafolioRepository(
    private val registroVisitaRepository: RegistroVisitaRepository,
    private val visitaRepository: VisitaRepository
) {

    private val destacados = MutableLiveData<Set<Int>>(emptySet())

    // Registros con fotos, destacados primero; se arma de nuevo con cada registro, visita o destacado.
    val trabajos: LiveData<List<TrabajoPortafolio>> = MediatorLiveData<List<TrabajoPortafolio>>().also { lista ->
        lista.addSource(registroVisitaRepository.registros) { lista.value = armarTrabajos() }
        lista.addSource(visitaRepository.visitas) { lista.value = armarTrabajos() }
        lista.addSource(destacados) { lista.value = armarTrabajos() }
    }

    // Solo registros que existen y tienen fotos.
    fun cambiarDestacado(registroId: Int, destacado: Boolean) {
        val registro = registroVisitaRepository.registros.value.orEmpty().find { it.id == registroId }
            ?: throw NoSuchElementException("No existe el registro $registroId")
        check(registro.tieneFotos()) { "El registro $registroId no tiene fotos" }

        val actuales = destacados.value.orEmpty()
        destacados.value = if (destacado) actuales + registroId else actuales - registroId
    }

    private fun armarTrabajos(): List<TrabajoPortafolio> = armarPortafolio(
        registroVisitaRepository.registros.value.orEmpty(),
        visitaRepository.visitas.value.orEmpty(),
        destacados.value.orEmpty()
    )
}
