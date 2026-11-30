package com.example.triplejardines7.modelo.aviso

enum class TipoAviso {
    VISITA_NUEVA,
    CARGO_NUEVO,
    POR_CALIFICAR,
    MENSAJE_NUEVO
}

data class Aviso(
    val clave: String,
    val tipo: TipoAviso,
    val nombre: String,
    val detalle: String
)

data class AvisosDelUsuario(
    val usuarioId: Int,
    val avisos: List<Aviso>
)
