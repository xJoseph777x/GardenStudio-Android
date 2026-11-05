package com.example.triplejardines7.vistamodelo.visita

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// Fecha y hora de las visitas para mostrar (sin Context: las usan los ViewModels y los ViewHolders).
// Los puntos de las abreviaturas se quitan para que quede como en la maqueta: "Lun 20 oct · 09:00".
private val LOCALE_MX: Locale = Locale.forLanguageTag("es-MX")
private val FORMATO_DIA: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM", LOCALE_MX)
private val FORMATO_FECHA: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM yyyy", LOCALE_MX)
private val FORMATO_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", LOCALE_MX)

fun formatearFechaHora(fecha: LocalDate, hora: LocalTime): String =
    "${fecha.format(FORMATO_DIA).limpiar()} · ${formatearHora(hora)}"

fun formatearFecha(fecha: LocalDate): String = fecha.format(FORMATO_FECHA).limpiar()

fun formatearHora(hora: LocalTime): String = hora.format(FORMATO_HORA)

private fun String.limpiar(): String =
    replace(".", "").replaceFirstChar { it.titlecase(LOCALE_MX) }
