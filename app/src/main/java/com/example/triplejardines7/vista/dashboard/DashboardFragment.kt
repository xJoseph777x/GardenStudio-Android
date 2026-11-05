package com.example.triplejardines7.vista.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentDashboardBinding
import com.example.triplejardines7.vista.visita.VisitaFragment
import com.example.triplejardines7.vistamodelo.dashboard.DashboardDestino
import com.example.triplejardines7.vistamodelo.dashboard.DashboardViewModel

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (event.getContentIfNotHandled()) {
                DashboardDestino.AGENDA -> findNavController().navigate(R.id.action_dashboard_to_visita)
                DashboardDestino.POR_REGISTRAR -> findNavController().navigate(
                    R.id.action_dashboard_to_visita,
                    Bundle().apply { putBoolean(VisitaFragment.ARG_SOLO_POR_REGISTRAR, true) }
                )
                DashboardDestino.PAGOS -> findNavController().navigate(R.id.action_dashboard_to_pago)
                DashboardDestino.INVENTARIO -> findNavController().navigate(R.id.action_dashboard_to_insumo)
                DashboardDestino.PEDIDOS -> findNavController().navigate(R.id.action_dashboard_to_pedido)
                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
