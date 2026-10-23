package com.example.triplejardines7.ui.cliente

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentClienteBinding
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.jardin.JardinFragment

class ClienteFragment : Fragment() {

    private var _binding: FragmentClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClienteViewModel by viewModels { Factory }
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

        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (state is ClienteUiState.Success) {
                adapter.submit(state.clientes)
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_to_jardin,
                    Bundle().apply { putInt(JardinFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevNuevoCliente.setOnClickListener {
            findNavController().navigate(R.id.action_dev_cliente_to_cliente_form)
        }

        // TEMPORAL-DISEÑO: borrar en etapa lógica
        binding.btnDevDetalleCliente.setOnClickListener {
            findNavController().navigate(R.id.action_dev_cliente_to_cliente_detalle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvClientes.adapter = null
        _binding = null
    }

    private class ClienteAdapter(
        private val onClick: (Cliente) -> Unit
    ) : RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder>() {

        private val clientes = mutableListOf<Cliente>()

        fun submit(items: List<Cliente>) {
            clientes.clear()
            clientes.addAll(items)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_cliente, parent, false)
            return ClienteViewHolder(view)
        }

        override fun getItemCount(): Int = clientes.size

        override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
            holder.bind(clientes[position], onClick)
        }

        class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)

            fun bind(cliente: Cliente, onClick: (Cliente) -> Unit) {
                tvNombre.text = cliente.nombre
                tvTelefono.text = cliente.telefono
                itemView.setOnClickListener { onClick(cliente) }
            }
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ClienteViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return ClienteViewModel(AppModule.provideClienteRepository()) as T
        }
    }
}
