package com.example.triplejardines7.vistamodelo.pedido

import java.util.Locale

// Número visible del pedido: id 3 → "0003" (se muestra como "Pedido #0003").
fun numeroPedido(id: Int): String = String.format(Locale.ROOT, "%04d", id)
