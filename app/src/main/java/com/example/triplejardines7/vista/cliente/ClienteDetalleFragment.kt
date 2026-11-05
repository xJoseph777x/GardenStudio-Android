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
import com.example.triplejardines7.databinding.FragmentClienteDetalleBinding
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.vista.contrato.colorAttr
import com.example.triplejardines7.vista.contrato.textoRes
import com.example.triplejardines7.vista.jardin.JardinFragment
import com.example.triplejardines7.vista.pago.EstadoCuentaFragment
import com.example.triplejardines7.vista.portafolio.PortafolioClienteFragment
import com.example.triplejardines7.vista.registro.textoRes
import com.example.triplejardines7.vistamodelo.cliente.ClienteDetalleViewModel
import com.example.triplejardines7.vistamodelo.contrato.FilaContrato
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import com.google.android.material.color.MaterialColors

class ClienteDetalleFragment : Fragment() {

    private var _binding: FragmentClienteDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClienteDetalleViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClienteDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        viewModel.mostrarCliente(requireArguments().getInt(ARG_CLIENTE_ID))

        val adapter = ContratoAdapter()
        binding.rvContratos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvContratos.adapter = adapter
        viewModel.contratosActivos.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.verJardinesEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_detalle_to_jardin,
                    Bundle().apply { putInt(JardinFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }

        viewModel.verPortafolioEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_detalle_to_portafolio_cliente,
                    Bundle().apply { putInt(PortafolioClienteFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }

        viewModel.verEstadoCuentaEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_detalle_to_estado_cuenta,
                    Bundle().apply { putInt(EstadoCuentaFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvContratos.adapter = null
        _binding = null
    }

    // Contratos activos del cliente: la fila no repite su nombre.
    private class ContratoAdapter : ListAdapter<FilaContrato, ContratoAdapter.ContratoViewHolder>(ContratoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContratoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_contrato, parent, false)
            return ContratoViewHolder(view)
        }

        override fun onBindViewHolder(holder: ContratoViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        class ContratoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
            private val tvServicio: TextView = itemView.findViewById(R.id.tvServicio)
            private val tvJardin: TextView = itemView.findViewById(R.id.tvJardin)
            private val tvVigencia: TextView = itemView.findViewById(R.id.tvVigencia)
            private val tvMensualidad: TextView = itemView.findViewById(R.id.tvMensualidad)

            fun bind(fila: FilaContrato) {
                val context = itemView.context
                val contrato = fila.contrato
                tvCliente.text = fila.nombreJardin
                tvEstado.setText(fila.estado.textoRes())
                tvEstado.setTextColor(MaterialColors.getColor(tvEstado, fila.estado.colorAttr()))
                tvServicio.text = context.resources.getQuantityString(
                    R.plurals.contrato_servicio,
                    contrato.visitasPorMes,
                    context.getString(contrato.tipoServicio.textoRes()),
                    contrato.visitasPorMes
                )
                tvJardin.visibility = View.GONE
                tvVigencia.text = context.getString(
                    R.string.contrato_vigencia,
                    formatearFecha(contrato.fechaInicio),
                    formatearFecha(contrato.fechaFin)
                )
                tvMensualidad.text = Dinero.formatear(contrato.mensualidadCentavos)
            }
        }

        private object ContratoDiff : DiffUtil.ItemCallback<FilaContrato>() {
            override fun areItemsTheSame(oldItem: FilaContrato, newItem: FilaContrato): Boolean =
                oldItem.contrato.id == newItem.contrato.id

            override fun areContentsTheSame(oldItem: FilaContrato, newItem: FilaContrato): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
    }
}
