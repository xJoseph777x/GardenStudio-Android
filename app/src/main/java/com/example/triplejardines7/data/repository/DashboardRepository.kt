package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.ResumenDia
import kotlinx.coroutines.flow.Flow

// GestorDashboard del UML: no guarda datos, consulta los de los otros módulos.
interface DashboardRepository {
    // Resumen de hoy; se actualiza solo con cada visita, pago, movimiento, pedido o calificación.
    fun observarResumen(): Flow<ResumenDia>
}
