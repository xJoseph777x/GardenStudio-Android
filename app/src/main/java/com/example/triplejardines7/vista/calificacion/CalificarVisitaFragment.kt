package com.example.triplejardines7.vista.calificacion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentCalificarVisitaBinding
import com.example.triplejardines7.vistamodelo.calificacion.CalificarVisitaViewModel
import com.example.triplejardines7.vistamodelo.calificacion.CierreCalificacion
import com.example.triplejardines7.vistamodelo.calificacion.ErrorCalificar
import com.google.android.material.snackbar.Snackbar

class CalificarVisitaFragment : Fragment() {

    private var _binding: FragmentCalificarVisitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CalificarVisitaViewModel by viewModels()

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
        viewModel.mostrarVisita(requireArguments().getInt(ARG_VISITA_ID))

        viewModel.errorAlEnviar.observe(viewLifecycleOwner) { evento ->
            val mensaje = when (evento.getContentIfNotHandled()) {
                ErrorCalificar.YA_CALIFICADA -> R.string.calificar_visita_ya_calificada
                ErrorCalificar.GUARDAR -> R.string.calificar_visita_error_guardar
                null -> return@observe
            }
            Snackbar.make(binding.root, mensaje, Snackbar.LENGTH_LONG).show()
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
}
