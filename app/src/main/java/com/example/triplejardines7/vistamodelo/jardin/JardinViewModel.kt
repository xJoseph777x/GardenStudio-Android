package com.example.triplejardines7.vistamodelo.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

class JardinViewModel : ViewModel() {

    private val repositorio = AppModule.provideJardinRepository()

    private val clienteId = MutableLiveData<Int>()

    val jardines: LiveData<List<Jardin>> = clienteId.switchMap { repositorio.jardinesDelCliente(it) }

    private val estado: LiveData<Estado> = jardines.map { if (it.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irADetalle = MutableLiveData<Event<Int>>()
    val irADetalle: LiveData<Event<Int>> get() = _irADetalle

    private val _irANuevo = MutableLiveData<Event<Int>>()
    val irANuevo: LiveData<Event<Int>> get() = _irANuevo

    fun mostrarJardines(id: Int) {
        if (clienteId.value != id) clienteId.value = id
    }

    fun onJardinSeleccionado(jardinId: Int) {
        _irADetalle.value = Event(jardinId)
    }

    fun onNuevoJardin() {
        _irANuevo.value = Event(clienteId.value ?: return)
    }
}
