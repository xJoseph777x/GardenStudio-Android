package com.example.triplejardines7.vistamodelo.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.insumo.CampoInsumo
import com.example.triplejardines7.modelo.insumo.DatosInsumo
import com.example.triplejardines7.modelo.insumo.TipoInsumo
import com.example.triplejardines7.modelo.insumo.UnidadInsumo
import com.example.triplejardines7.modelo.planta.Planta
import com.example.triplejardines7.vistamodelo.Event

class InsumoFormViewModel : ViewModel() {

    private val repositorio = AppModule.provideInsumoRepository()

    val nombre = MutableLiveData("")
    val existencia = MutableLiveData("")
    val minimo = MutableLiveData("")

    // Tipo, unidad y planta se eligen en menús desplegables; el Fragment llena sus opciones.
    private val _tipo = MutableLiveData<TipoInsumo?>(null)
    val tipo: LiveData<TipoInsumo?> get() = _tipo
    val esPlanta: LiveData<Boolean> = _tipo.map { it == TipoInsumo.PLANTA }

    private val _unidad = MutableLiveData<UnidadInsumo?>(null)
    val unidad: LiveData<UnidadInsumo?> get() = _unidad

    private val _planta = MutableLiveData<Planta?>(null)
    val planta: LiveData<Planta?> get() = _planta

    // Plantas del catálogo para ligar un insumo de tipo planta.
    val plantas: LiveData<List<Planta>> = AppModule.providePlantaRepository().plantas

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoInsumo, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoInsumo, ErrorCampo>> get() = _errores

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    fun onTipoSeleccionado(tipo: TipoInsumo) {
        _tipo.value = tipo
    }

    fun onUnidadSeleccionada(unidad: UnidadInsumo) {
        _unidad.value = unidad
    }

    fun onPlantaSeleccionada(planta: Planta) {
        _planta.value = planta
    }

    fun guardar() {
        val datos = leerDatos()
        val erroresEncontrados = datos.validar()
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarInsumo(datos.aInsumo())
            _guardado.value = Event(Unit)
        } catch (e: IllegalArgumentException) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun leerDatos() = DatosInsumo(
        nombre = nombre.value.orEmpty(),
        tipo = _tipo.value,
        unidad = _unidad.value,
        plantaId = _planta.value?.id,
        existencia = existencia.value.orEmpty(),
        minimo = minimo.value.orEmpty()
    )
}
