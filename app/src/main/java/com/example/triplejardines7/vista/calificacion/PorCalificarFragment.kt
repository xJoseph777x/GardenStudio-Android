package com.example.triplejardines7.vista.calificacion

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
import com.example.triplejardines7.databinding.FragmentPorCalificarBinding
import com.example.triplejardines7.vistamodelo.calificacion.FilaPorCalificar
import com.example.triplejardines7.vistamodelo.calificacion.PorCalificarViewModel
import com.example.triplejardines7.vistamodelo.visita.formatearFechaHora
import com.google.android.material.button.MaterialButton

class PorCalificarFragment : Fragment() {

    private var _binding: FragmentPorCalificarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PorCalificarViewModel by viewModels()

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
        // Desde el perfil del cliente llega su id; desde el Ranking, nada.
        viewModel.mostrarVisitas(arguments?.getInt(ARG_CLIENTE_ID, SIN_CLIENTE)?.takeIf { it != SIN_CLIENTE })

        val adapter = PorCalificarAdapter { viewModel.onCalificar(it.visita.id) }
        binding.rvVisitas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVisitas.adapter = adapter

        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irACalificar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { visitaId ->
                findNavController().navigate(
                    R.id.action_por_calificar_to_calificar_visita,
                    Bundle().apply { putInt(CalificarVisitaFragment.ARG_VISITA_ID, visitaId) }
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
        private const val SIN_CLIENTE = -1
    }
}
