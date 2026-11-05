package com.example.triplejardines7.vista.planta

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPlantaBinding
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.vista.mostrarFoto
import com.example.triplejardines7.vistamodelo.planta.FilaPlanta
import com.example.triplejardines7.vistamodelo.planta.PlantaViewModel
import com.google.android.material.color.MaterialColors
import kotlinx.coroutines.CoroutineScope

class PlantaFragment : Fragment() {

    private var _binding: FragmentPlantaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlantaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlantaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Las fotos se cargan con el ciclo de vida de la vista: se cancelan al salir de la pantalla.
        val adapter = PlantaAdapter(viewLifecycleOwner.lifecycleScope) {
            viewModel.onPlantaSeleccionada(it.planta.id)
        }
        binding.rvPlantas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPlantas.adapter = adapter

        viewModel.plantas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.irADetalle.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let { plantaId ->
                findNavController().navigate(
                    R.id.action_planta_to_planta_detalle,
                    Bundle().apply { putInt(PlantaDetalleFragment.ARG_PLANTA_ID, plantaId) }
                )
            }
        }

        viewModel.irANueva.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_planta_to_planta_form)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvPlantas.adapter = null
        _binding = null
    }

    private class PlantaAdapter(
        private val scope: CoroutineScope,
        private val onClick: (FilaPlanta) -> Unit
    ) : ListAdapter<FilaPlanta, PlantaAdapter.PlantaViewHolder>(PlantaDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantaViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_planta, parent, false)
            return PlantaViewHolder(view)
        }

        override fun onBindViewHolder(holder: PlantaViewHolder, position: Int) {
            holder.bind(getItem(position), scope, onClick)
        }

        class PlantaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val ivFoto: ImageView = itemView.findViewById(R.id.ivFoto)
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
            private val tvTemporada: TextView = itemView.findViewById(R.id.tvTemporada)
            private val tvDisponibilidad: TextView = itemView.findViewById(R.id.tvDisponibilidad)

            fun bind(fila: FilaPlanta, scope: CoroutineScope, onClick: (FilaPlanta) -> Unit) {
                val context = itemView.context
                val planta = fila.planta
                ivFoto.mostrarFoto(planta.fotoUri, scope)
                tvNombre.text = planta.nombre
                tvPrecio.text = Dinero.formatear(planta.precioCentavos)
                tvTemporada.text = context.getString(
                    R.string.planta_temporada,
                    context.getString(planta.temporada.textoRes())
                )
                tvDisponibilidad.setText(fila.disponibilidad.textoRes())
                tvDisponibilidad.setTextColor(
                    MaterialColors.getColor(tvDisponibilidad, fila.disponibilidad.colorAttr())
                )
                itemView.setOnClickListener { onClick(fila) }
            }
        }

        private object PlantaDiff : DiffUtil.ItemCallback<FilaPlanta>() {
            override fun areItemsTheSame(oldItem: FilaPlanta, newItem: FilaPlanta): Boolean =
                oldItem.planta.id == newItem.planta.id

            override fun areContentsTheSame(oldItem: FilaPlanta, newItem: FilaPlanta): Boolean =
                oldItem == newItem
        }
    }
}
