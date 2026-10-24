package com.example.triplejardines7.ui.visita

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentReasignarVisitaBinding
import com.example.triplejardines7.domain.Jardinero
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.snackbar.Snackbar

class ReasignarVisitaFragment : Fragment() {

    private var _binding: FragmentReasignarVisitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReasignarVisitaViewModel by viewModels { Factory }

    // Jardineros que muestra el menú, en el mismo orden que sus textos.
    private var opciones: List<Jardinero> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReasignarVisitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        binding.etJardinero.setOnItemClickListener { _, _, posicion, _ ->
            opciones.getOrNull(posicion)?.let { viewModel.onJardineroSeleccionado(it) }
        }
        viewModel.detalle.observe(viewLifecycleOwner) { detalle ->
            opciones = detalle?.opciones.orEmpty()
            binding.etJardinero.setSimpleItems(opciones.map { textoJardinero(it) }.toTypedArray())
        }
        viewModel.seleccionado.observe(viewLifecycleOwner) { jardinero ->
            jardinero?.let { binding.etJardinero.setText(textoJardinero(it), false) }
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.tilJardinero.error = when (state) {
                ReasignarVisitaUiState.SinJardinero -> getString(R.string.error_campo_obligatorio)
                ReasignarVisitaUiState.HorarioOcupado -> getString(R.string.error_horario_ocupado)
                else -> null
            }
            if (state is ReasignarVisitaUiState.ErrorGuardar) {
                Snackbar.make(binding.root, R.string.reasignar_visita_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.reasignar_visita_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun textoJardinero(jardinero: Jardinero): String =
        getString(R.string.visita_opcion, jardinero.nombre, jardinero.zona)

    companion object {
        const val ARG_VISITA_ID = "visitaId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(ReasignarVisitaViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para ReasignarVisitaFragment")
            val visitaId = args.getLong(ARG_VISITA_ID)
            return ReasignarVisitaViewModel(
                AppModule.provideVisitaRepository(),
                AppModule.provideJardinRepository(),
                AppModule.provideJardineroRepository(),
                visitaId
            ) as T
        }
    }
}
