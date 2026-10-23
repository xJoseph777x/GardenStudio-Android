package com.example.triplejardines7.ui.pago

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPagoBinding

class PagoFragment : Fragment() {

    private var _binding: FragmentPagoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PagoViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPagoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevContratos.setOnClickListener {
            findNavController().navigate(R.id.action_dev_pago_to_contrato)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevEstadoCuenta.setOnClickListener {
            findNavController().navigate(R.id.action_dev_pago_to_estado_cuenta)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevNuevoPago.setOnClickListener {
            findNavController().navigate(R.id.action_dev_pago_to_pago_form)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
