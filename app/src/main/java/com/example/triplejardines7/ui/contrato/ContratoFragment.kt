package com.example.triplejardines7.ui.contrato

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
import com.example.triplejardines7.databinding.FragmentContratoBinding
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.EstadoContrato
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.pago.EstadoCuentaFragment
import com.example.triplejardines7.ui.registro.textoRes
import com.example.triplejardines7.ui.visita.formatearFecha
import com.google.android.material.color.MaterialColors

class ContratoFragment : Fragment() {

    private var _binding: FragmentContratoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ContratoViewModel by viewModels { Factory }

    // Opciones del filtro: "Todos" (null) y cada estado.
    private val opcionesFiltro: List<EstadoContrato?> = listOf(null) + EstadoContrato.entries

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContratoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = ContratoAdapter { viewModel.onContratoSeleccionado(it.contrato.clienteId) }
        binding.rvContratos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvContratos.adapter = adapter

        binding.etEstado.setSimpleItems(opcionesFiltro.map { textoFiltro(it) }.toTypedArray())
        binding.etEstado.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onFiltroSeleccionado(opcionesFiltro[posicion])
        }
        viewModel.filtro.observe(viewLifecycleOwner) { estado ->
            binding.etEstado.setText(textoFiltro(estado), false)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ContratoUiState.Success -> adapter.submitList(state.filas)
                ContratoUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (val destino = event.getContentIfNotHandled()) {
                is ContratoNavegacion.EstadoCuenta -> findNavController().navigate(
                    R.id.action_contrato_to_estado_cuenta,
                    Bundle().apply { putLong(EstadoCuentaFragment.ARG_CLIENTE_ID, destino.clienteId) }
                )
                ContratoNavegacion.Nuevo -> findNavController().navigate(R.id.action_contrato_to_contrato_form)
                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvContratos.adapter = null
        _binding = null
    }

    private fun textoFiltro(estado: EstadoContrato?): String =
        getString(estado?.textoRes() ?: R.string.contrato_todos)

    private class ContratoAdapter(
        private val onClick: (FilaContrato) -> Unit
    ) : ListAdapter<FilaContrato, ContratoAdapter.ContratoViewHolder>(ContratoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContratoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_contrato, parent, false)
            return ContratoViewHolder(view)
        }

        override fun onBindViewHolder(holder: ContratoViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class ContratoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
            private val tvServicio: TextView = itemView.findViewById(R.id.tvServicio)
            private val tvJardin: TextView = itemView.findViewById(R.id.tvJardin)
            private val tvVigencia: TextView = itemView.findViewById(R.id.tvVigencia)
            private val tvMensualidad: TextView = itemView.findViewById(R.id.tvMensualidad)

            fun bind(fila: FilaContrato, onClick: (FilaContrato) -> Unit) {
                val context = itemView.context
                val contrato = fila.contrato
                tvCliente.text = fila.nombreCliente
                tvEstado.setText(fila.estado.textoRes())
                tvEstado.setTextColor(MaterialColors.getColor(tvEstado, fila.estado.colorAttr()))
                tvServicio.text = context.resources.getQuantityString(
                    R.plurals.contrato_servicio,
                    contrato.visitasPorMes,
                    context.getString(contrato.tipoServicio.textoRes()),
                    contrato.visitasPorMes
                )
                tvJardin.text = context.getString(R.string.contrato_jardin, fila.nombreJardin)
                tvVigencia.text = context.getString(
                    R.string.contrato_vigencia,
                    formatearFecha(contrato.fechaInicio),
                    formatearFecha(contrato.fechaFin)
                )
                tvMensualidad.text = Dinero.formatear(contrato.mensualidadCentavos)
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object ContratoDiff : DiffUtil.ItemCallback<FilaContrato>() {
            override fun areItemsTheSame(oldItem: FilaContrato, newItem: FilaContrato): Boolean =
                oldItem.contrato.id == newItem.contrato.id

            override fun areContentsTheSame(oldItem: FilaContrato, newItem: FilaContrato): Boolean =
                oldItem == newItem
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ContratoViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return ContratoViewModel(
                AppModule.provideContratoRepository(),
                AppModule.provideClienteRepository(),
                AppModule.provideJardinRepository()
            ) as T
        }
    }
}
