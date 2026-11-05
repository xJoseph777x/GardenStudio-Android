package com.example.triplejardines7.vistamodelo.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.insumo.Disponibilidad
import com.example.triplejardines7.modelo.planta.Planta
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Fila del catálogo: la planta con su disponibilidad según el inventario.
data class FilaPlanta(
    val planta: Planta,
    val disponibilidad: Disponibilidad
)

class PlantaViewModel : ViewModel() {

    private val repositorio = AppModule.providePlantaRepository()

    // Existencia de cada planta (id de la planta a cantidad). Una planta sin dato cuenta como agotada.
    private val existencias: LiveData<Map<Int, Int>> = AppModule.provideInsumoRepository().existenciaPorPlanta

    val plantas: LiveData<List<FilaPlanta>> = MediatorLiveData<List<FilaPlanta>>().apply {
        addSource(repositorio.plantas) { value = armarFilas(it, existencias.value.orEmpty()) }
        addSource(existencias) { value = armarFilas(repositorio.plantas.value.orEmpty(), it) }
    }

    private val estado: LiveData<Estado> = plantas.map { if (it.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irADetalle = MutableLiveData<Event<Int>>()
    val irADetalle: LiveData<Event<Int>> get() = _irADetalle

    private val _irANueva = MutableLiveData<Event<Unit>>()
    val irANueva: LiveData<Event<Unit>> get() = _irANueva

    fun onPlantaSeleccionada(plantaId: Int) {
        _irADetalle.value = Event(plantaId)
    }

    fun onNuevaPlanta() {
        _irANueva.value = Event(Unit)
    }

    private fun armarFilas(plantas: List<Planta>, existencias: Map<Int, Int>) =
        plantas.map { FilaPlanta(it, Disponibilidad.de(existencias[it.id] ?: 0)) }
}
