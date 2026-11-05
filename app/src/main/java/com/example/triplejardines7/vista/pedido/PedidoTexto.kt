package com.example.triplejardines7.vista.pedido

import androidx.annotation.AttrRes
import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.pedido.EstadoPedido

// Texto y color de cada estado (los ViewModels no usan Context; lo resuelve la vista).
@StringRes
fun EstadoPedido.textoRes(): Int = when (this) {
    EstadoPedido.PENDIENTE -> R.string.estado_pedido_pendiente
    EstadoPedido.DESPACHADO -> R.string.estado_pedido_despachado
    EstadoPedido.ENTREGADO -> R.string.estado_pedido_entregado
    EstadoPedido.CANCELADO -> R.string.estado_pedido_cancelado
}

@AttrRes
fun EstadoPedido.colorAttr(): Int = when (this) {
    EstadoPedido.CANCELADO -> com.google.android.material.R.attr.colorError
    EstadoPedido.ENTREGADO -> com.google.android.material.R.attr.colorOnSurfaceVariant
    else -> com.google.android.material.R.attr.colorPrimary
}
