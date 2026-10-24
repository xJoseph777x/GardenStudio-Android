package com.example.triplejardines7.ui.pago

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
import com.example.triplejardines7.databinding.FragmentPagoBinding
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.domain.TipoPago
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.color.MaterialColors

class PagoFragment : Fragment() {

    private var _binding: FragmentPagoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PagoViewModel by viewModels { Factory }

    // Opciones del filtro: "Todos" (null) y cada tipo.
    private val opcionesFiltro: List<TipoPago?> = listOf(null) + TipoPago.entries

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPagoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = PagoAdapter { viewModel.onPagoSeleccionado(it.pago.clienteId) }
        binding.rvPagos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPagos.adapter = adapter

        binding.etTipo.setSimpleItems(opcionesFiltro.map { textoFiltro(it) }.toTypedArray())
        binding.etTipo.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onFiltroSeleccionado(opcionesFiltro[posicion])
        }
        viewModel.filtro.observe(viewLifecycleOwner) { tipo ->
            binding.etTipo.setText(textoFiltro(tipo), false)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is PagoUiState.Success -> adapter.submitList(state.filas)
                PagoUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (val destino = event.getContentIfNotHandled()) {
                is PagoNavegacion.EstadoCuenta -> findNavController().navigate(
                    R.id.action_pago_to_estado_cuenta,
                    Bundle().apply { putLong(EstadoCuentaFragment.ARG_CLIENTE_ID, destino.clienteId) }
                )
                PagoNavegacion.Nuevo -> findNavController().navigate(R.id.action_pago_to_pago_form)
                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvPagos.adapter = null
        _binding = null
    }

    private fun textoFiltro(tipo: TipoPago?): String = getString(tipo?.textoRes() ?: R.string.pago_todos)

    private class PagoAdapter(
        private val onClick: (FilaPago) -> Unit
    ) : ListAdapter<FilaPago, PagoAdapter.PagoViewHolder>(PagoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PagoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_pago, parent, false)
            return PagoViewHolder(view)
        }

        override fun onBindViewHolder(holder: PagoViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class PagoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvConcepto: TextView = itemView.findViewById(R.id.tvConcepto)
            private val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvTipo: TextView = itemView.findViewById(R.id.tvTipo)
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
            private val tvMonto: TextView = itemView.findViewById(R.id.tvMonto)

            fun bind(fila: FilaPago, onClick: (FilaPago) -> Unit) {
                val context = itemView.context
                val pago = fila.pago
                tvConcepto.text = context.conceptoPago(pago)
                tvEstado.setText(fila.estado.textoRes())
                tvEstado.setTextColor(MaterialColors.getColor(tvEstado, fila.estado.colorAttr()))
                tvCliente.text = context.getString(R.string.pago_cliente, fila.nombreCliente)
                tvTipo.setText(pago.tipo.textoRes())
                tvFecha.text = context.fechaPago(pago)
                tvMonto.text = Dinero.formatear(pago.montoCentavos)
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object PagoDiff : DiffUtil.ItemCallback<FilaPago>() {
            override fun areItemsTheSame(oldItem: FilaPago, newItem: FilaPago): Boolean =
                oldItem.pago.id == newItem.pago.id

            override fun areContentsTheSame(oldItem: FilaPago, newItem: FilaPago): Boolean =
                oldItem == newItem
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(PagoViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return PagoViewModel(
                AppModule.providePagoRepository(),
                AppModule.provideClienteRepository()
            ) as T
        }
    }
}
