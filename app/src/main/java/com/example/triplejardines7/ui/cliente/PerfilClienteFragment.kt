package com.example.triplejardines7.ui.cliente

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
import com.example.triplejardines7.databinding.FragmentPerfilClienteBinding
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.calificacion.PorCalificarFragment
import com.example.triplejardines7.ui.jardin.JardinFragment
import com.example.triplejardines7.ui.pago.EstadoCuentaFragment
import com.example.triplejardines7.ui.pedido.PedidoFragment
import com.example.triplejardines7.ui.portafolio.PortafolioClienteFragment

class PerfilClienteFragment : Fragment() {

    private var _binding: FragmentPerfilClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PerfilClienteViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilClienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            val (destino, clienteId) = event.getContentIfNotHandled() ?: return@observe
            val navController = findNavController()
            when (destino) {
                PerfilDestino.MI_JARDIN -> navController.navigate(
                    R.id.action_perfil_cliente_to_portafolio_cliente,
                    Bundle().apply { putLong(PortafolioClienteFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.MIS_PEDIDOS -> navController.navigate(
                    R.id.action_perfil_cliente_to_pedido,
                    Bundle().apply { putLong(PedidoFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.ESTADO_CUENTA -> navController.navigate(
                    R.id.action_perfil_cliente_to_estado_cuenta,
                    Bundle().apply { putLong(EstadoCuentaFragment.ARG_CLIENTE_ID, clienteId) }
                )
                // Sus jardines: cada detalle tiene el historial de mantenimiento.
                PerfilDestino.HISTORIAL -> navController.navigate(
                    R.id.action_perfil_cliente_to_jardin,
                    Bundle().apply { putLong(JardinFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.CALIFICAR -> navController.navigate(
                    R.id.action_perfil_cliente_to_por_calificar,
                    Bundle().apply { putLong(PorCalificarFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.CATALOGO -> navController.navigate(R.id.action_perfil_cliente_to_planta)
            }
        }

        // Sin sesión o al cerrarla: al Login, sin poder regresar con Atrás.
        viewModel.sinSesionEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_perfil_cliente_to_login)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(PerfilClienteViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return PerfilClienteViewModel(
                AppModule.provideAuthRepository(),
                AppModule.provideClienteRepository()
            ) as T
        }
    }
}
