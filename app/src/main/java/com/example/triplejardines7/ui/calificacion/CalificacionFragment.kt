package com.example.triplejardines7.ui.calificacion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentCalificacionBinding

class CalificacionFragment : Fragment() {

    private var _binding: FragmentCalificacionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CalificacionViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalificacionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevCalificarVisita.setOnClickListener {
            findNavController().navigate(R.id.action_dev_calificacion_to_calificar_visita)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevHistorialJardinero.setOnClickListener {
            findNavController().navigate(R.id.action_dev_calificacion_to_historial_jardinero)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
