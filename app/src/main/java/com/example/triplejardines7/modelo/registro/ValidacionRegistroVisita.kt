package com.example.triplejardines7.modelo.registro

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.LocalDateTime

enum class CampoRegistro {
    TIPO_SERVICIO,
    ACTIVIDADES
}

// Datos del registro de visita tal como se llenan en la pantalla.
data class DatosRegistro(
    val visitaId: Int,
    val tipoServicio: TipoServicio?,
    val actividades: Set<Actividad>,
    val observaciones: String,
    val insumos: List<InsumoUtilizado>
) {

    fun validar(): Map<CampoRegistro, ErrorCampo> {
        val errores = mutableMapOf<CampoRegistro, ErrorCampo>()
        if (tipoServicio == null) {
            errores[CampoRegistro.TIPO_SERVICIO] = ErrorCampo.OBLIGATORIO
        } else if (actividades.none { it.tipo == tipoServicio }) {
            errores[CampoRegistro.ACTIVIDADES] = ErrorCampo.OBLIGATORIO
        }
        return errores
    }

    fun aRegistro(fechaHora: LocalDateTime): RegistroVisita {
        val tipo = tipoServicio ?: TipoServicio.MANTENIMIENTO_GENERAL
        return RegistroVisita(
            visitaId = visitaId,
            tipoServicio = tipo,
            actividades = actividades.filter { it.tipo == tipo }.toSet(),
            observaciones = observaciones.trim().ifEmpty { null },
            fechaHora = fechaHora,
            insumos = insumos.unidos()
        )
    }
}

// Junta las cantidades del mismo insumo y quita las que no son mayores que 0.
fun List<InsumoUtilizado>.unidos(): List<InsumoUtilizado> =
    groupBy { it.insumoId }
        .map { (insumoId, usos) -> InsumoUtilizado(insumoId, usos.sumOf { it.cantidad }) }
        .filter { it.cantidad > 0 }
