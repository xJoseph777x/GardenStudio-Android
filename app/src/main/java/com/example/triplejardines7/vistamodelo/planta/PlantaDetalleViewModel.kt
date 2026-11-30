package com.example.triplejardines7.vistamodelo.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.insumo.Disponibilidad
import com.example.triplejardines7.modelo.planta.Planta
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

class PlantaDetalleViewModel : ViewModel() {

    private val repositorio = AppModule.providePlantaRepository()
    private val fotoRepositorio = AppModule.provideFotoRepository()
    private var plantaId = 0

    private val plantaActual = MutableLiveData<Int>()
    val planta: LiveData<Planta?> =
        plantaActual.switchMap { id -> repositorio.plantas.map { lista -> lista.find { it.id == id } } }

    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(planta) { encontrada -> datos.value = if (encontrada == null) Estado.ERROR else Estado.CON_DATOS }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasPlanta: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    val foto: LiveData<ByteArray?> = MediatorLiveData<ByteArray?>().also { datos ->
        datos.addSource(planta) { datos.value = fotoRepositorio.buscarFoto(it?.foto) }
        datos.addSource(fotoRepositorio.fotos) { datos.value = fotoRepositorio.buscarFoto(planta.value?.foto) }
    }

    val nombre: LiveData<String> = planta.map { it?.nombre.orEmpty() }
    val precio: LiveData<String> = planta.map { p -> p?.let { Dinero.formatear(it.precioCentavos) }.orEmpty() }
    val cuidados: LiveData<String> = planta.map { it?.cuidados.orEmpty() }
    val riego: LiveData<String> = planta.map { it?.riego.orEmpty() }
    val poda: LiveData<String> = planta.map { it?.poda.orEmpty() }
    val fertilizacion: LiveData<String> = planta.map { it?.fertilizacion.orEmpty() }

    val tieneCuidados: LiveData<Boolean> = cuidados.map { it.isNotEmpty() }
    val tieneRiego: LiveData<Boolean> = riego.map { it.isNotEmpty() }
    val tienePoda: LiveData<Boolean> = poda.map { it.isNotEmpty() }
    val tieneFertilizacion: LiveData<Boolean> = fertilizacion.map { it.isNotEmpty() }
    val tieneGuia: LiveData<Boolean> = planta.map { p ->
        p != null && listOf(p.cuidados, p.riego, p.poda, p.fertilizacion).any { !it.isNullOrEmpty() }
    }

    val disponibilidad: LiveData<Disponibilidad> = plantaActual.switchMap { id ->
        AppModule.provideInsumoRepository().existenciaPorPlanta.map { Disponibilidad.de(it[id] ?: 0) }
    }
    val tieneDisponibilidad: LiveData<Boolean> = disponibilidad.map { true }

    val esAdministrador: Boolean = AppModule.provideAuthRepository().esAdministrador

    private val _elegirFoto = MutableLiveData<Event<Unit>>()
    val elegirFotoEvent: LiveData<Event<Unit>> get() = _elegirFoto

    private val _fotoCambiada = MutableLiveData<Event<Boolean>>()
    val fotoCambiada: LiveData<Event<Boolean>> get() = _fotoCambiada

    fun mostrarPlanta(id: Int) {
        if (id == plantaId) return
        plantaId = id
        plantaActual.value = id
    }

    fun onCambiarFoto() {
        if (esAdministrador) _elegirFoto.value = Event(Unit)
    }

    fun onFotoElegida(foto: ByteArray) {
        repositorio.cambiarFoto(plantaId, foto) { exito -> _fotoCambiada.value = Event(exito) }
    }
}
