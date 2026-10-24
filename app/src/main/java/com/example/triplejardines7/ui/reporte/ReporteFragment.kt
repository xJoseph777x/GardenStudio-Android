package com.example.triplejardines7.ui.reporte

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.triplejardines7.databinding.FragmentReporteBinding
import com.example.triplejardines7.domain.PeriodoReporte
import com.example.triplejardines7.ui.AppModule

class ReporteFragment : Fragment() {

    private var _binding: FragmentReporteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReporteViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReporteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Periodos: los textos necesitan Context, por eso las opciones las pone la vista.
        binding.etPeriodo.setSimpleItems(PeriodoReporte.entries.map { getString(it.textoRes()) }.toTypedArray())
        binding.etPeriodo.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onPeriodoSeleccionado(PeriodoReporte.entries[posicion])
        }
        viewModel.periodo.observe(viewLifecycleOwner) { periodo ->
            binding.etPeriodo.setText(getString(periodo.textoRes()), false)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ReporteViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return ReporteViewModel(AppModule.provideReporteRepository()) as T
        }
    }
}
