package com.example.triplejardines7.modelo.reporte

import com.example.triplejardines7.modelo.insumo.MovimientoInsumo
import com.example.triplejardines7.modelo.insumo.TipoMovimiento
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.registro.RegistroVisita
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.Visita
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// Periodos de calendario del reporte (decisión del 23/10/2026). La semana va de lunes a domingo.
enum class PeriodoReporte {
    HOY,
    SEMANA,
    MES,
    ANIO;

    // Primer y último día del periodo que contiene a hoy.
    fun rango(hoy: LocalDate): Pair<LocalDate, LocalDate> = when (this) {
        HOY -> hoy to hoy
        SEMANA -> hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) to
            hoy.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        MES -> hoy.withDayOfMonth(1) to hoy.with(TemporalAdjusters.lastDayOfMonth())
        ANIO -> hoy.withDayOfYear(1) to hoy.with(TemporalAdjusters.lastDayOfYear())
    }
}

// Indicadores consolidados del módulo 13. No tiene tabla propia: se calcula con los otros módulos.
data class Reporte(
    val jardinesAtendidos: Int,
    val visitasRealizadas: Int,
    val ingresosCentavos: Int,
    val insumosConsumidos: Int,
    val jardinerosActivos: Int,
    val serviciosPendientes: Int
)

// Definiciones de la usuaria (23/10/2026), con inicio y fin incluidos:
// visitas realizadas = registros del periodo; jardines y jardineros = distintos de esos registros;
// ingresos = cargos pagados en el periodo; insumos = distintos con algún consumo en el periodo
// (las ventas de pedidos no cuentan); pendientes = visitas programadas con fecha en el periodo.
fun calcularReporte(
    inicio: LocalDate,
    fin: LocalDate,
    registros: List<RegistroVisita>,
    visitas: List<Visita>,
    pagos: List<Pago>,
    movimientos: List<MovimientoInsumo>
): Reporte {
    fun enPeriodo(fecha: LocalDate): Boolean = !fecha.isBefore(inicio) && !fecha.isAfter(fin)

    val visitaPorId = visitas.associateBy { it.id }
    val registrosDelPeriodo = registros.filter { enPeriodo(it.fechaHora.toLocalDate()) }
    val visitasRegistradas = registrosDelPeriodo.mapNotNull { visitaPorId[it.visitaId] }
    return Reporte(
        jardinesAtendidos = visitasRegistradas.map { it.jardinId }.distinct().size,
        visitasRealizadas = registrosDelPeriodo.size,
        ingresosCentavos = pagos
            .filter { pago -> pago.fechaPago?.let { enPeriodo(it) } == true }
            .sumOf { it.montoCentavos },
        insumosConsumidos = movimientos
            .filter { it.tipo == TipoMovimiento.CONSUMO && enPeriodo(it.fechaHora.toLocalDate()) }
            .map { it.insumoId }
            .distinct()
            .size,
        jardinerosActivos = visitasRegistradas.map { it.jardineroId }.distinct().size,
        serviciosPendientes = visitas.count { it.estado == EstadoVisita.PROGRAMADA && enPeriodo(it.fecha) }
    )
}
