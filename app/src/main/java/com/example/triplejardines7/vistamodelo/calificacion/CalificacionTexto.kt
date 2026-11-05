package com.example.triplejardines7.vistamodelo.calificacion

import java.math.BigDecimal
import java.math.RoundingMode

// Promedio de estrellas para mostrar, con un decimal: 450 centésimas se ven "4.5" (sin Context: lo usan los ViewModels).
fun formatearPromedio(promedioCentesimas: Int): String =
    BigDecimal(promedioCentesimas).movePointLeft(2).setScale(1, RoundingMode.HALF_UP).toPlainString()
