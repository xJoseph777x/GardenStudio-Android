package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.ResumenDia

// TEMPORAL: reemplazar por repositorio con Room
class TemporaryDashboardRepository : DashboardRepository {
    override suspend fun obtenerResumen(): Result<ResumenDia> {
        return Result.success(ResumenDia(visitasHoy = 3, pagosVencidos = 1, insumosBajos = 2))
    }
}
