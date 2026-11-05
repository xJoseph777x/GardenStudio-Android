package com.example.triplejardines7.modelo.insumo

import java.time.LocalDateTime

// Tipos de insumo fijos (decisión del 23/10/2026).
enum class TipoInsumo {
    PLANTA,
    MACETA,
    TIERRA,
    HERRAMIENTA,
    FERTILIZANTE,
    OTRO
}

// Unidad de cada insumo; las cantidades son enteras (decisión del 23/10/2026).
enum class UnidadInsumo {
    PIEZA,
    KG,
    LITRO,
    BULTO
}

// Insumo del inventario (módulo 6). Un insumo de tipo planta se liga a una planta del catálogo.
data class Insumo(
    val id: Int = 0,
    val nombre: String,
    val tipo: TipoInsumo,
    val unidad: UnidadInsumo,
    val existencia: Int = 0,
    val minimo: Int = 0,
    val plantaId: Int? = null
) {
    // Alerta cuando la existencia baja del nivel mínimo.
    val stockBajo: Boolean get() = existencia < minimo
}

// Entrada (compra), consumo (registro de visitas, módulo 8), ajuste (merma o corrección)
// o venta (pedido despachado, módulo 9).
enum class TipoMovimiento {
    ENTRADA,
    CONSUMO,
    AJUSTE,
    VENTA
}

// Movimiento del historial de inventario. La cantidad lleva signo: positiva suma, negativa resta.
// usuarioId es quien lo hizo (vacío en los de ejemplo). visitaId solo en los consumos; pedidoId solo en las ventas.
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

// Disponibilidad de una planta del catálogo según su existencia en el inventario.
enum class Disponibilidad {
    DISPONIBLE,
    AGOTADA;

    companion object {
        fun de(existencia: Int): Disponibilidad = if (existencia > 0) DISPONIBLE else AGOTADA
    }
}
