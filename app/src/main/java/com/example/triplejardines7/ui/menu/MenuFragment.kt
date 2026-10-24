package com.example.triplejardines7.ui.menu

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
import com.example.triplejardines7.databinding.FragmentMenuBinding
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.usuario.textoRes

class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MenuViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // El nombre del rol necesita Context: el texto se resuelve aquí.
        viewModel.rol.observe(viewLifecycleOwner) { rol ->
            binding.tvRol.text = rol?.let { getString(it.textoRes()) }.orEmpty()
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { destino ->
                findNavController().navigate(destino.toActionId())
            }
        }

        // Sin sesión o al cerrarla: al Login, sin poder regresar con Atrás.
        viewModel.sinSesionEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_menu_to_login)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun MenuDestino.toActionId(): Int = when (this) {
        MenuDestino.DASHBOARD -> R.id.action_menu_to_dashboard
        MenuDestino.CLIENTES -> R.id.action_menu_to_cliente
        MenuDestino.CATALOGO -> R.id.action_menu_to_planta
        MenuDestino.INVENTARIO -> R.id.action_menu_to_insumo
        MenuDestino.AGENDA -> R.id.action_menu_to_visita
        MenuDestino.REGISTRO_VISITA -> R.id.action_menu_to_registro_visita
        MenuDestino.PEDIDOS -> R.id.action_menu_to_pedido
        MenuDestino.PAGOS -> R.id.action_menu_to_pago
        MenuDestino.CONTRATOS -> R.id.action_menu_to_contrato
        MenuDestino.RANKING -> R.id.action_menu_to_calificacion
        MenuDestino.PORTAFOLIO -> R.id.action_menu_to_portafolio
        MenuDestino.REPORTES -> R.id.action_menu_to_reporte
        MenuDestino.PERFIL_CLIENTE -> R.id.action_menu_to_perfil_cliente
        MenuDestino.USUARIOS -> R.id.action_menu_to_usuario
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(MenuViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return MenuViewModel(AppModule.provideAuthRepository()) as T
        }
    }
}
