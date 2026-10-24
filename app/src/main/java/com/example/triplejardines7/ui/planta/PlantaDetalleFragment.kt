package com.example.triplejardines7.ui.planta

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPlantaDetalleBinding
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.mostrarFoto
import com.google.android.material.color.MaterialColors

class PlantaDetalleFragment : Fragment() {

    private var _binding: FragmentPlantaDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantaDetalleViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlantaDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // La foto y el texto de la temporada los pone la vista: necesitan Context.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (state is PlantaDetalleUiState.Success) {
                binding.ivFoto.mostrarFoto(state.planta.fotoUri, viewLifecycleOwner.lifecycleScope)
                binding.tvTemporada.text = getString(
                    R.string.planta_temporada,
                    getString(state.planta.temporada.textoRes())
                )
            }
        }

        viewModel.disponibilidad.observe(viewLifecycleOwner) { disponibilidad ->
            disponibilidad?.let {
                binding.tvDisponibilidad.setText(it.textoRes())
                binding.tvDisponibilidad.setTextColor(
                    MaterialColors.getColor(binding.tvDisponibilidad, it.colorAttr())
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_PLANTA_ID = "plantaId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(PlantaDetalleViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para PlantaDetalleFragment")
            val plantaId = args.getLong(ARG_PLANTA_ID)
            return PlantaDetalleViewModel(
                AppModule.providePlantaRepository(),
                AppModule.provideInsumoRepository(),
                plantaId
            ) as T
        }
    }
}
