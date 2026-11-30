package com.example.triplejardines7.modelo.portafolio

import com.example.triplejardines7.modelo.registro.RegistroVisita
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.visita.Visita
import java.time.LocalDate

// Trabajo del portafolio
data class TrabajoPortafolio(
    val registroId: Int,
    val visitaId: Int,
    val jardinId: Int,
    val tipoServicio: TipoServicio,
    val fecha: LocalDate,
    val fotoAntes: String?,
    val fotoDespues: String?,
    val destacado: Boolean
)

fun RegistroVisita.tieneFotos(): Boolean = fotoAntes != null || fotoDespues != null

// Destacados primero y luego del más reciente al más antiguo.
fun armarPortafolio(
    registros: List<RegistroVisita>,
    visitas: List<Visita>,
    destacados: Set<Int>
): List<TrabajoPortafolio> {
    val visitaPorId = visitas.associateBy { it.id }
    return registros
        .filter { it.tieneFotos() }
        .sortedByDescending { it.fechaHora }
        .mapNotNull { registro ->
            val visita = visitaPorId[registro.visitaId] ?: return@mapNotNull null
            TrabajoPortafolio(
                registroId = registro.id,
                visitaId = visita.id,
                jardinId = visita.jardinId,
                tipoServicio = registro.tipoServicio,
                fecha = registro.fechaHora.toLocalDate(),
                fotoAntes = registro.fotoAntes,
                fotoDespues = registro.fotoDespues,
                destacado = registro.id in destacados
            )
        }
        .sortedBy { !it.destacado }
}
