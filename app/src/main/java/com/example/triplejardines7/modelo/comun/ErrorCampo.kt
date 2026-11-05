package com.example.triplejardines7.modelo.comun

// Errores de validación de los formularios (alta de cliente, alta de jardín...).
// El Fragment traduce cada uno a su texto según el campo.
enum class ErrorCampo {
    OBLIGATORIO,
    FORMATO_INVALIDO,
    FECHA_FUTURA
}
