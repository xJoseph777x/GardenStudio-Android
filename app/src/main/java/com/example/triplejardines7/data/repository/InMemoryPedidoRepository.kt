package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.DIAS_PARA_PAGAR_PEDIDO
import com.example.triplejardines7.domain.DetallePedido
import com.example.triplejardines7.domain.EstadoPedido
import com.example.triplejardines7.domain.Pago
import com.example.triplejardines7.domain.Pedido
import com.example.triplejardines7.domain.TipoPago
import com.example.triplejardines7.domain.unidas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

// Lógica v1: los pedidos viven en memoria mientras la app está abierta (tarea 46).
// Consulta clientes y plantas para no guardar pedidos de algo que no existe. Al despachar descuenta el
// inventario y crea el cargo de la compra (módulo 10).
class InMemoryPedidoRepository(
    private val clienteRepository: ClienteRepository,
    private val plantaRepository: PlantaRepository,
    private val insumoRepository: InsumoRepository,
    private val pagoRepository: PagoRepository
) : PedidoRepository {

    private val mutex = Mutex()
    private val pedidos = MutableStateFlow<List<Pedido>>(emptyList())

    private var siguientePedidoId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // clienteId 1 a 3 = María López, Juan Pérez y Ana Gómez (InMemoryClienteRepository).
        // plantaId 1 a 4 = Bugambilia, Lavanda, Crisantemo (agotada) y Helecho (InMemoryPlantaRepository).
        // El pedido entregado no tiene movimiento en el inventario de ejemplo.
        val hoy = LocalDate.now()
        pedidos.value = listOf(
            Pedido(
                clienteId = 1L,
                fecha = hoy.minusDays(5),
                detalle = listOf(DetallePedido(1L, 2, 18000), DetallePedido(2L, 3, 9550)),
                estado = EstadoPedido.ENTREGADO
            ),
            Pedido(clienteId = 2L, fecha = hoy.minusDays(1), detalle = listOf(DetallePedido(4L, 2, 12000))),
            Pedido(clienteId = 3L, fecha = hoy, detalle = listOf(DetallePedido(3L, 5, 7500)))
        ).map { it.copy(id = siguientePedidoId++) }.ordenados()
    }

    override fun observarPedidos(): Flow<List<Pedido>> = pedidos.asStateFlow()

    override suspend fun obtenerPedido(id: Long): Result<Pedido> {
        val pedido = pedidos.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el pedido $id"))
        return Result.success(pedido)
    }

    override suspend fun agregarPedido(pedido: Pedido): Result<Pedido> = mutex.withLock {
        // Se vuelve a revisar por si el alta llega sin pasar por la validación.
        val lineas = pedido.detalle.unidas()
        if (lineas.isEmpty()) {
            return@withLock Result.failure(IllegalArgumentException("El pedido no tiene plantas"))
        }
        if (clienteRepository.obtenerCliente(pedido.clienteId).isFailure) {
            return@withLock Result.failure(NoSuchElementException("No existe el cliente ${pedido.clienteId}"))
        }
        // El precio se congela con el del catálogo al crear el pedido.
        val conPrecio = lineas.map { linea ->
            val planta = plantaRepository.obtenerPlanta(linea.plantaId)
                .getOrElse { return@withLock Result.failure(it) }
            linea.copy(precioUnitarioCentavos = planta.precioCentavos)
        }
        val nuevo = pedido.copy(
            id = siguientePedidoId++,
            fecha = LocalDate.now(),
            detalle = conPrecio,
            estado = EstadoPedido.PENDIENTE
        )
        pedidos.value = (pedidos.value + nuevo).ordenados()
        Result.success(nuevo)
    }

    override suspend fun avanzarEstado(pedidoId: Long): Result<Pedido> = mutex.withLock {
        val actual = pedidos.value.find { it.id == pedidoId }
            ?: return@withLock Result.failure(NoSuchElementException("No existe el pedido $pedidoId"))
        val siguiente = actual.estado.siguiente()
            ?: return@withLock Result.failure(IllegalStateException("El pedido $pedidoId ya no avanza"))
        // Al despachar se descuenta el inventario antes de cambiar el estado (todo o nada).
        if (siguiente == EstadoPedido.DESPACHADO) {
            val plantas = actual.detalle.groupBy { it.plantaId }
                .mapValues { (_, lineas) -> lineas.sumOf { it.cantidad } }
            insumoRepository.descontarPlantas(plantas, actual.id)
                .getOrElse { return@withLock Result.failure(it) }
            // Cargo de la compra con fecha límite a 7 días (decisión del 23/10/2026).
            val hoy = LocalDate.now()
            val cargo = Pago(
                clienteId = actual.clienteId,
                tipo = TipoPago.COMPRA_PLANTAS,
                montoCentavos = actual.totalCentavos,
                fechaLimite = hoy.plusDays(DIAS_PARA_PAGAR_PEDIDO),
                pedidoId = actual.id
            )
            pagoRepository.agregarCargos(listOf(cargo)).getOrElse { return@withLock Result.failure(it) }
        }
        val avanzado = actual.copy(estado = siguiente)
        reemplazar(avanzado)
        Result.success(avanzado)
    }

    override suspend fun cancelarPedido(pedidoId: Long): Result<Pedido> = mutex.withLock {
        val actual = pedidos.value.find { it.id == pedidoId }
            ?: return@withLock Result.failure(NoSuchElementException("No existe el pedido $pedidoId"))
        if (!actual.estado.sePuedeCancelar) {
            return@withLock Result.failure(IllegalStateException("El pedido $pedidoId ya no se puede cancelar"))
        }
        val cancelado = actual.copy(estado = EstadoPedido.CANCELADO)
        reemplazar(cancelado)
        Result.success(cancelado)
    }

    private fun reemplazar(pedido: Pedido) {
        pedidos.value = pedidos.value.map { if (it.id == pedido.id) pedido else it }.ordenados()
    }

    private fun List<Pedido>.ordenados(): List<Pedido> =
        sortedWith(compareByDescending<Pedido> { it.fecha }.thenByDescending { it.id })
}
