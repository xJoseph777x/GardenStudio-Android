package com.example.triplejardines7.ui.insumo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentInsumoBinding

class InsumoFragment : Fragment() {

    private var _binding: FragmentInsumoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InsumoViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInsumoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevHistorial.setOnClickListener {
            findNavController().navigate(R.id.action_dev_insumo_to_historial_insumo)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevNuevoInsumo.setOnClickListener {
            findNavController().navigate(R.id.action_dev_insumo_to_insumo_form)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
