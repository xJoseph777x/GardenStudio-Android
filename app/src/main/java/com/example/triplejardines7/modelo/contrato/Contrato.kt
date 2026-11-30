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

// Estado del contrato por fechas.
enum class EstadoContrato {
    VIGENTE,
    POR_VENCER,
    VENCIDO
}

// "Por vencer"
const val DIAS_POR_VENCER = 30

// Un lote de Firestore acepta hasta 500 escrituras
const val MAXIMO_ESCRITURAS_LOTE = 500

// Contrato de servicio mensual de un cliente para uno de sus jardines.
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
    fun estado(hoy: LocalDate): EstadoContrato = when {
        fechaFin.isBefore(hoy) -> EstadoContrato.VENCIDO
        !fechaFin.isAfter(hoy.plus(Period.ofDays(DIAS_POR_VENCER))) -> EstadoContrato.POR_VENCER
        else -> EstadoContrato.VIGENTE
    }

    fun fechasMensualidad(): List<LocalDate> =
        generateSequence(0) { it + 1 }
            .map { fechaInicio.plus(Period.ofMonths(it)) }
            .takeWhile { !it.isAfter(fechaFin) }
            .toList()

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

    fun visitas(jardineroId: Int, hora: LocalTime, ahora: LocalDateTime): List<Visita> =
        fechasVisitas()
            .filter { !yaPaso(it, hora, ahora) }
            .map { Visita(jardinId = jardinId, jardineroId = jardineroId, fecha = it, hora = hora) }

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

class DemasiadasVisitasException : IllegalArgumentException("Son demasiadas visitas para un solo lote")
