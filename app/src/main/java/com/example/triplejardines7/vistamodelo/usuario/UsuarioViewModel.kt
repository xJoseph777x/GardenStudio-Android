package com.example.triplejardines7.vistamodelo.usuario

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.usuario.Usuario
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Fila de la lista: el usuario con el nombre de su cliente ligado (solo rol Cliente).
data class FilaUsuario(
    val usuario: Usuario,
    val nombreCliente: String?
)

// Solo el Administrador abre esta pantalla desde el menú.
class UsuarioViewModel : ViewModel() {

    private val repositorio = AppModule.provideUsuarioRepository()
    private val clienteRepositorio = AppModule.provideClienteRepository()

    // La lista se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _filas = MediatorLiveData<List<FilaUsuario>>().also { filas ->
        filas.addSource(repositorio.usuarios) { armarFilas() }
        filas.addSource(clienteRepositorio.clientes) { armarFilas() }
    }
    val filas: LiveData<List<FilaUsuario>> get() = _filas

    private val estado: LiveData<Estado> = filas.map { if (it.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _nuevoEvent = MutableLiveData<Event<Unit>>()
    val nuevoEvent: LiveData<Event<Unit>> get() = _nuevoEvent

    fun onNuevoUsuario() {
        _nuevoEvent.value = Event(Unit)
    }

    private fun armarFilas() {
        val usuarios = repositorio.usuarios.value ?: return
        val clientePorId = clienteRepositorio.clientes.value.orEmpty().associateBy { it.id }
        _filas.value = usuarios.map { usuario ->
            FilaUsuario(usuario, usuario.clienteId?.let { clientePorId[it] }?.nombres?.nombreCompleto)
        }
    }
}
