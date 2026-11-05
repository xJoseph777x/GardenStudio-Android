package com.example.triplejardines7.vista.calificacion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentHistorialJardineroBinding
import com.example.triplejardines7.vistamodelo.calificacion.FilaCalificacionJardinero
import com.example.triplejardines7.vistamodelo.calificacion.HistorialJardineroViewModel
import com.example.triplejardines7.vistamodelo.visita.formatearFecha

class HistorialJardineroFragment : Fragment() {

    private var _binding: FragmentHistorialJardineroBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistorialJardineroViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistorialJardineroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        viewModel.mostrarJardinero(requireArguments().getInt(ARG_JARDINERO_ID))

        val adapter = CalificacionAdapter()
        binding.rvCalificaciones.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCalificaciones.adapter = adapter

        viewModel.filas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        // Los plurales necesitan Context: el texto se resuelve aquí.
        viewModel.cantidad.observe(viewLifecycleOwner) { cantidad ->
            binding.tvCantidad.text = if (cantidad == 0) {
                getString(R.string.calificacion_sin_calificaciones)
            } else {
                resources.getQuantityString(R.plurals.calificacion_cantidad, cantidad, cantidad)
            }
        }
        viewModel.visitasRealizadas.observe(viewLifecycleOwner) { visitas ->
            binding.tvVisitas.text = resources.getQuantityString(R.plurals.historial_jardinero_visitas, visitas, visitas)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvCalificaciones.adapter = null
        _binding = null
    }

    private class CalificacionAdapter :
        ListAdapter<FilaCalificacionJardinero, CalificacionAdapter.CalificacionViewHolder>(CalificacionDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalificacionViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_calificacion_visita, parent, false)
            return CalificacionViewHolder(view)
        }

        override fun onBindViewHolder(holder: CalificacionViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        class CalificacionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
            private val ratingCalificacion: RatingBar = itemView.findViewById(R.id.ratingCalificacion)
            private val tvJardin: TextView = itemView.findViewById(R.id.tvJardin)
            private val tvComentario: TextView = itemView.findViewById(R.id.tvComentario)

            fun bind(fila: FilaCalificacionJardinero) {
                tvFecha.text = fila.fechaVisita?.let { formatearFecha(it) }.orEmpty()
                ratingCalificacion.rating = fila.calificacion.estrellas.toFloat()
                tvJardin.text = fila.nombreJardin
                val comentario = fila.calificacion.comentario
                tvComentario.text = comentario.orEmpty()
                tvComentario.visibility = if (comentario == null) View.GONE else View.VISIBLE
            }
        }

        private object CalificacionDiff : DiffUtil.ItemCallback<FilaCalificacionJardinero>() {
            override fun areItemsTheSame(oldItem: FilaCalificacionJardinero, newItem: FilaCalificacionJardinero): Boolean =
                oldItem.calificacion.id == newItem.calificacion.id

            override fun areContentsTheSame(oldItem: FilaCalificacionJardinero, newItem: FilaCalificacionJardinero): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_JARDINERO_ID = "jardineroId"
    }
}
