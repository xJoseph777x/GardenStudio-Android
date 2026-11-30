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
import com.example.triplejardines7.vistamodelo.mensaje.ConQuien
import com.example.triplejardines7.vistamodelo.mensaje.ConversacionesViewModel
import com.example.triplejardines7.vistamodelo.mensaje.FilaConversacion
import com.example.triplejardines7.vistamodelo.visita.formatearFechaHora
import java.time.ZoneId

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

        val adapter = ConversacionAdapter(viewModel.conQuien) { viewModel.onConversacionSeleccionada(it) }
        binding.rvConversaciones.layoutManager = LinearLayoutManager(requireContext())
        binding.rvConversaciones.adapter = adapter

        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irAConversacion.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { fila ->
                findNavController().navigate(
                    R.id.action_conversaciones_to_mensajes,
                    Bundle().apply {
                        putInt(MensajesFragment.ARG_CLIENTE_ID, fila.clienteId)
                        putInt(MensajesFragment.ARG_VENDEDOR_ID, fila.vendedorId)
                    }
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
        private val conQuien: ConQuien,
        private val onClick: (FilaConversacion) -> Unit
    ) : ListAdapter<FilaConversacion, ConversacionAdapter.ConversacionViewHolder>(ConversacionDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversacionViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_conversacion, parent, false)
            return ConversacionViewHolder(view)
        }

        override fun onBindViewHolder(holder: ConversacionViewHolder, position: Int) {
            holder.bind(getItem(position), conQuien, onClick)
        }

        class ConversacionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvUltimo: TextView = itemView.findViewById(R.id.tvUltimo)
            private val tvPorResponder: TextView = itemView.findViewById(R.id.tvPorResponder)

            fun bind(fila: FilaConversacion, conQuien: ConQuien, onClick: (FilaConversacion) -> Unit) {
                val context = itemView.context
                tvCliente.text = when (conQuien) {
                    ConQuien.VENDEDOR -> fila.nombreVendedor
                    ConQuien.CLIENTE -> fila.nombreCliente
                    ConQuien.LOS_DOS -> context.getString(
                        R.string.conversaciones_cliente_con_vendedor, fila.nombreCliente, fila.nombreVendedor
                    )
                }

                val ultimo = fila.ultimo
                if (ultimo == null) {
                    tvFechaHora.visibility = View.GONE
                    tvUltimo.text = context.getString(R.string.mensajes_vacio)
                } else {
                    tvFechaHora.visibility = View.VISIBLE
                    val local = ultimo.fechaHora.atZone(ZoneId.systemDefault())
                    tvFechaHora.text = formatearFechaHora(local.toLocalDate(), local.toLocalTime())
                    tvUltimo.text = ultimo.texto
                }
                tvPorResponder.visibility = if (fila.porResponder) View.VISIBLE else View.GONE
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object ConversacionDiff : DiffUtil.ItemCallback<FilaConversacion>() {
            override fun areItemsTheSame(oldItem: FilaConversacion, newItem: FilaConversacion): Boolean =
                oldItem.clienteId == newItem.clienteId && oldItem.vendedorId == newItem.vendedorId

            override fun areContentsTheSame(oldItem: FilaConversacion, newItem: FilaConversacion): Boolean =
                oldItem == newItem
        }
    }
}
