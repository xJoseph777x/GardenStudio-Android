package com.example.triplejardines7.modelo.registro

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.insumo.InsumoRepository
import com.example.triplejardines7.modelo.visita.VisitaRepository
import java.time.LocalDate
import java.time.LocalTime

class RegistroVisitaRepository(
    private val visitaRepository: VisitaRepository,
    private val insumoRepository: InsumoRepository
) {

    // Todos los registros, del más reciente al más antiguo.
    private val listaRegistros = MutableLiveData<List<RegistroVisita>>()
    val registros: LiveData<List<RegistroVisita>> get() = listaRegistros

    private var siguienteRegistroId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // visitaId 5 = visita realizada de ejemplo de VisitaRepository (Jardín Norte, hace 3 días).
        val fecha = LocalDate.now().minusDays(3)
        listaRegistros.value = listOf(
            RegistroVisita(
                id = siguienteRegistroId++,
                visitaId = 5,
                tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL,
                actividades = setOf(Actividad.CORTE_PASTO, Actividad.DESHIERBE),
                observaciones = "Pasto cortado y jardineras limpias; falta revisar el riego",
                fechaHora = fecha.atTime(LocalTime.of(10, 15))
            )
        )
    }

    // Descuenta los insumos, marca la visita como Realizada y guarda el registro. Si un insumo no
    // alcanza lanza ExistenciaInsuficienteException y no cambia nada.
    fun registrarVisita(registro: RegistroVisita): RegistroVisita {
        check(registros.value.orEmpty().none { it.visitaId == registro.visitaId }) {
            "La visita ${registro.visitaId} ya tiene registro"
        }
        require(registro.actividades.any { it.tipo == registro.tipoServicio }) { "Falta al menos una actividad" }

        val visita = visitaRepository.buscarVisita(registro.visitaId)
            ?: throw NoSuchElementException("No existe la visita ${registro.visitaId}")
        check(visita.sePuedeRegistrar(LocalDate.now())) { "La visita ${visita.id} no se puede registrar" }

        if (registro.insumos.isNotEmpty()) insumoRepository.gastarInsumos(registro.insumos, visita.id)
        visitaRepository.marcarComoRealizada(visita.id)

        val nuevo = registro.copy(id = siguienteRegistroId++)
        listaRegistros.value = (registros.value.orEmpty() + nuevo).sortedByDescending { it.fechaHora }
        return nuevo
    }
}
