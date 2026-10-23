package com.example.triplejardines7.ui.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.domain.CampoCliente
import com.example.triplejardines7.domain.DatosCliente
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Sexo
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface ClienteFormUiState {
    object Idle : ClienteFormUiState
    data class Invalido(val errores: Map<CampoCliente, ErrorCampo>) : ClienteFormUiState
    object Guardando : ClienteFormUiState
    object Guardado : ClienteFormUiState
    object ErrorGuardar : ClienteFormUiState
}

class ClienteFormViewModel(private val repository: ClienteRepository) : ViewModel() {

    private val _state = MutableLiveData<ClienteFormUiState>(ClienteFormUiState.Idle)
    val state: LiveData<ClienteFormUiState> get() = _state

    val isSaving: LiveData<Boolean> = _state.map { it is ClienteFormUiState.Guardando }

    // Campos del formulario, enlazados en doble vía (@={viewModel.x}).
    val nombre = MutableLiveData("")
    val apellidoPaterno = MutableLiveData("")
    val apellidoMaterno = MutableLiveData("")
    val curp = MutableLiveData("")
    val rfc = MutableLiveData("")
    val fechaNacimiento = MutableLiveData("")
    val esMasculino = MutableLiveData(false)
    val esFemenino = MutableLiveData(false)
    val correo = MutableLiveData("")
    val telefono = MutableLiveData("")
    val direccion = MutableLiveData("")
    val codigoPostal = MutableLiveData("")

    private val _guardadoEvent = MutableLiveData<Event<Unit>>()
    val guardadoEvent: LiveData<Event<Unit>> get() = _guardadoEvent

    fun guardar() {
        if (_state.value is ClienteFormUiState.Guardando) return

        val datos = DatosCliente(
            nombre = nombre.value.orEmpty(),
            apellidoPaterno = apellidoPaterno.value.orEmpty(),
            apellidoMaterno = apellidoMaterno.value.orEmpty(),
            curp = curp.value.orEmpty(),
            rfc = rfc.value.orEmpty(),
            fechaNacimiento = fechaNacimiento.value.orEmpty(),
            sexo = when {
                esMasculino.value == true -> Sexo.MASCULINO
                esFemenino.value == true -> Sexo.FEMENINO
                else -> null
            },
            correo = correo.value.orEmpty(),
            telefono = telefono.value.orEmpty(),
            direccion = direccion.value.orEmpty(),
            codigoPostal = codigoPostal.value.orEmpty()
        )

        val errores = datos.validar(hoy = LocalDate.now())
        if (errores.isNotEmpty()) {
            _state.value = ClienteFormUiState.Invalido(errores)
            return
        }

        _state.value = ClienteFormUiState.Guardando
        viewModelScope.launch {
            llamadaSegura { repository.agregarCliente(datos.aCliente()) }.fold(
                onSuccess = {
                    _state.value = ClienteFormUiState.Guardado
                    _guardadoEvent.value = Event(Unit)
                },
                onFailure = { _state.value = ClienteFormUiState.ErrorGuardar }
            )
        }
    }
}
