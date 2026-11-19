package com.example.triplejardines7.vista.planta

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPlantaDetalleBinding
import com.example.triplejardines7.vista.mostrarFoto
import com.example.triplejardines7.vistamodelo.planta.PlantaDetalleViewModel
import com.google.android.material.color.MaterialColors

class PlantaDetalleFragment : Fragment() {

    private var _binding: FragmentPlantaDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantaDetalleViewModel by viewModels()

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
        viewModel.mostrarPlanta(requireArguments().getInt(ARG_PLANTA_ID))

        // La foto y el texto de la temporada los pone la vista: necesitan Context.
        viewModel.foto.observe(viewLifecycleOwner) { foto ->
            binding.ivFoto.mostrarFoto(foto, viewLifecycleOwner.lifecycleScope)
        }
        viewModel.planta.observe(viewLifecycleOwner) { planta ->
            if (planta != null) {
                binding.tvTemporada.text = getString(
                    R.string.planta_temporada,
                    getString(planta.temporada.textoRes())
                )
            }
        }

        viewModel.disponibilidad.observe(viewLifecycleOwner) { disponibilidad ->
            binding.tvDisponibilidad.setText(disponibilidad.textoRes())
            binding.tvDisponibilidad.setTextColor(
                MaterialColors.getColor(binding.tvDisponibilidad, disponibilidad.colorAttr())
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_PLANTA_ID = "plantaId"
    }
}
