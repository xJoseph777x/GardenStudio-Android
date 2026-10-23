package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Planta
import com.example.triplejardines7.domain.Temporada
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Lógica v1: el catálogo vive en memoria mientras la app está abierta (tarea 46).
class InMemoryPlantaRepository : PlantaRepository {

    private val mutex = Mutex()
    private val plantas = MutableStateFlow<List<Planta>>(emptyList())

    private var siguientePlantaId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        plantas.value = listOf(
            Planta(
                nombre = "Bugambilia",
                precioCentavos = 18000,
                temporada = Temporada.PRIMAVERA,
                cuidados = "Sol directo; suelo con buen drenaje",
                riego = "Dos veces por semana; menos en invierno",
                poda = "Después de cada floración",
                fertilizacion = "Fertilizante rico en potasio cada mes"
            ),
            Planta(
                nombre = "Lavanda",
                precioCentavos = 9550,
                temporada = Temporada.VERANO,
                cuidados = "Sol directo y poca humedad",
                riego = "Una vez por semana"
            ),
            Planta(
                nombre = "Crisantemo",
                precioCentavos = 7500,
                temporada = Temporada.OTONO,
                riego = "Mantener el sustrato húmedo, sin encharcar"
            ),
            Planta(
                nombre = "Helecho",
                precioCentavos = 12000,
                temporada = Temporada.TODO_EL_ANIO,
                cuidados = "Sombra o luz indirecta",
                riego = "Tres veces por semana"
            )
        ).map { it.copy(id = siguientePlantaId++) }.ordenadas()
    }

    override fun observarPlantas(): Flow<List<Planta>> = plantas.asStateFlow()

    override suspend fun obtenerPlanta(id: Long): Result<Planta> {
        val planta = plantas.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe la planta $id"))
        return Result.success(planta)
    }

    override suspend fun agregarPlanta(planta: Planta): Result<Planta> = mutex.withLock {
        // Se vuelven a revisar los obligatorios por si el alta llega sin pasar por la validación.
        if (planta.nombre.isBlank() || planta.precioCentavos <= 0L) {
            return@withLock Result.failure(IllegalArgumentException("Faltan datos obligatorios"))
        }
        val nueva = planta.copy(id = siguientePlantaId++)
        plantas.value = (plantas.value + nueva).ordenadas()
        Result.success(nueva)
    }

    private fun List<Planta>.ordenadas(): List<Planta> = sortedBy { it.nombre.lowercase() }
}
