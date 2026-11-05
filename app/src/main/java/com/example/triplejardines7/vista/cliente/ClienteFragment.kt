package com.example.triplejardines7.vista.cliente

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
import com.example.triplejardines7.databinding.FragmentClienteBinding
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.vistamodelo.cliente.ClienteViewModel

class ClienteFragment : Fragment() {

    private var _binding: FragmentClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClienteViewModel by viewModels()
    private val adapter = ClienteAdapter { viewModel.onClienteSeleccionado(it.id) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        binding.rvClientes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvClientes.adapter = adapter

        viewModel.clientes.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irADetalle.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_to_cliente_detalle,
                    Bundle().apply { putInt(ClienteDetalleFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }

        viewModel.irANuevo.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_cliente_to_cliente_form)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvClientes.adapter = null
        _binding = null
    }

    private class ClienteAdapter(
        private val onClick: (Cliente) -> Unit
    ) : ListAdapter<Cliente, ClienteAdapter.ClienteViewHolder>(ClienteDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
            return ClienteViewHolder(view)
        }

        override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)

            fun bind(cliente: Cliente, onClick: (Cliente) -> Unit) {
                tvNombre.text = cliente.nombres.nombreCompleto
                tvTelefono.text = cliente.telefonos.firstOrNull()?.numeroTelefono.orEmpty()
                itemView.setOnClickListener { onClick(cliente) }
            }
        }

        private object ClienteDiff : DiffUtil.ItemCallback<Cliente>() {
            override fun areItemsTheSame(oldItem: Cliente, newItem: Cliente): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Cliente, newItem: Cliente): Boolean =
                oldItem == newItem
        }
    }
}
