package com.example.triplejardines7.ui.pedido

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
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPedidoDetalleBinding
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.ui.AppModule
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class PedidoDetalleFragment : Fragment() {

    private var _binding: FragmentPedidoDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PedidoDetalleViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPedidoDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = LineaAdapter()
        binding.rvDetalle.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDetalle.adapter = adapter
        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        // Texto y color del estado: necesitan Context.
        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            estado?.let {
                binding.tvEstado.setText(it.textoRes())
                binding.tvEstado.setTextColor(MaterialColors.getColor(binding.tvEstado, it.colorAttr()))
            }
        }

        viewModel.confirmarEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { confirmar(it) }
        }

        viewModel.mensajeEvent.observe(viewLifecycleOwner) { event ->
            val texto = when (val mensaje = event.getContentIfNotHandled()) {
                PedidoMensaje.EstadoCambiado -> getString(R.string.pedido_detalle_estado_cambiado)
                PedidoMensaje.Cancelado -> getString(R.string.pedido_detalle_cancelado)
                PedidoMensaje.ErrorCambiar -> getString(R.string.pedido_detalle_error_cambiar)
                is PedidoMensaje.SinExistencia ->
                    getString(R.string.pedido_detalle_error_existencia, mensaje.nombrePlanta)
                null -> return@observe
            }
            Snackbar.make(binding.root, texto, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvDetalle.adapter = null
        _binding = null
    }

    private fun confirmar(accion: ConfirmacionPedido) {
        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setNegativeButton(R.string.pedido_detalle_volver, null)
            .setPositiveButton(R.string.pedido_detalle_confirmar) { _, _ -> viewModel.confirmar(accion) }
        when (accion) {
            ConfirmacionPedido.DESPACHAR -> dialogo
                .setTitle(R.string.pedido_detalle_despachar_titulo)
                .setMessage(R.string.pedido_detalle_despachar_mensaje)
            ConfirmacionPedido.ENTREGAR -> dialogo.setTitle(R.string.pedido_detalle_entregar_titulo)
            ConfirmacionPedido.CANCELAR -> dialogo
                .setTitle(R.string.pedido_detalle_cancelar_titulo)
                .setMessage(R.string.pedido_detalle_cancelar_mensaje)
        }
        dialogo.show()
    }

    // Líneas del detalle: sin aviso de existencia ni botón Quitar.
    private class LineaAdapter : ListAdapter<FilaDetallePedido, LineaAdapter.LineaViewHolder>(LineaDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineaViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_detalle_pedido, parent, false)
            return LineaViewHolder(view)
        }

        override fun onBindViewHolder(holder: LineaViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        class LineaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
            private val tvSubtotal: TextView = itemView.findViewById(R.id.tvSubtotal)

            fun bind(fila: FilaDetallePedido) {
                val linea = fila.detalle
                tvNombre.text = fila.nombrePlanta
                tvCantidad.text = itemView.context.getString(
                    R.string.pedido_linea_cantidad,
                    linea.cantidad,
                    Dinero.formatear(linea.precioUnitarioCentavos)
                )
                tvSubtotal.text = Dinero.formatear(linea.subtotalCentavos)
            }
        }

        private object LineaDiff : DiffUtil.ItemCallback<FilaDetallePedido>() {
            override fun areItemsTheSame(oldItem: FilaDetallePedido, newItem: FilaDetallePedido): Boolean =
                oldItem.detalle.plantaId == newItem.detalle.plantaId

            override fun areContentsTheSame(oldItem: FilaDetallePedido, newItem: FilaDetallePedido): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_PEDIDO_ID = "pedidoId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(PedidoDetalleViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para PedidoDetalleFragment")
            val pedidoId = args.getLong(ARG_PEDIDO_ID)
            return PedidoDetalleViewModel(
                AppModule.providePedidoRepository(),
                AppModule.provideClienteRepository(),
                AppModule.providePlantaRepository(),
                pedidoId
            ) as T
        }
    }
}
