package com.example.triplejardines7.modelo.mensaje

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.LocalDateTime

// Letras que caben en un mensaje.
const val MAXIMO_LETRAS_MENSAJE = 500

// Mensaje de la conversación de un cliente con Garden Studio (tarea 97). El Cliente pide ahí visitas,
// plantas o avisa que pagó; el personal le contesta. El id es el nombre que le puso Firestore.
// El nombre del autor se guarda aquí porque el Cliente no puede leer los usuarios del personal.
data class Mensaje(
    val id: String,
    val clienteId: Int,
    val texto: String,
    val fechaHora: LocalDateTime,
    val autorId: Int,
    val autorNombre: String,
    val delCliente: Boolean
)

// Error del texto a enviar; null si se puede enviar.
fun validarMensaje(texto: String): ErrorCampo? = when {
    texto.isBlank() -> ErrorCampo.OBLIGATORIO
    texto.trim().length > MAXIMO_LETRAS_MENSAJE -> ErrorCampo.FORMATO_INVALIDO
    else -> null
}
