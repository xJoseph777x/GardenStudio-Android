package com.example.triplejardines7.ui.cliente

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentClienteDetalleBinding
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.jardin.JardinFragment

class ClienteDetalleFragment : Fragment() {

    private var _binding: FragmentClienteDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClienteDetalleViewModel by viewModels { Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClienteDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        viewModel.verJardinesEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { clienteId ->
                findNavController().navigate(
                    R.id.action_cliente_detalle_to_jardin,
                    Bundle().apply { putLong(JardinFragment.ARG_CLIENTE_ID, clienteId) }
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            require(modelClass.isAssignableFrom(ClienteDetalleViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            val args = extras[DEFAULT_ARGS_KEY]
                ?: throw IllegalArgumentException("Faltan argumentos para ClienteDetalleFragment")
            val clienteId = args.getLong(ARG_CLIENTE_ID)
            return ClienteDetalleViewModel(AppModule.provideClienteRepository(), clienteId) as T
        }
    }
}
