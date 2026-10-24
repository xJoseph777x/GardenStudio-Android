package com.example.triplejardines7.ui.insumo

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
import com.example.triplejardines7.databinding.FragmentInsumoFormBinding
import com.example.triplejardines7.domain.CampoInsumo
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Planta
import com.example.triplejardines7.domain.TipoInsumo
import com.example.triplejardines7.domain.UnidadInsumo
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class InsumoFormFragment : Fragment() {

    private var _binding: FragmentInsumoFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InsumoFormViewModel by viewModels { Factory }

    // Plantas que muestra el menú desplegable, en el mismo orden que sus opciones.
    private var plantas: List<Planta> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInsumoFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Opciones de los menús: los textos necesitan Context, por eso los pone la vista.
        binding.etTipo.setSimpleItems(TipoInsumo.entries.map { getString(it.textoRes()) }.toTypedArray())
        binding.etTipo.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onTipoSeleccionado(TipoInsumo.entries[posicion])
        }
        binding.etUnidad.setSimpleItems(UnidadInsumo.entries.map { getString(it.textoRes()) }.toTypedArray())
        binding.etUnidad.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onUnidadSeleccionada(UnidadInsumo.entries[posicion])
        }
        binding.etPlanta.setOnItemClickListener { _, _, posicion, _ ->
            plantas.getOrNull(posicion)?.let { viewModel.onPlantaSeleccionada(it) }
        }

        viewModel.plantas.observe(viewLifecycleOwner) { lista ->
            plantas = lista
            binding.etPlanta.setSimpleItems(lista.map { it.nombre }.toTypedArray())
        }

        // El texto elegido se vuelve a poner desde el ViewModel (por ejemplo, al girar la pantalla).
        viewModel.tipo.observe(viewLifecycleOwner) { tipo ->
            tipo?.let { binding.etTipo.setText(getString(it.textoRes()), false) }
        }
        viewModel.unidad.observe(viewLifecycleOwner) { unidad ->
            unidad?.let { binding.etUnidad.setText(getString(it.textoRes()), false) }
        }
        viewModel.planta.observe(viewLifecycleOwner) { planta ->
            planta?.let { binding.etPlanta.setText(it.nombre, false) }
        }

        // El ViewModel no puede traducir los errores sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val errores = (state as? InsumoFormUiState.Invalido)?.errores.orEmpty()
            CampoInsumo.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes()) }
            }
            if (state is InsumoFormUiState.ErrorGuardar) {
                Snackbar.make(binding.root, R.string.insumo_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.insumo_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun CampoInsumo.toInputLayout(): TextInputLayout = when (this) {
        CampoInsumo.NOMBRE -> binding.tilNombre
        CampoInsumo.TIPO -> binding.tilTipo
        CampoInsumo.UNIDAD -> binding.tilUnidad
        CampoInsumo.PLANTA -> binding.tilPlanta
        CampoInsumo.EXISTENCIA -> binding.tilExistencia
        CampoInsumo.MINIMO -> binding.tilMinimo
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(): Int = when (this) {
        ErrorCampo.FORMATO_INVALIDO -> R.string.error_cantidad
        else -> R.string.error_campo_obligatorio
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(InsumoFormViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return InsumoFormViewModel(
                AppModule.provideInsumoRepository(),
                AppModule.providePlantaRepository()
            ) as T
        }
    }
}
