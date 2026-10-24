package com.example.triplejardines7.ui.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.domain.CampoInsumo
import com.example.triplejardines7.domain.DatosInsumo
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Planta
import com.example.triplejardines7.domain.TipoInsumo
import com.example.triplejardines7.domain.UnidadInsumo
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface InsumoFormUiState {
    object Idle : InsumoFormUiState
    data class Invalido(val errores: Map<CampoInsumo, ErrorCampo>) : InsumoFormUiState
    object Guardando : InsumoFormUiState
    object Guardado : InsumoFormUiState
    object ErrorGuardar : InsumoFormUiState
}

class InsumoFormViewModel(
    private val repository: InsumoRepository,
    private val plantaRepository: PlantaRepository
) : ViewModel() {

    private val _state = MutableLiveData<InsumoFormUiState>(InsumoFormUiState.Idle)
    val state: LiveData<InsumoFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is InsumoFormUiState.Guardando }

    // Campos del formulario, enlazados en doble vía (@={viewModel.x}).
    val nombre = MutableLiveData("")
    val existencia = MutableLiveData("")
    val minimo = MutableLiveData("")

    // Tipo, unidad y planta se eligen en menús desplegables; el Fragment llena sus opciones.
    private val _tipo = MutableLiveData<TipoInsumo?>(null)
    val tipo: LiveData<TipoInsumo?> get() = _tipo
    val esPlanta: LiveData<Boolean> = _tipo.map { it == TipoInsumo.PLANTA }

    private val _unidad = MutableLiveData<UnidadInsumo?>(null)
    val unidad: LiveData<UnidadInsumo?> get() = _unidad

    private val _planta = MutableLiveData<Planta?>(null)
    val planta: LiveData<Planta?> get() = _planta

    // Plantas del catálogo para ligar un insumo de tipo planta.
    private val _plantas = MutableLiveData<List<Planta>>(emptyList())
    val plantas: LiveData<List<Planta>> get() = _plantas

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    init {
        viewModelScope.launch {
            plantaRepository.observarPlantas()
                .catch { _plantas.value = emptyList() }
                .collect { _plantas.value = it }
        }
    }

    fun onTipoSeleccionado(tipo: TipoInsumo) {
        _tipo.value = tipo
    }

    fun onUnidadSeleccionada(unidad: UnidadInsumo) {
        _unidad.value = unidad
    }

    fun onPlantaSeleccionada(planta: Planta) {
        _planta.value = planta
    }

    fun guardar() {
        if (_state.value is InsumoFormUiState.Guardando) return

        val datos = DatosInsumo(
            nombre = nombre.value.orEmpty(),
            tipo = _tipo.value,
            unidad = _unidad.value,
            plantaId = _planta.value?.id,
            existencia = existencia.value.orEmpty(),
            minimo = minimo.value.orEmpty()
        )

        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = InsumoFormUiState.Invalido(errores)
            return
        }

        _state.value = InsumoFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { repository.agregarInsumo(datos.aInsumo()) }.fold(
                onSuccess = {
                    _state.value = InsumoFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = InsumoFormUiState.ErrorGuardar }
            )
        }
    }
}
