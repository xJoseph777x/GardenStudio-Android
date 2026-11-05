package com.example.triplejardines7.vistamodelo.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.usuario.CredencialesInvalidasException
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.vistamodelo.Event

enum class LoginError {
    CAMPOS_VACIOS,
    CREDENCIALES_INVALIDAS
}

// Usuario y contraseña de los usuarios en memoria; el rol decide la pantalla de inicio.
class LoginViewModel : ViewModel() {

    private val repositorio = AppModule.provideAuthRepository()

    // Entrar es instantáneo: nunca se ve "cargando".
    val isLoading: LiveData<Boolean> = MutableLiveData(false)

    private val _error = MutableLiveData<LoginError?>(null)
    val error: LiveData<LoginError?> get() = _error
    val hasError: LiveData<Boolean> = _error.map { it != null }

    private val _navigationEvent = MutableLiveData<Event<Rol>>()
    val navigationEvent: LiveData<Event<Rol>> get() = _navigationEvent

    fun login(usuario: String, contrasena: String) {
        if (usuario.isBlank() || contrasena.isBlank()) {
            _error.value = LoginError.CAMPOS_VACIOS
            return
        }

        try {
            val entro = repositorio.iniciarSesion(usuario, contrasena)
            _error.value = null
            _navigationEvent.value = Event(entro.rol)
        } catch (e: CredencialesInvalidasException) {
            _error.value = LoginError.CREDENCIALES_INVALIDAS
        }
    }
}
