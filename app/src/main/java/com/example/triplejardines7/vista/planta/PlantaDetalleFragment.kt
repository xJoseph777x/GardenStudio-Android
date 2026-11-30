package com.example.triplejardines7.vista.planta

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPlantaDetalleBinding
import com.example.triplejardines7.vista.comprimirFoto
import com.example.triplejardines7.vista.mostrarFoto
import com.example.triplejardines7.vistamodelo.planta.PlantaDetalleViewModel
import com.google.android.material.color.MaterialColors
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class PlantaDetalleFragment : Fragment() {

    private var _binding: FragmentPlantaDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantaDetalleViewModel by viewModels()

    private val elegirFoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@registerForActivityResult
        viewLifecycleOwner.lifecycleScope.launch {
            comprimirFoto(requireContext(), uri)?.let { viewModel.onFotoElegida(it) }
        }
    }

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

        viewModel.elegirFotoEvent.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }

        viewModel.fotoCambiada.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { exito ->
                if (exito) {
                    Toast.makeText(requireContext(), R.string.planta_detalle_foto_cambiada, Toast.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, R.string.planta_detalle_error_foto, Snackbar.LENGTH_LONG).show()
                }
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
}
