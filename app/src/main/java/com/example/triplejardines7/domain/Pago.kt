package com.example.triplejardines7.domain

import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// Tipos de cargo (referencia, módulo 10): mensualidades, servicios adicionales y compras de plantas.
enum class TipoPago {
    MENSUALIDAD,
    SERVICIO_ADICIONAL,
    COMPRA_PLANTAS
}

// Estado de un cargo (decisión del 23/10/2026). Se calcula con la fecha: no se guarda.
enum class EstadoPago {
    PENDIENTE,
    VENCIDO,
    PAGADO
}

// Días que tiene el cliente para pagar un pedido despachado (decisión del 23/10/2026).
const val DIAS_PARA_PAGAR_PEDIDO = 7L

// Cargo de un cliente (módulo 10). "Registrar pago" lo liquida completo (sin pagos parciales).
// concepto solo en los servicios adicionales; contratoId en las mensualidades; pedidoId en las compras.
data class Pago(
    val id: Long = 0,
    val clienteId: Long,
    val tipo: TipoPago,
    val montoCentavos: Long,
    val fechaLimite: LocalDate,
    val fechaPago: LocalDate? = null,
    val concepto: String? = null,
    val contratoId: Long? = null,
    val pedidoId: Long? = null
) {
    val pagado: Boolean get() = fechaPago != null

    fun estado(hoy: LocalDate): EstadoPago = when {
        pagado -> EstadoPago.PAGADO
        fechaLimite.isBefore(hoy) -> EstadoPago.VENCIDO
        else -> EstadoPago.PENDIENTE
    }

    // Las mensualidades de meses futuros todavía no se cobran ni se muestran. Compras y servicios
    // adicionales siempre se muestran (una compra despachada a fin de mes vence el mes siguiente).
    fun esExigible(hoy: LocalDate): Boolean =
        tipo != TipoPago.MENSUALIDAD || !fechaLimite.isAfter(hoy.with(TemporalAdjusters.lastDayOfMonth()))
}

// Adeudo: cargos exigibles que no se han pagado.
fun List<Pago>.adeudoCentavos(hoy: LocalDate): Long =
    filter { it.esExigible(hoy) && !it.pagado }.sumOf { it.montoCentavos }
