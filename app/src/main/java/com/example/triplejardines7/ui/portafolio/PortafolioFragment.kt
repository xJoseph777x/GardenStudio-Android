package com.example.triplejardines7.ui.portafolio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPortafolioBinding

class PortafolioFragment : Fragment() {

    private var _binding: FragmentPortafolioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PortafolioViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPortafolioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevPortafolioCliente.setOnClickListener {
            findNavController().navigate(R.id.action_dev_portafolio_to_portafolio_cliente)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
