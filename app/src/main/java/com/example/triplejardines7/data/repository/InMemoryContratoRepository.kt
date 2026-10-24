package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Contrato
import com.example.triplejardines7.domain.TipoServicio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

// DATOS-EJEMPLO: borrar antes de publicar
// Contratos de ejemplo, con fechas relativas a hoy: vigente, por vencer y vencido. Los usa también
// InMemoryPagoRepository para crear sus mensualidades de ejemplo (una sola fuente).
// clienteId 1 = María López y 2 = Juan Pérez; jardinId 1 = Jardín Central, 2 = Jardín Norte y 3 = Jardín Sur.
internal fun contratosDeEjemplo(hoy: LocalDate): List<Contrato> {
    val inicioVigente = hoy.minusMonths(5).withDayOfMonth(1)
    val finPorVencer = hoy.plusDays(20)
    val finVencido = hoy.minusMonths(2)
    return listOf(
        Contrato(
            id = 1L, clienteId = 1L, jardinId = 1L,
            tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL, visitasPorMes = 4,
            fechaInicio = inicioVigente, fechaFin = inicioVigente.plusYears(1).minusDays(1),
            mensualidadCentavos = 150000
        ),
        Contrato(
            id = 2L, clienteId = 2L, jardinId = 3L,
            tipoServicio = TipoServicio.RIEGO, visitasPorMes = 2,
            fechaInicio = finPorVencer.plusDays(1).minusYears(1), fechaFin = finPorVencer,
            mensualidadCentavos = 80000
        ),
        Contrato(
            id = 3L, clienteId = 1L, jardinId = 2L,
            tipoServicio = TipoServicio.PODA, visitasPorMes = 1,
            fechaInicio = finVencido.minusYears(1).plusDays(1), fechaFin = finVencido,
            mensualidadCentavos = 60000
        )
    )
}

// Lógica v1: los contratos viven en memoria mientras la app está abierta (tarea 46).
// Al crear un contrato genera sus mensualidades en el repositorio de pagos (decisión del 23/10/2026).
class InMemoryContratoRepository(
    private val clienteRepository: ClienteRepository,
    private val jardinRepository: JardinRepository,
    private val pagoRepository: PagoRepository
) : ContratoRepository {

    private val mutex = Mutex()
    private val contratos = MutableStateFlow<List<Contrato>>(emptyList())

    private var siguienteContratoId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        val ejemplos = contratosDeEjemplo(LocalDate.now())
        contratos.value = ejemplos.ordenados()
        siguienteContratoId = (ejemplos.maxOfOrNull { it.id } ?: 0L) + 1
    }

    override fun observarContratos(): Flow<List<Contrato>> = contratos.asStateFlow()

    override suspend fun obtenerContrato(id: Long): Result<Contrato> {
        val contrato = contratos.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el contrato $id"))
        return Result.success(contrato)
    }

    override suspend fun agregarContrato(contrato: Contrato): Result<Contrato> = mutex.withLock {
        // Se vuelve a revisar por si el alta llega sin pasar por la validación.
        if (!contrato.fechaFin.isAfter(contrato.fechaInicio) ||
            contrato.mensualidadCentavos <= 0L || contrato.visitasPorMes !in 1..31
        ) {
            return@withLock Result.failure(IllegalArgumentException("Datos del contrato no válidos"))
        }
        if (clienteRepository.obtenerCliente(contrato.clienteId).isFailure) {
            return@withLock Result.failure(NoSuchElementException("No existe el cliente ${contrato.clienteId}"))
        }
        val jardin = jardinRepository.obtenerJardin(contrato.jardinId)
            .getOrElse { return@withLock Result.failure(it) }
        if (jardin.clienteId != contrato.clienteId) {
            return@withLock Result.failure(IllegalArgumentException("El jardín no es de ese cliente"))
        }

        val nuevo = contrato.copy(id = siguienteContratoId)
        // Primero las mensualidades: si fallan, el contrato no se guarda.
        pagoRepository.agregarCargos(nuevo.mensualidades()).getOrElse { return@withLock Result.failure(it) }
        siguienteContratoId++
        contratos.value = (contratos.value + nuevo).ordenados()
        Result.success(nuevo)
    }

    private fun List<Contrato>.ordenados(): List<Contrato> =
        sortedWith(compareByDescending<Contrato> { it.fechaInicio }.thenByDescending { it.id })
}
