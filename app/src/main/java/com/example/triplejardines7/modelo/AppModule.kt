package com.example.triplejardines7.modelo

import com.example.triplejardines7.modelo.auth.AuthRepository
import com.example.triplejardines7.modelo.calificacion.CalificacionRepository
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.contrato.ContratoRepository
import com.example.triplejardines7.modelo.insumo.InsumoRepository
import com.example.triplejardines7.modelo.jardin.JardinRepository
import com.example.triplejardines7.modelo.pago.PagoRepository
import com.example.triplejardines7.modelo.pedido.PedidoRepository
import com.example.triplejardines7.modelo.planta.PlantaRepository
import com.example.triplejardines7.modelo.portafolio.PortafolioRepository
import com.example.triplejardines7.modelo.registro.RegistroVisitaRepository
import com.example.triplejardines7.modelo.usuario.UsuarioRepository
import com.example.triplejardines7.modelo.visita.VisitaRepository

// Una sola instancia por repositorio, para que todas las pantallas vean los mismos datos.
object AppModule {
    private val clienteRepository: ClienteRepository by lazy { ClienteRepository() }
    private val usuarioRepository: UsuarioRepository by lazy { UsuarioRepository(clienteRepository) }
    private val authRepository: AuthRepository by lazy { AuthRepository(usuarioRepository) }
    private val jardinRepository: JardinRepository by lazy { JardinRepository(clienteRepository) }
    private val plantaRepository: PlantaRepository by lazy { PlantaRepository() }
    private val insumoRepository: InsumoRepository by lazy {
        InsumoRepository(plantaRepository) { usuarioConSesionId() }
    }
    private val visitaRepository: VisitaRepository by lazy { VisitaRepository(jardinRepository, usuarioRepository) }
    private val registroVisitaRepository: RegistroVisitaRepository by lazy {
        RegistroVisitaRepository(visitaRepository, insumoRepository)
    }
    private val calificacionRepository: CalificacionRepository by lazy {
        CalificacionRepository(visitaRepository) { usuarioConSesionId() }
    }
    private val portafolioRepository: PortafolioRepository by lazy {
        PortafolioRepository(registroVisitaRepository, visitaRepository)
    }
    private val pagoRepository: PagoRepository by lazy { PagoRepository(clienteRepository) }
    private val contratoRepository: ContratoRepository by lazy {
        ContratoRepository(clienteRepository, jardinRepository, pagoRepository)
    }
    private val pedidoRepository: PedidoRepository by lazy {
        PedidoRepository(clienteRepository, plantaRepository, insumoRepository, pagoRepository)
    }

    // Id del usuario con sesión, para los movimientos de inventario y las calificaciones.
    private fun usuarioConSesionId(): Int? = authRepository.sesion.value?.id

    fun provideAuthRepository(): AuthRepository = authRepository

    fun provideUsuarioRepository(): UsuarioRepository = usuarioRepository

    fun provideClienteRepository(): ClienteRepository = clienteRepository

    fun provideJardinRepository(): JardinRepository = jardinRepository

    fun providePlantaRepository(): PlantaRepository = plantaRepository

    fun provideInsumoRepository(): InsumoRepository = insumoRepository

    fun provideVisitaRepository(): VisitaRepository = visitaRepository

    fun provideRegistroVisitaRepository(): RegistroVisitaRepository = registroVisitaRepository

    fun provideCalificacionRepository(): CalificacionRepository = calificacionRepository

    fun providePortafolioRepository(): PortafolioRepository = portafolioRepository

    fun providePedidoRepository(): PedidoRepository = pedidoRepository

    fun providePagoRepository(): PagoRepository = pagoRepository

    fun provideContratoRepository(): ContratoRepository = contratoRepository
}
