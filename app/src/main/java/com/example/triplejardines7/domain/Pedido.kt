package com.example.triplejardines7.domain

import java.time.LocalDate

// Estados del pedido (decisión del 23/10/2026): avanzan en orden Pendiente → Despachado → Entregado.
// Solo se cancela si está Pendiente, para no tener que devolver existencias al inventario.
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

// Línea del pedido (clase de asociación de la referencia). El precio se congela al crear el pedido.
data class DetallePedido(
    val plantaId: Long,
    val cantidad: Int,
    val precioUnitarioCentavos: Long
) {
    val subtotalCentavos: Long get() = cantidad * precioUnitarioCentavos
}

// Pedido de plantas de un cliente (módulo 9). Al despacharse descuenta el inventario.
data class Pedido(
    val id: Long = 0,
    val clienteId: Long,
    val fecha: LocalDate,
    val detalle: List<DetallePedido>,
    val estado: EstadoPedido = EstadoPedido.PENDIENTE
) {
    val totalCentavos: Long get() = detalle.sumOf { it.subtotalCentavos }
    val totalPlantas: Int get() = detalle.sumOf { it.cantidad }
}

// Entre todos los insumos ligados a la planta no alcanza la cantidad pedida.
class PlantaInsuficienteException(val plantaId: Long) :
    IllegalStateException("No hay existencia suficiente de la planta $plantaId")
