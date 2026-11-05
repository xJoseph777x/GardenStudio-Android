package com.example.triplejardines7.vista.insumo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentMovimientoInsumoBinding
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.insumo.TipoMovimiento
import com.example.triplejardines7.vistamodelo.insumo.MovimientoInsumoViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

// Ventana inferior que se abre al tocar un insumo de la lista (destino <dialog> del grafo).
class MovimientoInsumoFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentMovimientoInsumoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovimientoInsumoViewModel by viewModels()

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
        viewModel.mostrarInsumo(requireArguments().getInt(ARG_INSUMO_ID))

        // La existencia con su unidad necesita los recursos: la escribe la vista.
        viewModel.insumo.observe(viewLifecycleOwner) { insumo ->
            binding.tvExistencia.text = insumo?.let {
                getString(
                    R.string.movimiento_insumo_existencia,
                    resources.cantidadConUnidad(it.unidad, it.existencia)
                )
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            binding.tilCantidad.error = error?.let { getString(it.toMessageRes()) }
        }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.movimiento_insumo_guardado, Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.movimiento_insumo_error_guardar, Toast.LENGTH_LONG).show()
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
}
