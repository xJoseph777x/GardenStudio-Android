package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardinero
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Lógica v1: lista fija de jardineros mientras no existan los usuarios (fase 4, decisión del 23/10/2026).
// En la fase 4 se cambia en AppModule por los usuarios con rol Jardinero, con los mismos ids.
class InMemoryJardineroRepository : JardineroRepository {

    private val jardineros = MutableStateFlow<List<Jardinero>>(emptyList())

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // Zonas de los jardines de ejemplo de InMemoryJardinRepository (Centro, Norte y Sur).
        var siguienteId = 1L
        jardineros.value = listOf(
            Jardinero(nombre = "Carlos Ramírez", zona = "Centro"),
            Jardinero(nombre = "Ana Torres", zona = "Norte"),
            Jardinero(nombre = "Luis Méndez", zona = "Sur"),
            Jardinero(nombre = "Sofía Herrera", zona = "Centro")
        ).map { it.copy(id = siguienteId++) }.sortedBy { it.nombre.lowercase() }
    }

    override fun observarJardineros(): Flow<List<Jardinero>> = jardineros.asStateFlow()

    override suspend fun obtenerJardinero(id: Long): Result<Jardinero> {
        val jardinero = jardineros.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el jardinero $id"))
        return Result.success(jardinero)
    }
}
