package com.example.triplejardines7.modelo.contrato

import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.visita.Visita
import com.example.triplejardines7.modelo.visita.yaPaso
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Period

// Estado del contrato por fechas (decisión del 23/10/2026). Se calcula: no se guarda.
enum class EstadoContrato {
    VIGENTE,
    POR_VENCER,
    VENCIDO
}

// "Por vencer": faltan estos días o menos para el fin.
const val DIAS_POR_VENCER = 30

// Un lote de Firestore acepta hasta 500 escrituras: el contrato, sus mensualidades y sus visitas.
const val MAXIMO_ESCRITURAS_LOTE = 500

// Contrato de servicio mensual de un cliente para uno de sus jardines (módulo 10).
data class Contrato(
    val id: Int = 0,
    val clienteId: Int,
    val jardinId: Int,
    val tipoServicio: TipoServicio,
    val visitasPorMes: Int,
    val fechaInicio: LocalDate,
    val fechaFin: LocalDate,
    val mensualidadCentavos: Int
) {
    // Un contrato que empieza en el futuro cuenta como vigente.
    fun estado(hoy: LocalDate): EstadoContrato = when {
        fechaFin.isBefore(hoy) -> EstadoContrato.VENCIDO
        !fechaFin.isAfter(hoy.plus(Period.ofDays(DIAS_POR_VENCER))) -> EstadoContrato.POR_VENCER
        else -> EstadoContrato.VIGENTE
    }

    // Fechas límite de las mensualidades: el mismo día del mes que el inicio, mientras no pase el fin.
    // Se suman meses desde el inicio (no uno tras otro) para que un 31 no se quede en 28 para siempre.
    fun fechasMensualidad(): List<LocalDate> =
        generateSequence(0) { it + 1 }
            .map { fechaInicio.plus(Period.ofMonths(it)) }
            .takeWhile { !it.isAfter(fechaFin) }
            .toList()

    // Fechas de las visitas (tarea 96): en cada mes del contrato, las visitas se reparten a lo largo
    // del mes desde el día en que empieza ese mes, sin pasar del fin. Como máximo una por día.
    fun fechasVisitas(): List<LocalDate> {
        val fechas = mutableListOf<LocalDate>()
        for (inicioDelMes in fechasMensualidad()) {
            val dias = inicioDelMes.lengthOfMonth()
            for (numero in 0 until visitasPorMes) {
                val fecha = inicioDelMes.plus(Period.ofDays(numero * dias / visitasPorMes))
                if (!fecha.isAfter(fechaFin)) fechas += fecha
            }
        }
        return fechas.distinct()
    }

    // Visitas que se programan al crear el contrato: las que todavía no pasaron.
    fun visitas(jardineroId: Int, hora: LocalTime, ahora: LocalDateTime): List<Visita> =
        fechasVisitas()
            .filter { !yaPaso(it, hora, ahora) }
            .map { Visita(jardinId = jardinId, jardineroId = jardineroId, fecha = it, hora = hora) }

    // Cargos de mensualidad del contrato (decisión del 23/10/2026: se generan al crearlo).
    fun mensualidades(): List<Pago> = fechasMensualidad().map {
        Pago(
            clienteId = clienteId,
            tipo = TipoPago.MENSUALIDAD,
            montoCentavos = mensualidadCentavos,
            fechaLimite = it,
            contratoId = id
        )
    }
}

// El contrato, sus mensualidades y sus visitas no caben en un solo lote de Firestore.
class DemasiadasVisitasException : IllegalArgumentException("Son demasiadas visitas para un solo lote")
