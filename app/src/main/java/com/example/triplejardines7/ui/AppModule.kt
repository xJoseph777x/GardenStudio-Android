package com.example.triplejardines7.ui

import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.data.repository.CalificacionRepository
import com.example.triplejardines7.data.repository.ClienteRepository
import com.example.triplejardines7.data.repository.ContratoRepository
import com.example.triplejardines7.data.repository.DashboardRepository
import com.example.triplejardines7.data.repository.InMemoryAuthRepository
import com.example.triplejardines7.data.repository.InMemoryCalificacionRepository
import com.example.triplejardines7.data.repository.InMemoryClienteRepository
import com.example.triplejardines7.data.repository.InMemoryContratoRepository
import com.example.triplejardines7.data.repository.InMemoryDashboardRepository
import com.example.triplejardines7.data.repository.InMemoryInsumoRepository
import com.example.triplejardines7.data.repository.InMemoryJardinRepository
import com.example.triplejardines7.data.repository.InMemoryPagoRepository
import com.example.triplejardines7.data.repository.InMemoryPedidoRepository
import com.example.triplejardines7.data.repository.InMemoryPlantaRepository
import com.example.triplejardines7.data.repository.InMemoryPortafolioRepository
import com.example.triplejardines7.data.repository.InMemoryRegistroVisitaRepository
import com.example.triplejardines7.data.repository.InMemoryReporteRepository
import com.example.triplejardines7.data.repository.InMemoryUsuarioRepository
import com.example.triplejardines7.data.repository.InMemoryVisitaRepository
import com.example.triplejardines7.data.repository.InsumoRepository
import com.example.triplejardines7.data.repository.JardinRepository
import com.example.triplejardines7.data.repository.JardineroRepository
import com.example.triplejardines7.data.repository.PagoRepository
import com.example.triplejardines7.data.repository.PedidoRepository
import com.example.triplejardines7.data.repository.PlantaRepository
import com.example.triplejardines7.data.repository.PortafolioRepository
import com.example.triplejardines7.data.repository.RegistroVisitaRepository
import com.example.triplejardines7.data.repository.ReporteRepository
import com.example.triplejardines7.data.repository.UsuarioJardineroRepository
import com.example.triplejardines7.data.repository.UsuarioRepository
import com.example.triplejardines7.data.repository.VisitaRepository

object AppModule {
    // Lógica v1 en memoria: una sola instancia por repositorio para que todas las pantallas
    // vean los mismos datos. En la versión 2 se cambian aquí por los repositorios con Room.
    private val clienteRepository: ClienteRepository by lazy { InMemoryClienteRepository() }
    private val usuarioRepository: UsuarioRepository by lazy { InMemoryUsuarioRepository(clienteRepository) }
    private val authRepository: AuthRepository by lazy { InMemoryAuthRepository(usuarioRepository) }
    private val jardinRepository: JardinRepository by lazy { InMemoryJardinRepository(clienteRepository) }
    private val plantaRepository: PlantaRepository by lazy { InMemoryPlantaRepository() }
    private val insumoRepository: InsumoRepository by lazy {
        InMemoryInsumoRepository(plantaRepository) { usuarioConSesionId() }
    }
    // Fase 4 (tarea 63): los jardineros son los usuarios con rol Jardinero.
    private val jardineroRepository: JardineroRepository by lazy { UsuarioJardineroRepository(usuarioRepository) }
    private val visitaRepository: VisitaRepository by lazy {
        InMemoryVisitaRepository(jardinRepository, jardineroRepository)
    }
    private val registroVisitaRepository: RegistroVisitaRepository by lazy {
        InMemoryRegistroVisitaRepository(visitaRepository, insumoRepository)
    }
    private val calificacionRepository: CalificacionRepository by lazy {
        InMemoryCalificacionRepository(visitaRepository) { usuarioConSesionId() }
    }
    private val portafolioRepository: PortafolioRepository by lazy {
        InMemoryPortafolioRepository(registroVisitaRepository, visitaRepository)
    }
    private val pagoRepository: PagoRepository by lazy { InMemoryPagoRepository(clienteRepository) }
    private val reporteRepository: ReporteRepository by lazy {
        InMemoryReporteRepository(registroVisitaRepository, visitaRepository, pagoRepository, insumoRepository)
    }
    private val contratoRepository: ContratoRepository by lazy {
        InMemoryContratoRepository(clienteRepository, jardinRepository, pagoRepository)
    }
    private val pedidoRepository: PedidoRepository by lazy {
        InMemoryPedidoRepository(clienteRepository, plantaRepository, insumoRepository, pagoRepository)
    }
    private val dashboardRepository: DashboardRepository by lazy {
        InMemoryDashboardRepository(
            visitaRepository, pagoRepository, insumoRepository, pedidoRepository, calificacionRepository
        )
    }

    // Id del usuario con sesión, para los movimientos de inventario y las calificaciones.
    private fun usuarioConSesionId(): Long? = authRepository.observarSesion().value?.id

    fun provideAuthRepository(): AuthRepository = authRepository

    fun provideUsuarioRepository(): UsuarioRepository = usuarioRepository

    fun provideDashboardRepository(): DashboardRepository = dashboardRepository

    fun provideClienteRepository(): ClienteRepository = clienteRepository

    fun provideJardinRepository(): JardinRepository = jardinRepository

    fun providePlantaRepository(): PlantaRepository = plantaRepository

    fun provideInsumoRepository(): InsumoRepository = insumoRepository

    fun provideJardineroRepository(): JardineroRepository = jardineroRepository

    fun provideVisitaRepository(): VisitaRepository = visitaRepository

    fun provideRegistroVisitaRepository(): RegistroVisitaRepository = registroVisitaRepository

    fun provideCalificacionRepository(): CalificacionRepository = calificacionRepository

    fun providePortafolioRepository(): PortafolioRepository = portafolioRepository

    fun provideReporteRepository(): ReporteRepository = reporteRepository

    fun providePedidoRepository(): PedidoRepository = pedidoRepository

    fun providePagoRepository(): PagoRepository = pagoRepository

    fun provideContratoRepository(): ContratoRepository = contratoRepository
}
