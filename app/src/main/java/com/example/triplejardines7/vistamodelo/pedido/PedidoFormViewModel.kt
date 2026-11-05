package com.example.triplejardines7.vistamodelo.pedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.insumo.leerCantidad
import com.example.triplejardines7.modelo.pedido.CampoPedido
import com.example.triplejardines7.modelo.pedido.DatosPedido
import com.example.triplejardines7.modelo.pedido.DetallePedido
import com.example.triplejardines7.modelo.pedido.unidas
import com.example.triplejardines7.modelo.planta.Planta
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

// Planta del menú con su existencia en el inventario (aviso; el bloqueo es al despachar).
data class OpcionPlanta(
    val planta: Planta,
    val existencia: Int
)

enum class ErrorLineaPedido {
    SIN_PLANTA,
    CANTIDAD
}

// Alta de pedido: cliente y plantas del catálogo con su cantidad. Se puede pedir más de la
// existencia: solo se avisa.
class PedidoFormViewModel : ViewModel() {

    private val repositorio = AppModule.providePedidoRepository()
    private val plantaRepositorio = AppModule.providePlantaRepository()
    private val insumoRepositorio = AppModule.provideInsumoRepository()

    // Opciones de los menús; el Fragment las convierte en texto.
    val clientes: LiveData<List<Cliente>> = AppModule.provideClienteRepository().clientes

    val plantas: LiveData<List<OpcionPlanta>> = MediatorLiveData<List<OpcionPlanta>>().also { opciones ->
        opciones.addSource(plantaRepositorio.plantas) { opciones.value = armarOpciones() }
        opciones.addSource(insumoRepositorio.insumos) { opciones.value = armarOpciones() }
    }

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    private val _plantaSeleccionada = MutableLiveData<OpcionPlanta?>(null)
    val plantaSeleccionada: LiveData<OpcionPlanta?> get() = _plantaSeleccionada
    val cantidad = MutableLiveData("")

    private val _errorLinea = MutableLiveData<ErrorLineaPedido?>(null)
    val errorLinea: LiveData<ErrorLineaPedido?> get() = _errorLinea

    // Líneas agregadas, con el precio de la planta al agregarla.
    private val lineas = MutableLiveData<List<DetallePedido>>(emptyList())
    private val _filas = MediatorLiveData<List<FilaDetallePedido>>().also { filas ->
        filas.addSource(lineas) { armarFilas() }
        filas.addSource(plantaRepositorio.plantas) { armarFilas() }
        filas.addSource(insumoRepositorio.insumos) { armarFilas() }
    }
    val filas: LiveData<List<FilaDetallePedido>> get() = _filas
    val sinPlantas: LiveData<Boolean> = filas.map { it.isEmpty() }
    val total: LiveData<String> = filas.map { lista -> Dinero.formatear(lista.sumOf { it.detalle.subtotalCentavos }) }

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoPedido, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoPedido, ErrorCampo>> get() = _errores

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    fun onClienteSeleccionado(cliente: Cliente) {
        _cliente.value = cliente
        _errores.value = emptyMap()
    }

    fun onPlantaSeleccionada(opcion: OpcionPlanta) {
        _plantaSeleccionada.value = opcion
        _errorLinea.value = null
    }

    fun onAgregarPlanta() {
        val opcion = _plantaSeleccionada.value
        if (opcion == null) {
            _errorLinea.value = ErrorLineaPedido.SIN_PLANTA
            return
        }
        val valor = leerCantidad(cantidad.value.orEmpty())
        if (valor == null || valor <= 0) {
            _errorLinea.value = ErrorLineaPedido.CANTIDAD
            return
        }

        val nueva = DetallePedido(opcion.planta.id, valor, opcion.planta.precioCentavos)
        lineas.value = (lineas.value.orEmpty() + nueva).unidas()
        _errorLinea.value = null
        _plantaSeleccionada.value = null
        cantidad.value = ""
        _errores.value = emptyMap()
    }

    fun onQuitarPlanta(plantaId: Int) {
        lineas.value = lineas.value.orEmpty().filter { it.plantaId != plantaId }
    }

    fun guardar() {
        val datos = DatosPedido(clienteId = _cliente.value?.id, detalle = lineas.value.orEmpty())
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarPedido(datos.aPedido(LocalDate.now()))
            _guardado.value = Event(Unit)
        } catch (e: Exception) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun armarOpciones() = plantaRepositorio.plantas.value.orEmpty()
        .map { OpcionPlanta(it, insumoRepositorio.existenciaDePlanta(it.id)) }

    private fun armarFilas() {
        val plantaPorId = plantaRepositorio.plantas.value.orEmpty().associateBy { it.id }
        _filas.value = lineas.value.orEmpty().map { linea ->
            FilaDetallePedido(
                detalle = linea,
                nombrePlanta = plantaPorId[linea.plantaId]?.nombre.orEmpty(),
                existencia = insumoRepositorio.existenciaDePlanta(linea.plantaId)
            )
        }
    }
}
