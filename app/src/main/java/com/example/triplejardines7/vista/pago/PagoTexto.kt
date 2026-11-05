package com.example.triplejardines7.vista.pago

import android.content.Context
import androidx.annotation.AttrRes
import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.pago.EstadoPago
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.vistamodelo.pedido.numeroPedido
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import java.time.format.DateTimeFormatter
import java.util.Locale

// Textos y colores de los cargos (los ViewModels no usan Context; los resuelve la vista).
@StringRes
fun TipoPago.textoRes(): Int = when (this) {
    TipoPago.MENSUALIDAD -> R.string.tipo_pago_mensualidad
    TipoPago.SERVICIO_ADICIONAL -> R.string.tipo_pago_servicio_adicional
    TipoPago.COMPRA_PLANTAS -> R.string.tipo_pago_compra_plantas
}

@StringRes
fun EstadoPago.textoRes(): Int = when (this) {
    EstadoPago.PENDIENTE -> R.string.estado_pago_pendiente
    EstadoPago.VENCIDO -> R.string.estado_pago_vencido
    EstadoPago.PAGADO -> R.string.estado_pago_pagado
}

@AttrRes
fun EstadoPago.colorAttr(): Int = when (this) {
    EstadoPago.PAGADO -> com.google.android.material.R.attr.colorPrimary
    EstadoPago.VENCIDO -> com.google.android.material.R.attr.colorError
    EstadoPago.PENDIENTE -> com.google.android.material.R.attr.colorOnSurfaceVariant
}

private val FORMATO_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-MX"))

// "Mensualidad octubre 2026", "Pedido #0002" o el concepto escrito del servicio adicional.
fun Context.conceptoPago(pago: Pago): String = when (pago.tipo) {
    TipoPago.MENSUALIDAD -> getString(R.string.pago_concepto_mensualidad, pago.fechaLimite.format(FORMATO_MES))
    TipoPago.COMPRA_PLANTAS -> pago.pedidoId
        ?.let { getString(R.string.pedido_numero, numeroPedido(it)) }
        ?: getString(R.string.tipo_pago_compra_plantas)
    TipoPago.SERVICIO_ADICIONAL -> pago.concepto ?: getString(R.string.tipo_pago_servicio_adicional)
}

// "Pagado el …" si ya se pagó; si no, "Vence el …".
fun Context.fechaPago(pago: Pago): String = pago.fechaPago
    ?.let { getString(R.string.pago_fecha_pago, formatearFecha(it)) }
    ?: getString(R.string.pago_fecha_limite, formatearFecha(pago.fechaLimite))
