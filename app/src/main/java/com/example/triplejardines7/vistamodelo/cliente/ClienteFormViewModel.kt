package com.example.triplejardines7.vistamodelo.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.cliente.CampoCliente
import com.example.triplejardines7.modelo.cliente.DatosCliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.comun.Sexo
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

class ClienteFormViewModel : ViewModel() {

    private val repositorio = AppModule.provideClienteRepository()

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

    // En memoria se guarda al instante: nunca se ve "guardando".
    val isSaving: LiveData<Boolean> = MutableLiveData(false)

    private val _errores = MutableLiveData<Map<CampoCliente, ErrorCampo>>(emptyMap())
    val errores: LiveData<Map<CampoCliente, ErrorCampo>> get() = _errores

    private val _guardado = MutableLiveData<Event<Unit>>()
    val guardado: LiveData<Event<Unit>> get() = _guardado

    private val _errorAlGuardar = MutableLiveData<Event<Unit>>()
    val errorAlGuardar: LiveData<Event<Unit>> get() = _errorAlGuardar

    fun guardar() {
        val datos = leerDatos()
        val erroresEncontrados = datos.validar(hoy = LocalDate.now())
        _errores.value = erroresEncontrados
        if (erroresEncontrados.isNotEmpty()) return

        try {
            repositorio.agregarCliente(datos.aCliente())
            _guardado.value = Event(Unit)
        } catch (e: IllegalArgumentException) {
            _errorAlGuardar.value = Event(Unit)
        }
    }

    private fun leerDatos() = DatosCliente(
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
}
