package com.example.triplejardines7.modelo.insumo

import java.time.LocalDateTime

// Tipos de insumo fijos.
enum class TipoInsumo {
    PLANTA,
    MACETA,
    TIERRA,
    HERRAMIENTA,
    FERTILIZANTE,
    OTRO
}

// Unidad de cada insumo
enum class UnidadInsumo {
    PIEZA,
    KG,
    LITRO,
    BULTO
}

// Insumo del inventario.
data class Insumo(
    val id: Int = 0,
    val nombre: String,
    val tipo: TipoInsumo,
    val unidad: UnidadInsumo,
    val existencia: Int = 0,
    val minimo: Int = 0,
    val plantaId: Int? = null
) {
    val stockBajo: Boolean get() = existencia < minimo
}

enum class TipoMovimiento {
    ENTRADA,
    CONSUMO,
    AJUSTE,
    VENTA
}

// Movimiento del historial de inventario.
data class MovimientoInsumo(
    val id: Int = 0,
    val insumoId: Int,
    val tipo: TipoMovimiento,
    val cantidad: Int,
    val fechaHora: LocalDateTime,
    val usuarioId: Int? = null,
    val visitaId: Int? = null,
    val pedidoId: Int? = null
)

enum class Disponibilidad {
    DISPONIBLE,
    AGOTADA;

    companion object {
        fun de(existencia: Int): Disponibilidad = if (existencia > 0) DISPONIBLE else AGOTADA
    }
}
