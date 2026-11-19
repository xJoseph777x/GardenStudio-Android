package com.example.triplejardines7.vista.contrato

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.triplejardines7.R
import com.example.triplejardines7.vista.alElegirFecha
import com.example.triplejardines7.databinding.FragmentContratoFormBinding
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.contrato.CampoContrato
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.usuario.Jardinero
import com.example.triplejardines7.vista.registro.textoRes
import com.example.triplejardines7.vistamodelo.contrato.ContratoFormViewModel
import com.example.triplejardines7.vistamodelo.contrato.ErrorVisitasContrato
import com.example.triplejardines7.vistamodelo.contrato.FechaContrato
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class ContratoFormFragment : Fragment() {

    private var _binding: FragmentContratoFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ContratoFormViewModel by viewModels()

    // Opciones de los menús, en el mismo orden que sus textos.
    private var clientes: List<Cliente> = emptyList()
    private var jardines: List<Jardin> = emptyList()
    private var jardineros: List<Jardinero> = emptyList()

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
        binding.etJardinero.setOnItemClickListener { _, _, posicion, _ ->
            jardineros.getOrNull(posicion)?.let { viewModel.onJardineroSeleccionado(it) }
        }
        viewModel.clientes.observe(viewLifecycleOwner) { lista ->
            clientes = lista
            binding.etCliente.setSimpleItems(lista.map { it.nombres.nombreCompleto }.toTypedArray())
        }
        viewModel.jardines.observe(viewLifecycleOwner) { lista ->
            jardines = lista
            binding.etJardin.setSimpleItems(lista.map { it.nombre }.toTypedArray())
        }
        viewModel.jardineros.observe(viewLifecycleOwner) { lista ->
            jardineros = lista
            binding.etJardinero.setSimpleItems(lista.map { textoJardinero(it) }.toTypedArray())
        }
        viewModel.jardinero.observe(viewLifecycleOwner) { jardinero ->
            binding.etJardinero.setText(jardinero?.let { textoJardinero(it) }.orEmpty(), false)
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
        viewModel.numeroVisitas.observe(viewLifecycleOwner) { numero ->
            binding.tvVisitasProgramadas.text =
                resources.getQuantityString(R.plurals.contrato_form_visitas_programadas, numero, numero)
        }

        viewModel.elegirHoraEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { mostrarSelectorHora(it.hora) }
        }
        (childFragmentManager.findFragmentByTag(TAG_HORA) as? MaterialTimePicker)?.let { escucharHora(it) }

        viewModel.elegirFechaEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { mostrarSelectorFecha(it.campo, it.fecha) }
        }
        // Si la pantalla giró con un selector abierto, se le vuelve a poner su respuesta.
        FechaContrato.entries.forEach { campo ->
            (childFragmentManager.findFragmentByTag(campo.tag()) as? MaterialDatePicker<*>)
                ?.let { escucharFecha(campo, it) }
        }

        viewModel.errores.observe(viewLifecycleOwner) { mostrarErrores() }
        viewModel.errorVisitas.observe(viewLifecycleOwner) { mostrarErrores() }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.contrato_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.contrato_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Los errores de los campos y el de las visitas (horario ocupado en el jardinero; demasiadas en
    // las visitas al mes).
    private fun mostrarErrores() {
        val errores = viewModel.errores.value.orEmpty()
        CampoContrato.entries.forEach { campo ->
            campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
        }
        when (viewModel.errorVisitas.value) {
            ErrorVisitasContrato.HORARIO_OCUPADO ->
                binding.tilJardinero.error = getString(R.string.error_horario_ocupado_contrato)
            ErrorVisitasContrato.DEMASIADAS -> binding.tilVisitas.error = getString(R.string.error_demasiadas_visitas)
            null -> Unit
        }
    }

    private fun textoJardinero(jardinero: Jardinero): String =
        getString(R.string.visita_opcion, jardinero.nombre, jardinero.zona)

    private fun mostrarSelectorHora(actual: LocalTime?) {
        val hora = actual ?: LocalTime.of(9, 0)
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(hora.hour)
            .setMinute(hora.minute)
            .setTitleText(R.string.contrato_form_hora)
            .build()
        escucharHora(picker)
        picker.show(childFragmentManager, TAG_HORA)
    }

    private fun escucharHora(picker: MaterialTimePicker) {
        picker.addOnPositiveButtonClickListener {
            viewModel.onHoraElegida(LocalTime.of(picker.hour, picker.minute))
        }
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
        picker.alElegirFecha { fecha -> viewModel.onFechaElegida(campo, fecha) }
    }

    private fun FechaContrato.tag(): String = "selectorFecha$name"

    private fun CampoContrato.toInputLayout(): TextInputLayout = when (this) {
        CampoContrato.CLIENTE -> binding.tilCliente
        CampoContrato.JARDIN -> binding.tilJardin
        CampoContrato.SERVICIO -> binding.tilServicio
        CampoContrato.VISITAS -> binding.tilVisitas
        CampoContrato.JARDINERO -> binding.tilJardinero
        CampoContrato.HORA -> binding.tilHora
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

    companion object {
        private const val TAG_HORA = "selectorHora"
    }
}
