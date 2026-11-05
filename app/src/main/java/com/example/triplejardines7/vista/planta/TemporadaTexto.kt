package com.example.triplejardines7.vista.planta

import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.planta.Temporada

// Texto visible de cada temporada (los ViewModels no usan Context; lo resuelve la vista).
@StringRes
fun Temporada.textoRes(): Int = when (this) {
    Temporada.PRIMAVERA -> R.string.temporada_primavera
    Temporada.VERANO -> R.string.temporada_verano
    Temporada.OTONO -> R.string.temporada_otono
    Temporada.INVIERNO -> R.string.temporada_invierno
    Temporada.TODO_EL_ANIO -> R.string.temporada_todo_el_anio
}
