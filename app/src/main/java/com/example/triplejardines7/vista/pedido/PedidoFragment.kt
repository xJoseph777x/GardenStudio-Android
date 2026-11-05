package com.example.triplejardines7.vista.pedido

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
import com.example.triplejardines7.databinding.FragmentPedidoBinding
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.pedido.EstadoPedido
import com.example.triplejardines7.vistamodelo.pedido.FilaPedido
import com.example.triplejardines7.vistamodelo.pedido.PedidoViewModel
import com.example.triplejardines7.vistamodelo.pedido.numeroPedido
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import com.google.android.material.color.MaterialColors

class PedidoFragment : Fragment() {

    private var _binding: FragmentPedidoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PedidoViewModel by viewModels()

    // Opciones del filtro: "Todos" (null) y cada estado.
    private val opcionesFiltro: List<EstadoPedido?> = listOf(null) + EstadoPedido.entries

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPedidoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        // Desde "Mis pedidos" del perfil del cliente llega su id; desde el menú, nada.
        viewModel.mostrarPedidos(arguments?.getInt(ARG_CLIENTE_ID, SIN_CLIENTE)?.takeIf { it != SIN_CLIENTE })

        val adapter = PedidoAdapter { viewModel.onPedidoSeleccionado(it.pedido.id) }
        binding.rvPedidos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPedidos.adapter = adapter

        binding.etEstado.setSimpleItems(opcionesFiltro.map { textoFiltro(it) }.toTypedArray())
        binding.etEstado.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onFiltroSeleccionado(opcionesFiltro[posicion])
        }
        viewModel.filtro.observe(viewLifecycleOwner) { estado ->
            binding.etEstado.setText(textoFiltro(estado), false)
        }

        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irADetalle.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { pedidoId ->
                findNavController().navigate(
                    R.id.action_pedido_to_pedido_detalle,
                    Bundle().apply { putInt(PedidoDetalleFragment.ARG_PEDIDO_ID, pedidoId) }
                )
            }
        }

        viewModel.irANuevo.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_pedido_to_pedido_form)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvPedidos.adapter = null
        _binding = null
    }

    private fun textoFiltro(estado: EstadoPedido?): String =
        getString(estado?.textoRes() ?: R.string.pedido_todos)

    private class PedidoAdapter(
        private val onClick: (FilaPedido) -> Unit
    ) : ListAdapter<FilaPedido, PedidoAdapter.PedidoViewHolder>(PedidoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pedido, parent, false)
            return PedidoViewHolder(view)
        }

        override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class PedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNumero: TextView = itemView.findViewById(R.id.tvNumero)
            private val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
            private val tvPlantas: TextView = itemView.findViewById(R.id.tvPlantas)
            private val tvTotal: TextView = itemView.findViewById(R.id.tvTotal)

            fun bind(fila: FilaPedido, onClick: (FilaPedido) -> Unit) {
                val context = itemView.context
                val pedido = fila.pedido
                tvNumero.text = context.getString(R.string.pedido_numero, numeroPedido(pedido.id))
                tvEstado.setText(pedido.estado.textoRes())
                tvEstado.setTextColor(MaterialColors.getColor(tvEstado, pedido.estado.colorAttr()))
                tvCliente.text = context.getString(R.string.pedido_cliente, fila.nombreCliente)
                tvFecha.text = formatearFecha(pedido.fecha)
                tvPlantas.text = context.resources.getQuantityString(
                    R.plurals.pedido_plantas, pedido.totalPlantas, pedido.totalPlantas
                )
                tvTotal.text = Dinero.formatear(pedido.totalCentavos)
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object PedidoDiff : DiffUtil.ItemCallback<FilaPedido>() {
            override fun areItemsTheSame(oldItem: FilaPedido, newItem: FilaPedido): Boolean =
                oldItem.pedido.id == newItem.pedido.id

            override fun areContentsTheSame(oldItem: FilaPedido, newItem: FilaPedido): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        // Opcional: -1 (por defecto) muestra todos los pedidos.
        const val ARG_CLIENTE_ID = "clienteId"
        private const val SIN_CLIENTE = -1
    }
}
