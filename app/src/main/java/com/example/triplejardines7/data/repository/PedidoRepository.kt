package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Pedido
import kotlinx.coroutines.flow.Flow

interface PedidoRepository {
    // Del más reciente al más antiguo; se actualiza solo con cada alta o cambio de estado.
    fun observarPedidos(): Flow<List<Pedido>>

    suspend fun obtenerPedido(id: Long): Result<Pedido>

    // Devuelve el pedido Pendiente con su id, la fecha de hoy y el precio actual de cada planta.
    suspend fun agregarPedido(pedido: Pedido): Result<Pedido>

    // Pendiente → Despachado (descuenta el inventario; falla con PlantaInsuficienteException si no
    // alcanza) → Entregado.
    suspend fun avanzarEstado(pedidoId: Long): Result<Pedido>

    // Solo pedidos pendientes.
    suspend fun cancelarPedido(pedidoId: Long): Result<Pedido>
}
