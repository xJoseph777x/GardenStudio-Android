package com.example.triplejardines7.vista.mensaje

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentMensajesBinding
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.vistamodelo.mensaje.FilaMensaje
import com.example.triplejardines7.vistamodelo.mensaje.MensajesViewModel
import com.example.triplejardines7.vistamodelo.visita.formatearFechaHora
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import com.google.android.material.snackbar.Snackbar
import java.time.ZoneId

class MensajesFragment : Fragment() {

    private var _binding: FragmentMensajesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MensajesViewModel by viewModels()

    private var modoTecladoAntes = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMensajesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        val argumentos = requireArguments()
        viewModel.mostrarConversacion(argumentos.getInt(ARG_CLIENTE_ID), argumentos.getInt(ARG_VENDEDOR_ID))

        val adapter = MensajeAdapter()
        binding.rvMensajes.layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        binding.rvMensajes.adapter = adapter

        mostrarEncimaDelTeclado()

        viewModel.filas.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista) {
                if (lista.isNotEmpty()) binding.rvMensajes.scrollToPosition(lista.size - 1)
            }
        }

        viewModel.errorTexto.observe(viewLifecycleOwner) { error ->
            binding.tilTexto.error = when (error) {
                ErrorCampo.OBLIGATORIO -> getString(R.string.error_campo_obligatorio)
                null -> null
                else -> getString(R.string.mensajes_error_largo)
            }
        }

        viewModel.errorAlEnviar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.mensajes_error_enviar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun mostrarEncimaDelTeclado() {
        val espacioAbajo = binding.root.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { pantalla, insets ->
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            pantalla.updatePadding(bottom = espacioAbajo + maxOf(0, teclado - barras))
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)

        val lista = binding.rvMensajes
        lista.addOnLayoutChangeListener { _, _, _, _, abajo, _, _, _, abajoAntes ->
            val total = lista.adapter?.itemCount ?: 0
            if (abajo < abajoAntes && total > 0) lista.post { lista.scrollToPosition(total - 1) }
        }
    }

    override fun onResume() {
        super.onResume()
        val ventana = requireActivity().window
        modoTecladoAntes = ventana.attributes.softInputMode
        ventana.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    override fun onPause() {
        requireActivity().window.setSoftInputMode(modoTecladoAntes)
        super.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvMensajes.adapter = null
        _binding = null
    }

    private class MensajeAdapter : ListAdapter<FilaMensaje, MensajeAdapter.MensajeViewHolder>(MensajeDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MensajeViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mensaje, parent, false)
            return MensajeViewHolder(view)
        }

        override fun onBindViewHolder(holder: MensajeViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        class MensajeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val cardMensaje: MaterialCardView = itemView.findViewById(R.id.cardMensaje)
            private val tvTexto: TextView = itemView.findViewById(R.id.tvTexto)
            private val tvAutorFecha: TextView = itemView.findViewById(R.id.tvAutorFecha)

            fun bind(fila: FilaMensaje) {
                val context = itemView.context
                val mensaje = fila.mensaje
                tvTexto.text = mensaje.texto
                val autor = if (fila.esMio) context.getString(R.string.mensajes_tu) else mensaje.autorNombre
                val local = mensaje.fechaHora.atZone(ZoneId.systemDefault())
                val fecha = formatearFechaHora(local.toLocalDate(), local.toLocalTime())
                tvAutorFecha.text = context.getString(R.string.mensajes_autor_fecha, autor, fecha)

                val margen = (MARGEN_LADO_DP * context.resources.displayMetrics.density).toInt()
                val lugar = cardMensaje.layoutParams as FrameLayout.LayoutParams
                lugar.gravity = if (fila.esMio) Gravity.END else Gravity.START
                lugar.marginStart = if (fila.esMio) margen else 0
                lugar.marginEnd = if (fila.esMio) 0 else margen
                cardMensaje.layoutParams = lugar
                val color = if (fila.esMio) {
                    com.google.android.material.R.attr.colorPrimaryContainer
                } else {
                    com.google.android.material.R.attr.colorSurfaceVariant
                }
                cardMensaje.setCardBackgroundColor(MaterialColors.getColor(cardMensaje, color))
            }
        }

        private object MensajeDiff : DiffUtil.ItemCallback<FilaMensaje>() {
            override fun areItemsTheSame(oldItem: FilaMensaje, newItem: FilaMensaje): Boolean =
                oldItem.mensaje.id == newItem.mensaje.id

            override fun areContentsTheSame(oldItem: FilaMensaje, newItem: FilaMensaje): Boolean =
                oldItem == newItem
        }
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
        const val ARG_VENDEDOR_ID = "vendedorId"
        private const val MARGEN_LADO_DP = 48
    }
}
