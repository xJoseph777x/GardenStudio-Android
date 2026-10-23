package com.example.triplejardines7.ui.planta

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPlantaBinding

class PlantaFragment : Fragment() {

    private var _binding: FragmentPlantaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlantaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevDetallePlanta.setOnClickListener {
            findNavController().navigate(R.id.action_dev_planta_to_planta_detalle)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevNuevaPlanta.setOnClickListener {
            findNavController().navigate(R.id.action_dev_planta_to_planta_form)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
