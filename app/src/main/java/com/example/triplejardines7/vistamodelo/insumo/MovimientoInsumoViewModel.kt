package com.example.triplejardines7.vistamodelo.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.insumo.DatosMovimiento
import com.example.triplejardines7.modelo.insumo.Insumo
import com.example.triplejardines7.modelo.insumo.TipoMovimiento
import com.example.triplejardines7.modelo.insumo.leerCantidad
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Ventana del inventario para registrar una entrada (compra) o un ajuste (merma o corrección).
class MovimientoInsumoViewModel : ViewModel() {

    private val repositorio = AppModule.provideInsumoRepository()
    private var insumoId = 0

    private val estado = MutableLiveData(Estado.CARGANDO)
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasInsumo: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    // Insumo tal como estaba al abrir la ventana; el Fragment muestra su existencia con la unidad.
    private val _insumo = MutableLiveData<Insumo?>(null)
    val insumo: LiveData<Insumo?> get() = _insumo
    val nombre: LiveData<String> = _insumo.map { it?.nombre.orEmpty() }

    private val _tipo = MutableLiveData(TipoMovimiento.ENTRADA)
    val tipo: LiveData<TipoMovimiento> get() = _tipo
    val esAjuste: LiveData<Boolean> = _tipo.map { it == TipoMovimiento.AJUSTE }

    // Cantidad que entra o existencia contada, según el tipo.
    val cantidad = MutableLiveData("")

    private val _error = MutableLiveData<ErrorCampo?>(null)
    val error: LiveData<ErrorCampo?> get() = _error

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    fun mostrarInsumo(id: Int) {
        if (id == insumoId) return
        insumoId = id

        val encontrado = repositorio.buscarInsumo(id)
        _insumo.value = encontrado
        estado.value = if (encontrado == null) Estado.ERROR else Estado.CON_DATOS
    }

    fun onTipoSeleccionado(tipo: TipoMovimiento) {
        if (_tipo.value == tipo) return
        _tipo.value = tipo
        // El error de un tipo no aplica al otro.
        _error.value = null
    }

    fun guardar() {
        val actual = _insumo.value ?: return
        val tipo = _tipo.value ?: TipoMovimiento.ENTRADA
        val texto = cantidad.value.orEmpty()

        val errorEncontrado = DatosMovimiento(tipo, texto, actual.existencia).validar()
        _error.value = errorEncontrado
        val valor = leerCantidad(texto)
        if (errorEncontrado != null || valor == null) return

        try {
            if (tipo == TipoMovimiento.AJUSTE) {
                repositorio.registrarAjuste(actual.id, valor)
            } else {
                repositorio.registrarEntrada(actual.id, valor)
            }
            _guardado.value = Event(Unit)
        } catch (e: IllegalArgumentException) {
            _errorAlGuardar.value = Event(Unit)
        } catch (e: NoSuchElementException) {
            _errorAlGuardar.value = Event(Unit)
        }
    }
}
