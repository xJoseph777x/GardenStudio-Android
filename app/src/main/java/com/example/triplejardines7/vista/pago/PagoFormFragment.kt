package com.example.triplejardines7.vista.pago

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
import com.example.triplejardines7.databinding.FragmentPagoFormBinding
import com.example.triplejardines7.modelo.cliente.Cliente
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.pago.CampoPago
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.vistamodelo.pago.PagoFormViewModel
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.ZoneOffset

class PagoFormFragment : Fragment() {

    private var _binding: FragmentPagoFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PagoFormViewModel by viewModels()

    // Opciones de los menús, en el mismo orden que sus textos.
    private var clientes: List<Cliente> = emptyList()
    private var cargos: List<Pago> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPagoFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        // Sin argumentos o con -1: sin cliente ni cargo elegidos.
        viewModel.prepararPago(
            arguments?.getInt(ARG_CLIENTE_ID, -1)?.takeIf { it > 0 },
            arguments?.getInt(ARG_PAGO_ID, -1)?.takeIf { it > 0 }
        )

        // Los textos de las opciones necesitan Context: los pone la vista.
        binding.etTipo.setSimpleItems(TipoPago.entries.map { getString(it.textoRes()) }.toTypedArray())
        binding.etTipo.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.onTipoSeleccionado(TipoPago.entries[posicion])
        }
        binding.etCliente.setOnItemClickListener { _, _, posicion, _ ->
            clientes.getOrNull(posicion)?.let { viewModel.onClienteSeleccionado(it) }
        }
        binding.etCargo.setOnItemClickListener { _, _, posicion, _ ->
            cargos.getOrNull(posicion)?.let { viewModel.onCargoSeleccionado(it) }
        }
        viewModel.clientes.observe(viewLifecycleOwner) { lista ->
            clientes = lista
            binding.etCliente.setSimpleItems(lista.map { it.nombres.nombreCompleto }.toTypedArray())
        }
        viewModel.cargos.observe(viewLifecycleOwner) { lista ->
            cargos = lista
            binding.etCargo.setSimpleItems(lista.map { textoCargo(it) }.toTypedArray())
        }
        viewModel.cliente.observe(viewLifecycleOwner) { cliente ->
            cliente?.let { binding.etCliente.setText(it.nombres.nombreCompleto, false) }
        }
        viewModel.tipo.observe(viewLifecycleOwner) { tipo ->
            tipo?.let { binding.etTipo.setText(getString(it.textoRes()), false) }
        }
        viewModel.cargo.observe(viewLifecycleOwner) { cargo ->
            binding.etCargo.setText(cargo?.let { textoCargo(it) }.orEmpty(), false)
        }

        viewModel.elegirFechaEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { mostrarSelectorFecha(it.fecha) }
        }
        // Si la pantalla giró con el selector abierto, se le vuelve a poner su respuesta.
        (childFragmentManager.findFragmentByTag(TAG_FECHA) as? MaterialDatePicker<*>)?.let { escucharFecha(it) }

        viewModel.errores.observe(viewLifecycleOwner) { errores ->
            CampoPago.entries.forEach { campo ->
                campo.toInputLayout().error = errores[campo]?.let { getString(it.toMessageRes(campo)) }
            }
        }

        viewModel.guardado.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), R.string.pago_form_guardado, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.errorAlGuardar.observe(viewLifecycleOwner) { evento ->
            evento.getContentIfNotHandled()?.let {
                Snackbar.make(binding.root, R.string.pago_form_error_guardar, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun textoCargo(cargo: Pago): String = getString(
        R.string.pago_form_opcion_cargo,
        requireContext().conceptoPago(cargo),
        Dinero.formatear(cargo.montoCentavos),
        formatearFecha(cargo.fechaLimite)
    )

    // Solo fechas de hoy hacia atrás. MaterialDatePicker trabaja con milisegundos en UTC.
    private fun mostrarSelectorFecha(actual: LocalDate?) {
        val hoyUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.pago_form_fecha)
            .setSelection(actual?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli() ?: hoyUtc)
            .setCalendarConstraints(
                CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointBackward.before(hoyUtc + UN_DIA_MS))
                    .build()
            )
            .build()
        escucharFecha(picker)
        picker.show(childFragmentManager, TAG_FECHA)
    }

    private fun escucharFecha(picker: MaterialDatePicker<*>) {
        picker.alElegirFecha { fecha -> viewModel.onFechaElegida(fecha) }
    }

    private fun CampoPago.toInputLayout(): TextInputLayout = when (this) {
        CampoPago.CLIENTE -> binding.tilCliente
        CampoPago.TIPO -> binding.tilTipo
        CampoPago.CARGO -> binding.tilCargo
        CampoPago.CONCEPTO -> binding.tilConcepto
        CampoPago.MONTO -> binding.tilMonto
        CampoPago.FECHA -> binding.tilFecha
    }

    @StringRes
    private fun ErrorCampo.toMessageRes(campo: CampoPago): Int = when {
        this == ErrorCampo.FECHA_FUTURA -> R.string.error_fecha_futura
        campo == CampoPago.MONTO && this == ErrorCampo.FORMATO_INVALIDO -> R.string.error_monto
        else -> R.string.error_campo_obligatorio
    }

    companion object {
        const val ARG_CLIENTE_ID = "clienteId"
        const val ARG_PAGO_ID = "pagoId"
        private const val TAG_FECHA = "selectorFechaPago"
        private const val UN_DIA_MS = 24 * 60 * 60 * 1000
    }
}
