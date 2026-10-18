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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentClienteBinding
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.ui.AppModule

class ClienteFragment : Fragment() {

    private var _binding: FragmentClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClienteViewModel by viewModels { Factory }
    private val adapter = ClienteAdapter()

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

        // El ViewModel no puede traducir el error sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ClienteUiState.Success -> {
                    adapter.submit(state.clientes)
                    binding.tvError.visibility = View.GONE
                }
                is ClienteUiState.Error -> {
                    binding.tvError.text = getString(R.string.cliente_error_carga)
                    binding.tvError.visibility = View.VISIBLE
                }
                ClienteUiState.Loading -> {
                    binding.tvError.visibility = View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvClientes.adapter = null
        _binding = null
    }

    private class ClienteAdapter : RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder>() {

        private val clientes = mutableListOf<Cliente>()

        fun submit(items: List<Cliente>) {
            clientes.clear()
            clientes.addAll(items)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            return ClienteViewHolder(view)
        }

        override fun getItemCount(): Int = clientes.size

        override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
            holder.bind(clientes[position])
        }

        class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(android.R.id.text1)
            private val tvTelefono: TextView = itemView.findViewById(android.R.id.text2)

            fun bind(cliente: Cliente) {
                tvNombre.text = cliente.nombre
                tvTelefono.text = cliente.telefono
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
