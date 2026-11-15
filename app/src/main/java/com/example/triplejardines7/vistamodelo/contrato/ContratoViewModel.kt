package com.example.triplejardines7.vistamodelo.contrato

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.contrato.Contrato
import com.example.triplejardines7.modelo.contrato.EstadoContrato
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

// Fila de un contrato con los nombres de su cliente y jardín, y su estado con la fecha de hoy.
// También la usa el detalle del cliente.
data class FilaContrato(
    val contrato: Contrato,
    val nombreCliente: String,
    val nombreJardin: String,
    val estado: EstadoContrato
)

// Contratos de servicio, del más reciente al más antiguo, con filtro por estado.
class ContratoViewModel : ViewModel() {

    private val repositorio = AppModule.provideContratoRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()

    // Estado elegido en el filtro; null muestra todos.
    private val _filtro = MutableLiveData<EstadoContrato?>(null)
    val filtro: LiveData<EstadoContrato?> get() = _filtro

    // La lista se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _filas = MediatorLiveData<List<FilaContrato>>().also { filas ->
        filas.addSource(repositorio.contratos) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
        filas.addSource(jardinRepositorio.jardines) { armarFilas() }
        filas.addSource(_filtro) { armarFilas() }
    }
    val filas: LiveData<List<FilaContrato>> get() = _filas

    // Empieza cargando hasta que Firestore entrega los datos.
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

    fun onFiltroSeleccionado(estado: EstadoContrato?) {
        _filtro.value = estado
    }

    fun onContratoSeleccionado(clienteId: Int) {
        _irAEstadoCuenta.value = Event(clienteId)
    }

    fun onNuevoContrato() {
        _irANuevo.value = Event(Unit)
    }

    private fun armarFilas() {
        val contratos = repositorio.contratos.value ?: return
        val hoy = LocalDate.now()
        val clientePorId = clienteRepositorio.clientes.value.orEmpty().associateBy { it.id }
        val jardinPorId = jardinRepositorio.jardines.value.orEmpty().associateBy { it.id }
        val estadoElegido = _filtro.value

        _filas.value = contratos
            .map {
                FilaContrato(
                    contrato = it,
                    nombreCliente = clientePorId[it.clienteId]?.nombres?.nombreCompleto.orEmpty(),
                    nombreJardin = jardinPorId[it.jardinId]?.nombre.orEmpty(),
                    estado = it.estado(hoy)
                )
            }
            .filter { estadoElegido == null || it.estado == estadoElegido }
    }
}
