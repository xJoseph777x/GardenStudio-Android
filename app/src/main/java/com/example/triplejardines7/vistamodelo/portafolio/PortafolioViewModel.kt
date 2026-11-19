package com.example.triplejardines7.vistamodelo.portafolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.FotoRepository
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.portafolio.TrabajoPortafolio
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event

// Trabajo con el nombre de su jardín y sus fotos (null si no tiene o mientras llegan).
data class FilaTrabajo(
    val trabajo: TrabajoPortafolio,
    val nombreJardin: String,
    val fotoAntes: ByteArray?,
    val fotoDespues: ByteArray?
)

// Portafolio general: registros de visita con fotos, destacados primero. Filtros por jardín, tipo de
// servicio y solo destacados. Solo el Administrador ve el botón de destacar.
class PortafolioViewModel : ViewModel() {

    private val repositorio = AppModule.providePortafolioRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val fotoRepositorio = AppModule.provideFotoRepository()

    val puedeDestacar: Boolean = AppModule.provideAuthRepository().sesion.value?.rol == Rol.ADMINISTRADOR

    private val _filtroJardin = MutableLiveData<Int?>(null)
    val filtroJardin: LiveData<Int?> get() = _filtroJardin

    private val _filtroServicio = MutableLiveData<TipoServicio?>(null)
    val filtroServicio: LiveData<TipoServicio?> get() = _filtroServicio

    private val _soloDestacados = MutableLiveData(false)
    val soloDestacados: LiveData<Boolean> get() = _soloDestacados

    // Jardines que tienen trabajos, para el filtro.
    private val _jardines = MutableLiveData<List<Jardin>>(emptyList())
    val jardines: LiveData<List<Jardin>> get() = _jardines

    // Hay trabajos, pero ninguno coincide con los filtros.
    private val _vacioPorFiltro = MutableLiveData(false)
    val vacioPorFiltro: LiveData<Boolean> get() = _vacioPorFiltro

    // La lista se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _filas = MediatorLiveData<List<FilaTrabajo>>().also { filas ->
        filas.addSource(repositorio.trabajos) { armarFilas() }
        filas.addSource(jardinRepositorio.jardines) { armarFilas() }
        filas.addSource(_filtroJardin) { armarFilas() }
        filas.addSource(_filtroServicio) { armarFilas() }
        filas.addSource(_soloDestacados) { armarFilas() }
        filas.addSource(fotoRepositorio.fotos) { armarFilas() }
    }
    val filas: LiveData<List<FilaTrabajo>> get() = _filas

    // Empieza cargando hasta que Firestore entrega los datos.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    private val _errorAlDestacar = MutableLiveData<Event<Unit>>()
    val errorAlDestacar: LiveData<Event<Unit>> get() = _errorAlDestacar

    fun onJardinSeleccionado(jardinId: Int?) {
        _filtroJardin.value = jardinId
    }

    fun onServicioSeleccionado(tipo: TipoServicio?) {
        _filtroServicio.value = tipo
    }

    fun onSoloDestacados(solo: Boolean) {
        if (_soloDestacados.value != solo) _soloDestacados.value = solo
    }

    fun onCambiarDestacado(trabajo: TrabajoPortafolio) {
        if (!puedeDestacar) return
        try {
            repositorio.cambiarDestacado(trabajo.registroId, !trabajo.destacado)
        } catch (e: Exception) {
            _errorAlDestacar.value = Event(Unit)
        }
    }

    private fun armarFilas() {
        // Todavía no llegan de Firestore.
        val trabajos = repositorio.trabajos.value ?: return
        val jardinesConNombre = jardinRepositorio.jardines.value ?: return
        val jardinPorId = jardinesConNombre.associateBy { it.id }
        val jardinElegido = _filtroJardin.value
        val servicioElegido = _filtroServicio.value
        val soloDestacados = _soloDestacados.value == true

        val conTrabajos = trabajos.map { it.jardinId }.toSet()
        _jardines.value = jardinesConNombre.filter { it.id in conTrabajos }.sortedBy { it.nombre.lowercase() }

        // Solo se piden las fotos de los trabajos que se ven.
        val visibles = trabajos
            .filter {
                (jardinElegido == null || it.jardinId == jardinElegido) &&
                    (servicioElegido == null || it.tipoServicio == servicioElegido) &&
                    (!soloDestacados || it.destacado)
            }
            .map { filaTrabajo(it, jardinPorId[it.jardinId]?.nombre.orEmpty(), fotoRepositorio) }
        _vacioPorFiltro.value = visibles.isEmpty() && trabajos.isNotEmpty()
        _filas.value = visibles
    }
}

// También la usa "Mi jardín" (PortafolioClienteViewModel).
fun filaTrabajo(trabajo: TrabajoPortafolio, nombreJardin: String, fotoRepositorio: FotoRepository) = FilaTrabajo(
    trabajo = trabajo,
    nombreJardin = nombreJardin,
    fotoAntes = fotoRepositorio.buscarFoto(trabajo.fotoAntes),
    fotoDespues = fotoRepositorio.buscarFoto(trabajo.fotoDespues)
)
