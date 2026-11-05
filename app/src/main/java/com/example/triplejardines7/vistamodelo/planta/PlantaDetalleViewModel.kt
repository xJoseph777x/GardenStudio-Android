package com.example.triplejardines7.vistamodelo.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.insumo.Disponibilidad
import com.example.triplejardines7.modelo.planta.Planta
import com.example.triplejardines7.vistamodelo.Estado

class PlantaDetalleViewModel : ViewModel() {

    private val repositorio = AppModule.providePlantaRepository()
    private var plantaId = 0

    private val _planta = MutableLiveData<Planta?>()
    val planta: LiveData<Planta?> get() = _planta

    private val estado = MutableLiveData(Estado.CARGANDO)
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasPlanta: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    val nombre: LiveData<String> = planta.map { it?.nombre.orEmpty() }
    val precio: LiveData<String> = planta.map { p -> p?.let { Dinero.formatear(it.precioCentavos) }.orEmpty() }
    val cuidados: LiveData<String> = planta.map { it?.cuidados.orEmpty() }
    val riego: LiveData<String> = planta.map { it?.riego.orEmpty() }
    val poda: LiveData<String> = planta.map { it?.poda.orEmpty() }
    val fertilizacion: LiveData<String> = planta.map { it?.fertilizacion.orEmpty() }

    // Cada dato de la guía que falta se oculta; sin ninguno, se oculta la sección.
    val tieneCuidados: LiveData<Boolean> = cuidados.map { it.isNotEmpty() }
    val tieneRiego: LiveData<Boolean> = riego.map { it.isNotEmpty() }
    val tienePoda: LiveData<Boolean> = poda.map { it.isNotEmpty() }
    val tieneFertilizacion: LiveData<Boolean> = fertilizacion.map { it.isNotEmpty() }
    val tieneGuia: LiveData<Boolean> = planta.map { p ->
        p != null && listOf(p.cuidados, p.riego, p.poda, p.fertilizacion).any { !it.isNullOrEmpty() }
    }

    private val plantaActual = MutableLiveData<Int>()
    val disponibilidad: LiveData<Disponibilidad> = plantaActual.switchMap { id ->
        AppModule.provideInsumoRepository().existenciaPorPlanta.map { Disponibilidad.de(it[id] ?: 0) }
    }
    val tieneDisponibilidad: LiveData<Boolean> = disponibilidad.map { true }

    fun mostrarPlanta(id: Int) {
        if (id == plantaId) return
        plantaId = id

        val encontrada = repositorio.buscarPlanta(id)
        _planta.value = encontrada
        estado.value = if (encontrada == null) Estado.ERROR else Estado.CON_DATOS
        plantaActual.value = id
    }
}
