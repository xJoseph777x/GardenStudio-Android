package com.example.triplejardines7.modelo.registro

import java.time.LocalDateTime

// Tipos de servicio fijos.
enum class TipoServicio {
    PODA,
    RIEGO,
    FERTILIZACION,
    MANTENIMIENTO_GENERAL,
    PLANTACION
}

// Checklist fijo de cada tipo de servicio.
enum class Actividad(val tipo: TipoServicio) {
    PODA_ARBUSTOS(TipoServicio.PODA),
    PODA_ARBOLES(TipoServicio.PODA),
    RETIRO_RAMAS(TipoServicio.PODA),
    LIMPIEZA_PODA(TipoServicio.PODA),
    RIEGO_AREAS_VERDES(TipoServicio.RIEGO),
    REVISION_ASPERSORES(TipoServicio.RIEGO),
    REVISION_FUGAS(TipoServicio.RIEGO),
    FERTILIZACION_PASTO(TipoServicio.FERTILIZACION),
    FERTILIZACION_PLANTAS(TipoServicio.FERTILIZACION),
    ABONO_JARDINERAS(TipoServicio.FERTILIZACION),
    CORTE_PASTO(TipoServicio.MANTENIMIENTO_GENERAL),
    DESHIERBE(TipoServicio.MANTENIMIENTO_GENERAL),
    BARRIDO_HOJAS(TipoServicio.MANTENIMIENTO_GENERAL),
    LIMPIEZA_GENERAL(TipoServicio.MANTENIMIENTO_GENERAL),
    PREPARACION_SUELO(TipoServicio.PLANTACION),
    PLANTACION_ESPECIES(TipoServicio.PLANTACION),
    RIEGO_INICIAL(TipoServicio.PLANTACION)
}

fun TipoServicio.actividades(): List<Actividad> = Actividad.entries.filter { it.tipo == this }

// Insumo usado en una visita.
data class InsumoUtilizado(
    val insumoId: Int,
    val cantidad: Int
)

// Registro de una visita realizada.
data class RegistroVisita(
    val id: Int = 0,
    val visitaId: Int,
    val tipoServicio: TipoServicio,
    val actividades: Set<Actividad>,
    val observaciones: String? = null,
    val fotoAntes: String? = null,
    val fotoDespues: String? = null,
    val fechaHora: LocalDateTime,
    val insumos: List<InsumoUtilizado> = emptyList()
)

// Un insumo no tiene existencia suficiente para el consumo pedido.
class ExistenciaInsuficienteException(val insumoId: Int) :
    IllegalStateException("No hay existencia suficiente del insumo $insumoId")
