package com.example.triplejardines7.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentDashboardBinding
import com.example.triplejardines7.ui.AppModule

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels { Factory }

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

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevClientes.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_cliente)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevCatalogo.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_planta)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevInventario.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_insumo)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevAgenda.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_visita)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevPedidos.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_pedido)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevPagos.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_pago)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevRanking.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_calificacion)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevPortafolio.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_portafolio)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevReportes.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_reporte)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevMenu.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_menu)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevPerfilCliente.setOnClickListener {
            findNavController().navigate(R.id.action_dev_dashboard_to_perfil_cliente)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return DashboardViewModel(AppModule.provideDashboardRepository()) as T
        }
    }
}
