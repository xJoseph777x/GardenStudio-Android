package com.example.triplejardines7.modelo.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.pedido.PlantaInsuficienteException
import com.example.triplejardines7.modelo.planta.PlantaRepository
import com.example.triplejardines7.modelo.registro.ExistenciaInsuficienteException
import com.example.triplejardines7.modelo.registro.InsumoUtilizado
import com.example.triplejardines7.modelo.registro.unidos
import java.time.LocalDateTime

// usuarioActual da el id del usuario con sesión, que queda en cada movimiento.
class InsumoRepository(
    private val plantaRepository: PlantaRepository,
    private val usuarioActual: () -> Int?
) {

    private val listaInsumos = MutableLiveData<List<Insumo>>()
    val insumos: LiveData<List<Insumo>> get() = listaInsumos

    // Del más reciente al más antiguo.
    private val listaMovimientos = MutableLiveData<List<MovimientoInsumo>>()
    val movimientos: LiveData<List<MovimientoInsumo>> get() = listaMovimientos

    // Existencia de cada planta del catálogo (id de la planta a existencia).
    val existenciaPorPlanta: LiveData<Map<Int, Int>> = insumos.map { lista ->
        lista.mapNotNull { insumo -> insumo.plantaId?.let { it to insumo.existencia } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, existencias) -> existencias.sum() }
    }

    private var siguienteInsumoId = 1
    private var siguienteMovimientoId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // plantaId 1 a 4 = Bugambilia, Lavanda, Crisantemo y Helecho (datos de ejemplo de PlantaRepository).
        val hoy = LocalDateTime.now().withSecond(0).withNano(0)
        cargarEjemplo(
            Insumo(nombre = "Bugambilia", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 5, plantaId = 1),
            fecha = hoy.minusDays(12), entrada = 12
        )
        cargarEjemplo(
            Insumo(nombre = "Lavanda", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 5, plantaId = 2),
            fecha = hoy.minusDays(10), entrada = 5, ajuste = -2
        )
        cargarEjemplo(
            Insumo(nombre = "Crisantemo", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 4, plantaId = 3),
            fecha = hoy.minusDays(9), entrada = 4, ajuste = -4
        )
        cargarEjemplo(
            Insumo(nombre = "Helecho", tipo = TipoInsumo.PLANTA, unidad = UnidadInsumo.PIEZA, minimo = 3, plantaId = 4),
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

    fun buscarInsumo(id: Int): Insumo? = insumos.value.orEmpty().find { it.id == id }

    // Suma de la existencia de los insumos ligados a la planta.
    fun existenciaDePlanta(plantaId: Int): Int =
        insumos.value.orEmpty().filter { it.plantaId == plantaId }.sumOf { it.existencia }

    // La existencia inicial queda como entrada.
    fun agregarInsumo(insumo: Insumo): Insumo {
        require(insumo.nombre.isNotBlank() && insumo.existencia >= 0 && insumo.minimo >= 0) {
            "Datos del insumo no válidos"
        }
        require((insumo.tipo == TipoInsumo.PLANTA) == (insumo.plantaId != null)) {
            "Solo los insumos de tipo planta se ligan a una planta"
        }
        require(insumo.plantaId == null || plantaRepository.buscarPlanta(insumo.plantaId) != null) {
            "No existe la planta ${insumo.plantaId}"
        }

        val nuevo = insumo.copy(id = siguienteInsumoId++)
        listaInsumos.value = (insumos.value.orEmpty() + nuevo).ordenados()
        if (nuevo.existencia > 0) {
            guardarMovimiento(nuevo.id, TipoMovimiento.ENTRADA, nuevo.existencia, LocalDateTime.now())
        }
        return nuevo
    }

    // Compra: suma la cantidad.
    fun registrarEntrada(insumoId: Int, cantidad: Int): Insumo {
        require(cantidad > 0) { "La entrada debe ser mayor que 0" }
        val actual = buscarInsumoOFalla(insumoId)
        return cambiarExistencia(actual, TipoMovimiento.ENTRADA, actual.existencia + cantidad)
    }

    // Merma o corrección: la existencia pasa a la contada y el movimiento guarda la diferencia.
    fun registrarAjuste(insumoId: Int, existenciaContada: Int): Insumo {
        require(existenciaContada >= 0) { "La existencia no puede ser negativa" }
        val actual = buscarInsumoOFalla(insumoId)
        return cambiarExistencia(actual, TipoMovimiento.AJUSTE, existenciaContada)
    }

    // Insumos usados en una visita: todo o nada. Lanza ExistenciaInsuficienteException si alguno no alcanza.
    fun gastarInsumos(consumos: List<InsumoUtilizado>, visitaId: Int) {
        val unidos = consumos.unidos()
        for (consumo in unidos) {
            val insumo = buscarInsumoOFalla(consumo.insumoId)
            if (insumo.existencia < consumo.cantidad) throw ExistenciaInsuficienteException(insumo.id)
        }

        val ahora = LocalDateTime.now()
        val porId = unidos.associateBy { it.insumoId }
        listaInsumos.value = insumos.value.orEmpty().map { insumo ->
            porId[insumo.id]?.let { insumo.copy(existencia = insumo.existencia - it.cantidad) } ?: insumo
        }
        unidos.forEach {
            guardarMovimiento(it.insumoId, TipoMovimiento.CONSUMO, -it.cantidad, ahora, visitaId)
        }
    }

    // Plantas de un pedido despachado (planta → cantidad): se descuentan de los insumos ligados a cada
    // planta, en orden, hasta cubrir la cantidad. Todo o nada; lanza PlantaInsuficienteException.
    fun venderPlantas(plantas: Map<Int, Int>, pedidoId: Int) {
        val descuentos = mutableMapOf<Int, Int>()
        for ((plantaId, cantidad) in plantas) {
            if (cantidad <= 0) continue
            var faltan = cantidad
            insumos.value.orEmpty()
                .filter { it.plantaId == plantaId }
                .sortedBy { it.id }
                .forEach { insumo ->
                    val toma = minOf(insumo.existencia, faltan)
                    if (toma > 0) {
                        descuentos[insumo.id] = toma
                        faltan -= toma
                    }
                }
            if (faltan > 0) throw PlantaInsuficienteException(plantaId)
        }

        val ahora = LocalDateTime.now()
        listaInsumos.value = insumos.value.orEmpty().map { insumo ->
            descuentos[insumo.id]?.let { insumo.copy(existencia = insumo.existencia - it) } ?: insumo
        }
        descuentos.forEach { (insumoId, cantidad) ->
            guardarMovimiento(insumoId, TipoMovimiento.VENTA, -cantidad, ahora, pedidoId = pedidoId)
        }
    }

    private fun buscarInsumoOFalla(id: Int): Insumo =
        buscarInsumo(id) ?: throw NoSuchElementException("No existe el insumo $id")

    private fun cambiarExistencia(actual: Insumo, tipo: TipoMovimiento, nuevaExistencia: Int): Insumo {
        val diferencia = nuevaExistencia - actual.existencia
        require(diferencia != 0) { "El movimiento no cambia la existencia" }

        val actualizado = actual.copy(existencia = nuevaExistencia)
        listaInsumos.value = insumos.value.orEmpty().map { if (it.id == actual.id) actualizado else it }
        guardarMovimiento(actual.id, tipo, diferencia, LocalDateTime.now())
        return actualizado
    }

    private fun guardarMovimiento(
        insumoId: Int,
        tipo: TipoMovimiento,
        cantidad: Int,
        fecha: LocalDateTime,
        visitaId: Int? = null,
        pedidoId: Int? = null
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
        listaMovimientos.value = (movimientos.value.orEmpty() + movimiento)
            .sortedWith(compareByDescending<MovimientoInsumo> { it.fechaHora }.thenByDescending { it.id })
    }

    // DATOS-EJEMPLO: borrar antes de publicar
    // Entrada inicial y, si se indica, un ajuste (merma) un día después.
    private fun cargarEjemplo(insumo: Insumo, fecha: LocalDateTime, entrada: Int, ajuste: Int = 0) {
        val nuevo = insumo.copy(id = siguienteInsumoId++, existencia = entrada + ajuste)
        listaInsumos.value = (insumos.value.orEmpty() + nuevo).ordenados()
        guardarMovimiento(nuevo.id, TipoMovimiento.ENTRADA, entrada, fecha)
        if (ajuste != 0) guardarMovimiento(nuevo.id, TipoMovimiento.AJUSTE, ajuste, fecha.plusDays(1))
    }

    private fun List<Insumo>.ordenados(): List<Insumo> = sortedBy { it.nombre.lowercase() }
}
