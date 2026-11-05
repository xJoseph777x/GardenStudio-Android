package com.example.triplejardines7.vista.reporte

import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.reporte.PeriodoReporte

// Texto visible de los periodos del reporte (los ViewModels no usan Context).
@StringRes
fun PeriodoReporte.textoRes(): Int = when (this) {
    PeriodoReporte.HOY -> R.string.periodo_hoy
    PeriodoReporte.SEMANA -> R.string.periodo_semana
    PeriodoReporte.MES -> R.string.periodo_mes
    PeriodoReporte.ANIO -> R.string.periodo_anio
}
