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

// Fila del catálogo: la planta con su disponibilidad según el inventario y su foto (null mientras llega).
data class FilaPlanta(
    val planta: Planta,
    val disponibilidad: Disponibilidad,
    val foto: ByteArray?
)

class PlantaViewModel : ViewModel() {

    // El Cliente no ve los botones del personal (tarea 94).
    val esPersonal: Boolean = AppModule.provideAuthRepository().esPersonal

    private val repositorio = AppModule.providePlantaRepository()
    private val fotoRepositorio = AppModule.provideFotoRepository()

    // Existencia de cada planta (id de la planta a cantidad). Una planta sin dato cuenta como agotada.
    private val existencias: LiveData<Map<Int, Int>> = AppModule.provideInsumoRepository().existenciaPorPlanta

    val plantas: LiveData<List<FilaPlanta>> = MediatorLiveData<List<FilaPlanta>>().apply {
        addSource(repositorio.plantas) { value = armarFilas(it, existencias.value.orEmpty()) }
        // Sin plantas todavía no se arma: se vería "vacío" mientras llegan de Firestore.
        addSource(existencias) { mapa -> repositorio.plantas.value?.let { value = armarFilas(it, mapa) } }
        addSource(fotoRepositorio.fotos) {
            repositorio.plantas.value?.let { value = armarFilas(it, existencias.value.orEmpty()) }
        }
    }

    // Empieza cargando hasta que Firestore entrega las plantas.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(plantas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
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

    private fun armarFilas(plantas: List<Planta>, existencias: Map<Int, Int>) = plantas.map {
        FilaPlanta(it, Disponibilidad.de(existencias[it.id] ?: 0), fotoRepositorio.buscarFoto(it.foto))
    }
}
