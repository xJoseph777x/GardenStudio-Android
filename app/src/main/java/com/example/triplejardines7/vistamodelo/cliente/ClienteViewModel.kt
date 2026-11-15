package com.example.triplejardines7.vistamodelo.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

class ClienteViewModel : ViewModel() {

    private val repositorio = AppModule.provideClienteRepository()

    val clientes: LiveData<List<Cliente>> = repositorio.clientes

    // Empieza cargando hasta que Firestore entrega los clientes.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(clientes) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irADetalle = MutableLiveData<Event<Int>>()
    val irADetalle: LiveData<Event<Int>> get() = _irADetalle

    private val _irANuevo = MutableLiveData<Event<Unit>>()
    val irANuevo: LiveData<Event<Unit>> get() = _irANuevo

    fun onClienteSeleccionado(clienteId: Int) {
        _irADetalle.value = Event(clienteId)
    }

    fun onNuevoCliente() {
        _irANuevo.value = Event(Unit)
    }
}
