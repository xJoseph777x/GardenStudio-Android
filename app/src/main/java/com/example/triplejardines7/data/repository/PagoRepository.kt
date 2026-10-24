package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Pago
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface PagoRepository {
    // Todos los cargos, también los futuros; se actualiza sola con cada alta o pago.
    fun observarPagos(): Flow<List<Pago>>

    suspend fun obtenerPago(id: Long): Result<Pago>

    // Cargos nuevos (mensualidades de un contrato, compra de un pedido o servicio adicional).
    // Todo o nada. Devuelve los cargos con su id.
    suspend fun agregarCargos(cargos: List<Pago>): Result<List<Pago>>

    // Liquida un cargo sin pagar. La fecha de pago no puede ser futura.
    suspend fun registrarPago(pagoId: Long, fechaPago: LocalDate): Result<Pago>
}
