package com.example.triplejardines7.vista.portafolio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPortafolioClienteBinding
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.vista.mostrarFoto
import com.example.triplejardines7.vista.registro.textoRes
import com.example.triplejardines7.vistamodelo.portafolio.FilaTrabajo
import com.example.triplejardines7.vistamodelo.portafolio.PortafolioClienteViewModel
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import kotlinx.coroutines.CoroutineScope

class PortafolioClienteFragment : Fragment() {

    private var _binding: FragmentPortafolioClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PortafolioClienteViewModel by viewModels()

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
        viewModel.mostrarPortafolio(requireArguments().getInt(ARG_CLIENTE_ID))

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

        viewModel.trabajos.observe(viewLifecycleOwner) { adapter.submitList(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvTrabajos.adapter = null
        _binding = null
    }

    // Como el del portafolio general, pero sin el botón de destacar.
    private class TrabajoClienteAdapter(
        private val scope: CoroutineScope
    ) : ListAdapter<FilaTrabajo, TrabajoClienteAdapter.TrabajoViewHolder>(TrabajoDiff) {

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

            fun bind(fila: FilaTrabajo, scope: CoroutineScope) {
                val trabajo = fila.trabajo
                ivAntes.mostrarFoto(fila.fotoAntes, scope)
                ivDespues.mostrarFoto(fila.fotoDespues, scope)
                // El nombre del jardín ya está en la tarjeta de arriba.
                tvJardin.text = itemView.context.getString(trabajo.tipoServicio.textoRes())
                tvServicio.visibility = View.GONE
                tvDestacado.visibility = if (trabajo.destacado) View.VISIBLE else View.GONE
                tvFecha.text = formatearFecha(trabajo.fecha)
            }
        }

        private object TrabajoDiff : DiffUtil.ItemCallback<FilaTrabajo>() {
            override fun areItemsTheSame(oldItem: FilaTrabajo, newItem: FilaTrabajo): Boolean =
                oldItem.trabajo.registroId == newItem.trabajo.registroId

            override fun areContentsTheSame(oldItem: FilaTrabajo, newItem: FilaTrabajo): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
    }
}
