package com.example.triplejardines7.vista.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentLoginBinding
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.vistamodelo.auth.LoginError
import com.example.triplejardines7.vistamodelo.auth.LoginViewModel

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        binding.btnCrearCuenta.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_crear_cuenta)
        }

        // El ViewModel no puede traducir el error sin Context: el texto se resuelve aquí.
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) binding.tvError.text = getString(error.toMessageRes())
        }

        // Pantalla de inicio por rol (fase 4): el Cliente entra a su perfil; los demás, al menú.
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { rol ->
                val accion = if (rol == Rol.CLIENTE) R.id.action_login_to_perfil_cliente else R.id.action_login_to_menu
                findNavController().navigate(accion)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun LoginError.toMessageRes(): Int = when (this) {
        LoginError.CAMPOS_VACIOS -> R.string.error_login_campos_obligatorios
        LoginError.CREDENCIALES_INVALIDAS -> R.string.error_login_credenciales
    }
}
