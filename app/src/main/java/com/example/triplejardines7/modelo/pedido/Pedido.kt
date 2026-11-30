package com.example.triplejardines7.modelo.pedido

import java.time.LocalDate

// Estados del pedido
enum class EstadoPedido {
    PENDIENTE,
    DESPACHADO,
    ENTREGADO,
    CANCELADO;

    fun siguiente(): EstadoPedido? = when (this) {
        PENDIENTE -> DESPACHADO
        DESPACHADO -> ENTREGADO
        ENTREGADO, CANCELADO -> null
    }

    val sePuedeCancelar: Boolean get() = this == PENDIENTE
}

// Línea del pedido.
data class DetallePedido(
    val plantaId: Int,
    val cantidad: Int,
    val precioUnitarioCentavos: Int
) {
    val subtotalCentavos: Int get() = cantidad * precioUnitarioCentavos
}

// Pedido de plantas de un cliente.
data class Pedido(
    val id: Int = 0,
    val clienteId: Int,
    val fecha: LocalDate,
    val detalle: List<DetallePedido>,
    val estado: EstadoPedido = EstadoPedido.PENDIENTE
) {
    val totalCentavos: Int get() = detalle.sumOf { it.subtotalCentavos }
    val totalPlantas: Int get() = detalle.sumOf { it.cantidad }
}

// Entre todos los insumos ligados a la planta no alcanza la cantidad pedida.
class PlantaInsuficienteException(val plantaId: Int) :
    IllegalStateException("No hay existencia suficiente de la planta $plantaId")
