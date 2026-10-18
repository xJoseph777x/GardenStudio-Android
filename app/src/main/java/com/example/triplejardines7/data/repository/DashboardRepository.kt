package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.ResumenDia

interface DashboardRepository {
    suspend fun obtenerResumen(): Result<ResumenDia>
}
