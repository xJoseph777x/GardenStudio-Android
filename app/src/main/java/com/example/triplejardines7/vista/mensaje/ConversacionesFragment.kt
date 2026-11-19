package com.example.triplejardines7.vista.mensaje

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentConversacionesBinding
import com.example.triplejardines7.vistamodelo.mensaje.ConversacionesViewModel
import com.example.triplejardines7.vistamodelo.mensaje.FilaConversacion
import com.example.triplejardines7.vistamodelo.visita.formatearFechaHora

class ConversacionesFragment : Fragment() {

    private var _binding: FragmentConversacionesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ConversacionesViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConversacionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = ConversacionAdapter { viewModel.onConversacionSeleccionada(it.clienteId) }
        binding.rvConversaciones.layoutManager = LinearLayoutManager(requireContext())
        binding.rvConversaciones.adapter = adapter

        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irAConversacion.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_conversaciones_to_mensajes,
                    Bundle().apply { putInt(MensajesFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvConversaciones.adapter = null
        _binding = null
    }

    private class ConversacionAdapter(
        private val onClick: (FilaConversacion) -> Unit
    ) : ListAdapter<FilaConversacion, ConversacionAdapter.ConversacionViewHolder>(ConversacionDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversacionViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_conversacion, parent, false)
            return ConversacionViewHolder(view)
        }

        override fun onBindViewHolder(holder: ConversacionViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class ConversacionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvUltimo: TextView = itemView.findViewById(R.id.tvUltimo)
            private val tvPorResponder: TextView = itemView.findViewById(R.id.tvPorResponder)

            fun bind(fila: FilaConversacion, onClick: (FilaConversacion) -> Unit) {
                val fecha = fila.ultimo.fechaHora
                tvFechaHora.text = formatearFechaHora(fecha.toLocalDate(), fecha.toLocalTime())
                tvCliente.text = fila.nombreCliente
                tvUltimo.text = fila.ultimo.texto
                tvPorResponder.visibility = if (fila.porResponder) View.VISIBLE else View.GONE
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object ConversacionDiff : DiffUtil.ItemCallback<FilaConversacion>() {
            override fun areItemsTheSame(oldItem: FilaConversacion, newItem: FilaConversacion): Boolean =
                oldItem.clienteId == newItem.clienteId

            override fun areContentsTheSame(oldItem: FilaConversacion, newItem: FilaConversacion): Boolean =
                oldItem == newItem
        }
    }
}
