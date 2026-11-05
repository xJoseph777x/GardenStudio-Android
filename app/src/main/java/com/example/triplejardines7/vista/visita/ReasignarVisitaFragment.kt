package com.example.triplejardines7.vista.visita

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentReasignarVisitaBinding
import com.example.triplejardines7.modelo.usuario.Jardinero
import com.example.triplejardines7.vistamodelo.visita.ErrorReasignar
import com.example.triplejardines7.vistamodelo.visita.ReasignarVisitaViewModel
import com.google.android.material.snackbar.Snackbar

class ReasignarVisitaFragment : Fragment() {

    private var _binding: FragmentReasignarVisitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReasignarVisitaViewModel by viewModels()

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
        viewModel.mostrarVisita(requireArguments().getInt(ARG_VISITA_ID))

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

        viewModel.error.observe(viewLifecycleOwner) { error ->
            binding.tilJardinero.error = when (error) {
                ErrorReasignar.SIN_JARDINERO -> getString(R.string.error_campo_obligatorio)
                ErrorReasignar.HORARIO_OCUPADO -> getString(R.string.error_horario_ocupado)
                null -> null
            }
        }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.reasignar_visita_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.reasignar_visita_error_guardar, Snackbar.LENGTH_LONG).show()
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
}
