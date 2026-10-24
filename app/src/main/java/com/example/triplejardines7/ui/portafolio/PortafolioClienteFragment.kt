package com.example.triplejardines7.ui.portafolio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPortafolioClienteBinding
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.domain.TrabajoPortafolio
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.mostrarFoto
import com.example.triplejardines7.ui.registro.textoRes
import com.example.triplejardines7.ui.visita.formatearFecha
import kotlinx.coroutines.CoroutineScope

class PortafolioClienteFragment : Fragment() {

    private var _binding: FragmentPortafolioClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PortafolioClienteViewModel by viewModels { Factory }

    // Jardines que muestra el menú, en el mismo orden que sus textos.
    private var jardines: List<Jardin> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPortafolioClienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = TrabajoClienteAdapter(viewLifecycleOwner.lifecycleScope)
        binding.rvTrabajos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTrabajos.adapter = adapter

        binding.etJardin.setOnItemClickListener { _, _, posicion, _ ->
            jardines.getOrNull(posicion)?.let { viewModel.onJardinSeleccionado(it) }
        }
        viewModel.jardines.observe(viewLifecycleOwner) { lista ->
            jardines = lista
            binding.etJardin.setSimpleItems(lista.map { it.nombre }.toTypedArray())
        }
        viewModel.jardinSeleccionado.observe(viewLifecycleOwner) { jardin ->
            binding.etJardin.setText(jardin?.nombre.orEmpty(), false)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            adapter.submitList((state as? PortafolioClienteUiState.Success)?.trabajos.orEmpty())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvTrabajos.adapter = null
        _binding = null
    }

    // Como el del portafolio general, pero sin el botón de destacar.
    private class TrabajoClienteAdapter(
        private val scope: CoroutineScope
    ) : ListAdapter<TrabajoPortafolio, TrabajoClienteAdapter.TrabajoViewHolder>(TrabajoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrabajoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_portafolio, parent, false)
            return TrabajoViewHolder(view)
        }

        override fun onBindViewHolder(holder: TrabajoViewHolder, position: Int) {
            holder.bind(getItem(position), scope)
        }

        class TrabajoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val ivAntes: ImageView = itemView.findViewById(R.id.ivAntes)
            private val ivDespues: ImageView = itemView.findViewById(R.id.ivDespues)
            private val tvJardin: TextView = itemView.findViewById(R.id.tvJardin)
            private val tvDestacado: TextView = itemView.findViewById(R.id.tvDestacado)
            private val tvServicio: TextView = itemView.findViewById(R.id.tvServicio)
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)

            fun bind(trabajo: TrabajoPortafolio, scope: CoroutineScope) {
                ivAntes.mostrarFoto(trabajo.fotoAntesUri, scope)
                ivDespues.mostrarFoto(trabajo.fotoDespuesUri, scope)
                // El nombre del jardín ya está en la tarjeta de arriba.
                tvJardin.text = itemView.context.getString(trabajo.tipoServicio.textoRes())
                tvServicio.visibility = View.GONE
                tvDestacado.visibility = if (trabajo.destacado) View.VISIBLE else View.GONE
                tvFecha.text = formatearFecha(trabajo.fecha)
            }
        }

        private object TrabajoDiff : DiffUtil.ItemCallback<TrabajoPortafolio>() {
            override fun areItemsTheSame(oldItem: TrabajoPortafolio, newItem: TrabajoPortafolio): Boolean =
                oldItem.registroId == newItem.registroId

            override fun areContentsTheSame(oldItem: TrabajoPortafolio, newItem: TrabajoPortafolio): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(PortafolioClienteViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para PortafolioClienteFragment")
            val clienteId = args.getLong(ARG_CLIENTE_ID)
            return PortafolioClienteViewModel(
                AppModule.providePortafolioRepository(),
                AppModule.provideJardinRepository(),
                AppModule.provideClienteRepository(),
                clienteId
            ) as T
        }
    }
}
