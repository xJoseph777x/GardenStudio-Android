package com.example.triplejardines7.ui.registro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentRegistroVisitaBinding
import com.example.triplejardines7.domain.Actividad
import com.example.triplejardines7.domain.CampoRegistro
import com.example.triplejardines7.domain.Insumo
import com.example.triplejardines7.domain.TipoServicio
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.calificacion.CalificarVisitaFragment
import com.example.triplejardines7.ui.insumo.cantidadConUnidad
import com.example.triplejardines7.ui.mostrarFoto
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.snackbar.Snackbar

class RegistroVisitaFragment : Fragment() {

    private var _binding: FragmentRegistroVisitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegistroVisitaViewModel by viewModels { Factory }

    // Insumos que muestra el menú, en el mismo orden que sus textos.
    private var insumos: List<Insumo> = emptyList()

    // Un selector por foto, para saber a cuál va la elegida aunque la pantalla gire.
    private val elegirFotoAntes = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            conservarPermiso(it)
            viewModel.onFotoElegida(FotoRegistro.ANTES, it.toString())
        }
    }
    private val elegirFotoDespues = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            conservarPermiso(it)
            viewModel.onFotoElegida(FotoRegistro.DESPUES, it.toString())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistroVisitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Tipo de servicio: los textos necesitan Context, por eso las opciones las pone la vista.
        binding.etTipoServicio.setSimpleItems(TipoServicio.entries.map { getString(it.textoRes()) }.toTypedArray())
        binding.etTipoServicio.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onTipoSeleccionado(TipoServicio.entries[posicion])
        }
        viewModel.tipo.observe(viewLifecycleOwner) { tipo ->
            tipo?.let { binding.etTipoServicio.setText(getString(it.textoRes()), false) }
        }

        val actividadAdapter = ActividadAdapter { actividad, marcada ->
            viewModel.onActividadCambiada(actividad, marcada)
        }
        binding.rvActividades.layoutManager = LinearLayoutManager(requireContext())
        binding.rvActividades.adapter = actividadAdapter
        viewModel.actividades.observe(viewLifecycleOwner) { actividadAdapter.submitList(it) }

        // Insumos.
        binding.etInsumo.setOnItemClickListener { _, _, posicion, _ ->
            insumos.getOrNull(posicion)?.let { viewModel.onInsumoSeleccionado(it) }
        }
        viewModel.insumosDisponibles.observe(viewLifecycleOwner) { lista ->
            insumos = lista
            binding.etInsumo.setSimpleItems(lista.map { textoInsumo(it) }.toTypedArray())
        }
        viewModel.insumoSeleccionado.observe(viewLifecycleOwner) { insumo ->
            binding.etInsumo.setText(insumo?.let { textoInsumo(it) }.orEmpty(), false)
        }
        val usadoAdapter = InsumoUtilizadoAdapter { viewModel.onQuitarInsumo(it.insumo.id) }
        binding.rvInsumosUtilizados.layoutManager = LinearLayoutManager(requireContext())
        binding.rvInsumosUtilizados.adapter = usadoAdapter
        viewModel.insumosUtilizados.observe(viewLifecycleOwner) { usadoAdapter.submitList(it) }
        viewModel.errorInsumo.observe(viewLifecycleOwner) { error ->
            binding.tilInsumo.error = if (error is ErrorAgregarInsumo.SinInsumo) {
                getString(R.string.error_campo_obligatorio)
            } else {
                null
            }
            binding.tilCantidadInsumo.error = when (error) {
                ErrorAgregarInsumo.Cantidad -> getString(R.string.registro_visita_error_cantidad)
                is ErrorAgregarInsumo.Existencia -> getString(
                    R.string.registro_visita_error_existencia,
                    resources.cantidadConUnidad(error.insumo.unidad, error.disponible)
                )
                else -> null
            }
        }

        // Fotos: sin foto, la tarjeta queda vacía con su texto.
        viewModel.fotoAntes.observe(viewLifecycleOwner) { mostrar(binding.ivFotoAntes, it) }
        viewModel.fotoDespues.observe(viewLifecycleOwner) { mostrar(binding.ivFotoDespues, it) }
        viewModel.elegirFotoEvent.observe(viewLifecycleOwner) { event ->
            val pedido = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            when (event.getContentIfNotHandled()) {
                FotoRegistro.ANTES -> elegirFotoAntes.launch(pedido)
                FotoRegistro.DESPUES -> elegirFotoDespues.launch(pedido)
                null -> Unit
            }
        }

        // El ViewModel no puede traducir los errores sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val errores = (state as? RegistroVisitaUiState.Invalido)?.errores.orEmpty()
            binding.tilTipoServicio.error = errores[CampoRegistro.TIPO_SERVICIO]
                ?.let { getString(R.string.error_campo_obligatorio) }
            binding.tvErrorActividades.visibility =
                if (errores.containsKey(CampoRegistro.ACTIVIDADES)) View.VISIBLE else View.GONE
            val mensaje = when (state) {
                RegistroVisitaUiState.ErrorInventario -> R.string.registro_visita_error_inventario
                RegistroVisitaUiState.ErrorGuardar -> R.string.registro_visita_error_guardar
                else -> null
            }
            mensaje?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() }
        }

        // Al cerrar el registro se pide la calificación (módulo 11). La acción saca el registro de la
        // pila: al enviar u omitir se regresa a la Agenda.
        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.registro_visita_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigate(
                    R.id.action_registro_visita_to_calificar_visita,
                    Bundle().apply {
                        putLong(CalificarVisitaFragment.ARG_VISITA_ID, requireArguments().getLong(ARG_VISITA_ID))
                    }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvActividades.adapter = null
        binding.rvInsumosUtilizados.adapter = null
        _binding = null
    }

    private fun textoInsumo(insumo: Insumo): String = getString(
        R.string.registro_visita_opcion_insumo,
        insumo.nombre,
        resources.cantidadConUnidad(insumo.unidad, insumo.existencia)
    )

    private fun mostrar(imageView: ImageView, uri: String?) {
        if (uri == null) {
            imageView.setImageDrawable(null)
        } else {
            imageView.mostrarFoto(uri, viewLifecycleOwner.lifecycleScope)
        }
    }

    // Permiso de lectura permanente sobre la foto (como el catálogo, tarea 53).
    private fun conservarPermiso(uri: Uri) {
        try {
            requireContext().contentResolver
                .takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Sin permiso permanente: no impide usar la foto ahora.
        }
    }

    private class ActividadAdapter(
        private val onCambio: (Actividad, Boolean) -> Unit
    ) : ListAdapter<FilaActividad, ActividadAdapter.ActividadViewHolder>(ActividadDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActividadViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_actividad, parent, false)
            return ActividadViewHolder(view)
        }

        override fun onBindViewHolder(holder: ActividadViewHolder, position: Int) {
            holder.bind(getItem(position), onCambio)
        }

        class ActividadViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val cbActividad: MaterialCheckBox = itemView.findViewById(R.id.cbActividad)

            fun bind(fila: FilaActividad, onCambio: (Actividad, Boolean) -> Unit) {
                // Sin listener mientras se pone el valor, para no avisar un cambio que no hizo el usuario.
                cbActividad.setOnCheckedChangeListener(null)
                cbActividad.setText(fila.actividad.textoRes())
                cbActividad.isChecked = fila.marcada
                cbActividad.setOnCheckedChangeListener { _, marcada -> onCambio(fila.actividad, marcada) }
            }
        }

        private object ActividadDiff : DiffUtil.ItemCallback<FilaActividad>() {
            override fun areItemsTheSame(oldItem: FilaActividad, newItem: FilaActividad): Boolean =
                oldItem.actividad == newItem.actividad

            override fun areContentsTheSame(oldItem: FilaActividad, newItem: FilaActividad): Boolean =
                oldItem == newItem
        }
    }

    private class InsumoUtilizadoAdapter(
        private val onQuitar: (FilaInsumoUtilizado) -> Unit
    ) : ListAdapter<FilaInsumoUtilizado, InsumoUtilizadoAdapter.UsadoViewHolder>(UsadoDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsadoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_insumo_utilizado, parent, false)
            return UsadoViewHolder(view)
        }

        override fun onBindViewHolder(holder: UsadoViewHolder, position: Int) {
            holder.bind(getItem(position), onQuitar)
        }

        class UsadoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
            private val btnQuitar: MaterialButton = itemView.findViewById(R.id.btnQuitar)

            fun bind(fila: FilaInsumoUtilizado, onQuitar: (FilaInsumoUtilizado) -> Unit) {
                tvNombre.text = fila.insumo.nombre
                tvCantidad.text = itemView.resources.cantidadConUnidad(fila.insumo.unidad, fila.cantidad)
                btnQuitar.setOnClickListener { onQuitar(fila) }
            }
        }

        private object UsadoDiff : DiffUtil.ItemCallback<FilaInsumoUtilizado>() {
            override fun areItemsTheSame(oldItem: FilaInsumoUtilizado, newItem: FilaInsumoUtilizado): Boolean =
                oldItem.insumo.id == newItem.insumo.id

            override fun areContentsTheSame(oldItem: FilaInsumoUtilizado, newItem: FilaInsumoUtilizado): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_VISITA_ID = "visitaId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(RegistroVisitaViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para RegistroVisitaFragment")
            val visitaId = args.getLong(ARG_VISITA_ID)
            return RegistroVisitaViewModel(
                AppModule.provideRegistroVisitaRepository(),
                AppModule.provideVisitaRepository(),
                AppModule.provideJardinRepository(),
                AppModule.provideClienteRepository(),
                AppModule.provideInsumoRepository(),
                visitaId
            ) as T
        }
    }
}
