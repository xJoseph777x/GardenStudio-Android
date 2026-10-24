package com.example.triplejardines7.ui.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.domain.DatosMovimiento
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Insumo
import com.example.triplejardines7.domain.TipoMovimiento
import com.example.triplejardines7.domain.leerCantidad
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface MovimientoInsumoUiState {
    object Loading : MovimientoInsumoUiState
    object Idle : MovimientoInsumoUiState
    data class Invalido(val error: ErrorCampo) : MovimientoInsumoUiState
    object Guardando : MovimientoInsumoUiState
    object Guardado : MovimientoInsumoUiState
    object ErrorGuardar : MovimientoInsumoUiState
    object ErrorCarga : MovimientoInsumoUiState
}

// Ventana del inventario para registrar una entrada (compra) o un ajuste (merma o corrección).
// El consumo lo registra el módulo 8 al cerrar una visita.
class MovimientoInsumoViewModel(
    private val repository: InsumoRepository,
    private val insumoId: Long
) : ViewModel() {

    private val _state = MutableLiveData<MovimientoInsumoUiState>(MovimientoInsumoUiState.Loading)
    val state: LiveData<MovimientoInsumoUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is MovimientoInsumoUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is MovimientoInsumoUiState.ErrorCarga }
    val hasInsumo: LiveData<Boolean> = _state.map {
        it !is MovimientoInsumoUiState.Loading && it !is MovimientoInsumoUiState.ErrorCarga
    }
    val isSaving: LiveData<Boolean> = _state.map { it is MovimientoInsumoUiState.Guardando }

    // Insumo tal como estaba al abrir la ventana; el Fragment muestra su existencia con la unidad.
    private val _insumo = MutableLiveData<Insumo?>(null)
    val insumo: LiveData<Insumo?> get() = _insumo
    val nombre: LiveData<String> = _insumo.map { it?.nombre.orEmpty() }

    // Entrada o ajuste, con los RadioButton (checked enlazado y onClick).
    private val _tipo = MutableLiveData(TipoMovimiento.ENTRADA)
    val tipo: LiveData<TipoMovimiento> get() = _tipo
    val esAjuste: LiveData<Boolean> = _tipo.map { it == TipoMovimiento.AJUSTE }

    // Cantidad que entra o existencia contada, según el tipo (doble vía).
    val cantidad = MutableLiveData("")

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    init {
        cargar()
    }

    fun cargar() {
        _state.value = MovimientoInsumoUiState.Loading
        viewModelScope.launch {
            llamadaSegura { repository.obtenerInsumo(insumoId) }.fold(
                onSuccess = {
                    _insumo.value = it
                    _state.value = MovimientoInsumoUiState.Idle
                },
                onFailure = { _state.value = MovimientoInsumoUiState.ErrorCarga }
            )
        }
    }

    fun onTipoSeleccionado(tipo: TipoMovimiento) {
        if (_tipo.value == tipo) return
        _tipo.value = tipo
        // El error de un tipo no aplica al otro.
        if (_state.value is MovimientoInsumoUiState.Invalido) _state.value = MovimientoInsumoUiState.Idle
    }

    fun guardar() {
        val actual = _insumo.value ?: return
        if (_state.value is MovimientoInsumoUiState.Guardando) return

        val tipo = _tipo.value ?: TipoMovimiento.ENTRADA
        val texto = cantidad.value.orEmpty()
        val error = DatosMovimiento(tipo, texto, actual.existencia).validar()
        if (error != null) {
            _state.value = MovimientoInsumoUiState.Invalido(error)
            return
        }
        val valor = leerCantidad(texto) ?: return

        _state.value = MovimientoInsumoUiState.Guardando
        viewModelScope.launch {
            llamadaSegura {
                if (tipo == TipoMovimiento.AJUSTE) {
                    repository.registrarAjuste(actual.id, valor)
                } else {
                    repository.registrarEntrada(actual.id, valor)
                }
            }.fold(
                onSuccess = {
                    _state.value = MovimientoInsumoUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = MovimientoInsumoUiState.ErrorGuardar }
            )
        }
    }
}
