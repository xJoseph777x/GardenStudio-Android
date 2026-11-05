package com.example.triplejardines7.vistamodelo.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.planta.CampoPlanta
import com.example.triplejardines7.modelo.planta.DatosPlanta
import com.example.triplejardines7.modelo.planta.Temporada
import com.example.triplejardines7.vistamodelo.Event

class PlantaFormViewModel : ViewModel() {

    private val repositorio = AppModule.providePlantaRepository()

    val nombre = MutableLiveData("")
    val precio = MutableLiveData("")
    val cuidados = MutableLiveData("")
    val riego = MutableLiveData("")
    val poda = MutableLiveData("")
    val fertilizacion = MutableLiveData("")

    private val _temporada = MutableLiveData(Temporada.TODO_EL_ANIO)
    val temporada: LiveData<Temporada> get() = _temporada

    private val _fotoUri = MutableLiveData<String?>(null)
    val fotoUri: LiveData<String?> get() = _fotoUri
    val tieneFoto: LiveData<Boolean> = _fotoUri.map { it != null }

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoPlanta, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoPlanta, ErrorCampo>> get() = _errores

    private val _elegirFoto = MutableLiveData<Event<Unit>>()
    val elegirFotoEvent: LiveData<Event<Unit>> get() = _elegirFoto

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    fun onTemporadaSeleccionada(temporada: Temporada) {
        _temporada.value = temporada
    }

    // El ViewModel no abre el selector de fotos: se lo pide al Fragment.
    fun onElegirFoto() {
        _elegirFoto.value = Event(Unit)
    }

    fun onFotoElegida(uri: String) {
        _fotoUri.value = uri
    }

    fun guardar() {
        val datos = leerDatos()
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarPlanta(datos.aPlanta())
            _guardado.value = Event(Unit)
        } catch (e: IllegalArgumentException) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun leerDatos() = DatosPlanta(
        nombre = nombre.value.orEmpty(),
        precio = precio.value.orEmpty(),
        temporada = _temporada.value ?: Temporada.TODO_EL_ANIO,
        cuidados = cuidados.value.orEmpty(),
        riego = riego.value.orEmpty(),
        poda = poda.value.orEmpty(),
        fertilizacion = fertilizacion.value.orEmpty(),
        fotoUri = _fotoUri.value
    )
}
