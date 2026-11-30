package com.example.triplejardines7.modelo.comun

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// El dinero se guarda en centavos y solo se formatea al mostrarlo.
object Dinero {

    private val FORMATO_PESOS = Regex("^\\d+([.,]\\d{1,2})?$")

    fun leerPesos(texto: String): Int? {
        val limpio = texto.trim()
        if (!FORMATO_PESOS.matches(limpio)) return null
        return try {
            BigDecimal(limpio.replace(',', '.')).movePointRight(2).intValueExact()
        } catch (e: ArithmeticException) {
            null
        }
    }

    fun formatear(centavos: Int): String {
        val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
        return formato.format(BigDecimal(centavos).movePointLeft(2))
    }
}
