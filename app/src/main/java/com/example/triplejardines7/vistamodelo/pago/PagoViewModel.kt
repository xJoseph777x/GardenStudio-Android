package com.example.triplejardines7.vistamodelo.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.pago.EstadoPago
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.modelo.pago.adeudoCentavos
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

// Fila de un cargo
data class FilaPago(
    val pago: Pago,
    val nombreCliente: String,
    val estado: EstadoPago
)

class PagoViewModel : ViewModel() {

    private val repositorio = AppModule.providePagoRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()

    private val _filtro = MutableLiveData<TipoPago?>(null)
    val filtro: LiveData<TipoPago?> get() = _filtro

    private val _adeudo = MutableLiveData(Dinero.formatear(0))
    val adeudo: LiveData<String> get() = _adeudo

    private val _filas = MediatorLiveData<List<FilaPago>>().also { filas ->
        filas.addSource(repositorio.pagos) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
        filas.addSource(_filtro) { armarFilas() }
    }
    val filas: LiveData<List<FilaPago>> get() = _filas

    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _irAEstadoCuenta = MutableLiveData<Event<Int>>()
    val irAEstadoCuenta: LiveData<Event<Int>> get() = _irAEstadoCuenta

    private val _irANuevo = MutableLiveData<Event<Unit>>()
    val irANuevo: LiveData<Event<Unit>> get() = _irANuevo

    fun onFiltroSeleccionado(tipo: TipoPago?) {
        _filtro.value = tipo
    }

    fun onPagoSeleccionado(clienteId: Int) {
        _irAEstadoCuenta.value = Event(clienteId)
    }

    fun onNuevoPago() {
        _irANuevo.value = Event(Unit)
    }

    private fun armarFilas() {
        val pagos = repositorio.pagos.value ?: return
        val hoy = LocalDate.now()
        val clientePorId = clienteRepositorio.clientes.value.orEmpty().associateBy { it.id }
        val tipoElegido = _filtro.value

        _adeudo.value = Dinero.formatear(pagos.adeudoCentavos(hoy))
        _filas.value = pagos
            .filter { it.esExigible(hoy) }
            .filter { tipoElegido == null || it.tipo == tipoElegido }
            .map { FilaPago(it, clientePorId[it.clienteId]?.nombres?.nombreCompleto.orEmpty(), it.estado(hoy)) }
    }
}
