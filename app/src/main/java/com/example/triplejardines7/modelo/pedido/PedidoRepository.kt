package com.example.triplejardines7.modelo.pedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.insumo.InsumoRepository
import com.example.triplejardines7.modelo.pago.DIAS_PARA_PAGAR_PEDIDO
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pago.PagoRepository
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.modelo.planta.PlantaRepository
import java.time.LocalDate
import java.time.Period

// Al despachar un pedido descuenta el inventario y crea el cargo de la compra (módulo de Pagos).
class PedidoRepository(
    private val clienteRepository: ClienteRepository,
    private val plantaRepository: PlantaRepository,
    private val insumoRepository: InsumoRepository,
    private val pagoRepository: PagoRepository
) {

    // Del más reciente al más antiguo.
    private val listaPedidos = MutableLiveData<List<Pedido>>()
    val pedidos: LiveData<List<Pedido>> get() = listaPedidos

    private var siguientePedidoId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // clienteId 1 a 3 = María López, Juan Pérez y Ana Gómez (ClienteRepository).
        // plantaId 1 a 4 = Bugambilia, Lavanda, Crisantemo (agotada) y Helecho (PlantaRepository).
        // El pedido entregado no tiene movimiento en el inventario de ejemplo.
        val hoy = LocalDate.now()
        listaPedidos.value = listOf(
            Pedido(
                clienteId = 1,
                fecha = hoy.minusDays(5),
                detalle = listOf(DetallePedido(1, 2, 18000), DetallePedido(2, 3, 9550)),
                estado = EstadoPedido.ENTREGADO
            ),
            Pedido(clienteId = 2, fecha = hoy.minusDays(1), detalle = listOf(DetallePedido(4, 2, 12000))),
            Pedido(clienteId = 3, fecha = hoy, detalle = listOf(DetallePedido(3, 5, 7500)))
        ).map { it.copy(id = siguientePedidoId++) }.ordenados()
    }

    fun buscarPedido(id: Int): Pedido? = pedidos.value.orEmpty().find { it.id == id }

    // Devuelve el pedido Pendiente con su id, la fecha de hoy y el precio actual de cada planta.
    fun agregarPedido(pedido: Pedido): Pedido {
        val lineas = pedido.detalle.unidas()
        require(lineas.isNotEmpty()) { "El pedido no tiene plantas" }
        require(clienteRepository.buscarCliente(pedido.clienteId) != null) {
            "No existe el cliente ${pedido.clienteId}"
        }

        // El precio se congela con el del catálogo al crear el pedido.
        val conPrecio = lineas.map { linea ->
            val planta = plantaRepository.buscarPlanta(linea.plantaId)
            requireNotNull(planta) { "No existe la planta ${linea.plantaId}" }
            linea.copy(precioUnitarioCentavos = planta.precioCentavos)
        }
        val nuevo = pedido.copy(
            id = siguientePedidoId++,
            fecha = LocalDate.now(),
            detalle = conPrecio,
            estado = EstadoPedido.PENDIENTE
        )
        listaPedidos.value = (pedidos.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    // Pendiente → Despachado (descuenta el inventario; lanza PlantaInsuficienteException si no alcanza)
    // → Entregado.
    fun avanzarEstado(pedidoId: Int): Pedido {
        val actual = buscarPedidoOFalla(pedidoId)
        val siguiente = checkNotNull(actual.estado.siguiente()) { "El pedido $pedidoId ya no avanza" }

        // Al despachar se descuenta el inventario antes de cambiar el estado (todo o nada).
        if (siguiente == EstadoPedido.DESPACHADO) {
            val plantas = actual.detalle.groupBy { it.plantaId }
                .mapValues { (_, lineas) -> lineas.sumOf { it.cantidad } }
            insumoRepository.venderPlantas(plantas, actual.id)
            crearCargoDeLaCompra(actual)
        }

        val avanzado = actual.copy(estado = siguiente)
        reemplazar(avanzado)
        return avanzado
    }

    // Solo pedidos pendientes.
    fun cancelarPedido(pedidoId: Int): Pedido {
        val actual = buscarPedidoOFalla(pedidoId)
        check(actual.estado.sePuedeCancelar) { "El pedido $pedidoId ya no se puede cancelar" }

        val cancelado = actual.copy(estado = EstadoPedido.CANCELADO)
        reemplazar(cancelado)
        return cancelado
    }

    // Cargo de la compra con fecha límite a 7 días.
    private fun crearCargoDeLaCompra(pedido: Pedido) {
        val cargo = Pago(
            clienteId = pedido.clienteId,
            tipo = TipoPago.COMPRA_PLANTAS,
            montoCentavos = pedido.totalCentavos,
            fechaLimite = LocalDate.now().plus(Period.ofDays(DIAS_PARA_PAGAR_PEDIDO)),
            pedidoId = pedido.id
        )
        pagoRepository.crearCargos(listOf(cargo))
    }

    private fun buscarPedidoOFalla(id: Int): Pedido =
        buscarPedido(id) ?: throw NoSuchElementException("No existe el pedido $id")

    private fun reemplazar(pedido: Pedido) {
        listaPedidos.value = pedidos.value.orEmpty().map { if (it.id == pedido.id) pedido else it }.ordenados()
    }

    private fun List<Pedido>.ordenados(): List<Pedido> =
        sortedWith(compareByDescending<Pedido> { it.fecha }.thenByDescending { it.id })
}
