package com.example.triplejardines7.modelo.comun

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// El dinero se guarda en centavos (Int) y solo se formatea al mostrarlo (regla de datos).
object Dinero {

    private val FORMATO_PESOS = Regex("^\\d+([.,]\\d{1,2})?$")

    // "150", "150.5" o "150,50" a centavos. Null si el texto no es un monto válido.
    fun leerPesos(texto: String): Int? {
        val limpio = texto.trim()
        if (!FORMATO_PESOS.matches(limpio)) return null
        return try {
            BigDecimal(limpio.replace(',', '.')).movePointRight(2).intValueExact()
        } catch (e: ArithmeticException) {
            null
        }
    }

    // 123450 a "$1,234.50" (formato de México).
    fun formatear(centavos: Int): String {
        val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
        return formato.format(BigDecimal(centavos).movePointLeft(2))
    }
}
