package com.example.triplejardines7.modelo

import com.example.triplejardines7.modelo.auth.AuthRepository
import com.example.triplejardines7.modelo.calificacion.CalificacionRepository
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.comun.FotoRepository
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.example.triplejardines7.modelo.contrato.ContratoRepository
import com.example.triplejardines7.modelo.insumo.InsumoRepository
import com.example.triplejardines7.modelo.jardin.JardinRepository
import com.example.triplejardines7.modelo.mensaje.MensajeRepository
import com.example.triplejardines7.modelo.pago.PagoRepository
import com.example.triplejardines7.modelo.pedido.PedidoRepository
import com.example.triplejardines7.modelo.planta.PlantaRepository
import com.example.triplejardines7.modelo.portafolio.PortafolioRepository
import com.example.triplejardines7.modelo.registro.RegistroVisitaRepository
import com.example.triplejardines7.modelo.usuario.UsuarioRepository
import com.example.triplejardines7.modelo.visita.VisitaRepository

// Una sola instancia por repositorio, para que todas las pantallas vean los mismos datos.
object AppModule {
    // Al cerrar sesión se quitan las escuchas de Firestore y los repositorios se crean de nuevo.
    private val authRepository: AuthRepository by lazy {
        AuthRepository {
            escuchasAbiertas.forEach { it.remove() }
            escuchasAbiertas.clear()
            datos = RepositoriosDeDatos()
        }
    }

    // Los repositorios de datos escuchan Firestore, que pide sesión iniciada: se crean la primera vez
    // que una pantalla los pide (después de entrar) y de nuevo después de cerrar sesión, porque sin
    // sesión Firestore corta sus escuchas.
    private var datos = RepositoriosDeDatos()

    fun provideAuthRepository(): AuthRepository = authRepository

    fun provideUsuarioRepository(): UsuarioRepository = datos.usuarioRepository

    fun provideClienteRepository(): ClienteRepository = datos.clienteRepository

    fun provideJardinRepository(): JardinRepository = datos.jardinRepository

    fun providePlantaRepository(): PlantaRepository = datos.plantaRepository

    fun provideFotoRepository(): FotoRepository = datos.fotoRepository

    fun provideInsumoRepository(): InsumoRepository = datos.insumoRepository

    fun provideVisitaRepository(): VisitaRepository = datos.visitaRepository

    fun provideRegistroVisitaRepository(): RegistroVisitaRepository = datos.registroVisitaRepository

    fun provideCalificacionRepository(): CalificacionRepository = datos.calificacionRepository

    fun providePortafolioRepository(): PortafolioRepository = datos.portafolioRepository

    fun providePedidoRepository(): PedidoRepository = datos.pedidoRepository

    fun providePagoRepository(): PagoRepository = datos.pagoRepository

    fun provideContratoRepository(): ContratoRepository = datos.contratoRepository

    fun provideMensajeRepository(): MensajeRepository = datos.mensajeRepository

    // Id del usuario con sesión, para los movimientos de inventario y las calificaciones.
    private fun usuarioConSesionId(): Int? = authRepository.sesion.value?.id

    // Los repositorios de datos de una sesión.
    private class RepositoriosDeDatos {
        val clienteRepository: ClienteRepository by lazy { ClienteRepository() }
        val usuarioRepository: UsuarioRepository by lazy { UsuarioRepository(clienteRepository) }
        val jardinRepository: JardinRepository by lazy { JardinRepository(clienteRepository) }
        val fotoRepository: FotoRepository by lazy { FotoRepository() }
        val plantaRepository: PlantaRepository by lazy { PlantaRepository(fotoRepository) }
        val insumoRepository: InsumoRepository by lazy {
            InsumoRepository(plantaRepository) { usuarioConSesionId() }
        }
        val visitaRepository: VisitaRepository by lazy { VisitaRepository(jardinRepository, usuarioRepository) }
        val registroVisitaRepository: RegistroVisitaRepository by lazy {
            RegistroVisitaRepository(visitaRepository, insumoRepository, fotoRepository)
        }
        val calificacionRepository: CalificacionRepository by lazy {
            CalificacionRepository(visitaRepository) { usuarioConSesionId() }
        }
        val portafolioRepository: PortafolioRepository by lazy {
            PortafolioRepository(registroVisitaRepository, visitaRepository)
        }
        val pagoRepository: PagoRepository by lazy { PagoRepository(clienteRepository) }
        val contratoRepository: ContratoRepository by lazy {
            ContratoRepository(clienteRepository, jardinRepository, pagoRepository, visitaRepository)
        }
        val mensajeRepository: MensajeRepository by lazy { MensajeRepository { authRepository.sesion.value } }
        val pedidoRepository: PedidoRepository by lazy {
            PedidoRepository(clienteRepository, plantaRepository, insumoRepository, pagoRepository)
        }
    }
}
