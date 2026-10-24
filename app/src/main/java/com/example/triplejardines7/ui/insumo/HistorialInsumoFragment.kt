package com.example.triplejardines7.ui.insumo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentHistorialInsumoBinding
import com.example.triplejardines7.domain.TipoMovimiento
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.pedido.numeroPedido
import com.google.android.material.color.MaterialColors
import java.time.format.DateTimeFormatter
import java.util.Locale

class HistorialInsumoFragment : Fragment() {

    private var _binding: FragmentHistorialInsumoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistorialInsumoViewModel by viewModels { Factory }

    // Opciones del filtro: "Todos" (null) y cada tipo de movimiento.
    private val opcionesFiltro: List<TipoMovimiento?> = listOf(null) + TipoMovimiento.entries

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistorialInsumoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = MovimientoAdapter()
        binding.rvMovimientos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMovimientos.adapter = adapter

        binding.etTipo.setSimpleItems(opcionesFiltro.map { textoFiltro(it) }.toTypedArray())
        binding.etTipo.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onFiltroSeleccionado(opcionesFiltro[posicion])
        }
        viewModel.filtro.observe(viewLifecycleOwner) { tipo ->
            binding.etTipo.setText(textoFiltro(tipo), false)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HistorialInsumoUiState.Success -> adapter.submitList(state.filas)
                HistorialInsumoUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvMovimientos.adapter = null
        _binding = null
    }

    private fun textoFiltro(tipo: TipoMovimiento?): String =
        getString(tipo?.textoRes() ?: R.string.historial_insumo_todos)

    private class MovimientoAdapter :
        ListAdapter<FilaMovimiento, MovimientoAdapter.MovimientoViewHolder>(MovimientoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovimientoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_movimiento_insumo, parent, false)
            return MovimientoViewHolder(view)
        }

        override fun onBindViewHolder(holder: MovimientoViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        class MovimientoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvInsumo: TextView = itemView.findViewById(R.id.tvInsumo)
            private val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
            private val tvTipo: TextView = itemView.findViewById(R.id.tvTipo)
            private val tvUsuario: TextView = itemView.findViewById(R.id.tvUsuario)
            private val tvVisita: TextView = itemView.findViewById(R.id.tvVisita)
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)

            fun bind(fila: FilaMovimiento) {
                val movimiento = fila.movimiento
                tvInsumo.text = fila.nombreInsumo
                tvCantidad.text = itemView.resources.cantidadConUnidad(fila.unidad, movimiento.cantidad, conSigno = true)
                // Verde (color primario) si suma a la existencia; rojo si resta.
                val color = if (movimiento.cantidad > 0) {
                    com.google.android.material.R.attr.colorPrimary
                } else {
                    com.google.android.material.R.attr.colorError
                }
                tvCantidad.setTextColor(MaterialColors.getColor(tvCantidad, color))
                tvTipo.setText(movimiento.tipo.textoRes())
                // Quién lo hizo (fase 4); los de ejemplo no tienen usuario. Origen del movimiento:
                // la visita de un consumo (módulo 8) o el pedido de una venta (módulo 9).
                tvUsuario.text = fila.nombreUsuario ?: itemView.context.getString(R.string.historial_insumo_sin_usuario)
                val context = itemView.context
                val origen = when {
                    fila.jardinVisita != null -> context.getString(R.string.historial_insumo_visita, fila.jardinVisita)
                    movimiento.pedidoId != null ->
                        context.getString(R.string.pedido_numero, numeroPedido(movimiento.pedidoId))
                    else -> null
                }
                tvVisita.visibility = if (origen != null) View.VISIBLE else View.GONE
                tvVisita.text = origen
                tvFecha.text = movimiento.fechaHora.format(FORMATO_FECHA)
            }
        }

        private object MovimientoDiff : DiffUtil.ItemCallback<FilaMovimiento>() {
            override fun areItemsTheSame(oldItem: FilaMovimiento, newItem: FilaMovimiento): Boolean =
                oldItem.movimiento.id == newItem.movimiento.id

            override fun areContentsTheSame(oldItem: FilaMovimiento, newItem: FilaMovimiento): Boolean =
                oldItem == newItem
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HistorialInsumoViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return HistorialInsumoViewModel(
                AppModule.provideInsumoRepository(),
                AppModule.provideVisitaRepository(),
                AppModule.provideJardinRepository(),
                AppModule.provideUsuarioRepository()
            ) as T
        }
    }

    private companion object {
        // "20 oct 2026 · 09:30" (formato de la maqueta).
        val FORMATO_FECHA: DateTimeFormatter =
            DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.forLanguageTag("es-MX"))
    }
}
