package com.example.triplejardines7.ui.planta

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPlantaFormBinding
import com.example.triplejardines7.domain.CampoPlanta
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.mostrarFoto
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class PlantaFormFragment : Fragment() {

    private var _binding: FragmentPlantaFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantaFormViewModel by viewModels { Factory }

    // Selector de fotos de Android: no necesita permisos de almacenamiento.
    private val elegirFoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            conservarPermiso(it)
            viewModel.onFotoElegida(it.toString())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlantaFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Sin foto elegida, la tarjeta queda vacía con su texto "Agregar foto".
        viewModel.fotoUri.observe(viewLifecycleOwner) { uri ->
            if (uri == null) {
                binding.ivFoto.setImageDrawable(null)
            } else {
                binding.ivFoto.mostrarFoto(uri, viewLifecycleOwner.lifecycleScope)
            }
        }

        viewModel.elegirFotoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }

        // El ViewModel no puede traducir los errores sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val errores = (state as? PlantaFormUiState.Invalido)?.errores.orEmpty()
            CampoPlanta.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
            if (state is PlantaFormUiState.ErrorGuardar) {
                Snackbar.make(binding.root, R.string.planta_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.planta_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Permiso de lectura permanente sobre la foto, para que siga visible después (versión 2 con Room).
    // Si el sistema no lo concede, la foto se ve igual mientras la app esté abierta.
    private fun conservarPermiso(uri: Uri) {
        try {
            requireContext().contentResolver
                .takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Sin permiso permanente: no impide usar la foto ahora.
        }
    }

    private fun CampoPlanta.toInputLayout(): TextInputLayout = when (this) {
        CampoPlanta.NOMBRE -> binding.tilNombre
        CampoPlanta.PRECIO -> binding.tilPrecio
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(campo: CampoPlanta): Int = when {
        campo == CampoPlanta.PRECIO && this == ErrorCampo.FORMATO_INVALIDO -> R.string.error_precio
        else -> R.string.error_campo_obligatorio
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(PlantaFormViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return PlantaFormViewModel(AppModule.providePlantaRepository()) as T
        }
    }
}
