package com.example.triplejardines7.vistamodelo.calificacion

import java.math.BigDecimal
import java.math.RoundingMode

// Promedio de estrellas para mostrar, con un decimal
fun formatearPromedio(promedioCentesimas: Int): String =
    BigDecimal(promedioCentesimas).movePointLeft(2).setScale(1, RoundingMode.HALF_UP).toPlainString()
