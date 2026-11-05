package com.example.triplejardines7.vista.pedido

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPedidoFormBinding
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.pedido.CampoPedido
import com.example.triplejardines7.vistamodelo.pedido.ErrorLineaPedido
import com.example.triplejardines7.vistamodelo.pedido.FilaDetallePedido
import com.example.triplejardines7.vistamodelo.pedido.OpcionPlanta
import com.example.triplejardines7.vistamodelo.pedido.PedidoFormViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class PedidoFormFragment : Fragment() {

    private var _binding: FragmentPedidoFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PedidoFormViewModel by viewModels()

    // Opciones de los menús, en el mismo orden que sus textos.
    private var clientes: List<Cliente> = emptyList()
    private var plantas: List<OpcionPlanta> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPedidoFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Los textos de las opciones necesitan Context: los pone la vista.
        binding.etCliente.setOnItemClickListener { _, _, posicion, _ ->
            clientes.getOrNull(posicion)?.let { viewModel.onClienteSeleccionado(it) }
        }
        binding.etPlanta.setOnItemClickListener { _, _, posicion, _ ->
            plantas.getOrNull(posicion)?.let { viewModel.onPlantaSeleccionada(it) }
        }
        viewModel.clientes.observe(viewLifecycleOwner) { lista ->
            clientes = lista
            binding.etCliente.setSimpleItems(lista.map { it.nombres.nombreCompleto }.toTypedArray())
        }
        viewModel.plantas.observe(viewLifecycleOwner) { lista ->
            plantas = lista
            binding.etPlanta.setSimpleItems(lista.map { textoPlanta(it) }.toTypedArray())
        }
        viewModel.cliente.observe(viewLifecycleOwner) { cliente ->
            cliente?.let { binding.etCliente.setText(it.nombres.nombreCompleto, false) }
        }
        viewModel.plantaSeleccionada.observe(viewLifecycleOwner) { opcion ->
            binding.etPlanta.setText(opcion?.let { textoPlanta(it) }.orEmpty(), false)
        }
        viewModel.errorLinea.observe(viewLifecycleOwner) { error ->
            binding.tilPlanta.error =
                if (error == ErrorLineaPedido.SIN_PLANTA) getString(R.string.error_campo_obligatorio) else null
            binding.tilCantidad.error =
                if (error == ErrorLineaPedido.CANTIDAD) getString(R.string.pedido_form_error_cantidad) else null
        }

        val adapter = LineaAdapter { viewModel.onQuitarPlanta(it.detalle.plantaId) }
        binding.rvDetalle.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDetalle.adapter = adapter
        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.errores.observe(viewLifecycleOwner) { errores ->
            binding.tilCliente.error = errores[CampoPedido.CLIENTE]?.let { getString(R.string.error_campo_obligatorio) }
            binding.tvErrorPlantas.visibility =
                if (errores.containsKey(CampoPedido.PLANTAS)) View.VISIBLE else View.GONE
        }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.pedido_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.pedido_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvDetalle.adapter = null
        _binding = null
    }

    private fun textoPlanta(opcion: OpcionPlanta): String = getString(
        R.string.pedido_form_opcion_planta,
        opcion.planta.nombre,
        Dinero.formatear(opcion.planta.precioCentavos),
        opcion.existencia
    )

    // Líneas del alta: con aviso si la cantidad pasa la existencia y botón Quitar.
    private class LineaAdapter(
        private val onQuitar: (FilaDetallePedido) -> Unit
    ) : ListAdapter<FilaDetallePedido, LineaAdapter.LineaViewHolder>(LineaDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineaViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_detalle_pedido, parent, false)
            return LineaViewHolder(view)
        }

        override fun onBindViewHolder(holder: LineaViewHolder, position: Int) {
            holder.bind(getItem(position), onQuitar)
        }

        class LineaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
            private val tvAviso: TextView = itemView.findViewById(R.id.tvAviso)
            private val tvSubtotal: TextView = itemView.findViewById(R.id.tvSubtotal)
            private val btnQuitar: MaterialButton = itemView.findViewById(R.id.btnQuitar)

            fun bind(fila: FilaDetallePedido, onQuitar: (FilaDetallePedido) -> Unit) {
                val context = itemView.context
                val linea = fila.detalle
                tvNombre.text = fila.nombrePlanta
                tvCantidad.text = context.getString(
                    R.string.pedido_linea_cantidad,
                    linea.cantidad,
                    Dinero.formatear(linea.precioUnitarioCentavos)
                )
                tvSubtotal.text = Dinero.formatear(linea.subtotalCentavos)
                tvAviso.visibility = if (fila.superaExistencia) View.VISIBLE else View.GONE
                tvAviso.text = context.getString(R.string.pedido_form_aviso_existencia, fila.existencia ?: 0)
                btnQuitar.visibility = View.VISIBLE
                btnQuitar.setOnClickListener { onQuitar(fila) }
            }
        }

        private object LineaDiff : DiffUtil.ItemCallback<FilaDetallePedido>() {
            override fun areItemsTheSame(oldItem: FilaDetallePedido, newItem: FilaDetallePedido): Boolean =
                oldItem.detalle.plantaId == newItem.detalle.plantaId

            override fun areContentsTheSame(oldItem: FilaDetallePedido, newItem: FilaDetallePedido): Boolean =
                oldItem == newItem
        }
    }
}
