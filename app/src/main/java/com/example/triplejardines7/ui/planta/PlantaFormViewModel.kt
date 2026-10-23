package com.example.triplejardines7.ui.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.domain.CampoPlanta
import com.example.triplejardines7.domain.DatosPlanta
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Temporada
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface PlantaFormUiState {
    object Idle : PlantaFormUiState
    data class Invalido(val errores: Map<CampoPlanta, ErrorCampo>) : PlantaFormUiState
    object Guardando : PlantaFormUiState
    object Guardado : PlantaFormUiState
    object ErrorGuardar : PlantaFormUiState
}

class PlantaFormViewModel(private val repository: PlantaRepository) : ViewModel() {

    private val _state = MutableLiveData<PlantaFormUiState>(PlantaFormUiState.Idle)
    val state: LiveData<PlantaFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is PlantaFormUiState.Guardando }

    // Campos del formulario, enlazados en doble vía (@={viewModel.x}).
    val nombre = MutableLiveData("")
    val precio = MutableLiveData("")
    val cuidados = MutableLiveData("")
    val riego = MutableLiveData("")
    val poda = MutableLiveData("")
    val fertilizacion = MutableLiveData("")

    // La temporada se elige con los RadioButton (checked enlazado y onClick).
    private val _temporada = MutableLiveData(Temporada.TODO_EL_ANIO)
    val temporada: LiveData<Temporada> get() = _temporada

    // URI de la foto elegida en la galería; el Fragment la muestra.
    private val _fotoUri = MutableLiveData<String?>(null)
    val fotoUri: LiveData<String?> get() = _fotoUri
    val tieneFoto: LiveData<Boolean> = _fotoUri.map { it != null }

    // El ViewModel no abre el selector de fotos: lo pide al Fragment.
    private val _elegirFotoEvent = MutableLiveData<Event<Unit>>()
    val elegirFotoEvent: LiveData<Event<Unit>> get() = _elegirFotoEvent

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    fun onTemporadaSeleccionada(temporada: Temporada) {
        _temporada.value = temporada
    }

    fun onElegirFoto() {
        _elegirFotoEvent.value = Event(Unit)
    }

    fun onFotoElegida(uri: String) {
        _fotoUri.value = uri
    }

    fun guardar() {
        if (_state.value is PlantaFormUiState.Guardando) return

        val datos = DatosPlanta(
            nombre = nombre.value.orEmpty(),
            precio = precio.value.orEmpty(),
            temporada = _temporada.value ?: Temporada.TODO_EL_ANIO,
            cuidados = cuidados.value.orEmpty(),
            riego = riego.value.orEmpty(),
            poda = poda.value.orEmpty(),
            fertilizacion = fertilizacion.value.orEmpty(),
            fotoUri = _fotoUri.value
        )

        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = PlantaFormUiState.Invalido(errores)
            return
        }

        _state.value = PlantaFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { repository.agregarPlanta(datos.aPlanta()) }.fold(
                onSuccess = {
                    _state.value = PlantaFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = PlantaFormUiState.ErrorGuardar }
            )
        }
    }
}
