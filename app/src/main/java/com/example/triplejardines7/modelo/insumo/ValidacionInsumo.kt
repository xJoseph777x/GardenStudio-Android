package com.example.triplejardines7.modelo.insumo

import com.example.triplejardines7.modelo.comun.ErrorCampo

enum class CampoInsumo {
    NOMBRE,
    TIPO,
    UNIDAD,
    PLANTA,
    EXISTENCIA,
    MINIMO
}

// Cantidades enteras sin signo, de hasta 6 dígitos.
private val FORMATO_CANTIDAD = Regex("^\\d{1,6}$")

// Texto a cantidad entera, o null si no es válida (también si está vacío).
fun leerCantidad(texto: String): Int? {
    val limpio = texto.trim()
    if (!FORMATO_CANTIDAD.matches(limpio)) return null
    return limpio.toInt()
}

// Datos del alta de insumo tal como se escriben en el formulario.
// Obligatorios: nombre, tipo y unidad; la planta, si el tipo es planta.
// Existencia inicial y nivel mínimo vacíos cuentan como 0.
data class DatosInsumo(
    val nombre: String,
    val tipo: TipoInsumo?,
    val unidad: UnidadInsumo?,
    val plantaId: Int?,
    val existencia: String,
    val minimo: String
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(): Map<CampoInsumo, ErrorCampo> {
        val errores = mutableMapOf<CampoInsumo, ErrorCampo>()

        if (nombre.isBlank()) errores[CampoInsumo.NOMBRE] = ErrorCampo.OBLIGATORIO
        if (tipo == null) errores[CampoInsumo.TIPO] = ErrorCampo.OBLIGATORIO
        if (unidad == null) errores[CampoInsumo.UNIDAD] = ErrorCampo.OBLIGATORIO
        if (tipo == TipoInsumo.PLANTA && plantaId == null) {
            errores[CampoInsumo.PLANTA] = ErrorCampo.OBLIGATORIO
        }
        if (existencia.isNotBlank() && leerCantidad(existencia) == null) {
            errores[CampoInsumo.EXISTENCIA] = ErrorCampo.FORMATO_INVALIDO
        }
        if (minimo.isNotBlank() && leerCantidad(minimo) == null) {
            errores[CampoInsumo.MINIMO] = ErrorCampo.FORMATO_INVALIDO
        }

        return errores
    }

    // Llamar solo con datos válidos (validar() vacío).
    fun aInsumo(): Insumo = Insumo(
        nombre = nombre.trim(),
        tipo = tipo ?: TipoInsumo.OTRO,
        unidad = unidad ?: UnidadInsumo.PIEZA,
        existencia = leerCantidad(existencia) ?: 0,
        minimo = leerCantidad(minimo) ?: 0,
        plantaId = if (tipo == TipoInsumo.PLANTA) plantaId else null
    )
}

// Movimiento escrito en la ventana del inventario.
// Entrada: cantidad que entra, mayor que 0.
// Ajuste: existencia contada (0 o más), distinta de la actual; el movimiento guarda la diferencia.
data class DatosMovimiento(
    val tipo: TipoMovimiento,
    val cantidad: String,
    val existenciaActual: Int
) {

    // Error del campo cantidad, o null si es válido.
    fun validar(): ErrorCampo? {
        if (cantidad.isBlank()) return ErrorCampo.OBLIGATORIO
        val valor = leerCantidad(cantidad) ?: return ErrorCampo.FORMATO_INVALIDO
        val valido = when (tipo) {
            TipoMovimiento.AJUSTE -> valor != existenciaActual
            else -> valor > 0
        }
        return if (valido) null else ErrorCampo.FORMATO_INVALIDO
    }
}
