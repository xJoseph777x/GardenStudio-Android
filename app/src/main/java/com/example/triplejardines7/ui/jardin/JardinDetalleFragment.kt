package com.example.triplejardines7.ui.jardin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentJardinDetalleBinding
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.registro.textoRes
import com.example.triplejardines7.ui.visita.VisitaFormFragment
import com.example.triplejardines7.ui.visita.formatearFecha

class JardinDetalleFragment : Fragment() {

    private var _binding: FragmentJardinDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JardinDetalleViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJardinDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = HistorialAdapter()
        binding.rvHistorial.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistorial.adapter = adapter
        viewModel.historial.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.programarVisitaEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { jardinId ->
                findNavController().navigate(
                    R.id.action_jardin_detalle_to_visita_form,
                    Bundle().apply { putLong(VisitaFormFragment.ARG_JARDIN_ID, jardinId) }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvHistorial.adapter = null
        _binding = null
    }

    private class HistorialAdapter :
        ListAdapter<FilaHistorialJardin, HistorialAdapter.HistorialViewHolder>(HistorialDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistorialViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_historial_jardin, parent, false)
            return HistorialViewHolder(view)
        }

        override fun onBindViewHolder(holder: HistorialViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        class HistorialViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
            private val tvServicio: TextView = itemView.findViewById(R.id.tvServicio)
            private val tvJardinero: TextView = itemView.findViewById(R.id.tvJardinero)
            private val tvObservaciones: TextView = itemView.findViewById(R.id.tvObservaciones)

            fun bind(fila: FilaHistorialJardin) {
                val registro = fila.registro
                tvFecha.text = formatearFecha(registro.fechaHora.toLocalDate())
                tvServicio.setText(registro.tipoServicio.textoRes())
                tvJardinero.text = itemView.context.getString(R.string.visita_jardinero, fila.nombreJardinero)
                tvObservaciones.text = registro.observaciones
                tvObservaciones.visibility = if (registro.observaciones != null) View.VISIBLE else View.GONE
            }
        }

        private object HistorialDiff : DiffUtil.ItemCallback<FilaHistorialJardin>() {
            override fun areItemsTheSame(oldItem: FilaHistorialJardin, newItem: FilaHistorialJardin): Boolean =
                oldItem.registro.id == newItem.registro.id

            override fun areContentsTheSame(oldItem: FilaHistorialJardin, newItem: FilaHistorialJardin): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_JARDIN_ID = "jardinId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(JardinDetalleViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para JardinDetalleFragment")
            val jardinId = args.getLong(ARG_JARDIN_ID)
            return JardinDetalleViewModel(
                AppModule.provideJardinRepository(),
                AppModule.provideClienteRepository(),
                AppModule.provideRegistroVisitaRepository(),
                AppModule.provideVisitaRepository(),
                AppModule.provideJardineroRepository(),
                jardinId
            ) as T
        }
    }
}
