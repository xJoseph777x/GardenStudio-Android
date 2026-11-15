package com.example.triplejardines7.vistamodelo.insumo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.insumo.MovimientoInsumo
import com.example.triplejardines7.modelo.insumo.TipoMovimiento
import com.example.triplejardines7.modelo.insumo.UnidadInsumo
import com.example.triplejardines7.vistamodelo.Estado

// Fila del historial: el movimiento con el nombre y la unidad de su insumo, el jardín de su
// visita si es un consumo y el nombre de quien lo hizo (null si no tiene usuario).
data class FilaMovimiento(
    val movimiento: MovimientoInsumo,
    val nombreInsumo: String,
    val unidad: UnidadInsumo,
    val jardinVisita: String? = null,
    val nombreUsuario: String? = null
)

// Historial de movimientos de todos los insumos, del más reciente al más antiguo.
class HistorialInsumoViewModel : ViewModel() {

    private val repositorio = AppModule.provideInsumoRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()

    // Tipo de movimiento elegido en el filtro; null muestra todos.
    private val _filtro = MutableLiveData<TipoMovimiento?>(null)
    val filtro: LiveData<TipoMovimiento?> get() = _filtro

    // La lista se vuelve a armar cuando cambia cualquiera de sus fuentes.
    private val _filas = MediatorLiveData<List<FilaMovimiento>>().also { filas ->
        filas.addSource(repositorio.movimientos) { armarFilas() }
        filas.addSource(repositorio.insumos) { armarFilas() }
        filas.addSource(visitaRepositorio.visitas) { armarFilas() }
        filas.addSource(jardinRepositorio.jardines) { armarFilas() }
        filas.addSource(usuarioRepositorio.usuarios) { armarFilas() }
        filas.addSource(_filtro) { armarFilas() }
    }
    val filas: LiveData<List<FilaMovimiento>> get() = _filas

    // Empieza cargando hasta que Firestore entrega los movimientos y los insumos.
    private val estado = MediatorLiveData(Estado.CARGANDO).also { datos ->
        datos.addSource(_filas) { lista -> datos.value = if (lista.isEmpty()) Estado.VACIO else Estado.CON_DATOS }
        datos.addSource(repositorio.errorAlCargar) { error -> if (error) datos.value = Estado.ERROR }
    }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasEmpty: LiveData<Boolean> = estado.map { it == Estado.VACIO }

    fun onFiltroSeleccionado(tipo: TipoMovimiento?) {
        _filtro.value = tipo
    }

    private fun armarFilas() {
        val movimientos = repositorio.movimientos.value ?: return
        val insumos = repositorio.insumos.value ?: return
        val insumoPorId = insumos.associateBy { it.id }
        val visitaPorId = visitaRepositorio.visitas.value.orEmpty().associateBy { it.id }
        val jardinPorId = jardinRepositorio.jardines.value.orEmpty().associateBy { it.id }
        val usuarioPorId = usuarioRepositorio.usuarios.value.orEmpty().associateBy { it.id }
        val tipo = _filtro.value

        _filas.value = movimientos
            .filter { tipo == null || it.tipo == tipo }
            .mapNotNull { movimiento ->
                insumoPorId[movimiento.insumoId]?.let { insumo ->
                    val jardin = movimiento.visitaId
                        ?.let { visitaPorId[it] }
                        ?.let { jardinPorId[it.jardinId] }
                    val usuario = movimiento.usuarioId?.let { usuarioPorId[it] }
                    FilaMovimiento(
                        movimiento, insumo.nombre, insumo.unidad, jardin?.nombre, usuario?.nombres?.nombreCompleto
                    )
                }
            }
    }
}
