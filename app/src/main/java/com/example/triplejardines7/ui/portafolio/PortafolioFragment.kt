package com.example.triplejardines7.ui.portafolio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentPortafolioBinding
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.domain.TipoServicio
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.mostrarFoto
import com.example.triplejardines7.ui.registro.textoRes
import com.example.triplejardines7.ui.visita.formatearFecha
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope

class PortafolioFragment : Fragment() {

    private var _binding: FragmentPortafolioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PortafolioViewModel by viewModels { Factory }

    // Opciones de los filtros: "Todos" (null) y los valores, en el mismo orden que los menús.
    private var opcionesJardin: List<Long?> = listOf(null)
    private val opcionesServicio: List<TipoServicio?> = listOf(null) + TipoServicio.entries

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPortafolioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = TrabajoAdapter(viewLifecycleOwner.lifecycleScope, viewModel.puedeDestacar) {
            viewModel.onCambiarDestacado(it.trabajo)
        }
        binding.rvTrabajos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTrabajos.adapter = adapter

        // Filtro de jardín: los nombres los da el ViewModel; "Todos los jardines" necesita Context.
        binding.etJardin.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onJardinSeleccionado(opcionesJardin.getOrNull(posicion))
        }
        viewModel.jardines.observe(viewLifecycleOwner) { jardines ->
            opcionesJardin = listOf(null) + jardines.map { it.id }
            val textos = listOf(getString(R.string.portafolio_todos_los_jardines)) + jardines.map { it.nombre }
            binding.etJardin.setSimpleItems(textos.toTypedArray())
            val elegido = opcionesJardin.indexOf(viewModel.filtroJardin.value).coerceAtLeast(0)
            binding.etJardin.setText(textos[elegido], false)
        }

        binding.etServicio.setSimpleItems(opcionesServicio.map { textoServicio(it) }.toTypedArray())
        binding.etServicio.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onServicioSeleccionado(opcionesServicio.getOrNull(posicion))
        }
        viewModel.filtroServicio.observe(viewLifecycleOwner) { tipo ->
            binding.etServicio.setText(textoServicio(tipo), false)
        }

        binding.cbSoloDestacados.setOnCheckedChangeListener { _, marcado -> viewModel.onSoloDestacados(marcado) }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is PortafolioUiState.Success -> adapter.submitList(state.filas)
                is PortafolioUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.errorDestacarEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.portafolio_error_destacar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvTrabajos.adapter = null
        _binding = null
    }

    private fun textoServicio(tipo: TipoServicio?): String =
        getString(tipo?.textoRes() ?: R.string.portafolio_todos_los_servicios)

    private class TrabajoAdapter(
        private val scope: CoroutineScope,
        private val puedeDestacar: Boolean,
        private val onCambiarDestacado: (FilaTrabajo) -> Unit
    ) : ListAdapter<FilaTrabajo, TrabajoAdapter.TrabajoViewHolder>(TrabajoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrabajoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_portafolio, parent, false)
            return TrabajoViewHolder(view)
        }

        override fun onBindViewHolder(holder: TrabajoViewHolder, position: Int) {
            holder.bind(getItem(position), scope, puedeDestacar, onCambiarDestacado)
        }

        class TrabajoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val ivAntes: ImageView = itemView.findViewById(R.id.ivAntes)
            private val ivDespues: ImageView = itemView.findViewById(R.id.ivDespues)
            private val tvJardin: TextView = itemView.findViewById(R.id.tvJardin)
            private val tvDestacado: TextView = itemView.findViewById(R.id.tvDestacado)
            private val tvServicio: TextView = itemView.findViewById(R.id.tvServicio)
            private val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
            private val btnDestacar: MaterialButton = itemView.findViewById(R.id.btnDestacar)

            fun bind(
                fila: FilaTrabajo,
                scope: CoroutineScope,
                puedeDestacar: Boolean,
                onCambiarDestacado: (FilaTrabajo) -> Unit
            ) {
                val trabajo = fila.trabajo
                // Sin una de las fotos se ve el logo (decisión del 23/10/2026).
                ivAntes.mostrarFoto(trabajo.fotoAntesUri, scope)
                ivDespues.mostrarFoto(trabajo.fotoDespuesUri, scope)
                tvJardin.text = fila.nombreJardin
                tvDestacado.visibility = if (trabajo.destacado) View.VISIBLE else View.GONE
                tvServicio.setText(trabajo.tipoServicio.textoRes())
                tvFecha.text = formatearFecha(trabajo.fecha)
                // Solo el Administrador destaca trabajos (fase 4).
                btnDestacar.visibility = if (puedeDestacar) View.VISIBLE else View.GONE
                btnDestacar.setText(
                    if (trabajo.destacado) R.string.portafolio_quitar_destacado else R.string.portafolio_destacar
                )
                btnDestacar.setOnClickListener { onCambiarDestacado(fila) }
            }
        }

        private object TrabajoDiff : DiffUtil.ItemCallback<FilaTrabajo>() {
            override fun areItemsTheSame(oldItem: FilaTrabajo, newItem: FilaTrabajo): Boolean =
                oldItem.trabajo.registroId == newItem.trabajo.registroId

            override fun areContentsTheSame(oldItem: FilaTrabajo, newItem: FilaTrabajo): Boolean =
                oldItem == newItem
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(PortafolioViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val puedeDestacar = AppModule.provideAuthRepository().observarSesion().value?.rol == Rol.ADMINISTRADOR
            return PortafolioViewModel(
                AppModule.providePortafolioRepository(),
                AppModule.provideJardinRepository(),
                puedeDestacar
            ) as T
        }
    }
}
