package com.example.triplejardines7.vista.planta

import androidx.annotation.AttrRes
import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.insumo.Disponibilidad

// Texto y color de la disponibilidad de una planta (los ViewModels no usan Context; lo resuelve la vista).
@StringRes
fun Disponibilidad.textoRes(): Int = when (this) {
    Disponibilidad.DISPONIBLE -> R.string.planta_disponible
    Disponibilidad.AGOTADA -> R.string.planta_agotada
}

// Color del tema: primario si hay existencia; de error si está agotada.
@AttrRes
fun Disponibilidad.colorAttr(): Int = when (this) {
    Disponibilidad.DISPONIBLE -> com.google.android.material.R.attr.colorPrimary
    Disponibilidad.AGOTADA -> com.google.android.material.R.attr.colorError
}
