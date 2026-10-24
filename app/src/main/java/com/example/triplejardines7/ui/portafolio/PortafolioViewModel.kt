package com.example.triplejardines7.ui.portafolio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.PortafolioRepository
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.domain.TipoServicio
import com.example.triplejardines7.domain.TrabajoPortafolio
import com.example.triplejardines7.ui.Event
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// Trabajo con el nombre de su jardín.
data class FilaTrabajo(
    val trabajo: TrabajoPortafolio,
    val nombreJardin: String
)

sealed interface PortafolioUiState {
    object Loading : PortafolioUiState
    data class Success(val filas: List<FilaTrabajo>) : PortafolioUiState
    // porFiltro: hay trabajos, pero ninguno coincide con los filtros.
    data class Empty(val porFiltro: Boolean) : PortafolioUiState
    object Error : PortafolioUiState
}

// Portafolio general (módulo 12): registros de visita con fotos, destacados primero
// (decisión del 23/10/2026). Filtros por jardín, tipo de servicio y solo destacados.
// puedeDestacar: solo el Administrador ve el botón de destacar (fase 4).
class PortafolioViewModel(
    private val portafolioRepository: PortafolioRepository,
    private val jardinRepository: JardinRepository,
    val puedeDestacar: Boolean
) : ViewModel() {

    private val _state = MutableLiveData<PortafolioUiState>(PortafolioUiState.Loading)
    val state: LiveData<PortafolioUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PortafolioUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PortafolioUiState.Error }
    val hasEmpty: LiveData<Boolean> = _state.map { it is PortafolioUiState.Empty }
    val vacioPorFiltro: LiveData<Boolean> = _state.map { (it as? PortafolioUiState.Empty)?.porFiltro == true }

    // Jardines que tienen trabajos, para el filtro; null en los filtros = todos.
    private val _jardines = MutableLiveData<List<Jardin>>(emptyList())
    val jardines: LiveData<List<Jardin>> get() = _jardines

    private val _filtroJardin = MutableLiveData<Long?>(null)
    val filtroJardin: LiveData<Long?> get() = _filtroJardin

    private val _filtroServicio = MutableLiveData<TipoServicio?>(null)
    val filtroServicio: LiveData<TipoServicio?> get() = _filtroServicio

    private val _soloDestacados = MutableLiveData(false)
    val soloDestacados: LiveData<Boolean> get() = _soloDestacados

    private val _errorDestacarEvent = MutableLiveData<Event<Unit>>()
    val errorDestacarEvent: LiveData<Event<Unit>> get() = _errorDestacarEvent

    private var filas: List<FilaTrabajo> = emptyList()
    private var observacion: Job? = null

    init {
        cargar()
    }

    // Se actualiza sola con cada registro nuevo o cambio de destacado.
    fun cargar() {
        observacion?.cancel()
        _state.value = PortafolioUiState.Loading
        observacion = viewModelScope.launch {
            combine(
                portafolioRepository.observarTrabajos(),
                jardinRepository.observarTodosLosJardines()
            ) { trabajos, jardines ->
                val jardinPorId = jardines.associateBy { it.id }
                val filas = trabajos.map { FilaTrabajo(it, jardinPorId[it.jardinId]?.nombre.orEmpty()) }
                val conTrabajos = trabajos.map { it.jardinId }.toSet()
                filas to jardines.filter { it.id in conTrabajos }.sortedBy { it.nombre.lowercase() }
            }
                .catch { _state.value = PortafolioUiState.Error }
                .collect { (nuevas, jardinesConTrabajos) ->
                    filas = nuevas
                    _jardines.value = jardinesConTrabajos
                    publicar()
                }
        }
    }

    fun onJardinSeleccionado(jardinId: Long?) {
        _filtroJardin.value = jardinId
        republicar()
    }

    fun onServicioSeleccionado(tipo: TipoServicio?) {
        _filtroServicio.value = tipo
        republicar()
    }

    fun onSoloDestacados(solo: Boolean) {
        if (_soloDestacados.value == solo) return
        _soloDestacados.value = solo
        republicar()
    }

    fun onCambiarDestacado(trabajo: TrabajoPortafolio) {
        if (!puedeDestacar) return
        viewModelScope.launch {
            llamadaSegura { portafolioRepository.cambiarDestacado(trabajo.registroId, !trabajo.destacado) }
                .onFailure { _errorDestacarEvent.value = Event(Unit) }
        }
    }

    private fun republicar() {
        val actual = _state.value
        if (actual is PortafolioUiState.Success || actual is PortafolioUiState.Empty) publicar()
    }

    private fun publicar() {
        val jardinId = _filtroJardin.value
        val tipo = _filtroServicio.value
        val solo = _soloDestacados.value == true
        val visibles = filas.filter {
            (jardinId == null || it.trabajo.jardinId == jardinId) &&
                (tipo == null || it.trabajo.tipoServicio == tipo) &&
                (!solo || it.trabajo.destacado)
        }
        _state.value = if (visibles.isEmpty()) {
            PortafolioUiState.Empty(porFiltro = filas.isNotEmpty())
        } else {
            PortafolioUiState.Success(visibles)
        }
    }
}
