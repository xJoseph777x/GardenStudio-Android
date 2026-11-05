package com.example.triplejardines7.modelo.planta

import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.comun.ErrorCampo

enum class CampoPlanta {
    NOMBRE,
    PRECIO
}

// Datos del alta de planta tal como se escriben en el formulario.
// Obligatorios: nombre y precio (mayor que 0). La guía de cuidado y la foto son opcionales.
data class DatosPlanta(
    val nombre: String,
    val precio: String,
    val temporada: Temporada,
    val cuidados: String,
    val riego: String,
    val poda: String,
    val fertilizacion: String,
    val fotoUri: String?
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(): Map<CampoPlanta, ErrorCampo> {
        val errores = mutableMapOf<CampoPlanta, ErrorCampo>()

        if (nombre.isBlank()) errores[CampoPlanta.NOMBRE] = ErrorCampo.OBLIGATORIO

        if (precio.isBlank()) {
            errores[CampoPlanta.PRECIO] = ErrorCampo.OBLIGATORIO
        } else {
            val centavos = Dinero.leerPesos(precio)
            if (centavos == null || centavos <= 0) {
                errores[CampoPlanta.PRECIO] = ErrorCampo.FORMATO_INVALIDO
            }
        }

        return errores
    }

    // Llamar solo con datos válidos (validar() vacío).
    fun aPlanta(): Planta = Planta(
        nombre = nombre.trim(),
        precioCentavos = Dinero.leerPesos(precio) ?: 0,
        temporada = temporada,
        cuidados = cuidados.trim().ifEmpty { null },
        riego = riego.trim().ifEmpty { null },
        poda = poda.trim().ifEmpty { null },
        fertilizacion = fertilizacion.trim().ifEmpty { null },
        fotoUri = fotoUri
    )
}
