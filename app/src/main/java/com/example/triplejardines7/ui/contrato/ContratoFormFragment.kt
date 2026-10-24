package com.example.triplejardines7.ui.contrato

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.databinding.FragmentContratoFormBinding
import com.example.triplejardines7.domain.CampoContrato
import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.ErrorCampo
import com.example.triplejardines7.domain.Jardin
import com.example.triplejardines7.domain.TipoServicio
import com.example.triplejardines7.ui.AppModule
import com.example.triplejardines7.ui.registro.textoRes
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class ContratoFormFragment : Fragment() {

    private var _binding: FragmentContratoFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ContratoFormViewModel by viewModels { Factory }

    // Opciones de los menús, en el mismo orden que sus textos.
    private var clientes: List<Cliente> = emptyList()
    private var jardines: List<Jardin> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContratoFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Los textos de las opciones necesitan Context: los pone la vista.
        binding.etServicio.setSimpleItems(TipoServicio.entries.map { getString(it.textoRes()) }.toTypedArray())
        binding.etServicio.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onServicioSeleccionado(TipoServicio.entries[posicion])
        }
        binding.etCliente.setOnItemClickListener { _, _, posicion, _ ->
            clientes.getOrNull(posicion)?.let { viewModel.onClienteSeleccionado(it) }
        }
        binding.etJardin.setOnItemClickListener { _, _, posicion, _ ->
            jardines.getOrNull(posicion)?.let { viewModel.onJardinSeleccionado(it) }
        }
        viewModel.clientes.observe(viewLifecycleOwner) { lista ->
            clientes = lista
            binding.etCliente.setSimpleItems(lista.map { it.nombres.nombreCompleto }.toTypedArray())
        }
        viewModel.jardines.observe(viewLifecycleOwner) { lista ->
            jardines = lista
            binding.etJardin.setSimpleItems(lista.map { it.nombre }.toTypedArray())
        }
        viewModel.cliente.observe(viewLifecycleOwner) { cliente ->
            cliente?.let { binding.etCliente.setText(it.nombres.nombreCompleto, false) }
        }
        viewModel.jardin.observe(viewLifecycleOwner) { jardin ->
            binding.etJardin.setText(jardin?.nombre.orEmpty(), false)
        }
        viewModel.servicio.observe(viewLifecycleOwner) { servicio ->
            servicio?.let { binding.etServicio.setText(getString(it.textoRes()), false) }
        }
        viewModel.numeroMensualidades.observe(viewLifecycleOwner) { numero ->
            binding.tvMensualidades.text =
                resources.getQuantityString(R.plurals.contrato_form_mensualidades, numero, numero)
        }

        viewModel.elegirFechaEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { mostrarSelectorFecha(it.campo, it.fecha) }
        }
        // Si la pantalla giró con un selector abierto, se le vuelve a poner su respuesta.
        FechaContrato.entries.forEach { campo ->
            (childFragmentManager.findFragmentByTag(campo.tag()) as? MaterialDatePicker<*>)
                ?.let { escucharFecha(campo, it) }
        }

        // El ViewModel no puede traducir los errores sin Context: el texto se resuelve aquí.
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val errores = (state as? ContratoFormUiState.Invalido)?.errores.orEmpty()
            CampoContrato.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
            if (state is ContratoFormUiState.ErrorGuardar) {
                Snackbar.make(binding.root, R.string.contrato_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.guardadoEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.contrato_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // MaterialDatePicker trabaja con milisegundos en UTC; se convierten sin zona horaria.
    // El inicio puede ser pasado (contratos que ya corren).
    private fun mostrarSelectorFecha(campo: FechaContrato, actual: LocalDate?) {
        val inicial = actual ?: LocalDate.now()
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(if (campo == FechaContrato.INICIO) R.string.contrato_form_fecha_inicio else R.string.contrato_form_fecha_fin)
            .setSelection(inicial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
            .build()
        escucharFecha(campo, picker)
        picker.show(childFragmentManager, campo.tag())
    }

    private fun escucharFecha(campo: FechaContrato, picker: MaterialDatePicker<*>) {
        picker.addOnPositiveButtonClickListener { seleccion ->
            (seleccion as? Long)?.let {
                viewModel.onFechaElegida(campo, Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
            }
        }
    }

    private fun FechaContrato.tag(): String = "selectorFecha$name"

    private fun CampoContrato.toInputLayout(): TextInputLayout = when (this) {
        CampoContrato.CLIENTE -> binding.tilCliente
        CampoContrato.JARDIN -> binding.tilJardin
        CampoContrato.SERVICIO -> binding.tilServicio
        CampoContrato.VISITAS -> binding.tilVisitas
        CampoContrato.FECHA_INICIO -> binding.tilFechaInicio
        CampoContrato.FECHA_FIN -> binding.tilFechaFin
        CampoContrato.MENSUALIDAD -> binding.tilMensualidad
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(campo: CampoContrato): Int = when {
        this != ErrorCampo.FORMATO_INVALIDO -> R.string.error_campo_obligatorio
        campo == CampoContrato.VISITAS -> R.string.error_visitas
        campo == CampoContrato.FECHA_FIN -> R.string.error_fecha_fin
        else -> R.string.error_monto
    }

    private object Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ContratoFormViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return ContratoFormViewModel(
                AppModule.provideContratoRepository(),
                AppModule.provideClienteRepository(),
                AppModule.provideJardinRepository()
            ) as T
        }
    }
}
