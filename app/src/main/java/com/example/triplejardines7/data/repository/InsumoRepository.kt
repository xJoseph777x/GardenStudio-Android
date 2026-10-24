package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Insumo
import com.example.triplejardines7.domain.InsumoUtilizado
import com.example.triplejardines7.domain.MovimientoInsumo
import kotlinx.coroutines.flow.Flow

interface InsumoRepository {
    // El inventario y el historial se actualizan solos con cada alta o movimiento.
    fun observarInsumos(): Flow<List<Insumo>>

    // Del más reciente al más antiguo.
    fun observarMovimientos(): Flow<List<MovimientoInsumo>>

    // Existencia de cada planta del catálogo (id de la planta a existencia), para su disponibilidad.
    fun observarExistenciaPorPlanta(): Flow<Map<Long, Int>>

    suspend fun obtenerInsumo(id: Long): Result<Insumo>

    // Devuelve el insumo con su id asignado. La existencia inicial queda como entrada.
    suspend fun agregarInsumo(insumo: Insumo): Result<Insumo>

    // Compra: suma la cantidad. Devuelve el insumo actualizado.
    suspend fun registrarEntrada(insumoId: Long, cantidad: Int): Result<Insumo>

    // Merma o corrección: la existencia pasa a la contada y el movimiento guarda la diferencia.
    suspend fun registrarAjuste(insumoId: Long, existenciaContada: Int): Result<Insumo>

    // Insumos usados en una visita (módulo 8): todo o nada. Falla con ExistenciaInsuficienteException
    // si alguno no alcanza. Cada consumo queda en el historial con la visita.
    suspend fun registrarConsumo(consumos: List<InsumoUtilizado>, visitaId: Long): Result<Unit>

    // Plantas de un pedido despachado (módulo 9), como pares planta → cantidad: se descuentan de los
    // insumos ligados a cada planta, en orden, hasta cubrir la cantidad. Todo o nada; falla con
    // PlantaInsuficienteException si entre todos no alcanza. Cada descuento queda como Venta.
    suspend fun descontarPlantas(plantas: Map<Long, Int>, pedidoId: Long): Result<Unit>
}
