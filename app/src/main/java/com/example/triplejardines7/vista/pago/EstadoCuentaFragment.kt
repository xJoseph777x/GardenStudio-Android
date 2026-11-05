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
import com.example.triplejardines7.databinding.FragmentEstadoCuentaBinding
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.vista.registro.textoRes
import com.example.triplejardines7.vistamodelo.pago.EstadoCuentaViewModel
import com.example.triplejardines7.vistamodelo.pago.FilaPago
import com.google.android.material.color.MaterialColors

class EstadoCuentaFragment : Fragment() {

    private var _binding: FragmentEstadoCuentaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EstadoCuentaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEstadoCuentaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        viewModel.mostrarEstadoCuenta(requireArguments().getInt(ARG_CLIENTE_ID))

        val adapter = CargoAdapter { viewModel.onCargoSeleccionado(it) }
        binding.rvMovimientos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMovimientos.adapter = adapter
        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        // Un renglón por contrato activo: "Servicio · Jardín". Los textos necesitan Context.
        viewModel.contratos.observe(viewLifecycleOwner) { contratos ->
            binding.tvContrato.text = if (contratos.isEmpty()) {
                getString(R.string.estado_cuenta_sin_contrato)
            } else {
                contratos.joinToString("\n") {
                    getString(R.string.visita_opcion, getString(it.tipoServicio.textoRes()), it.nombreJardin)
                }
            }
        }

        viewModel.irAPagarCargo.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { pagoId ->
                findNavController().navigate(
                    R.id.action_estado_cuenta_to_pago_form,
                    Bundle().apply { putInt(PagoFormFragment.ARG_PAGO_ID, pagoId) }
                )
            }
        }

        viewModel.irARegistrarPago.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_estado_cuenta_to_pago_form,
                    Bundle().apply { putInt(PagoFormFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvMovimientos.adapter = null
        _binding = null
    }

    private class CargoAdapter(
        private val onClick: (FilaPago) -> Unit
    ) : ListAdapter<FilaPago, CargoAdapter.CargoViewHolder>(CargoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CargoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_estado_cuenta, parent, false)
            return CargoViewHolder(view)
        }

        override fun onBindViewHolder(holder: CargoViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class CargoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvConcepto: TextView = itemView.findViewById(R.id.tvConcepto)
            private val tvMonto: TextView = itemView.findViewById(R.id.tvMonto)
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
            private val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)

            fun bind(fila: FilaPago, onClick: (FilaPago) -> Unit) {
                val context = itemView.context
                tvConcepto.text = context.conceptoPago(fila.pago)
                tvMonto.text = Dinero.formatear(fila.pago.montoCentavos)
                tvFecha.text = context.fechaPago(fila.pago)
                tvEstado.setText(fila.estado.textoRes())
                tvEstado.setTextColor(MaterialColors.getColor(tvEstado, fila.estado.colorAttr()))
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object CargoDiff : DiffUtil.ItemCallback<FilaPago>() {
            override fun areItemsTheSame(oldItem: FilaPago, newItem: FilaPago): Boolean =
                oldItem.pago.id == newItem.pago.id

            override fun areContentsTheSame(oldItem: FilaPago, newItem: FilaPago): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
    }
}
