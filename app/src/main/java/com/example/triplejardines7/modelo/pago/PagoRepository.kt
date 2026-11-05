package com.example.triplejardines7.modelo.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.contrato.contratosDeEjemplo
import java.time.LocalDate

class PagoRepository(private val clienteRepository: ClienteRepository) {

    // Todos los cargos, también los futuros; del más reciente al más antiguo por fecha límite.
    private val listaPagos = MutableLiveData<List<Pago>>()
    val pagos: LiveData<List<Pago>> get() = listaPagos

    private var siguientePagoId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // Mensualidades de los contratos de ejemplo (contratosDeEjemplo): pagadas a tiempo hasta el mes
        // pasado, menos la última del contrato 2 (Juan Pérez), que queda vencida.
        // Además, la compra del pedido 1 (María López, entregado y pagado) y un servicio adicional
        // de Ana Gómez (clienteId 3) vencido hace 2 días.
        val hoy = LocalDate.now()
        val inicioMes = hoy.withDayOfMonth(1)
        val mensualidades = contratosDeEjemplo(hoy).flatMap { contrato ->
            val cargos = contrato.mensualidades()
            val ultimaPasada = cargos.lastOrNull { it.fechaLimite.isBefore(inicioMes) }
            cargos.map { cargo ->
                val queda = contrato.id == 2 && cargo == ultimaPasada
                if (cargo.fechaLimite.isBefore(inicioMes) && !queda) cargo.copy(fechaPago = cargo.fechaLimite) else cargo
            }
        }
        val otros = listOf(
            Pago(
                clienteId = 1, tipo = TipoPago.COMPRA_PLANTAS, montoCentavos = 64650,
                fechaLimite = hoy.minusDays(5).plusDays(7), fechaPago = hoy.minusDays(4), pedidoId = 1
            ),
            Pago(
                clienteId = 3, tipo = TipoPago.SERVICIO_ADICIONAL, montoCentavos = 120000,
                fechaLimite = hoy.minusDays(2), concepto = "Retiro de árbol seco"
            )
        )
        listaPagos.value = (mensualidades + otros).map { it.copy(id = siguientePagoId++) }.ordenados()
    }

    fun buscarPago(id: Int): Pago? = pagos.value.orEmpty().find { it.id == id }

    // Cargos nuevos (mensualidades de un contrato, compra de un pedido o servicio adicional).
    // Todo o nada. Devuelve los cargos con su id.
    fun crearCargos(cargos: List<Pago>): List<Pago> {
        for (cargo in cargos) {
            require(cargo.montoCentavos > 0) { "El monto debe ser mayor que 0" }
            require(clienteRepository.buscarCliente(cargo.clienteId) != null) {
                "No existe el cliente ${cargo.clienteId}"
            }
        }

        val nuevos = cargos.map { it.copy(id = siguientePagoId++) }
        listaPagos.value = (pagos.value.orEmpty() + nuevos).ordenados()
        return nuevos
    }

    // Liquida un cargo sin pagar. La fecha de pago no puede ser futura.
    fun registrarPago(pagoId: Int, fechaPago: LocalDate): Pago {
        val actual = buscarPago(pagoId) ?: throw NoSuchElementException("No existe el cargo $pagoId")
        check(!actual.pagado) { "El cargo $pagoId ya está pagado" }
        require(!fechaPago.isAfter(LocalDate.now())) { "La fecha de pago no puede ser futura" }

        val pagado = actual.copy(fechaPago = fechaPago)
        listaPagos.value = pagos.value.orEmpty().map { if (it.id == pagoId) pagado else it }.ordenados()
        return pagado
    }

    private fun List<Pago>.ordenados(): List<Pago> =
        sortedWith(compareByDescending<Pago> { it.fechaLimite }.thenByDescending { it.id })
}
