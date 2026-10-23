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
import com.example.triplejardines7.databinding.FragmentJardinBinding
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.ui.AppModule

class JardinFragment : Fragment() {

    private var _binding: FragmentJardinBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JardinViewModel by viewModels { Factory }
    private val adapter = JardinAdapter { viewModel.onJardinSeleccionado(it.id) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJardinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        binding.rvJardines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJardines.adapter = adapter

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is JardinUiState.Success -> adapter.submitList(state.jardines)
                JardinUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (val destino = event.getContentIfNotHandled()) {
                is JardinNavegacion.Detalle -> findNavController().navigate(
                    R.id.action_jardin_to_jardin_detalle,
                    Bundle().apply { putLong(JardinDetalleFragment.ARG_JARDIN_ID, destino.jardinId) }
                )
                is JardinNavegacion.Nuevo -> findNavController().navigate(
                    R.id.action_jardin_to_jardin_form,
                    Bundle().apply { putLong(JardinFormFragment.ARG_CLIENTE_ID, destino.clienteId) }
                )
                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvJardines.adapter = null
        _binding = null
    }

    private class JardinAdapter(
        private val onClick: (Jardin) -> Unit
    ) : ListAdapter<Jardin, JardinAdapter.JardinViewHolder>(JardinDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JardinViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_jardin, parent, false)
            return JardinViewHolder(view)
        }

        override fun onBindViewHolder(holder: JardinViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class JardinViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvDireccion: TextView = itemView.findViewById(R.id.tvDireccion)
            private val tvZona: TextView = itemView.findViewById(R.id.tvZona)

            fun bind(jardin: Jardin, onClick: (Jardin) -> Unit) {
                tvNombre.text = jardin.nombre
                tvDireccion.text = jardin.direccion
                tvZona.text = itemView.context.getString(R.string.jardin_zona, jardin.zona)
                itemView.setOnClickListener { onClick(jardin) }
            }
        }

        private object JardinDiff : DiffUtil.ItemCallback<Jardin>() {
            override fun areItemsTheSame(oldItem: Jardin, newItem: Jardin): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Jardin, newItem: Jardin): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(JardinViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para JardinFragment")
            val clienteId = args.getLong(ARG_CLIENTE_ID)
            return JardinViewModel(AppModule.provideJardinRepository(), clienteId) as T
        }
    }
}
