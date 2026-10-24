package com.example.triplejardines7.ui.calificacion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPorCalificarBinding
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.visita.formatearFechaHora
import com.google.android.material.button.MaterialButton

class PorCalificarFragment : Fragment() {

    private var _binding: FragmentPorCalificarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PorCalificarViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPorCalificarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = PorCalificarAdapter { viewModel.onCalificar(it.visita.id) }
        binding.rvVisitas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVisitas.adapter = adapter

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is PorCalificarUiState.Success -> adapter.submitList(state.filas)
                PorCalificarUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { visitaId ->
                findNavController().navigate(
                    R.id.action_por_calificar_to_calificar_visita,
                    Bundle().apply { putLong(CalificarVisitaFragment.ARG_VISITA_ID, visitaId) }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvVisitas.adapter = null
        _binding = null
    }

    private class PorCalificarAdapter(
        private val onCalificar: (FilaPorCalificar) -> Unit
    ) : ListAdapter<FilaPorCalificar, PorCalificarAdapter.PorCalificarViewHolder>(PorCalificarDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PorCalificarViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_por_calificar, parent, false)
            return PorCalificarViewHolder(view)
        }

        override fun onBindViewHolder(holder: PorCalificarViewHolder, position: Int) {
            holder.bind(getItem(position), onCalificar)
        }

        class PorCalificarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
            private val tvJardin: TextView = itemView.findViewById(R.id.tvJardin)
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvJardinero: TextView = itemView.findViewById(R.id.tvJardinero)
            private val btnCalificar: MaterialButton = itemView.findViewById(R.id.btnCalificar)

            fun bind(fila: FilaPorCalificar, onCalificar: (FilaPorCalificar) -> Unit) {
                val context = itemView.context
                tvFechaHora.text = formatearFechaHora(fila.visita.fecha, fila.visita.hora)
                tvJardin.text = fila.nombreJardin
                tvCliente.text = context.getString(R.string.visita_cliente, fila.nombreCliente)
                tvJardinero.text = context.getString(R.string.visita_jardinero, fila.nombreJardinero)
                btnCalificar.setOnClickListener { onCalificar(fila) }
            }
        }

        private object PorCalificarDiff : DiffUtil.ItemCallback<FilaPorCalificar>() {
            override fun areItemsTheSame(oldItem: FilaPorCalificar, newItem: FilaPorCalificar): Boolean =
                oldItem.visita.id == newItem.visita.id

            override fun areContentsTheSame(oldItem: FilaPorCalificar, newItem: FilaPorCalificar): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        // Opcional: -1 (por defecto) muestra las visitas de todos los clientes.
        const val ARG_CLIENTE_ID = "clienteId"
        private const val SIN_CLIENTE = -1L
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(PorCalificarViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            // Desde el perfil del cliente llega su id; desde el Ranking, nada.
            val clienteId = extras[DEFAULT_ARGS_KEY]?.getLong(ARG_CLIENTE_ID, SIN_CLIENTE)
                ?.takeIf { it != SIN_CLIENTE }
            return PorCalificarViewModel(
                AppModule.provideVisitaRepository(),
                AppModule.provideCalificacionRepository(),
                AppModule.provideJardinRepository(),
                AppModule.provideClienteRepository(),
                AppModule.provideJardineroRepository(),
                clienteId
            ) as T
        }
    }
}
