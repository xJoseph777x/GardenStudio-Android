package com.example.triplejardines7.ui

import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.DashboardRepository
import com.example.triplejardines7.data.repository.InMemoryClienteRepository
import com.example.triplejardines7.data.repository.InMemoryJardinRepository
import com.example.triplejardines7.data.repository.InMemoryPlantaRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.data.repository.TemporaryAuthRepository
import com.example.triplejardines7.data.repository.TemporaryDashboardRepository

object AppModule {
    // Lógica v1 en memoria: una sola instancia por repositorio para que todas las pantallas
    // vean los mismos datos. En la versión 2 se cambian aquí por los repositorios con Room.
    private val clienteRepository: ClienteRepository by lazy { InMemoryClienteRepository() }
    private val jardinRepository: JardinRepository by lazy { InMemoryJardinRepository(clienteRepository) }
    private val plantaRepository: PlantaRepository by lazy { InMemoryPlantaRepository() }

    // TEMPORAL: punto único de inyección. Cambiar aquí cuando exista el repositorio con Room.
    fun provideAuthRepository(): AuthRepository = TemporaryAuthRepository()

    // TEMPORAL: reemplazar por repositorio con Room.
    fun provideDashboardRepository(): DashboardRepository = TemporaryDashboardRepository()

    fun provideClienteRepository(): ClienteRepository = clienteRepository

    fun provideJardinRepository(): JardinRepository = jardinRepository

    fun providePlantaRepository(): PlantaRepository = plantaRepository
}
