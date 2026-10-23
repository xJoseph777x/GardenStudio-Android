package com.example.triplejardines7.ui.visita

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentVisitaBinding

class VisitaFragment : Fragment() {

    private var _binding: FragmentVisitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VisitaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVisitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevNuevaVisita.setOnClickListener {
            findNavController().navigate(R.id.action_dev_visita_to_visita_form)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevRegistrarVisita.setOnClickListener {
            findNavController().navigate(R.id.action_dev_visita_to_registro_visita)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevReasignarVisita.setOnClickListener {
            findNavController().navigate(R.id.action_dev_visita_to_reasignar_visita)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
