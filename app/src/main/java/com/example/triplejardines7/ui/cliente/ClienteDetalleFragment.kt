package com.example.triplejardines7.ui.cliente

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
import com.example.triplejardines7.databinding.FragmentClienteDetalleBinding
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.contrato.FilaContrato
import com.example.triplejardines7.ui.contrato.colorAttr
import com.example.triplejardines7.ui.contrato.textoRes
import com.example.triplejardines7.ui.jardin.JardinFragment
import com.example.triplejardines7.ui.pago.EstadoCuentaFragment
import com.example.triplejardines7.ui.portafolio.PortafolioClienteFragment
import com.example.triplejardines7.ui.registro.textoRes
import com.example.triplejardines7.ui.visita.formatearFecha
import com.google.android.material.color.MaterialColors

class ClienteDetalleFragment : Fragment() {

    private var _binding: FragmentClienteDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClienteDetalleViewModel by viewModels { Factory }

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

        val adapter = ContratoAdapter()
        binding.rvContratos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvContratos.adapter = adapter
        viewModel.contratosActivos.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.verJardinesEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_detalle_to_jardin,
                    Bundle().apply { putLong(JardinFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }

        viewModel.verPortafolioEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_detalle_to_portafolio_cliente,
                    Bundle().apply { putLong(PortafolioClienteFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }

        viewModel.verEstadoCuentaEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_detalle_to_estado_cuenta,
                    Bundle().apply { putLong(EstadoCuentaFragment.ARG_CLIENTE_ID, clienteId) }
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

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(ClienteDetalleViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para ClienteDetalleFragment")
            val clienteId = args.getLong(ARG_CLIENTE_ID)
            return ClienteDetalleViewModel(
                AppModule.provideClienteRepository(),
                AppModule.provideContratoRepository(),
                AppModule.providePagoRepository(),
                AppModule.provideJardinRepository(),
                clienteId
            ) as T
        }
    }
}
