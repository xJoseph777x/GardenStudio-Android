package com.example.triplejardines7.ui.planta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.Planta
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface PlantaDetalleUiState {
    object Loading : PlantaDetalleUiState
    data class Success(val planta: Planta) : PlantaDetalleUiState
    object Error : PlantaDetalleUiState
}

// Datos y guía de cuidado de la planta (módulo 5). La disponibilidad llega con el inventario (módulo 6).
class PlantaDetalleViewModel(
    private val repository: PlantaRepository,
    private val plantaId: Long
) : ViewModel() {

    private val _state = MutableLiveData<PlantaDetalleUiState>(PlantaDetalleUiState.Loading)
    val state: LiveData<PlantaDetalleUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is PlantaDetalleUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is PlantaDetalleUiState.Error }
    val hasPlanta: LiveData<Boolean> = _state.map { it is PlantaDetalleUiState.Success }

    private val planta: LiveData<Planta?> = _state.map { (it as? PlantaDetalleUiState.Success)?.planta }

    val nombre: LiveData<String> = planta.map { it?.nombre.orEmpty() }
    val precio: LiveData<String> = planta.map { p -> p?.let { Dinero.formatear(it.precioCentavos) }.orEmpty() }
    val cuidados: LiveData<String> = planta.map { it?.cuidados.orEmpty() }
    val riego: LiveData<String> = planta.map { it?.riego.orEmpty() }
    val poda: LiveData<String> = planta.map { it?.poda.orEmpty() }
    val fertilizacion: LiveData<String> = planta.map { it?.fertilizacion.orEmpty() }

    // Cada dato de la guía que falta se oculta con su etiqueta; sin ninguno, se oculta la sección.
    val tieneCuidados: LiveData<Boolean> = cuidados.map { it.isNotEmpty() }
    val tieneRiego: LiveData<Boolean> = riego.map { it.isNotEmpty() }
    val tienePoda: LiveData<Boolean> = poda.map { it.isNotEmpty() }
    val tieneFertilizacion: LiveData<Boolean> = fertilizacion.map { it.isNotEmpty() }
    val tieneGuia: LiveData<Boolean> = planta.map { p ->
        p != null && listOf(p.cuidados, p.riego, p.poda, p.fertilizacion).any { !it.isNullOrEmpty() }
    }

    init {
        cargar()
    }

    fun cargar() {
        _state.value = PlantaDetalleUiState.Loading
        viewModelScope.launch {
            llamadaSegura { repository.obtenerPlanta(plantaId) }.fold(
                onSuccess = { _state.value = PlantaDetalleUiState.Success(it) },
                onFailure = { _state.value = PlantaDetalleUiState.Error }
            )
        }
    }
}
