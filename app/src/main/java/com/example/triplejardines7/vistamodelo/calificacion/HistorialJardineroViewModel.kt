package com.example.triplejardines7.vistamodelo.calificacion

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.calificacion.Calificacion
import com.example.triplejardines7.modelo.calificacion.promedioCentesimas
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.vistamodelo.Estado
import java.time.LocalDate

// Calificación recibida, con la fecha y el jardín de su visita.
data class FilaCalificacionJardinero(
    val calificacion: Calificacion,
    val fechaVisita: LocalDate?,
    val nombreJardin: String
)

// Historial de un jardinero: promedio, cantidad de calificaciones, visitas realizadas y sus
// calificaciones por fecha de la visita, de la más reciente a la más antigua.
class HistorialJardineroViewModel : ViewModel() {

    private val calificacionRepositorio = AppModule.provideCalificacionRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val jardinRepositorio = AppModule.provideJardinRepository()
    private val usuarioRepositorio = AppModule.provideUsuarioRepository()
    private var jardineroId = 0

    private val estado = MutableLiveData(Estado.CARGANDO)
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasJardinero: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    // Resumen.
    private val _nombreJardinero = MutableLiveData("")
    val nombreJardinero: LiveData<String> get() = _nombreJardinero
    private val _promedio = MutableLiveData<Int?>(null)
    val tienePromedio: LiveData<Boolean> = _promedio.map { it != null }
    val promedioTexto: LiveData<String> = _promedio.map { it?.let { promedio -> formatearPromedio(promedio) }.orEmpty() }
    val promedioEstrellas: LiveData<Float> = _promedio.map { (it ?: 0) / 100f }
    private val _cantidad = MutableLiveData(0)
    val cantidad: LiveData<Int> get() = _cantidad
    private val _visitasRealizadas = MutableLiveData(0)
    val visitasRealizadas: LiveData<Int> get() = _visitasRealizadas

    // Se vuelve a armar cuando cambia cualquiera de sus fuentes (por ejemplo, una calificación nueva).
    private val _filas = MediatorLiveData<List<FilaCalificacionJardinero>>().also { filas ->
        filas.addSource(calificacionRepositorio.calificaciones) { armarHistorial() }
        filas.addSource(visitaRepositorio.visitas) { armarHistorial() }
        filas.addSource(jardinRepositorio.jardines) { armarHistorial() }
    }
    val filas: LiveData<List<FilaCalificacionJardinero>> get() = _filas
    val sinCalificaciones: LiveData<Boolean> = filas.map { it.isEmpty() }

    fun mostrarJardinero(id: Int) {
        if (id == jardineroId) return
        jardineroId = id

        val jardinero = usuarioRepositorio.buscarJardinero(id)
        if (jardinero == null) {
            estado.value = Estado.ERROR
            return
        }
        _nombreJardinero.value = jardinero.nombre
        estado.value = Estado.CON_DATOS
        armarHistorial()
    }

    private fun armarHistorial() {
        if (jardineroId == 0) return
        val calificaciones = calificacionRepositorio.calificaciones.value ?: return
        val visitas = visitaRepositorio.visitas.value ?: return

        val suyas = calificaciones.filter { it.jardineroId == jardineroId }
        val visitaPorId = visitas.associateBy { it.id }
        val jardinPorId = jardinRepositorio.jardines.value.orEmpty().associateBy { it.id }

        val filas = suyas
            .map { calificacion ->
                val visita = visitaPorId[calificacion.visitaId]
                FilaCalificacionJardinero(
                    calificacion = calificacion,
                    fechaVisita = visita?.fecha,
                    nombreJardin = visita?.let { jardinPorId[it.jardinId] }?.nombre.orEmpty()
                )
            }
            .sortedWith(
                compareByDescending<FilaCalificacionJardinero> { it.fechaVisita }
                    .thenByDescending { it.calificacion.fechaHora }
            )

        _promedio.value = suyas.promedioCentesimas()
        _cantidad.value = filas.size
        _visitasRealizadas.value = visitas.count { it.jardineroId == jardineroId && it.estado == EstadoVisita.REALIZADA }
        _filas.value = filas
    }
}
