package com.example.triplejardines7.vistamodelo.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.vistamodelo.Event

enum class LoginError {
    CAMPOS_VACIOS,
    CREDENCIALES_INVALIDAS
}

// Usuario y contraseña con Firebase Authentication; el rol decide la pantalla de inicio.
// Si Firebase recuerda la sesión, entra solo al abrir la app.
class LoginViewModel : ViewModel() {

    private val repositorio = AppModule.provideAuthRepository()

    // Mientras Firebase revisa la contraseña, "Iniciar Sesión" está desactivado.
    val isLoading: LiveData<Boolean> = repositorio.entrando

    private val _error = MutableLiveData<LoginError?>(null)
    val error: LiveData<LoginError?> get() = _error
    val hasError: LiveData<Boolean> = _error.map { it != null }

    // Se navega en cuanto hay sesión: al entrar o al abrir la app con la sesión recordada.
    private val _navigationEvent = MediatorLiveData<Event<Rol>>().also { evento ->
        evento.addSource(repositorio.sesion) { usuario ->
            if (usuario != null) evento.value = Event(usuario.rol)
        }
    }
    val navigationEvent: LiveData<Event<Rol>> get() = _navigationEvent

    fun login(usuario: String, contrasena: String) {
        if (isLoading.value == true) return
        if (usuario.isBlank() || contrasena.isBlank()) {
            _error.value = LoginError.CAMPOS_VACIOS
            return
        }

        _error.value = null
        repositorio.iniciarSesion(usuario, contrasena) {
            _error.value = LoginError.CREDENCIALES_INVALIDAS
        }
    }
}
