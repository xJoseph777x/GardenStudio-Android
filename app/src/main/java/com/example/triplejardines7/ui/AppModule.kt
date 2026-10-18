package com.example.triplejardines7.ui

import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.DashboardRepository
import com.example.triplejardines7.data.repository.TemporaryAuthRepository
import com.example.triplejardines7.data.repository.TemporaryClienteRepository
import com.example.triplejardines7.data.repository.TemporaryDashboardRepository

object AppModule {
    // TEMPORAL: punto único de inyección. Cambiar aquí cuando exista el repositorio con Room.
    fun provideAuthRepository(): AuthRepository = TemporaryAuthRepository()

    // TEMPORAL: reemplazar por repositorio con Room.
    fun provideDashboardRepository(): DashboardRepository = TemporaryDashboardRepository()

    // TEMPORAL: reemplazar por repositorio con Room.
    fun provideClienteRepository(): ClienteRepository = TemporaryClienteRepository()
}
