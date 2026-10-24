package com.example.triplejardines7.ui.insumo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentMovimientoInsumoBinding
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.TipoMovimiento
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

// Ventana inferior que se abre al tocar un insumo de la lista (destino <dialog> del grafo).
class MovimientoInsumoFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentMovimientoInsumoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovimientoInsumoViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovimientoInsumoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // La existencia con su unidad necesita los recursos: la escribe la vista.
        viewModel.insumo.observe(viewLifecycleOwner) { insumo ->
            binding.tvExistencia.text = insumo?.let {
                getString(
                    R.string.movimiento_insumo_existencia,
                    resources.cantidadConUnidad(it.unidad, it.existencia)
                )
            }
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.tilCantidad.error = (state as? MovimientoInsumoUiState.Invalido)
                ?.let { getString(it.error.toMessageRes()) }
            if (state is MovimientoInsumoUiState.ErrorGuardar) {
                Toast.makeText(requireContext(), R.string.movimiento_insumo_error_guardar, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.movimiento_insumo_guardado, Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun ErrorCampo.toMessageRes(): Int = when {
        this == ErrorCampo.OBLIGATORIO -> R.string.error_campo_obligatorio
        viewModel.tipo.value == TipoMovimiento.AJUSTE -> R.string.error_cantidad_ajuste
        else -> R.string.error_cantidad_entrada
    }

    companion object {
        const val ARG_INSUMO_ID = "insumoId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(MovimientoInsumoViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para MovimientoInsumoFragment")
            val insumoId = args.getLong(ARG_INSUMO_ID)
            return MovimientoInsumoViewModel(AppModule.provideInsumoRepository(), insumoId) as T
        }
    }
}
