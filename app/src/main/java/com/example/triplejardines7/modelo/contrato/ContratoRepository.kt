package com.example.triplejardines7.modelo.contrato

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.jardin.JardinRepository
import com.example.triplejardines7.modelo.pago.PagoRepository
import com.example.triplejardines7.modelo.registro.TipoServicio
import java.time.LocalDate

// DATOS-EJEMPLO: borrar antes de publicar
// Contratos de ejemplo, con fechas relativas a hoy: vigente, por vencer y vencido. Los usa también
// PagoRepository para crear sus mensualidades de ejemplo (una sola fuente).
// clienteId 1 = María López y 2 = Juan Pérez; jardinId 1 = Jardín Central, 2 = Jardín Norte y 3 = Jardín Sur.
internal fun contratosDeEjemplo(hoy: LocalDate): List<Contrato> {
    val inicioVigente = hoy.minusMonths(5).withDayOfMonth(1)
    val finPorVencer = hoy.plusDays(20)
    val finVencido = hoy.minusMonths(2)
    return listOf(
        Contrato(
            id = 1, clienteId = 1, jardinId = 1,
            tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL, visitasPorMes = 4,
            fechaInicio = inicioVigente, fechaFin = inicioVigente.plusYears(1).minusDays(1),
            mensualidadCentavos = 150000
        ),
        Contrato(
            id = 2, clienteId = 2, jardinId = 3,
            tipoServicio = TipoServicio.RIEGO, visitasPorMes = 2,
            fechaInicio = finPorVencer.plusDays(1).minusYears(1), fechaFin = finPorVencer,
            mensualidadCentavos = 80000
        ),
        Contrato(
            id = 3, clienteId = 1, jardinId = 2,
            tipoServicio = TipoServicio.PODA, visitasPorMes = 1,
            fechaInicio = finVencido.minusYears(1).plusDays(1), fechaFin = finVencido,
            mensualidadCentavos = 60000
        )
    )
}

// Al crear un contrato genera sus mensualidades en el repositorio de pagos.
class ContratoRepository(
    private val clienteRepository: ClienteRepository,
    private val jardinRepository: JardinRepository,
    private val pagoRepository: PagoRepository
) {

    // Del más reciente al más antiguo.
    private val listaContratos = MutableLiveData<List<Contrato>>()
    val contratos: LiveData<List<Contrato>> get() = listaContratos

    private var siguienteContratoId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        val ejemplos = contratosDeEjemplo(LocalDate.now())
        listaContratos.value = ejemplos.ordenados()
        siguienteContratoId = (ejemplos.maxOfOrNull { it.id } ?: 0) + 1
    }

    // Devuelve el contrato con su id y genera sus mensualidades. Lanza IllegalArgumentException si los
    // datos no son válidos, si el cliente no existe o si el jardín no es de ese cliente.
    fun agregarContrato(contrato: Contrato): Contrato {
        require(contrato.fechaFin.isAfter(contrato.fechaInicio)) { "La vigencia no es válida" }
        require(contrato.mensualidadCentavos > 0) { "La mensualidad debe ser mayor que 0" }
        require(contrato.visitasPorMes in 1..31) { "Las visitas al mes deben ser de 1 a 31" }
        require(clienteRepository.buscarCliente(contrato.clienteId) != null) {
            "No existe el cliente ${contrato.clienteId}"
        }
        val jardin = jardinRepository.buscarJardin(contrato.jardinId)
        requireNotNull(jardin) { "No existe el jardín ${contrato.jardinId}" }
        require(jardin.clienteId == contrato.clienteId) { "El jardín no es de ese cliente" }

        val nuevo = contrato.copy(id = siguienteContratoId)
        // Primero las mensualidades: si fallan, el contrato no se guarda.
        pagoRepository.crearCargos(nuevo.mensualidades())
        siguienteContratoId++
        listaContratos.value = (contratos.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    private fun List<Contrato>.ordenados(): List<Contrato> =
        sortedWith(compareByDescending<Contrato> { it.fechaInicio }.thenByDescending { it.id })
}
