package com.example.triplejardines7.vista.insumo

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.insumo.TipoInsumo
import com.example.triplejardines7.modelo.insumo.TipoMovimiento
import com.example.triplejardines7.modelo.insumo.UnidadInsumo
import kotlin.math.abs

// Textos visibles del inventario (los ViewModels no usan Context; los resuelve la vista).
@StringRes
fun TipoInsumo.textoRes(): Int = when (this) {
    TipoInsumo.PLANTA -> R.string.tipo_insumo_planta
    TipoInsumo.MACETA -> R.string.tipo_insumo_maceta
    TipoInsumo.TIERRA -> R.string.tipo_insumo_tierra
    TipoInsumo.HERRAMIENTA -> R.string.tipo_insumo_herramienta
    TipoInsumo.FERTILIZANTE -> R.string.tipo_insumo_fertilizante
    TipoInsumo.OTRO -> R.string.tipo_insumo_otro
}

@StringRes
fun UnidadInsumo.textoRes(): Int = when (this) {
    UnidadInsumo.PIEZA -> R.string.unidad_pieza
    UnidadInsumo.KG -> R.string.unidad_kg
    UnidadInsumo.LITRO -> R.string.unidad_litro
    UnidadInsumo.BULTO -> R.string.unidad_bulto
}

@StringRes
fun TipoMovimiento.textoRes(): Int = when (this) {
    TipoMovimiento.ENTRADA -> R.string.movimiento_entrada
    TipoMovimiento.CONSUMO -> R.string.movimiento_consumo
    TipoMovimiento.AJUSTE -> R.string.movimiento_ajuste
    TipoMovimiento.VENTA -> R.string.movimiento_venta
}

@PluralsRes
private fun UnidadInsumo.cantidadRes(): Int = when (this) {
    UnidadInsumo.PIEZA -> R.plurals.cantidad_pieza
    UnidadInsumo.KG -> R.plurals.cantidad_kg
    UnidadInsumo.LITRO -> R.plurals.cantidad_litro
    UnidadInsumo.BULTO -> R.plurals.cantidad_bulto
}

// "12 piezas", "1 bulto"; con signo para el historial: "+5 kg", "-2 piezas".
fun Resources.cantidadConUnidad(unidad: UnidadInsumo, cantidad: Int, conSigno: Boolean = false): String {
    val numero = if (conSigno && cantidad > 0) "+$cantidad" else cantidad.toString()
    return getQuantityString(unidad.cantidadRes(), abs(cantidad), numero)
}
