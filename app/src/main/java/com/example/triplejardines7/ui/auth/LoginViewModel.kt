package com.example.triplejardines7.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

enum class LoginError {
    CAMPOS_VACIOS,
    CREDENCIALES_INVALIDAS
}

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    object Success : LoginUiState
    data class Error(val error: LoginError) : LoginUiState
}

// Login real (fase 4): usuario y contraseña de los usuarios en memoria; el rol decide la pantalla de inicio.
class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableLiveData<LoginUiState>(LoginUiState.Idle)
    val state: LiveData<LoginUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is LoginUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is LoginUiState.Error }

    private val _navigationEvent = MutableLiveData<Event<Rol>>()
    val navigationEvent: LiveData<Event<Rol>> get() = _navigationEvent

    fun login(usuario: String, contrasena: String) {
        if (_state.value is LoginUiState.Loading) return

        if (usuario.isBlank() || contrasena.isBlank()) {
            _state.value = LoginUiState.Error(LoginError.CAMPOS_VACIOS)
            return
        }

        _state.value = LoginUiState.Loading
        viewModelScope.launch {
            llamadaSegura { authRepository.login(usuario, contrasena) }.fold(
                onSuccess = {
                    _state.value = LoginUiState.Success
                    _navigationEvent.value = Event(it.rol)
                },
                onFailure = {
                    _state.value = LoginUiState.Error(LoginError.CREDENCIALES_INVALIDAS)
                }
            )
        }
    }
}
