package com.example.triplejardines7.vista.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentCrearCuentaBinding
import com.example.triplejardines7.modelo.cliente.CampoCliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.usuario.CampoUsuario
import com.example.triplejardines7.vistamodelo.auth.CrearCuentaViewModel
import com.google.android.material.snackbar.Snackbar

class CrearCuentaFragment : Fragment() {

    private var _binding: FragmentCrearCuentaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CrearCuentaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrearCuentaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // El ViewModel no puede traducir los errores sin Context: el texto se resuelve aquí.
        viewModel.erroresCliente.observe(viewLifecycleOwner) { errores ->
            binding.tilNombre.error = errores[CampoCliente.NOMBRE]?.let { getString(R.string.error_campo_obligatorio) }
            binding.tilApellidoPaterno.error =
                errores[CampoCliente.APELLIDO_PATERNO]?.let { getString(R.string.error_campo_obligatorio) }
            binding.tilTelefono.error = errores[CampoCliente.TELEFONO]?.let { getString(it.mensaje(R.string.error_telefono)) }
            binding.tilDireccion.error = errores[CampoCliente.DIRECCION]?.let { getString(R.string.error_campo_obligatorio) }
        }

        viewModel.erroresUsuario.observe(viewLifecycleOwner) { errores ->
            binding.tilNombreUsuario.error =
                errores[CampoUsuario.NOMBRE_USUARIO]?.let { getString(it.mensaje(R.string.usuario_form_error_formato_usuario)) }
            binding.tilContrasena.error =
                errores[CampoUsuario.CONTRASENA]?.let { getString(it.mensaje(R.string.usuario_form_error_contrasena)) }
        }

        viewModel.usuarioRepetido.observe(viewLifecycleOwner) { repetido ->
            if (repetido) binding.tilNombreUsuario.error = getString(R.string.usuario_form_error_repetido)
        }

        viewModel.errorInesperado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.crear_cuenta_error, Snackbar.LENGTH_LONG).show()
            }
        }

        // Ya hay sesión: el Login manda a la pantalla de inicio del rol Cliente.
        viewModel.creada.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.crear_cuenta_creada, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    @StringRes
    private fun ErrorCampo.mensaje(@StringRes formatoInvalido: Int): Int =
        if (this == ErrorCampo.FORMATO_INVALIDO) formatoInvalido else R.string.error_campo_obligatorio
}
