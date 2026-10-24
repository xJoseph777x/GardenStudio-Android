package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Actividad
import com.example.triplejardines7.domain.RegistroVisita
import com.example.triplejardines7.domain.TipoServicio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.LocalTime

// Lógica v1: los registros viven en memoria mientras la app está abierta (tarea 46).
// Registrar una visita toca tres listas (inventario, visitas y registros). Se revisa todo lo que se
// puede antes de cambiar algo; en la versión 2 con Room irá en una sola transacción.
class InMemoryRegistroVisitaRepository(
    private val visitaRepository: VisitaRepository,
    private val insumoRepository: InsumoRepository
) : RegistroVisitaRepository {

    private val mutex = Mutex()
    private val registros = MutableStateFlow<List<RegistroVisita>>(emptyList())

    private var siguienteRegistroId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // visitaId 5 = visita realizada de ejemplo de InMemoryVisitaRepository (Jardín Norte, hace 3 días).
        val fecha = LocalDate.now().minusDays(3)
        registros.value = listOf(
            RegistroVisita(
                id = siguienteRegistroId++,
                visitaId = 5L,
                tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL,
                actividades = setOf(Actividad.CORTE_PASTO, Actividad.DESHIERBE),
                observaciones = "Pasto cortado y jardineras limpias; falta revisar el riego",
                fechaHora = fecha.atTime(LocalTime.of(10, 15))
            )
        )
    }

    override fun observarRegistros(): Flow<List<RegistroVisita>> = registros.asStateFlow()

    override suspend fun registrarVisita(registro: RegistroVisita): Result<RegistroVisita> =
        mutex.withLock {
            if (registros.value.any { it.visitaId == registro.visitaId }) {
                return@withLock Result.failure(IllegalStateException("La visita ${registro.visitaId} ya tiene registro"))
            }
            if (registro.actividades.none { it.tipo == registro.tipoServicio }) {
                return@withLock Result.failure(IllegalArgumentException("Falta al menos una actividad"))
            }
            val visita = visitaRepository.obtenerVisita(registro.visitaId)
                .getOrElse { return@withLock Result.failure(it) }
            if (!visita.sePuedeRegistrar(LocalDate.now())) {
                return@withLock Result.failure(IllegalStateException("La visita ${visita.id} no se puede registrar"))
            }
            // El consumo es todo o nada: si un insumo no alcanza, no se descuenta ninguno.
            if (registro.insumos.isNotEmpty()) {
                insumoRepository.registrarConsumo(registro.insumos, visita.id)
                    .getOrElse { return@withLock Result.failure(it) }
            }
            visitaRepository.marcarRealizada(visita.id).getOrElse { return@withLock Result.failure(it) }

            val nuevo = registro.copy(id = siguienteRegistroId++)
            registros.value = (registros.value + nuevo).sortedByDescending { it.fechaHora }
            Result.success(nuevo)
        }
}
