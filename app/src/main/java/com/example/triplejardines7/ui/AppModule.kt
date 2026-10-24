package com.example.triplejardines7.ui

import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.ContratoRepository
import com.example.triplejardines7.data.repository.DashboardRepository
import com.example.triplejardines7.data.repository.InMemoryClienteRepository
import com.example.triplejardines7.data.repository.InMemoryContratoRepository
import com.example.triplejardines7.data.repository.InMemoryInsumoRepository
import com.example.triplejardines7.data.repository.InMemoryJardinRepository
import com.example.triplejardines7.data.repository.InMemoryJardineroRepository
import com.example.triplejardines7.data.repository.InMemoryPagoRepository
import com.example.triplejardines7.data.repository.InMemoryPedidoRepository
import com.example.triplejardines7.data.repository.InMemoryPlantaRepository
import com.example.triplejardines7.data.repository.InMemoryRegistroVisitaRepository
import com.example.triplejardines7.data.repository.InMemoryVisitaRepository
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.PagoRepository
import com.example.triplejardines7.data.repository.PedidoRepository
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.data.repository.RegistroVisitaRepository
import com.example.triplejardines7.data.repository.VisitaRepository
import com.example.triplejardines7.data.repository.TemporaryAuthRepository
import com.example.triplejardines7.data.repository.TemporaryDashboardRepository

object AppModule {
    // Lógica v1 en memoria: una sola instancia por repositorio para que todas las pantallas
    // vean los mismos datos. En la versión 2 se cambian aquí por los repositorios con Room.
    private val clienteRepository: ClienteRepository by lazy { InMemoryClienteRepository() }
    private val jardinRepository: JardinRepository by lazy { InMemoryJardinRepository(clienteRepository) }
    private val plantaRepository: PlantaRepository by lazy { InMemoryPlantaRepository() }
    private val insumoRepository: InsumoRepository by lazy { InMemoryInsumoRepository(plantaRepository) }
    // Hasta la fase 4: se cambia por los usuarios con rol Jardinero.
    private val jardineroRepository: JardineroRepository by lazy { InMemoryJardineroRepository() }
    private val visitaRepository: VisitaRepository by lazy {
        InMemoryVisitaRepository(jardinRepository, jardineroRepository)
    }
    private val registroVisitaRepository: RegistroVisitaRepository by lazy {
        InMemoryRegistroVisitaRepository(visitaRepository, insumoRepository)
    }
    private val pagoRepository: PagoRepository by lazy { InMemoryPagoRepository(clienteRepository) }
    private val contratoRepository: ContratoRepository by lazy {
        InMemoryContratoRepository(clienteRepository, jardinRepository, pagoRepository)
    }
    private val pedidoRepository: PedidoRepository by lazy {
        InMemoryPedidoRepository(clienteRepository, plantaRepository, insumoRepository, pagoRepository)
    }

    // TEMPORAL: punto único de inyección. Cambiar aquí cuando exista el repositorio con Room.
    fun provideAuthRepository(): AuthRepository = TemporaryAuthRepository()

    // TEMPORAL: reemplazar por repositorio con Room.
    fun provideDashboardRepository(): DashboardRepository = TemporaryDashboardRepository()

    fun provideClienteRepository(): ClienteRepository = clienteRepository

    fun provideJardinRepository(): JardinRepository = jardinRepository

    fun providePlantaRepository(): PlantaRepository = plantaRepository

    fun provideInsumoRepository(): InsumoRepository = insumoRepository

    fun provideJardineroRepository(): JardineroRepository = jardineroRepository

    fun provideVisitaRepository(): VisitaRepository = visitaRepository

    fun provideRegistroVisitaRepository(): RegistroVisitaRepository = registroVisitaRepository

    fun providePedidoRepository(): PedidoRepository = pedidoRepository

    fun providePagoRepository(): PagoRepository = pagoRepository

    fun provideContratoRepository(): ContratoRepository = contratoRepository
}
