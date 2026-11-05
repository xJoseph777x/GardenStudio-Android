package com.example.triplejardines7.vista.registro

import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.registro.Actividad
import com.example.triplejardines7.modelo.registro.TipoServicio

// Texto visible de los tipos de servicio y de su checklist (los ViewModels no usan Context).
@StringRes
fun TipoServicio.textoRes(): Int = when (this) {
    TipoServicio.PODA -> R.string.tipo_servicio_poda
    TipoServicio.RIEGO -> R.string.tipo_servicio_riego
    TipoServicio.FERTILIZACION -> R.string.tipo_servicio_fertilizacion
    TipoServicio.MANTENIMIENTO_GENERAL -> R.string.tipo_servicio_mantenimiento_general
    TipoServicio.PLANTACION -> R.string.tipo_servicio_plantacion
}

@StringRes
fun Actividad.textoRes(): Int = when (this) {
    Actividad.PODA_ARBUSTOS -> R.string.actividad_poda_arbustos
    Actividad.PODA_ARBOLES -> R.string.actividad_poda_arboles
    Actividad.RETIRO_RAMAS -> R.string.actividad_retiro_ramas
    Actividad.LIMPIEZA_PODA -> R.string.actividad_limpieza_poda
    Actividad.RIEGO_AREAS_VERDES -> R.string.actividad_riego_areas_verdes
    Actividad.REVISION_ASPERSORES -> R.string.actividad_revision_aspersores
    Actividad.REVISION_FUGAS -> R.string.actividad_revision_fugas
    Actividad.FERTILIZACION_PASTO -> R.string.actividad_fertilizacion_pasto
    Actividad.FERTILIZACION_PLANTAS -> R.string.actividad_fertilizacion_plantas
    Actividad.ABONO_JARDINERAS -> R.string.actividad_abono_jardineras
    Actividad.CORTE_PASTO -> R.string.actividad_corte_pasto
    Actividad.DESHIERBE -> R.string.actividad_deshierbe
    Actividad.BARRIDO_HOJAS -> R.string.actividad_barrido_hojas
    Actividad.LIMPIEZA_GENERAL -> R.string.actividad_limpieza_general
    Actividad.PREPARACION_SUELO -> R.string.actividad_preparacion_suelo
    Actividad.PLANTACION_ESPECIES -> R.string.actividad_plantacion_especies
    Actividad.RIEGO_INICIAL -> R.string.actividad_riego_inicial
}
