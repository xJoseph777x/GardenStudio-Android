package com.example.triplejardines7.vistamodelo.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.CampoCliente
import com.example.triplejardines7.modelo.cliente.DatosCliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.usuario.CampoUsuario
import com.example.triplejardines7.modelo.usuario.DatosUsuario
import com.example.triplejardines7.modelo.usuario.NombreUsuarioRepetidoException
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

// Registro desde el Login (tarea 93): quien se registra siempre es Cliente. Se validan los datos del
// cliente y los del usuario con las mismas reglas que sus altas; el cliente ligado se crea al guardar.
class CrearCuentaViewModel : ViewModel() {

    private val repositorio = AppModule.provideAuthRepository()

    val nombre = MutableLiveData("")
    val apellidoPaterno = MutableLiveData("")
    val apellidoMaterno = MutableLiveData("")
    val telefono = MutableLiveData("")
    val direccion = MutableLiveData("")
    val nombreUsuario = MutableLiveData("")
    val contrasena = MutableLiveData("")

    // "Guardando" mientras Firebase crea la cuenta (pide internet).
    private val _isSaving = MutableLiveData(false)
    val isSaving: LiveData<Boolean> get() = _isSaving

    private val _erroresCliente = MutableLiveData<Map<CampoCliente, ErrorCampo>>(emptyMap())
    val erroresCliente: LiveData<Map<CampoCliente, ErrorCampo>> get() = _erroresCliente

    private val _erroresUsuario = MutableLiveData<Map<CampoUsuario, ErrorCampo>>(emptyMap())
    val erroresUsuario: LiveData<Map<CampoUsuario, ErrorCampo>> get() = _erroresUsuario

    private val _usuarioRepetido = MutableLiveData(false)
    val usuarioRepetido: LiveData<Boolean> get() = _usuarioRepetido

    private val _errorInesperado = MutableLiveData<Event<Unit>>()
    val errorInesperado: LiveData<Event<Unit>> get() = _errorInesperado

    // Ya hay sesión con la cuenta nueva.
    private val _creada = MutableLiveData<Event<Unit>>()
    val creada: LiveData<Event<Unit>> get() = _creada

    fun crearCuenta() {
        if (_isSaving.value == true) return
        val datosCliente = leerDatosCliente()
        val datosUsuario = leerDatosUsuario()
        _erroresCliente.value = datosCliente.validar(LocalDate.now())
        // El nombre y el apellido ya los revisa el cliente; el cliente ligado todavía no existe.
        _erroresUsuario.value = datosUsuario.validar()
            .filterKeys { it == CampoUsuario.NOMBRE_USUARIO || it == CampoUsuario.CONTRASENA }
        _usuarioRepetido.value = false
        if (_erroresCliente.value.orEmpty().isNotEmpty() || _erroresUsuario.value.orEmpty().isNotEmpty()) return

        _isSaving.value = true
        repositorio.crearCuenta(datosCliente.aCliente(), datosUsuario.aUsuario(), datosUsuario.contrasena) { error ->
            _isSaving.value = false
            when (error) {
                null -> _creada.value = Event(Unit)
                is NombreUsuarioRepetidoException -> _usuarioRepetido.value = true
                else -> _errorInesperado.value = Event(Unit)
            }
        }
    }

    private fun leerDatosCliente() = DatosCliente(
        nombre = nombre.value.orEmpty(),
        apellidoPaterno = apellidoPaterno.value.orEmpty(),
        apellidoMaterno = apellidoMaterno.value.orEmpty(),
        curp = "",
        rfc = "",
        fechaNacimiento = "",
        sexo = null,
        correo = "",
        telefono = telefono.value.orEmpty(),
        direccion = direccion.value.orEmpty(),
        codigoPostal = ""
    )

    private fun leerDatosUsuario() = DatosUsuario(
        nombre = nombre.value.orEmpty(),
        apellidoPaterno = apellidoPaterno.value.orEmpty(),
        apellidoMaterno = apellidoMaterno.value.orEmpty(),
        nombreUsuario = nombreUsuario.value.orEmpty(),
        contrasena = contrasena.value.orEmpty(),
        rol = Rol.CLIENTE,
        zona = "",
        clienteId = null
    )
}
