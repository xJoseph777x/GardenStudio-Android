package com.example.triplejardines7.modelo.portafolio

import com.example.triplejardines7.modelo.registro.RegistroVisita
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.visita.Visita
import java.time.LocalDate

// Trabajo del portafolio (módulo 12): un registro de visita con al menos una foto (decisión del
// 23/10/2026). El destacado es dato del portafolio, no del registro.
data class TrabajoPortafolio(
    val registroId: Int,
    val visitaId: Int,
    val jardinId: Int,
    val tipoServicio: TipoServicio,
    val fecha: LocalDate,
    val fotoAntesUri: String?,
    val fotoDespuesUri: String?,
    val destacado: Boolean
)

fun RegistroVisita.tieneFotos(): Boolean = fotoAntesUri != null || fotoDespuesUri != null

// Destacados primero y luego del más reciente al más antiguo. Se quedan fuera los registros
// sin fotos y los que no tienen su visita (no se sabría de qué jardín son).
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
                fotoAntesUri = registro.fotoAntesUri,
                fotoDespuesUri = registro.fotoDespuesUri,
                destacado = registro.id in destacados
            )
        }
        // sortedBy es estable: dentro de cada grupo se conserva el orden por fecha.
        .sortedBy { !it.destacado }
}
