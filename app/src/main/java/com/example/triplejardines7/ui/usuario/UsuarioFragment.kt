package com.example.triplejardines7.ui.usuario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.example.triplejardines7.databinding.FragmentUsuarioBinding
import com.example.triplejardines7.ui.AppModule

class UsuarioFragment : Fragment() {

    private var _binding: FragmentUsuarioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UsuarioViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsuarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        val adapter = UsuarioAdapter()
        binding.rvUsuarios.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUsuarios.adapter = adapter

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UsuarioUiState.Success -> adapter.submitList(state.filas)
                UsuarioUiState.Empty -> adapter.submitList(emptyList())
                else -> Unit
            }
        }

        viewModel.nuevoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_usuario_to_usuario_form)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvUsuarios.adapter = null
        _binding = null
    }

    private class UsuarioAdapter : ListAdapter<FilaUsuario, UsuarioAdapter.UsuarioViewHolder>(UsuarioDiff) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_usuario, parent, false)
            return UsuarioViewHolder(view)
        }

        override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        class UsuarioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
            private val tvNombreUsuario: TextView = itemView.findViewById(R.id.tvNombreUsuario)
            private val tvRol: TextView = itemView.findViewById(R.id.tvRol)
            private val tvDetalle: TextView = itemView.findViewById(R.id.tvDetalle)

            fun bind(fila: FilaUsuario) {
                val context = itemView.context
                val usuario = fila.usuario
                tvNombre.text = usuario.nombres.nombreCompleto
                tvNombreUsuario.text = context.getString(R.string.usuario_nombre_usuario, usuario.nombreUsuario)
                tvRol.setText(usuario.rol.textoRes())
                // Zona del jardinero o cliente ligado; nada para los otros roles.
                val detalle = when {
                    usuario.zona != null -> context.getString(R.string.jardin_zona, usuario.zona)
                    fila.nombreCliente != null -> context.getString(R.string.visita_cliente, fila.nombreCliente)
                    else -> null
                }
                tvDetalle.text = detalle
                tvDetalle.visibility = if (detalle != null) View.VISIBLE else View.GONE
            }
        }

        private object UsuarioDiff : DiffUtil.ItemCallback<FilaUsuario>() {
            override fun areItemsTheSame(oldItem: FilaUsuario, newItem: FilaUsuario): Boolean =
                oldItem.usuario.id == newItem.usuario.id

            override fun areContentsTheSame(oldItem: FilaUsuario, newItem: FilaUsuario): Boolean =
                oldItem == newItem
        }
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(UsuarioViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return UsuarioViewModel(
                AppModule.provideUsuarioRepository(),
                AppModule.provideClienteRepository()
            ) as T
        }
    }
}
