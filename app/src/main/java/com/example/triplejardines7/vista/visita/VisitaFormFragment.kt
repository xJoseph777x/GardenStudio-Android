package com.example.triplejardines7.vista.visita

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
import com.example.triplejardines7.databinding.FragmentVisitaFormBinding
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.usuario.Jardinero
import com.example.triplejardines7.modelo.visita.CampoVisita
import com.example.triplejardines7.vistamodelo.visita.OpcionJardin
import com.example.triplejardines7.vistamodelo.visita.VisitaFormViewModel
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class VisitaFormFragment : Fragment() {

    private var _binding: FragmentVisitaFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VisitaFormViewModel by viewModels()

    // Opciones de los menús, en el mismo orden que sus textos.
    private var jardines: List<OpcionJardin> = emptyList()
    private var jardineros: List<Jardinero> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVisitaFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        // Sin argumento (desde la Agenda) o con -1: ningún jardín elegido.
        viewModel.prepararAlta(arguments?.getInt(ARG_JARDIN_ID, -1)?.takeIf { it > 0 })

        // Los textos de las opciones necesitan Context: los pone la vista.
        binding.etJardin.setOnItemClickListener { _, _, posicion, _ ->
            jardines.getOrNull(posicion)?.let { viewModel.onJardinSeleccionado(it) }
        }
        binding.etJardinero.setOnItemClickListener { _, _, posicion, _ ->
            jardineros.getOrNull(posicion)?.let { viewModel.onJardineroSeleccionado(it) }
        }
        viewModel.jardines.observe(viewLifecycleOwner) { lista ->
            jardines = lista
            binding.etJardin.setSimpleItems(lista.map { textoJardin(it) }.toTypedArray())
        }
        viewModel.jardineros.observe(viewLifecycleOwner) { lista ->
            jardineros = lista
            binding.etJardinero.setSimpleItems(lista.map { textoJardinero(it) }.toTypedArray())
        }
        viewModel.jardin.observe(viewLifecycleOwner) { opcion ->
            opcion?.let { binding.etJardin.setText(textoJardin(it), false) }
        }
        viewModel.jardinero.observe(viewLifecycleOwner) { jardinero ->
            jardinero?.let { binding.etJardinero.setText(textoJardinero(it), false) }
        }

        viewModel.elegirFechaEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { mostrarSelectorFecha(it.fecha) }
        }
        viewModel.elegirHoraEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { mostrarSelectorHora(it.hora) }
        }
        // Si la pantalla giró con un selector abierto, se le vuelve a poner su respuesta.
        (childFragmentManager.findFragmentByTag(TAG_FECHA) as? MaterialDatePicker<*>)?.let { escucharFecha(it) }
        (childFragmentManager.findFragmentByTag(TAG_HORA) as? MaterialTimePicker)?.let { escucharHora(it) }

        viewModel.errores.observe(viewLifecycleOwner) { mostrarErrores() }
        viewModel.horarioOcupado.observe(viewLifecycleOwner) { mostrarErrores() }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.visita_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.visita_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    // Los errores de los campos y el aviso de horario ocupado (que va en el campo del jardinero).
    private fun mostrarErrores() {
        val errores = viewModel.errores.value.orEmpty()
        CampoVisita.entries.forEach { campo ->
            campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
        }
        if (viewModel.horarioOcupado.value == true) {
            binding.tilJardinero.error = getString(R.string.error_horario_ocupado)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun textoJardin(opcion: OpcionJardin): String =
        if (opcion.nombreCliente.isEmpty()) {
            opcion.jardin.nombre
        } else {
            getString(R.string.visita_opcion, opcion.jardin.nombre, opcion.nombreCliente)
        }

    private fun textoJardinero(jardinero: Jardinero): String =
        getString(R.string.visita_opcion, jardinero.nombre, jardinero.zona)

    // MaterialDatePicker trabaja con milisegundos en UTC; se convierten sin zona horaria.
    private fun mostrarSelectorFecha(actual: LocalDate?) {
        val hoyUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.visita_form_fecha)
            .setSelection(actual?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli() ?: hoyUtc)
            .setCalendarConstraints(
                CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointForward.from(hoyUtc))
                    .build()
            )
            .build()
        escucharFecha(picker)
        picker.show(childFragmentManager, TAG_FECHA)
    }

    private fun escucharFecha(picker: MaterialDatePicker<*>) {
        picker.alElegirFecha { fecha -> viewModel.onFechaElegida(fecha) }
    }

    private fun mostrarSelectorHora(actual: LocalTime?) {
        val hora = actual ?: LocalTime.of(9, 0)
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(hora.hour)
            .setMinute(hora.minute)
            .setTitleText(R.string.visita_form_hora)
            .build()
        escucharHora(picker)
        picker.show(childFragmentManager, TAG_HORA)
    }

    private fun escucharHora(picker: MaterialTimePicker) {
        picker.addOnPositiveButtonClickListener {
            viewModel.onHoraElegida(LocalTime.of(picker.hour, picker.minute))
        }
    }

    private fun CampoVisita.toInputLayout(): TextInputLayout = when (this) {
        CampoVisita.JARDIN -> binding.tilJardin
        CampoVisita.FECHA -> binding.tilFecha
        CampoVisita.HORA -> binding.tilHora
        CampoVisita.JARDINERO -> binding.tilJardinero
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(campo: CampoVisita): Int = when {
        this != ErrorCampo.FORMATO_INVALIDO -> R.string.error_campo_obligatorio
        campo == CampoVisita.HORA -> R.string.error_hora_pasada
        else -> R.string.error_fecha_pasada
    }

    companion object {
        const val ARG_JARDIN_ID = "jardinId"
        private const val TAG_FECHA = "selectorFecha"
        private const val TAG_HORA = "selectorHora"
    }
}
