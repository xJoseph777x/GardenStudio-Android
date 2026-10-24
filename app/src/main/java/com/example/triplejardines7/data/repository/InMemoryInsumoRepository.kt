package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.ExistenciaInsuficienteException
import com.example.triplejardines7.domain.Insumo
import com.example.triplejardines7.domain.InsumoUtilizado
import com.example.triplejardines7.domain.MovimientoInsumo
import com.example.triplejardines7.domain.PlantaInsuficienteException
import com.example.triplejardines7.domain.TipoInsumo
import com.example.triplejardines7.domain.TipoMovimiento
import com.example.triplejardines7.domain.UnidadInsumo
import com.example.triplejardines7.domain.unidos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDateTime

// Lógica v1: el inventario y su historial viven en memoria mientras la app está abierta (tarea 46).
// Consulta el catálogo para no ligar un insumo a una planta que no existe.
// Cada operación revisa todo antes de cambiar el insumo y guardar su movimiento.
// usuarioActual da el id del usuario con sesión, que queda en cada movimiento (fase 4).
class InMemoryInsumoRepository(
    private val plantaRepository: PlantaRepository,
    private val usuarioActual: () -> Long?
) : InsumoRepository {

    private val mutex = Mutex()
    private val insumos = MutableStateFlow<List<Insumo>>(emptyList())
    private val movimientos = MutableStateFlow<List<MovimientoInsumo>>(emptyList())

    private var siguienteInsumoId = 1L
    private var siguienteMovimientoId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // plantaId 1 a 4 = Bugambilia, Lavanda, Crisantemo y Helecho (datos de ejemplo de InMemoryPlantaRepository).
        val hoy = LocalDateTime.now().withSecond(0).withNano(0)
        cargarEjemplo(
            Insumo(nombre = "Bugambilia", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 5, plantaId = 1L),
            fecha = hoy.minusDays(12), entrada = 12
        )
        cargarEjemplo(
            Insumo(nombre = "Lavanda", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 5, plantaId = 2L),
            fecha = hoy.minusDays(10), entrada = 5, ajuste = -2
        )
        cargarEjemplo(
            Insumo(nombre = "Crisantemo", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 4, plantaId = 3L),
            fecha = hoy.minusDays(9), entrada = 4, ajuste = -4
        )
        cargarEjemplo(
            Insumo(nombre = "Helecho", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 3, plantaId = 4L),
            fecha = hoy.minusDays(8), entrada = 8
        )
        cargarEjemplo(
            Insumo(nombre = "Maceta de barro 30 cm", tipo = TipoInsumo.MACETA, unidad = UnidadInsumo.PIEZA, minimo = 10),
            fecha = hoy.minusDays(7), entrada = 20
        )
        cargarEjemplo(
            Insumo(nombre = "Tierra preparada", tipo = TipoInsumo.TIERRA, unidad = UnidadInsumo.BULTO, minimo = 10),
            fecha = hoy.minusDays(6), entrada = 8, ajuste = -2
        )
        cargarEjemplo(
            Insumo(nombre = "Fertilizante triple 17", tipo = TipoInsumo.FERTILIZANTE, unidad = UnidadInsumo.KG, minimo = 5),
            fecha = hoy.minusDays(5), entrada = 15
        )
        cargarEjemplo(
            Insumo(nombre = "Tijeras de podar", tipo = TipoInsumo.HERRAMIENTA, unidad = UnidadInsumo.PIEZA, minimo = 2),
            fecha = hoy.minusDays(4), entrada = 4
        )
    }

    override fun observarInsumos(): Flow<List<Insumo>> = insumos.asStateFlow()

    override fun observarMovimientos(): Flow<List<MovimientoInsumo>> = movimientos.asStateFlow()

    override fun observarExistenciaPorPlanta(): Flow<Map<Long, Int>> =
        insumos.map { lista ->
            lista.mapNotNull { insumo -> insumo.plantaId?.let { it to insumo.existencia } }
                .groupBy({ it.first }, { it.second })
                .mapValues { (_, existencias) -> existencias.sum() }
        }

    override suspend fun obtenerInsumo(id: Long): Result<Insumo> {
        val insumo = insumos.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el insumo $id"))
        return Result.success(insumo)
    }

    override suspend fun agregarInsumo(insumo: Insumo): Result<Insumo> = mutex.withLock {
        // Se vuelven a revisar los datos por si el alta llega sin pasar por la validación.
        if (insumo.nombre.isBlank() || insumo.existencia < 0 || insumo.minimo < 0) {
            return@withLock Result.failure(IllegalArgumentException("Datos del insumo no válidos"))
        }
        val esPlanta = insumo.tipo == TipoInsumo.PLANTA
        if (esPlanta != (insumo.plantaId != null)) {
            return@withLock Result.failure(
                IllegalArgumentException("Solo los insumos de tipo planta se ligan a una planta")
            )
        }
        val plantaId = insumo.plantaId
        if (plantaId != null && plantaRepository.obtenerPlanta(plantaId).isFailure) {
            return@withLock Result.failure(NoSuchElementException("No existe la planta $plantaId"))
        }

        val nuevo = insumo.copy(id = siguienteInsumoId++)
        insumos.value = (insumos.value + nuevo).ordenados()
        // La existencia inicial cuenta como entrada (decisión del 23/10/2026).
        if (nuevo.existencia > 0) {
            guardarMovimiento(nuevo.id, TipoMovimiento.ENTRADA, nuevo.existencia, LocalDateTime.now())
        }
        Result.success(nuevo)
    }

    override suspend fun registrarEntrada(insumoId: Long, cantidad: Int): Result<Insumo> =
        mutex.withLock {
            if (cantidad <= 0) {
                return@withLock Result.failure(IllegalArgumentException("La entrada debe ser mayor que 0"))
            }
            cambiarExistencia(insumoId, TipoMovimiento.ENTRADA) { it + cantidad }
        }

    override suspend fun registrarAjuste(insumoId: Long, existenciaContada: Int): Result<Insumo> =
        mutex.withLock {
            if (existenciaContada < 0) {
                return@withLock Result.failure(IllegalArgumentException("La existencia no puede ser negativa"))
            }
            cambiarExistencia(insumoId, TipoMovimiento.AJUSTE) { existenciaContada }
        }

    override suspend fun registrarConsumo(consumos: List<InsumoUtilizado>, visitaId: Long): Result<Unit> =
        mutex.withLock {
            val unidos = consumos.unidos()
            // Primero se revisa todo; si algo falla, no se descuenta nada.
            for (consumo in unidos) {
                val insumo = insumos.value.find { it.id == consumo.insumoId }
                    ?: return@withLock Result.failure(NoSuchElementException("No existe el insumo ${consumo.insumoId}"))
                if (insumo.existencia < consumo.cantidad) {
                    return@withLock Result.failure(ExistenciaInsuficienteException(insumo.id))
                }
            }
            val ahora = LocalDateTime.now()
            val porId = unidos.associateBy { it.insumoId }
            insumos.value = insumos.value.map { insumo ->
                porId[insumo.id]?.let { insumo.copy(existencia = insumo.existencia - it.cantidad) } ?: insumo
            }
            unidos.forEach {
                guardarMovimiento(it.insumoId, TipoMovimiento.CONSUMO, -it.cantidad, ahora, visitaId)
            }
            Result.success(Unit)
        }

    override suspend fun descontarPlantas(plantas: Map<Long, Int>, pedidoId: Long): Result<Unit> =
        mutex.withLock {
            // Primero se calcula todo el reparto; si una planta no alcanza, no se descuenta nada.
            val descuentos = mutableMapOf<Long, Int>()
            for ((plantaId, cantidad) in plantas) {
                if (cantidad <= 0) continue
                var faltan = cantidad
                insumos.value
                    .filter { it.plantaId == plantaId }
                    .sortedBy { it.id }
                    .forEach { insumo ->
                        if (faltan > 0) {
                            val toma = minOf(insumo.existencia, faltan)
                            if (toma > 0) {
                                descuentos[insumo.id] = toma
                                faltan -= toma
                            }
                        }
                    }
                if (faltan > 0) return@withLock Result.failure(PlantaInsuficienteException(plantaId))
            }
            val ahora = LocalDateTime.now()
            insumos.value = insumos.value.map { insumo ->
                descuentos[insumo.id]?.let { insumo.copy(existencia = insumo.existencia - it) } ?: insumo
            }
            descuentos.forEach { (insumoId, cantidad) ->
                guardarMovimiento(insumoId, TipoMovimiento.VENTA, -cantidad, ahora, pedidoId = pedidoId)
            }
            Result.success(Unit)
        }

    // Llamar dentro del mutex. Cambia la existencia y guarda la diferencia como movimiento.
    private fun cambiarExistencia(
        insumoId: Long,
        tipo: TipoMovimiento,
        nuevaExistencia: (Int) -> Int
    ): Result<Insumo> {
        val actual = insumos.value.find { it.id == insumoId }
            ?: return Result.failure(NoSuchElementException("No existe el insumo $insumoId"))
        val existencia = nuevaExistencia(actual.existencia)
        val diferencia = existencia - actual.existencia
        if (diferencia == 0) {
            return Result.failure(IllegalArgumentException("El movimiento no cambia la existencia"))
        }

        val actualizado = actual.copy(existencia = existencia)
        insumos.value = insumos.value.map { if (it.id == insumoId) actualizado else it }
        guardarMovimiento(insumoId, tipo, diferencia, LocalDateTime.now())
        return Result.success(actualizado)
    }

    private fun guardarMovimiento(
        insumoId: Long,
        tipo: TipoMovimiento,
        cantidad: Int,
        fecha: LocalDateTime,
        visitaId: Long? = null,
        pedidoId: Long? = null
    ) {
        val movimiento = MovimientoInsumo(
            id = siguienteMovimientoId++,
            insumoId = insumoId,
            tipo = tipo,
            cantidad = cantidad,
            fechaHora = fecha,
            usuarioId = usuarioActual(),
            visitaId = visitaId,
            pedidoId = pedidoId
        )
        movimientos.value = (movimientos.value + movimiento)
            .sortedWith(compareByDescending<MovimientoInsumo> { it.fechaHora }.thenByDescending { it.id })
    }

    // DATOS-EJEMPLO: borrar antes de publicar
    // Entrada inicial y, si se indica, un ajuste (merma) un día después.
    private fun cargarEjemplo(insumo: Insumo, fecha: LocalDateTime, entrada: Int, ajuste: Int = 0) {
        val nuevo = insumo.copy(id = siguienteInsumoId++, existencia = entrada + ajuste)
        insumos.value = (insumos.value + nuevo).ordenados()
        guardarMovimiento(nuevo.id, TipoMovimiento.ENTRADA, entrada, fecha)
        if (ajuste != 0) guardarMovimiento(nuevo.id, TipoMovimiento.AJUSTE, ajuste, fecha.plusDays(1))
    }

    private fun List<Insumo>.ordenados(): List<Insumo> = sortedBy { it.nombre.lowercase() }
}
