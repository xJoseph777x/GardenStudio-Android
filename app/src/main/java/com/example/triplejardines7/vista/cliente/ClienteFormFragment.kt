package com.example.triplejardines7.vista.cliente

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
import com.example.triplejardines7.databinding.FragmentClienteFormBinding
import com.example.triplejardines7.modelo.cliente.CampoCliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.vistamodelo.cliente.ClienteFormViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class ClienteFormFragment : Fragment() {

    private var _binding: FragmentClienteFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClienteFormViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClienteFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        viewModel.errores.observe(viewLifecycleOwner) { errores ->
            CampoCliente.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
        }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.cliente_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.cliente_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun CampoCliente.toInputLayout(): TextInputLayout = when (this) {
        CampoCliente.NOMBRE -> binding.tilNombre
        CampoCliente.APELLIDO_PATERNO -> binding.tilApellidoPaterno
        CampoCliente.CURP -> binding.tilCurp
        CampoCliente.RFC -> binding.tilRfc
        CampoCliente.FECHA_NACIMIENTO -> binding.tilFechaNacimiento
        CampoCliente.CORREO -> binding.tilCorreo
        CampoCliente.TELEFONO -> binding.tilTelefono
        CampoCliente.DIRECCION -> binding.tilDireccion
        CampoCliente.CODIGO_POSTAL -> binding.tilCodigoPostal
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(campo: CampoCliente): Int = when (this) {
        ErrorCampo.OBLIGATORIO -> R.string.error_campo_obligatorio
        ErrorCampo.FECHA_FUTURA -> R.string.error_fecha_futura
        ErrorCampo.FORMATO_INVALIDO -> when (campo) {
            CampoCliente.CURP -> R.string.error_curp
            CampoCliente.RFC -> R.string.error_rfc
            CampoCliente.FECHA_NACIMIENTO -> R.string.error_fecha
            CampoCliente.CORREO -> R.string.error_correo
            CampoCliente.TELEFONO -> R.string.error_telefono
            CampoCliente.CODIGO_POSTAL -> R.string.error_codigo_postal
            CampoCliente.NOMBRE,
            CampoCliente.APELLIDO_PATERNO,
            CampoCliente.DIRECCION -> R.string.error_campo_obligatorio
        }
    }
}
