package com.example.triplejardines7.vista.usuario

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
import com.example.triplejardines7.databinding.FragmentUsuarioFormBinding
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.usuario.CampoUsuario
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.vistamodelo.usuario.ErrorAlGuardarUsuario
import com.example.triplejardines7.vistamodelo.usuario.UsuarioFormViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class UsuarioFormFragment : Fragment() {

    private var _binding: FragmentUsuarioFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UsuarioFormViewModel by viewModels()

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
        viewModel.errores.observe(viewLifecycleOwner) { errores ->
            CampoUsuario.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { error ->
            when (error) {
                ErrorAlGuardarUsuario.USUARIO_REPETIDO ->
                    binding.tilNombreUsuario.error = getString(R.string.usuario_form_error_repetido)
                ErrorAlGuardarUsuario.CLIENTE_CON_CUENTA ->
                    binding.tilCliente.error = getString(R.string.usuario_form_error_cliente_con_cuenta)
                null -> Unit
            }
        }

        viewModel.errorInesperado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.usuario_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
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
}
