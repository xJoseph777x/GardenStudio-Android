package com.example.triplejardines7.ui.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.domain.Jardin
import kotlinx.coroutines.launch

sealed interface JardinUiState {
    object Loading : JardinUiState
    data class Success(val jardines: List<Jardin>) : JardinUiState
    object Error : JardinUiState
}

class JardinViewModel(
    private val repository: JardinRepository,
    private val clienteId: Int
) : ViewModel() {

    private val _state = MutableLiveData<JardinUiState>(JardinUiState.Loading)
    val state: LiveData<JardinUiState> get() = _state

    val isLoading: LiveData<Boolean> = _state.map { it is JardinUiState.Loading }
    val hasError: LiveData<Boolean> = _state.map { it is JardinUiState.Error }
    val hasEmpty: LiveData<Boolean> =
        _state.map { it is JardinUiState.Success && it.jardines.isEmpty() }

    init {
        viewModelScope.launch {
            repository.obtenerJardines(clienteId).fold(
                onSuccess = { _state.value = JardinUiState.Success(it) },
                onFailure = { _state.value = JardinUiState.Error }
            )
        }
    }
}
