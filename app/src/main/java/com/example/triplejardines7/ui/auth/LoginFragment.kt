package com.example.triplejardines7.ui.auth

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
import com.example.triplejardines7.databinding.FragmentLoginBinding
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.ui.AppModule

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels { Factory }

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

        // El ViewModel no puede traducir el error sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (state is LoginUiState.Error) {
                binding.tvError.text = getString(state.error.toMessageRes())
            }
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

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return LoginViewModel(AppModule.provideAuthRepository()) as T
        }
    }
}
