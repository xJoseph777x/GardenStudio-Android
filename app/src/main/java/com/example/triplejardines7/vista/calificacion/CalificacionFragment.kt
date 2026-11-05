package com.example.triplejardines7.vista.calificacion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentCalificacionBinding
import com.example.triplejardines7.vistamodelo.calificacion.CalificacionViewModel
import com.example.triplejardines7.vistamodelo.calificacion.FilaRanking
import com.example.triplejardines7.vistamodelo.calificacion.formatearPromedio

class CalificacionFragment : Fragment() {

    private var _binding: FragmentCalificacionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CalificacionViewModel by viewModels()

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

        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irAPorCalificar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_calificacion_to_por_calificar)
            }
        }

        viewModel.irAHistorial.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { jardineroId ->
                findNavController().navigate(
                    R.id.action_calificacion_to_historial_jardinero,
                    Bundle().apply { putInt(HistorialJardineroFragment.ARG_JARDINERO_ID, jardineroId) }
                )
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
                val promedio = fila.resumen.promedioCentesimas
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
                    ratingPromedio.rating = it / 100f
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
}
