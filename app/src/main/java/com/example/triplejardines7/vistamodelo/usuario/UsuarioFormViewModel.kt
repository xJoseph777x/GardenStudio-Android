package com.example.triplejardines7.vistamodelo.usuario

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.usuario.CampoUsuario
import com.example.triplejardines7.modelo.usuario.ClienteConCuentaException
import com.example.triplejardines7.modelo.usuario.DatosUsuario
import com.example.triplejardines7.modelo.usuario.NombreUsuarioRepetidoException
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.vistamodelo.Event

// Errores que solo se conocen al guardar; se ven en el campo que los causó.
enum class ErrorAlGuardarUsuario {
    USUARIO_REPETIDO,
    CLIENTE_CON_CUENTA
}

// La zona solo se pide al Jardinero y el cliente ligado solo al rol Cliente
// (se proponen los clientes que todavía no tienen cuenta).
class UsuarioFormViewModel : ViewModel() {

    private val repositorio = AppModule.provideUsuarioRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()

    val nombre = MutableLiveData("")
    val apellidoPaterno = MutableLiveData("")
    val apellidoMaterno = MutableLiveData("")
    val nombreUsuario = MutableLiveData("")
    val contrasena = MutableLiveData("")
    val zona = MutableLiveData("")

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _rol = MutableLiveData<Rol?>(null)
    val rol: LiveData<Rol?> get() = _rol
    val esJardinero: LiveData<Boolean> = _rol.map { it == Rol.JARDINERO }
    val esCliente: LiveData<Boolean> = _rol.map { it == Rol.CLIENTE }

    private val _cliente = MutableLiveData<Cliente?>(null)
    val cliente: LiveData<Cliente?> get() = _cliente

    // Clientes sin cuenta; se actualiza con cada alta de usuario.
    val clientesSinCuenta: LiveData<List<Cliente>> = MediatorLiveData<List<Cliente>>().also { lista ->
        lista.addSource(clienteRepositorio.clientes) { lista.value = buscarClientesSinCuenta() }
        lista.addSource(repositorio.usuarios) { lista.value = buscarClientesSinCuenta() }
    }

    private val _errores = MutableLiveData<Map<CampoUsuario, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoUsuario, ErrorCampo>> get() = _errores

    private val _errorAlGuardar = MutableLiveData<ErrorAlGuardarUsuario?>(null)
    val errorAlGuardar: LiveData<ErrorAlGuardarUsuario?> get() = _errorAlGuardar

    private val _errorInesperado = MutableLiveData<Event<Unit>>()
    val errorInesperado: LiveData<Event<Unit>> get() = _errorInesperado

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    fun onRolSeleccionado(rol: Rol) {
        _rol.value = rol
        limpiarErrores()
    }

    fun onClienteSeleccionado(cliente: Cliente) {
        _cliente.value = cliente
        limpiarErrores()
    }

    fun guardar() {
        val datos = leerDatos()
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        _errorAlGuardar.value = null
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarUsuario(datos.aUsuario())
            _guardado.value = Event(Unit)
        } catch (e: NombreUsuarioRepetidoException) {
            _errorAlGuardar.value = ErrorAlGuardarUsuario.USUARIO_REPETIDO
        } catch (e: ClienteConCuentaException) {
            _errorAlGuardar.value = ErrorAlGuardarUsuario.CLIENTE_CON_CUENTA
        } catch (e: Exception) {
            _errorInesperado.value = Event(Unit)
        }
    }

    private fun leerDatos() = DatosUsuario(
        nombre = nombre.value.orEmpty(),
        apellidoPaterno = apellidoPaterno.value.orEmpty(),
        apellidoMaterno = apellidoMaterno.value.orEmpty(),
        nombreUsuario = nombreUsuario.value.orEmpty(),
        contrasena = contrasena.value.orEmpty(),
        rol = _rol.value,
        zona = zona.value.orEmpty(),
        clienteId = _cliente.value?.id
    )

    private fun buscarClientesSinCuenta(): List<Cliente> {
        val conCuenta = repositorio.usuarios.value.orEmpty().mapNotNull { it.clienteId }.toSet()
        return clienteRepositorio.clientes.value.orEmpty().filter { it.id !in conCuenta }
    }

    private fun limpiarErrores() {
        _errores.value = emptyMap()
        _errorAlGuardar.value = null
    }
}
