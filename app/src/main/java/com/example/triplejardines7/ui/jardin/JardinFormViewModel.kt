package com.example.triplejardines7.ui.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.domain.CampoJardin
import com.example.triplejardines7.domain.DatosJardin
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface JardinFormUiState {
    object Idle : JardinFormUiState
    data class Invalido(val errores: Map<CampoJardin, ErrorCampo>) : JardinFormUiState
    object Guardando : JardinFormUiState
    object Guardado : JardinFormUiState
    object ErrorGuardar : JardinFormUiState
}

class JardinFormViewModel(
    private val repository: JardinRepository,
    private val clienteId: Long
) : ViewModel() {

    private val _state = MutableLiveData<JardinFormUiState>(JardinFormUiState.Idle)
    val state: LiveData<JardinFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is JardinFormUiState.Guardando }

    // Campos del formulario, enlazados en doble vía (@={viewModel.x}).
    val nombre = MutableLiveData("")
    val direccion = MutableLiveData("")
    val zona = MutableLiveData("")
    val superficie = MutableLiveData("")
    val descripcion = MutableLiveData("")

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    fun guardar() {
        if (_state.value is JardinFormUiState.Guardando) return

        val datos = DatosJardin(
            clienteId = clienteId,
            nombre = nombre.value.orEmpty(),
            direccion = direccion.value.orEmpty(),
            zona = zona.value.orEmpty(),
            superficie = superficie.value.orEmpty(),
            descripcion = descripcion.value.orEmpty()
        )

        val errores = datos.validar()
        if (errores.isNotEmpty()) {
            _state.value = JardinFormUiState.Invalido(errores)
            return
        }

        _state.value = JardinFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { repository.agregarJardin(datos.aJardin()) }.fold(
                onSuccess = {
                    _state.value = JardinFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = JardinFormUiState.ErrorGuardar }
            )
        }
    }
}
