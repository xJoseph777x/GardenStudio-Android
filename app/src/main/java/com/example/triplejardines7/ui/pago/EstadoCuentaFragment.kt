package com.example.triplejardines7.ui.pago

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
import com.example.triplejardines7.databinding.FragmentEstadoCuentaBinding
import com.example.triplejardines7.domain.Dinero
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.registro.textoRes
import com.google.android.material.color.MaterialColors

class EstadoCuentaFragment : Fragment() {

    private var _binding: FragmentEstadoCuentaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EstadoCuentaViewModel by viewModels { Factory }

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

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            val args = when (val destino = event.getContentIfNotHandled()) {
                is EstadoCuentaNavegacion.PagarCargo ->
                    Bundle().apply { putLong(PagoFormFragment.ARG_PAGO_ID, destino.pagoId) }
                is EstadoCuentaNavegacion.RegistrarPago ->
                    Bundle().apply { putLong(PagoFormFragment.ARG_CLIENTE_ID, destino.clienteId) }
                null -> return@observe
            }
            findNavController().navigate(R.id.action_estado_cuenta_to_pago_form, args)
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

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(EstadoCuentaViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para EstadoCuentaFragment")
            val clienteId = args.getLong(ARG_CLIENTE_ID)
            return EstadoCuentaViewModel(
                AppModule.providePagoRepository(),
                AppModule.provideClienteRepository(),
                AppModule.provideContratoRepository(),
                AppModule.provideJardinRepository(),
                clienteId
            ) as T
        }
    }
}
