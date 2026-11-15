package com.example.triplejardines7.vistamodelo.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.insumo.Insumo
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

class InsumoViewModel : ViewModel() {

    private val repositorio = AppModule.provideInsumoRepository()

    val insumos: LiveData<List<Insumo>> = repositorio.insumos

    // Empieza cargando hasta que Firestore entrega los insumos.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(insumos) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irAMovimiento = MutableLiveData<Event<Int>>()
    val irAMovimiento: LiveData<Event<Int>> get() = _irAMovimiento

    private val _irAHistorial = MutableLiveData<Event<Unit>>()
    val irAHistorial: LiveData<Event<Unit>> get() = _irAHistorial

    private val _irANuevo = MutableLiveData<Event<Unit>>()
    val irANuevo: LiveData<Event<Unit>> get() = _irANuevo

    // Tocar un insumo abre la ventana para registrar una entrada o un ajuste.
    fun onInsumoSeleccionado(insumoId: Int) {
        _irAMovimiento.value = Event(insumoId)
    }

    fun onVerMovimientos() {
        _irAHistorial.value = Event(Unit)
    }

    fun onNuevoInsumo() {
        _irANuevo.value = Event(Unit)
    }
}
