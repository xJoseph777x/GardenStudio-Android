package com.example.triplejardines7.modelo.mensaje

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.Instant

// Letras que caben en un mensaje.
const val MAXIMO_LETRAS_MENSAJE = 500

data class Mensaje(
    val id: String,
    val clienteId: Int,
    val vendedorId: Int,
    val texto: String,
    val fechaHora: Instant,
    val autorId: Int,
    val autorNombre: String,
    val delCliente: Boolean
)

// Error del texto a enviar
fun validarMensaje(texto: String): ErrorCampo? = when {
    texto.isBlank() -> ErrorCampo.OBLIGATORIO
    texto.trim().length > MAXIMO_LETRAS_MENSAJE -> ErrorCampo.FORMATO_INVALIDO
    else -> null
}
