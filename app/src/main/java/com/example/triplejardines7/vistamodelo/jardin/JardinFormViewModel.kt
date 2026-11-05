package com.example.triplejardines7.vistamodelo.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.jardin.CampoJardin
import com.example.triplejardines7.modelo.jardin.DatosJardin
import com.example.triplejardines7.vistamodelo.Event

class JardinFormViewModel : ViewModel() {

    private val repositorio = AppModule.provideJardinRepository()
    private var clienteId = 0

    val nombre = MutableLiveData("")
    val direccion = MutableLiveData("")
    val zona = MutableLiveData("")
    val superficie = MutableLiveData("")
    val descripcion = MutableLiveData("")

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoJardin, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoJardin, ErrorCampo>> get() = _errores

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    fun prepararAlta(id: Int) {
        clienteId = id
    }

    fun guardar() {
        val datos = leerDatos()
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarJardin(datos.aJardin())
            _guardado.value = Event(Unit)
        } catch (e: IllegalArgumentException) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun leerDatos() = DatosJardin(
        clienteId = clienteId,
        nombre = nombre.value.orEmpty(),
        direccion = direccion.value.orEmpty(),
        zona = zona.value.orEmpty(),
        superficie = superficie.value.orEmpty(),
        descripcion = descripcion.value.orEmpty()
    )
}
