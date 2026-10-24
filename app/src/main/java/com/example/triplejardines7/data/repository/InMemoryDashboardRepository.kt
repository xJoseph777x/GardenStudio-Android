package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.ResumenDia
import com.example.triplejardines7.domain.calcularResumenDia
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

// Lógica v1: combina las listas en memoria de los otros repositorios (tarea 46). No tiene datos
// propios ni de ejemplo. En la versión 2 se cambia por consultas de Room en AppModule.
class InMemoryDashboardRepository(
    private val visitaRepository: VisitaRepository,
    private val pagoRepository: PagoRepository,
    private val insumoRepository: InsumoRepository,
    private val pedidoRepository: PedidoRepository,
    private val calificacionRepository: CalificacionRepository
) : DashboardRepository {

    override fun observarResumen(): Flow<ResumenDia> = combine(
        visitaRepository.observarVisitas(),
        pagoRepository.observarPagos(),
        insumoRepository.observarInsumos(),
        pedidoRepository.observarPedidos(),
        calificacionRepository.observarCalificaciones()
    ) { visitas, pagos, insumos, pedidos, calificaciones ->
        calcularResumenDia(LocalDate.now(), visitas, pagos, insumos, pedidos, calificaciones)
    }
}
