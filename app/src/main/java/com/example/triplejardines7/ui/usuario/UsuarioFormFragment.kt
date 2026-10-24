package com.example.triplejardines7.ui.usuario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentUsuarioFormBinding
import com.example.triplejardines7.domain.CampoUsuario
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class UsuarioFormFragment : Fragment() {

    private var _binding: FragmentUsuarioFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UsuarioFormViewModel by viewModels { Factory }

    // Clientes que muestra el menú, en el mismo orden que sus textos.
    private var clientes: List<Cliente> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsuarioFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Rol: los textos necesitan Context, por eso las opciones las pone la vista.
        binding.etRol.setSimpleItems(Rol.entries.map { getString(it.textoRes()) }.toTypedArray())
        binding.etRol.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onRolSeleccionado(Rol.entries[posicion])
        }
        viewModel.rol.observe(viewLifecycleOwner) { rol ->
            rol?.let { binding.etRol.setText(getString(it.textoRes()), false) }
        }

        // Cliente ligado (solo rol Cliente): los que todavía no tienen cuenta.
        binding.etCliente.setOnItemClickListener { _, _, posicion, _ ->
            clientes.getOrNull(posicion)?.let { viewModel.onClienteSeleccionado(it) }
        }
        viewModel.clientesSinCuenta.observe(viewLifecycleOwner) { lista ->
            clientes = lista
            binding.etCliente.setSimpleItems(lista.map { it.nombres.nombreCompleto }.toTypedArray())
        }
        viewModel.cliente.observe(viewLifecycleOwner) { cliente ->
            binding.etCliente.setText(cliente?.nombres?.nombreCompleto.orEmpty(), false)
        }

        // El ViewModel no puede traducir los errores sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val errores = (state as? UsuarioFormUiState.Invalido)?.errores.orEmpty()
            CampoUsuario.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
            when (state) {
                UsuarioFormUiState.UsuarioRepetido ->
                    binding.tilNombreUsuario.error = getString(R.string.usuario_form_error_repetido)
                UsuarioFormUiState.ClienteConCuenta ->
                    binding.tilCliente.error = getString(R.string.usuario_form_error_cliente_con_cuenta)
                UsuarioFormUiState.ErrorGuardar ->
                    Snackbar.make(binding.root, R.string.usuario_form_error_guardar, Snackbar.LENGTH_LONG).show()
                else -> Unit
            }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.usuario_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun CampoUsuario.toInputLayout(): TextInputLayout = when (this) {
        CampoUsuario.NOMBRE -> binding.tilNombre
        CampoUsuario.APELLIDO_PATERNO -> binding.tilApellidoPaterno
        CampoUsuario.NOMBRE_USUARIO -> binding.tilNombreUsuario
        CampoUsuario.CONTRASENA -> binding.tilContrasena
        CampoUsuario.ROL -> binding.tilRol
        CampoUsuario.ZONA -> binding.tilZona
        CampoUsuario.CLIENTE -> binding.tilCliente
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(campo: CampoUsuario): Int = when {
        this != ErrorCampo.FORMATO_INVALIDO -> R.string.error_campo_obligatorio
        campo == CampoUsuario.NOMBRE_USUARIO -> R.string.usuario_form_error_formato_usuario
        campo == CampoUsuario.CONTRASENA -> R.string.usuario_form_error_contrasena
        else -> R.string.error_campo_obligatorio
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(UsuarioFormViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return UsuarioFormViewModel(
                AppModule.provideUsuarioRepository(),
                AppModule.provideClienteRepository()
            ) as T
        }
    }
}
