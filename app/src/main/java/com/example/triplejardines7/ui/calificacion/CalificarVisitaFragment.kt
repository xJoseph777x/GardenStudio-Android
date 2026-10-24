package com.example.triplejardines7.ui.calificacion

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
import com.example.triplejardines7.databinding.FragmentCalificarVisitaBinding
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.snackbar.Snackbar

class CalificarVisitaFragment : Fragment() {

    private var _binding: FragmentCalificarVisitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CalificarVisitaViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalificarVisitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // El ViewModel no puede traducir los mensajes sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val mensaje = when (state) {
                CalificarVisitaUiState.YaCalificada -> R.string.calificar_visita_ya_calificada
                CalificarVisitaUiState.ErrorGuardar -> R.string.calificar_visita_error_guardar
                else -> null
            }
            mensaje?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() }
        }

        viewModel.cerrarEvent.observe(viewLifecycleOwner) { event ->
            when (event.getContentIfNotHandled()) {
                CierreCalificacion.GUARDADA -> {
                    Toast.makeText(requireContext(), R.string.calificar_visita_guardado, Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                CierreCalificacion.OMITIDA -> findNavController().navigateUp()
                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_VISITA_ID = "visitaId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(CalificarVisitaViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para CalificarVisitaFragment")
            val visitaId = args.getLong(ARG_VISITA_ID)
            return CalificarVisitaViewModel(
                AppModule.provideCalificacionRepository(),
                AppModule.provideVisitaRepository(),
                AppModule.provideJardinRepository(),
                AppModule.provideJardineroRepository(),
                visitaId
            ) as T
        }
    }
}
