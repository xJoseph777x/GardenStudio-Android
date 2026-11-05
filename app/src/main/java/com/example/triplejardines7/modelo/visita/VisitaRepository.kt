package com.example.triplejardines7.modelo.visita

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.jardin.JardinRepository
import com.example.triplejardines7.modelo.usuario.UsuarioRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class VisitaRepository(
    private val jardinRepository: JardinRepository,
    private val usuarioRepository: UsuarioRepository
) {

    // Todas las visitas, por fecha y hora.
    private val listaVisitas = MutableLiveData<List<Visita>>()
    val visitas: LiveData<List<Visita>> get() = listaVisitas

    private var siguienteVisitaId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // jardinId 1 a 3 = Jardín Central (Centro), Jardín Norte (Norte) y Jardín Sur (Sur), de JardinRepository.
        // jardineroId 1 a 4 = Carlos Ramírez (Centro), Ana Torres (Norte), Luis Méndez (Sur) y Sofía Herrera (Centro).
        val hoy = LocalDate.now()
        listaVisitas.value = listOf(
            Visita(jardinId = 1, jardineroId = 1, fecha = hoy, hora = LocalTime.of(9, 0)),
            Visita(jardinId = 2, jardineroId = 2, fecha = hoy.plusDays(1), hora = LocalTime.of(10, 30)),
            Visita(jardinId = 3, jardineroId = 3, fecha = hoy.plusDays(2), hora = LocalTime.of(8, 0)),
            Visita(jardinId = 1, jardineroId = 4, fecha = hoy.plusDays(3), hora = LocalTime.of(12, 0)),
            Visita(
                jardinId = 2, jardineroId = 2, fecha = hoy.minusDays(3), hora = LocalTime.of(9, 0),
                estado = EstadoVisita.REALIZADA
            ),
            // Atrasada: programada ayer y sin registrar.
            Visita(jardinId = 3, jardineroId = 3, fecha = hoy.minusDays(1), hora = LocalTime.of(11, 0))
        ).map { it.copy(id = siguienteVisitaId++) }.ordenadas()
    }

    fun buscarVisita(id: Int): Visita? = visitas.value.orEmpty().find { it.id == id }

    // Devuelve la visita programada con su id. Lanza HorarioOcupadoException si el jardinero
    // ya tiene otra visita a esa fecha y hora.
    fun agregarVisita(visita: Visita): Visita {
        require(!yaPaso(visita.fecha, visita.hora, LocalDateTime.now())) { "La fecha y hora ya pasaron" }
        require(jardinRepository.buscarJardin(visita.jardinId) != null) { "No existe el jardín ${visita.jardinId}" }
        require(usuarioRepository.buscarJardinero(visita.jardineroId) != null) {
            "No existe el jardinero ${visita.jardineroId}"
        }

        // Sin id todavía (0): no coincide con ninguna visita guardada.
        val programada = visita.copy(id = 0, estado = EstadoVisita.PROGRAMADA)
        if (horarioOcupado(programada)) throw HorarioOcupadoException(programada.jardineroId)

        val nueva = programada.copy(id = siguienteVisitaId++)
        listaVisitas.value = (visitas.value.orEmpty() + nueva).ordenadas()
        return nueva
    }

    // Solo visitas programadas. Mismo control de horario que el alta.
    fun reasignarVisita(visitaId: Int, jardineroId: Int): Visita {
        val actual = buscarProgramada(visitaId)
        require(actual.jardineroId != jardineroId) { "Es el mismo jardinero" }
        require(usuarioRepository.buscarJardinero(jardineroId) != null) { "No existe el jardinero $jardineroId" }

        val reasignada = actual.copy(jardineroId = jardineroId)
        if (horarioOcupado(reasignada)) throw HorarioOcupadoException(jardineroId)

        reemplazar(reasignada)
        return reasignada
    }

    // Solo visitas programadas; la visita se conserva con estado Cancelada.
    fun cancelarVisita(visitaId: Int): Visita {
        val cancelada = buscarProgramada(visitaId).copy(estado = EstadoVisita.CANCELADA)
        reemplazar(cancelada)
        return cancelada
    }

    // Al finalizar su registro. Solo visitas que se pueden registrar (hoy o atrasadas).
    fun marcarComoRealizada(visitaId: Int): Visita {
        val actual = buscarProgramada(visitaId)
        check(actual.sePuedeRegistrar(LocalDate.now())) { "La visita $visitaId todavía no se puede registrar" }

        val realizada = actual.copy(estado = EstadoVisita.REALIZADA)
        reemplazar(realizada)
        return realizada
    }

    // La visita debe existir y seguir programada.
    private fun buscarProgramada(visitaId: Int): Visita {
        val visita = buscarVisita(visitaId) ?: throw NoSuchElementException("No existe la visita $visitaId")
        check(visita.estado == EstadoVisita.PROGRAMADA) { "La visita $visitaId no está programada" }
        return visita
    }

    // Otra visita programada del mismo jardinero a la misma fecha y hora.
    private fun horarioOcupado(visita: Visita): Boolean = visitas.value.orEmpty().any {
        it.id != visita.id &&
            it.estado == EstadoVisita.PROGRAMADA &&
            it.jardineroId == visita.jardineroId &&
            it.fecha == visita.fecha &&
            it.hora == visita.hora
    }

    private fun reemplazar(visita: Visita) {
        listaVisitas.value = visitas.value.orEmpty().map { if (it.id == visita.id) visita else it }.ordenadas()
    }

    private fun List<Visita>.ordenadas(): List<Visita> = sortedWith(compareBy({ it.fecha }, { it.hora }))
}
