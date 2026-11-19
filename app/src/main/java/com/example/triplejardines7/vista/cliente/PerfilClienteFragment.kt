package com.example.triplejardines7.vista.cliente

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPerfilClienteBinding
import com.example.triplejardines7.vista.calificacion.PorCalificarFragment
import com.example.triplejardines7.vista.jardin.JardinFragment
import com.example.triplejardines7.vista.mensaje.MensajesFragment
import com.example.triplejardines7.vista.pago.EstadoCuentaFragment
import com.example.triplejardines7.vista.pedido.PedidoFragment
import com.example.triplejardines7.vista.portafolio.PortafolioClienteFragment
import com.example.triplejardines7.vistamodelo.cliente.PerfilClienteViewModel
import com.example.triplejardines7.vistamodelo.cliente.PerfilDestino

class PerfilClienteFragment : Fragment() {

    private var _binding: FragmentPerfilClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PerfilClienteViewModel by viewModels()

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
                    Bundle().apply { putInt(PortafolioClienteFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.MIS_PEDIDOS -> navController.navigate(
                    R.id.action_perfil_cliente_to_pedido,
                    Bundle().apply { putInt(PedidoFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.ESTADO_CUENTA -> navController.navigate(
                    R.id.action_perfil_cliente_to_estado_cuenta,
                    Bundle().apply { putInt(EstadoCuentaFragment.ARG_CLIENTE_ID, clienteId) }
                )
                // Sus jardines: cada detalle tiene el historial de mantenimiento.
                PerfilDestino.HISTORIAL -> navController.navigate(
                    R.id.action_perfil_cliente_to_jardin,
                    Bundle().apply { putInt(JardinFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.CALIFICAR -> navController.navigate(
                    R.id.action_perfil_cliente_to_por_calificar,
                    Bundle().apply { putInt(PorCalificarFragment.ARG_CLIENTE_ID, clienteId) }
                )
                PerfilDestino.CATALOGO -> navController.navigate(R.id.action_perfil_cliente_to_planta)
                PerfilDestino.MENSAJES -> navController.navigate(
                    R.id.action_perfil_cliente_to_mensajes,
                    Bundle().apply { putInt(MensajesFragment.ARG_CLIENTE_ID, clienteId) }
                )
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
}
