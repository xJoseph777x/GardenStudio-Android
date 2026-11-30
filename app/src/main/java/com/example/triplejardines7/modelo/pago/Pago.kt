package com.example.triplejardines7.modelo.pago

import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// Tipos de cargo
enum class TipoPago {
    MENSUALIDAD,
    SERVICIO_ADICIONAL,
    COMPRA_PLANTAS
}

// Estado de un cargo.
enum class EstadoPago {
    PENDIENTE,
    VENCIDO,
    PAGADO
}

// Días que tiene el cliente para pagar un pedido despachado.
const val DIAS_PARA_PAGAR_PEDIDO = 7

// Cargo de un cliente.
data class Pago(
    val id: Int = 0,
    val clienteId: Int,
    val tipo: TipoPago,
    val montoCentavos: Int,
    val fechaLimite: LocalDate,
    val fechaPago: LocalDate? = null,
    val concepto: String? = null,
    val contratoId: Int? = null,
    val pedidoId: Int? = null
) {
    val pagado: Boolean get() = fechaPago != null

    fun estado(hoy: LocalDate): EstadoPago = when {
        pagado -> EstadoPago.PAGADO
        fechaLimite.isBefore(hoy) -> EstadoPago.VENCIDO
        else -> EstadoPago.PENDIENTE
    }

    fun esExigible(hoy: LocalDate): Boolean =
        tipo != TipoPago.MENSUALIDAD || !fechaLimite.isAfter(hoy.with(TemporalAdjusters.lastDayOfMonth()))
}

// Adeudo
fun List<Pago>.adeudoCentavos(hoy: LocalDate): Int =
    filter { it.esExigible(hoy) && !it.pagado }.sumOf { it.montoCentavos }
