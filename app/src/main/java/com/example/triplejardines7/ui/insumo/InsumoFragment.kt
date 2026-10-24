package com.example.triplejardines7.ui.insumo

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
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentInsumoBinding
import com.example.triplejardines7.domain.Insumo
import com.example.triplejardines7.ui.AppModule

class InsumoFragment : Fragment() {

    private var _binding: FragmentInsumoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InsumoViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInsumoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = InsumoAdapter { viewModel.onInsumoSeleccionado(it.id) }
        binding.rvInsumos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvInsumos.adapter = adapter

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is InsumoUiState.Success -> adapter.submitList(state.insumos)
                InsumoUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (val destino = event.getContentIfNotHandled()) {
                is InsumoNavegacion.Movimiento -> findNavController().navigate(
                    R.id.action_insumo_to_movimiento_insumo,
                    Bundle().apply { putLong(MovimientoInsumoFragment.ARG_INSUMO_ID, destino.insumoId) }
                )
                InsumoNavegacion.Historial ->
                    findNavController().navigate(R.id.action_insumo_to_historial_insumo)
                InsumoNavegacion.Nuevo ->
                    findNavController().navigate(R.id.action_insumo_to_insumo_form)
                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvInsumos.adapter = null
        _binding = null
    }

    private class InsumoAdapter(
        private val onClick: (Insumo) -> Unit
    ) : ListAdapter<Insumo, InsumoAdapter.InsumoViewHolder>(InsumoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InsumoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_insumo, parent, false)
            return InsumoViewHolder(view)
        }

        override fun onBindViewHolder(holder: InsumoViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class InsumoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvTipo: TextView = itemView.findViewById(R.id.tvTipo)
            private val tvExistencia: TextView = itemView.findViewById(R.id.tvExistencia)
            private val tvStockBajo: TextView = itemView.findViewById(R.id.tvStockBajo)

            fun bind(insumo: Insumo, onClick: (Insumo) -> Unit) {
                val context = itemView.context
                tvNombre.text = insumo.nombre
                tvTipo.setText(insumo.tipo.textoRes())
                tvExistencia.text = context.getString(
                    R.string.insumo_existencia,
                    context.resources.cantidadConUnidad(insumo.unidad, insumo.existencia),
                    insumo.minimo
                )
                tvStockBajo.visibility = if (insumo.stockBajo) View.VISIBLE else View.GONE
                itemView.setOnClickListener { onClick(insumo) }
            }
        }

        private object InsumoDiff : DiffUtil.ItemCallback<Insumo>() {
            override fun areItemsTheSame(oldItem: Insumo, newItem: Insumo): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Insumo, newItem: Insumo): Boolean =
                oldItem == newItem
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(InsumoViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return InsumoViewModel(AppModule.provideInsumoRepository()) as T
        }
    }
}
