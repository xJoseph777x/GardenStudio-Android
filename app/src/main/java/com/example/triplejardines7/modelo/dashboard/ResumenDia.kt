package com.example.triplejardines7.modelo.dashboard

import com.example.triplejardines7.modelo.calificacion.Calificacion
import com.example.triplejardines7.modelo.insumo.Insumo
import com.example.triplejardines7.modelo.pago.EstadoPago
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pedido.EstadoPedido
import com.example.triplejardines7.modelo.pedido.Pedido
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.Visita
import java.time.LocalDate
import java.time.Period

// Días hacia adelante que cuenta "Servicios próximos" (decisión del 23/10/2026).
const val DIAS_SERVICIOS_PROXIMOS = 7

// Resumen del día (módulo 2). No tiene tabla propia: se calcula con los otros módulos.
data class ResumenDia(
    val visitasHoy: Int,
    val jardinesPendientes: Int,
    val pagosVencidos: Int,
    val insumosBajos: Int,
    val serviciosProximos: Int,
    val pedidosPendientes: Int,
    val visitasPorCalificar: Int
) {
    // "Actividades pendientes": pedidos por despachar más visitas por calificar.
    val actividadesPendientes: Int get() = pedidosPendientes + visitasPorCalificar
}

// Definiciones del 23/10/2026: visitas de hoy = programadas con fecha de hoy; jardines pendientes =
// jardines distintos con visitas atrasadas; pagos vencidos = cargos con estado Vencido; insumos bajos =
// existencia menor que el mínimo; servicios próximos = programadas de mañana a dentro de 7 días;
// pedidos pendientes = estado Pendiente; por calificar = realizadas sin calificación.
fun calcularResumenDia(
    hoy: LocalDate,
    visitas: List<Visita>,
    pagos: List<Pago>,
    insumos: List<Insumo>,
    pedidos: List<Pedido>,
    calificaciones: List<Calificacion>
): ResumenDia {
    val programadas = visitas.filter { it.estado == EstadoVisita.PROGRAMADA }
    val limiteProximos = hoy.plus(Period.ofDays(DIAS_SERVICIOS_PROXIMOS))
    val calificadas = calificaciones.map { it.visitaId }.toSet()
    return ResumenDia(
        visitasHoy = programadas.count { it.fecha == hoy },
        jardinesPendientes = programadas.filter { it.estaAtrasada(hoy) }.map { it.jardinId }.distinct().size,
        pagosVencidos = pagos.count { it.estado(hoy) == EstadoPago.VENCIDO },
        insumosBajos = insumos.count { it.stockBajo },
        serviciosProximos = programadas.count { it.fecha.isAfter(hoy) && !it.fecha.isAfter(limiteProximos) },
        pedidosPendientes = pedidos.count { it.estado == EstadoPedido.PENDIENTE },
        visitasPorCalificar = visitas.count { it.estado == EstadoVisita.REALIZADA && it.id !in calificadas }
    )
}
