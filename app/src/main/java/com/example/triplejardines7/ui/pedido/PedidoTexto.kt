package com.example.triplejardines7.ui.pedido

import androidx.annotation.AttrRes
import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.domain.EstadoPedido
import java.util.Locale

// Número visible del pedido: id 3 → "0003" (se muestra como "Pedido #0003").
fun numeroPedido(id: Long): String = String.format(Locale.ROOT, "%04d", id)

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
