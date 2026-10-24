package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Pago
import com.example.triplejardines7.domain.TipoPago
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

// Lógica v1: los cargos viven en memoria mientras la app está abierta (tarea 46).
// Consulta el repositorio de clientes para no guardar cargos de un cliente que no existe.
class InMemoryPagoRepository(
    private val clienteRepository: ClienteRepository
) : PagoRepository {

    private val mutex = Mutex()
    private val pagos = MutableStateFlow<List<Pago>>(emptyList())

    private var siguientePagoId = 1L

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
                val queda = contrato.id == 2L && cargo == ultimaPasada
                if (cargo.fechaLimite.isBefore(inicioMes) && !queda) cargo.copy(fechaPago = cargo.fechaLimite) else cargo
            }
        }
        val otros = listOf(
            Pago(
                clienteId = 1L, tipo = TipoPago.COMPRA_PLANTAS, montoCentavos = 64650,
                fechaLimite = hoy.minusDays(5).plusDays(7), fechaPago = hoy.minusDays(4), pedidoId = 1L
            ),
            Pago(
                clienteId = 3L, tipo = TipoPago.SERVICIO_ADICIONAL, montoCentavos = 120000,
                fechaLimite = hoy.minusDays(2), concepto = "Retiro de árbol seco"
            )
        )
        pagos.value = (mensualidades + otros).map { it.copy(id = siguientePagoId++) }.ordenados()
    }

    override fun observarPagos(): Flow<List<Pago>> = pagos.asStateFlow()

    override suspend fun obtenerPago(id: Long): Result<Pago> {
        val pago = pagos.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el cargo $id"))
        return Result.success(pago)
    }

    override suspend fun agregarCargos(cargos: List<Pago>): Result<List<Pago>> = mutex.withLock {
        // Primero se revisa todo; si algo falla, no se guarda ninguno.
        for (cargo in cargos) {
            if (cargo.montoCentavos <= 0L) {
                return@withLock Result.failure(IllegalArgumentException("El monto debe ser mayor que 0"))
            }
            if (clienteRepository.obtenerCliente(cargo.clienteId).isFailure) {
                return@withLock Result.failure(NoSuchElementException("No existe el cliente ${cargo.clienteId}"))
            }
        }
        val nuevos = cargos.map { it.copy(id = siguientePagoId++) }
        pagos.value = (pagos.value + nuevos).ordenados()
        Result.success(nuevos)
    }

    override suspend fun registrarPago(pagoId: Long, fechaPago: LocalDate): Result<Pago> = mutex.withLock {
        val actual = pagos.value.find { it.id == pagoId }
            ?: return@withLock Result.failure(NoSuchElementException("No existe el cargo $pagoId"))
        if (actual.pagado) {
            return@withLock Result.failure(IllegalStateException("El cargo $pagoId ya está pagado"))
        }
        if (fechaPago.isAfter(LocalDate.now())) {
            return@withLock Result.failure(IllegalArgumentException("La fecha de pago no puede ser futura"))
        }
        val pagado = actual.copy(fechaPago = fechaPago)
        pagos.value = pagos.value.map { if (it.id == pagoId) pagado else it }.ordenados()
        Result.success(pagado)
    }

    // Del más reciente al más antiguo por fecha límite.
    private fun List<Pago>.ordenados(): List<Pago> =
        sortedWith(compareByDescending<Pago> { it.fechaLimite }.thenByDescending { it.id })
}
