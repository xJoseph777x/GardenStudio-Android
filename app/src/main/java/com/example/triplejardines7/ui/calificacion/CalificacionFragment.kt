package com.example.triplejardines7.ui.calificacion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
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
import com.example.triplejardines7.databinding.FragmentCalificacionBinding
import com.example.triplejardines7.ui.AppModule

class CalificacionFragment : Fragment() {

    private var _binding: FragmentCalificacionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CalificacionViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalificacionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = RankingAdapter { viewModel.onJardineroSeleccionado(it.resumen.jardinero.id) }
        binding.rvJardineros.layoutManager = LinearLayoutManager(requireContext())
        binding.rvJardineros.adapter = adapter

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is CalificacionUiState.Success -> adapter.submitList(state.filas)
                CalificacionUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (val destino = event.getContentIfNotHandled()) {
                CalificacionNavegacion.PorCalificar ->
                    findNavController().navigate(R.id.action_calificacion_to_por_calificar)
                is CalificacionNavegacion.Historial -> findNavController().navigate(
                    R.id.action_calificacion_to_historial_jardinero,
                    Bundle().apply { putLong(HistorialJardineroFragment.ARG_JARDINERO_ID, destino.jardineroId) }
                )
                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvJardineros.adapter = null
        _binding = null
    }

    private class RankingAdapter(
        private val onClick: (FilaRanking) -> Unit
    ) : ListAdapter<FilaRanking, RankingAdapter.RankingViewHolder>(RankingDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_calificacion_jardinero, parent, false)
            return RankingViewHolder(view)
        }

        override fun onBindViewHolder(holder: RankingViewHolder, position: Int) {
            holder.bind(getItem(position), onClick)
        }

        class RankingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvPosicion: TextView = itemView.findViewById(R.id.tvPosicion)
            private val tvJardinero: TextView = itemView.findViewById(R.id.tvJardinero)
            private val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
            private val tvPromedio: TextView = itemView.findViewById(R.id.tvPromedio)
            private val ratingPromedio: RatingBar = itemView.findViewById(R.id.ratingPromedio)

            fun bind(fila: FilaRanking, onClick: (FilaRanking) -> Unit) {
                val context = itemView.context
                val promedio = fila.resumen.promedio
                tvPosicion.text = fila.posicion?.toString() ?: context.getString(R.string.calificacion_sin_posicion)
                tvJardinero.text = fila.resumen.jardinero.nombre
                // Sin calificaciones: sin promedio ni estrellas (decisión del 23/10/2026).
                tvCantidad.text = if (promedio == null) {
                    context.getString(R.string.calificacion_sin_calificaciones)
                } else {
                    context.resources.getQuantityString(
                        R.plurals.calificacion_cantidad, fila.resumen.cantidad, fila.resumen.cantidad
                    )
                }
                tvPromedio.visibility = if (promedio == null) View.GONE else View.VISIBLE
                ratingPromedio.visibility = if (promedio == null) View.GONE else View.VISIBLE
                promedio?.let {
                    tvPromedio.text = formatearPromedio(it)
                    ratingPromedio.rating = it.toFloat()
                }
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object RankingDiff : DiffUtil.ItemCallback<FilaRanking>() {
            override fun areItemsTheSame(oldItem: FilaRanking, newItem: FilaRanking): Boolean =
                oldItem.resumen.jardinero.id == newItem.resumen.jardinero.id

            override fun areContentsTheSame(oldItem: FilaRanking, newItem: FilaRanking): Boolean =
                oldItem == newItem
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(CalificacionViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return CalificacionViewModel(
                AppModule.provideCalificacionRepository(),
                AppModule.provideJardineroRepository(),
                AppModule.provideVisitaRepository()
            ) as T
        }
    }
}
