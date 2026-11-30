package com.example.triplejardines7.vistamodelo.pedido

import java.util.Locale

// Número visible del pedido
fun numeroPedido(id: Int): String = String.format(Locale.ROOT, "%04d", id)
