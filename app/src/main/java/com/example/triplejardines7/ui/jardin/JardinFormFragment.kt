package com.example.triplejardines7.ui.jardin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentJardinFormBinding
import com.example.triplejardines7.domain.CampoJardin
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class JardinFormFragment : Fragment() {

    private var _binding: FragmentJardinFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JardinFormViewModel by viewModels { Factory }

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

        // El ViewModel no puede traducir los errores sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val errores = (state as? JardinFormUiState.Invalido)?.errores.orEmpty()
            CampoJardin.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
            if (state is JardinFormUiState.ErrorGuardar) {
                Snackbar.make(binding.root, R.string.jardin_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.jardin_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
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

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(JardinFormViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para JardinFormFragment")
            val clienteId = args.getLong(ARG_CLIENTE_ID)
            return JardinFormViewModel(AppModule.provideJardinRepository(), clienteId) as T
        }
    }
}
