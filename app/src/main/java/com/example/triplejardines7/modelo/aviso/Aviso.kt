package com.example.triplejardines7.modelo.aviso

// Qué se avisa (tarea 98).
enum class TipoAviso {
    VISITA_NUEVA,
    CARGO_NUEVO,
    POR_CALIFICAR,
    MENSAJE_NUEVO
}

// Un aviso para el usuario con sesión. Sale de los datos que la app ya escucha: no se guarda en
// Firestore. La clave no se repite, para no avisar dos veces lo mismo. nombre y detalle son los dos
// datos que lleva el texto (por ejemplo, el jardín y la fecha); la vista arma el texto.
data class Aviso(
    val clave: String,
    val tipo: TipoAviso,
    val nombre: String,
    val detalle: String
)

// Los avisos del usuario con sesión; el id separa lo ya avisado de cada usuario en el teléfono.
data class AvisosDelUsuario(
    val usuarioId: Int,
    val avisos: List<Aviso>
)
