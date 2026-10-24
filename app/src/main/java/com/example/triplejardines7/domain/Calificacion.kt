package com.example.triplejardines7.domain

import java.time.LocalDateTime

// Calificación de una visita realizada (módulo 11): de 1 a 5 estrellas y comentario opcional.
// Una por visita y no se edita (decisión del 23/10/2026). Guarda el jardinero de la visita y el
// usuario que la capturó (fase 4; null en la de ejemplo).
data class Calificacion(
    val id: Long = 0,
    val visitaId: Long,
    val jardineroId: Long,
    val estrellas: Int,
    val comentario: String? = null,
    val fechaHora: LocalDateTime,
    val usuarioId: Long? = null
)

const val ESTRELLAS_MINIMO = 1
const val ESTRELLAS_MAXIMO = 5

// Promedio y cantidad de calificaciones de un jardinero; promedio null si no tiene ninguna.
data class ResumenJardinero(
    val jardinero: Jardinero,
    val cantidad: Int,
    val promedio: Double?
)

fun List<Calificacion>.promedio(): Double? = if (isEmpty()) null else map { it.estrellas }.average()

// Ranking (decisión del 23/10/2026): mayor promedio primero; si empatan, el de más calificaciones
// y luego por nombre. Los jardineros sin calificaciones van al final.
fun rankingJardineros(jardineros: List<Jardinero>, calificaciones: List<Calificacion>): List<ResumenJardinero> {
    val porJardinero = calificaciones.groupBy { it.jardineroId }
    return jardineros
        .map { jardinero ->
            val suyas = porJardinero[jardinero.id].orEmpty()
            ResumenJardinero(jardinero, suyas.size, suyas.promedio())
        }
        .sortedWith(
            compareBy<ResumenJardinero> { it.promedio == null }
                .thenByDescending { it.promedio ?: 0.0 }
                .thenByDescending { it.cantidad }
                .thenBy { it.jardinero.nombre.lowercase() }
        )
}

// La visita ya tiene su calificación.
class VisitaYaCalificadaException(visitaId: Long) :
    IllegalStateException("La visita $visitaId ya fue calificada")
