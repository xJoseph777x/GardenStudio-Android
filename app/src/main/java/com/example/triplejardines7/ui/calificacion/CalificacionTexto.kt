package com.example.triplejardines7.ui.calificacion

import java.util.Locale

// Promedio de estrellas para mostrar, con un decimal: "4.5" (sin Context: lo usan los ViewModels).
fun formatearPromedio(promedio: Double): String = String.format(Locale.forLanguageTag("es-MX"), "%.1f", promedio)
