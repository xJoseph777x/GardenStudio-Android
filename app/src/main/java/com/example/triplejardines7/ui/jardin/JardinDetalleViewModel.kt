package com.example.triplejardines7.ui.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.ui.llamadaSegura
import kotlinx.coroutines.launch

sealed interface JardinDetalleUiState {
    object Loading : JardinDetalleUiState
    data class Success(val jardin: Jardin, val nombreCliente: String) : JardinDetalleUiState
    object Error : JardinDetalleUiState
}

// Datos y características del jardín (módulo 4). El historial de mantenimiento llega con el módulo 8.
class JardinDetalleViewModel(
    private val jardinRepository: JardinRepository,
    private val clienteRepository: ClienteRepository,
    private val jardinId: Long
) : ViewModel() {

    private val _state = MutableLiveData<JardinDetalleUiState>(JardinDetalleUiState.Loading)
    val state: LiveData<JardinDetalleUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is JardinDetalleUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is JardinDetalleUiState.Error }
    val hasJardin: LiveData<Boolean> = _state.map { it is JardinDetalleUiState.Success }

    private val exito: LiveData<JardinDetalleUiState.Success?> =
        _state.map { it as? JardinDetalleUiState.Success }

    val nombre: LiveData<String> = exito.map { it?.jardin?.nombre.orEmpty() }
    val direccion: LiveData<String> = exito.map { it?.jardin?.direccion.orEmpty() }
    val nombreCliente: LiveData<String> = exito.map { it?.nombreCliente.orEmpty() }
    val zona: LiveData<String> = exito.map { it?.jardin?.zona.orEmpty() }
    val superficie: LiveData<String> = exito.map { it?.jardin?.superficieM2?.let(::formatearSuperficie).orEmpty() }
    val descripcion: LiveData<String> = exito.map { it?.jardin?.descripcion.orEmpty() }

    // Los datos opcionales que faltan se ocultan.
    val tieneCliente: LiveData<Boolean> = nombreCliente.map { it.isNotEmpty() }
    val tieneSuperficie: LiveData<Boolean> = superficie.map { it.isNotEmpty() }
    val tieneDescripcion: LiveData<Boolean> = descripcion.map { it.isNotEmpty() }

    init {
        cargar()
    }

    fun cargar() {
        _state.value = JardinDetalleUiState.Loading
        viewModelScope.launch {
            llamadaSegura { jardinRepository.obtenerJardin(jardinId) }.fold(
                onSuccess = { jardin ->
                    // Si el cliente no se encuentra, el jardín se muestra igual, sin su nombre.
                    val nombreCliente = llamadaSegura { clienteRepository.obtenerCliente(jardin.clienteId) }
                        .getOrNull()?.nombres?.nombreCompleto.orEmpty()
                    _state.value = JardinDetalleUiState.Success(jardin, nombreCliente)
                },
                onFailure = { _state.value = JardinDetalleUiState.Error }
            )
        }
    }

    // 250.0 se muestra como "250" y 80.5 como "80.5".
    private fun formatearSuperficie(metros: Double): String =
        if (metros % 1.0 == 0.0) metros.toLong().toString() else metros.toString()
}
