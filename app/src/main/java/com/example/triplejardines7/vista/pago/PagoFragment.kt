package com.example.triplejardines7.vista.pago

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
import com.example.triplejardines7.databinding.FragmentPagoBinding
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.vistamodelo.pago.FilaPago
import com.example.triplejardines7.vistamodelo.pago.PagoViewModel
import com.google.android.material.color.MaterialColors

class PagoFragment : Fragment() {

    private var _binding: FragmentPagoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PagoViewModel by viewModels()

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

        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irAEstadoCuenta.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_pago_to_estado_cuenta,
                    Bundle().apply { putInt(EstadoCuentaFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }

        viewModel.irANuevo.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_pago_to_pago_form)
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
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pago, parent, false)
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
}
