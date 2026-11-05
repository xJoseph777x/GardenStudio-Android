package com.example.triplejardines7.modelo.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class PlantaRepository {

    private val listaPlantas = MutableLiveData<List<Planta>>()
    val plantas: LiveData<List<Planta>> get() = listaPlantas

    private var siguientePlantaId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        listaPlantas.value = listOf(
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

    fun buscarPlanta(id: Int): Planta? = plantas.value.orEmpty().find { it.id == id }

    fun agregarPlanta(planta: Planta): Planta {
        require(planta.nombre.isNotBlank() && planta.precioCentavos > 0) { "Faltan datos obligatorios" }

        val nueva = planta.copy(id = siguientePlantaId++)
        listaPlantas.value = (plantas.value.orEmpty() + nueva).ordenadas()
        return nueva
    }

    private fun List<Planta>.ordenadas(): List<Planta> = sortedBy { it.nombre.lowercase() }
}
