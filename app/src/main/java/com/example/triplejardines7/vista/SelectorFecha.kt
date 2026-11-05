package com.example.triplejardines7.vista

import com.google.android.material.datepicker.MaterialDatePicker
import java.math.BigDecimal
import java.time.LocalDate
import java.time.Period

private const val MILISEGUNDOS_POR_DIA = 86_400_000

// El selector de Material entrega la fecha en milisegundos (UTC). Aquí se convierte a días con Int
// y se suma a 1970-01-01, para no escribir el tipo de 64 bits en el resto del código.
fun MaterialDatePicker<*>.alElegirFecha(accion: (LocalDate) -> Unit) {
    addOnPositiveButtonClickListener {
        val dias = BigDecimal(selection.toString()).divideToIntegralValue(BigDecimal(MILISEGUNDOS_POR_DIA)).toInt()
        accion(LocalDate.of(1970, 1, 1).plus(Period.ofDays(dias)))
    }
}
