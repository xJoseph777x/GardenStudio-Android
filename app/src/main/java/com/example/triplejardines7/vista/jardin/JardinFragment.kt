package com.example.triplejardines7.vista.jardin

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
import com.example.triplejardines7.databinding.FragmentJardinBinding
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.vistamodelo.jardin.JardinViewModel

class JardinFragment : Fragment() {

    private var _binding: FragmentJardinBinding? = null
    private val binding get() = _binding!!

    private val viewModel: JardinViewModel by viewModels()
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
        viewModel.mostrarJardines(requireArguments().getInt(ARG_CLIENTE_ID))

        binding.rvJardines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJardines.adapter = adapter

        viewModel.jardines.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irADetalle.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { jardinId ->
                findNavController().navigate(
                    R.id.action_jardin_to_jardin_detalle,
                    Bundle().apply { putInt(JardinDetalleFragment.ARG_JARDIN_ID, jardinId) }
                )
            }
        }

        viewModel.irANuevo.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_jardin_to_jardin_form,
                    Bundle().apply { putInt(JardinFormFragment.ARG_CLIENTE_ID, clienteId) }
                )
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
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_jardin, parent, false)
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
}
