package com.example.triplejardines7.vista.jardin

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
import com.example.triplejardines7.databinding.FragmentJardinFormBinding
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.jardin.CampoJardin
import com.example.triplejardines7.vistamodelo.jardin.JardinFormViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class JardinFormFragment : Fragment() {

    private var _binding: FragmentJardinFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JardinFormViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJardinFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        viewModel.prepararAlta(requireArguments().getInt(ARG_CLIENTE_ID))

        viewModel.errores.observe(viewLifecycleOwner) { errores ->
            CampoJardin.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
        }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.jardin_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.jardin_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun CampoJardin.toInputLayout(): TextInputLayout = when (this) {
        CampoJardin.NOMBRE -> binding.tilNombre
        CampoJardin.DIRECCION -> binding.tilDireccion
        CampoJardin.ZONA -> binding.tilZona
        CampoJardin.SUPERFICIE -> binding.tilSuperficie
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(campo: CampoJardin): Int = when {
        campo == CampoJardin.SUPERFICIE && this == ErrorCampo.FORMATO_INVALIDO -> R.string.error_superficie
        else -> R.string.error_campo_obligatorio
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
    }
}
