package com.example.triplejardines7.ui.visita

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
import com.example.triplejardines7.databinding.FragmentVisitaBinding
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.registro.RegistroVisitaFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class VisitaFragment : Fragment() {

    private var _binding: FragmentVisitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VisitaViewModel by viewModels { Factory }

    // Opciones del filtro: "Todas" (null) y las zonas de la agenda, en el mismo orden que el menú.
    private var opcionesZona: List<String?> = listOf(null)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVisitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = VisitaAdapter(
            onReasignar = { viewModel.onReasignar(it.visita.id) },
            onCancelar = { confirmarCancelacion(it) },
            onRegistrar = { viewModel.onRegistrar(it.visita.id) }
        )
        binding.rvVisitas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVisitas.adapter = adapter

        binding.etZona.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onZonaSeleccionada(opcionesZona.getOrNull(posicion))
        }
        viewModel.zonas.observe(viewLifecycleOwner) { zonas ->
            opcionesZona = listOf(null) + zonas
            binding.etZona.setSimpleItems(opcionesZona.map { textoZona(it) }.toTypedArray())
        }
        viewModel.filtroZona.observe(viewLifecycleOwner) { zona ->
            binding.etZona.setText(textoZona(zona), false)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is VisitaUiState.Success -> adapter.submitList(state.filas)
                VisitaUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            when (val destino = event.getContentIfNotHandled()) {
                VisitaNavegacion.Nueva ->
                    findNavController().navigate(R.id.action_visita_to_visita_form)
                is VisitaNavegacion.Reasignar -> findNavController().navigate(
                    R.id.action_visita_to_reasignar_visita,
                    Bundle().apply { putLong(ReasignarVisitaFragment.ARG_VISITA_ID, destino.visitaId) }
                )
                is VisitaNavegacion.Registrar -> findNavController().navigate(
                    R.id.action_visita_to_registro_visita,
                    Bundle().apply { putLong(RegistroVisitaFragment.ARG_VISITA_ID, destino.visitaId) }
                )
                null -> Unit
            }
        }

        viewModel.mensajeEvent.observe(viewLifecycleOwner) { event ->
            val texto = when (event.getContentIfNotHandled()) {
                VisitaMensaje.CANCELADA -> R.string.visita_cancelada
                VisitaMensaje.ERROR_CANCELAR -> R.string.visita_error_cancelar
                null -> return@observe
            }
            Snackbar.make(binding.root, texto, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvVisitas.adapter = null
        _binding = null
    }

    private fun textoZona(zona: String?): String = zona ?: getString(R.string.visita_todas_las_zonas)

    private fun confirmarCancelacion(fila: FilaVisita) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.visita_cancelar_titulo)
            .setMessage(
                getString(
                    R.string.visita_cancelar_mensaje,
                    formatearFechaHora(fila.visita.fecha, fila.visita.hora),
                    fila.nombreJardin
                )
            )
            .setNegativeButton(R.string.visita_cancelar_volver, null)
            .setPositiveButton(R.string.visita_cancelar_confirmar) { _, _ ->
                viewModel.onCancelarVisita(fila.visita.id)
            }
            .show()
    }

    private class VisitaAdapter(
        private val onReasignar: (FilaVisita) -> Unit,
        private val onCancelar: (FilaVisita) -> Unit,
        private val onRegistrar: (FilaVisita) -> Unit
    ) : ListAdapter<FilaVisita, VisitaAdapter.VisitaViewHolder>(VisitaDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitaViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_visita, parent, false)
            return VisitaViewHolder(view)
        }

        override fun onBindViewHolder(holder: VisitaViewHolder, position: Int) {
            holder.bind(getItem(position), onReasignar, onCancelar, onRegistrar)
        }

        class VisitaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
            private val tvJardin: TextView = itemView.findViewById(R.id.tvJardin)
            private val tvCliente: TextView = itemView.findViewById(R.id.tvCliente)
            private val tvJardinero: TextView = itemView.findViewById(R.id.tvJardinero)
            private val tvZona: TextView = itemView.findViewById(R.id.tvZona)
            private val btnReasignar: MaterialButton = itemView.findViewById(R.id.btnReasignar)
            private val btnCancelar: MaterialButton = itemView.findViewById(R.id.btnCancelar)
            private val btnRegistrar: MaterialButton = itemView.findViewById(R.id.btnRegistrar)
            private val tvAtrasada: TextView = itemView.findViewById(R.id.tvAtrasada)

            fun bind(
                fila: FilaVisita,
                onReasignar: (FilaVisita) -> Unit,
                onCancelar: (FilaVisita) -> Unit,
                onRegistrar: (FilaVisita) -> Unit
            ) {
                val context = itemView.context
                tvFechaHora.text = formatearFechaHora(fila.visita.fecha, fila.visita.hora)
                tvAtrasada.visibility = if (fila.atrasada) View.VISIBLE else View.GONE
                // Solo se registran las de hoy o atrasadas (módulo 8).
                btnRegistrar.visibility = if (fila.registrable) View.VISIBLE else View.GONE
                btnRegistrar.setOnClickListener { onRegistrar(fila) }
                tvJardin.text = fila.nombreJardin
                tvCliente.text = context.getString(R.string.visita_cliente, fila.nombreCliente)
                tvJardinero.text = context.getString(R.string.visita_jardinero, fila.nombreJardinero)
                tvZona.text = context.getString(R.string.jardin_zona, fila.zona)
                btnReasignar.setOnClickListener { onReasignar(fila) }
                btnCancelar.setOnClickListener { onCancelar(fila) }
            }
        }

        private object VisitaDiff : DiffUtil.ItemCallback<FilaVisita>() {
            override fun areItemsTheSame(oldItem: FilaVisita, newItem: FilaVisita): Boolean =
                oldItem.visita.id == newItem.visita.id

            override fun areContentsTheSame(oldItem: FilaVisita, newItem: FilaVisita): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_SOLO_POR_REGISTRAR = "soloPorRegistrar"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(VisitaViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            // Desde la tarjeta "Registro de visitas" del menú llega true; desde "Agenda", false.
            val soloPorRegistrar = extras[DEFAULT_ARGS_KEY]?.getBoolean(ARG_SOLO_POR_REGISTRAR, false) ?: false
            // El jardinero con sesión solo ve sus visitas (fase 4).
            val jardineroId = AppModule.provideAuthRepository().observarSesion().value
                ?.takeIf { it.rol == Rol.JARDINERO }?.id
            return VisitaViewModel(
                AppModule.provideVisitaRepository(),
                AppModule.provideJardinRepository(),
                AppModule.provideClienteRepository(),
                AppModule.provideJardineroRepository(),
                soloPorRegistrar,
                jardineroId
            ) as T
        }
    }
}
