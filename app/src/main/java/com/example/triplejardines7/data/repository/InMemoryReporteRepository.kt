package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.PeriodoReporte
import com.example.triplejardines7.domain.Reporte
import com.example.triplejardines7.domain.calcularReporte
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

// Lógica v1: combina las listas en memoria de los otros repositorios (tarea 46). No tiene datos
// propios ni de ejemplo. En la versión 2 se cambia por consultas de Room en AppModule.
class InMemoryReporteRepository(
    private val registroVisitaRepository: RegistroVisitaRepository,
    private val visitaRepository: VisitaRepository,
    private val pagoRepository: PagoRepository,
    private val insumoRepository: InsumoRepository
) : ReporteRepository {

    override fun observarReporte(periodo: PeriodoReporte): Flow<Reporte> = combine(
        registroVisitaRepository.observarRegistros(),
        visitaRepository.observarVisitas(),
        pagoRepository.observarPagos(),
        insumoRepository.observarMovimientos()
    ) { registros, visitas, pagos, movimientos ->
        val (inicio, fin) = periodo.rango(LocalDate.now())
        calcularReporte(inicio, fin, registros, visitas, pagos, movimientos)
    }
}
