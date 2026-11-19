package com.example.triplejardines7.vistamodelo.aviso

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.aviso.Aviso
import com.example.triplejardines7.modelo.aviso.AvisosDelUsuario
import com.example.triplejardines7.modelo.aviso.TipoAviso
import com.example.triplejardines7.modelo.calificacion.Calificacion
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.jardin.Jardin
import com.example.triplejardines7.modelo.mensaje.Mensaje
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.modelo.usuario.Usuario
import com.example.triplejardines7.modelo.visita.EstadoVisita
import com.example.triplejardines7.modelo.visita.Visita
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import com.example.triplejardines7.vistamodelo.visita.formatearFechaHora
import java.time.LocalDate

// Avisos del usuario con sesión (tarea 98). Es de la actividad, no de una pantalla: los avisos se
// escuchan en todas. Salen de los datos que la app ya escucha para cada rol.
class AvisosViewModel : ViewModel() {

    // Al cambiar la sesión se arma de nuevo con los repositorios de esa sesión (AppModule los crea de
    // nuevo al cerrar sesión). Sin sesión, o mientras faltan datos, es null.
    val avisos: LiveData<AvisosDelUsuario?> = AppModule.provideAuthRepository().sesion.switchMap { usuario ->
        if (usuario == null) MutableLiveData(null) else avisosDe(usuario)
    }

    private fun avisosDe(usuario: Usuario): LiveData<AvisosDelUsuario?> = when (usuario.rol) {
        Rol.JARDINERO -> avisosDelJardinero(usuario.id)
        Rol.CLIENTE -> avisosDelCliente(usuario.id, usuario.clienteId ?: 0)
        Rol.ADMINISTRADOR, Rol.VENDEDOR -> avisosDelPersonal(usuario.id)
    }

    // Visitas programadas a su nombre, de hoy en adelante.
    private fun avisosDelJardinero(usuarioId: Int): LiveData<AvisosDelUsuario?> {
        val visitas = AppModule.provideVisitaRepository().visitas
        val jardines = AppModule.provideJardinRepository().jardines
        return MediatorLiveData<AvisosDelUsuario?>().also { datos ->
            datos.addSource(visitas) { datos.value = armarDelJardinero(usuarioId, visitas.value, jardines.value) }
            datos.addSource(jardines) { datos.value = armarDelJardinero(usuarioId, visitas.value, jardines.value) }
        }
    }

    // Sus cargos por pagar, sus visitas por calificar y los mensajes del personal.
    private fun avisosDelCliente(usuarioId: Int, clienteId: Int): LiveData<AvisosDelUsuario?> {
        val fuentes = FuentesDelCliente(
            pagos = AppModule.providePagoRepository().pagos,
            visitas = AppModule.provideVisitaRepository().visitas,
            jardines = AppModule.provideJardinRepository().jardines,
            calificaciones = AppModule.provideCalificacionRepository().calificaciones,
            mensajes = AppModule.provideMensajeRepository().mensajes
        )
        return MediatorLiveData<AvisosDelUsuario?>().also { datos ->
            val armar = { datos.value = armarDelCliente(usuarioId, clienteId, fuentes) }
            datos.addSource(fuentes.pagos) { armar() }
            datos.addSource(fuentes.visitas) { armar() }
            datos.addSource(fuentes.jardines) { armar() }
            datos.addSource(fuentes.calificaciones) { armar() }
            datos.addSource(fuentes.mensajes) { armar() }
        }
    }

    // Los mensajes de los clientes.
    private fun avisosDelPersonal(usuarioId: Int): LiveData<AvisosDelUsuario?> {
        val mensajes = AppModule.provideMensajeRepository().mensajes
        return MediatorLiveData<AvisosDelUsuario?>().also { datos ->
            datos.addSource(mensajes) { lista ->
                val avisos = lista.filter { it.delCliente }.map { avisoDeMensaje(it) }
                datos.value = AvisosDelUsuario(usuarioId, avisos)
            }
        }
    }

    // null mientras falta algún dato: si se avisara antes, faltarían nombres o se avisaría de más.
    private fun armarDelJardinero(usuarioId: Int, visitas: List<Visita>?, jardines: List<Jardin>?): AvisosDelUsuario? {
        if (visitas == null || jardines == null) return null
        val nombrePorId = jardines.associate { it.id to it.nombre }
        val hoy = LocalDate.now()
        val avisos = visitas
            .filter { it.estado == EstadoVisita.PROGRAMADA && it.jardineroId == usuarioId && !it.fecha.isBefore(hoy) }
            .map {
                Aviso(
                    clave = "visita-${it.id}-${it.jardineroId}",
                    tipo = TipoAviso.VISITA_NUEVA,
                    nombre = nombrePorId[it.jardinId].orEmpty(),
                    detalle = formatearFechaHora(it.fecha, it.hora)
                )
            }
        return AvisosDelUsuario(usuarioId, avisos)
    }

    private fun armarDelCliente(usuarioId: Int, clienteId: Int, fuentes: FuentesDelCliente): AvisosDelUsuario? {
        val pagos = fuentes.pagos.value ?: return null
        val visitas = fuentes.visitas.value ?: return null
        val jardines = fuentes.jardines.value ?: return null
        val calificaciones = fuentes.calificaciones.value ?: return null
        val mensajes = fuentes.mensajes.value ?: return null

        val avisos = cargosPorPagar(pagos) +
            visitasPorCalificar(clienteId, visitas, jardines, calificaciones) +
            mensajes.filter { !it.delCliente }.map { avisoDeMensaje(it) }
        return AvisosDelUsuario(usuarioId, avisos)
    }

    // Una mensualidad se avisa el mes en que se cobra (cuando pasa a exigible).
    private fun cargosPorPagar(pagos: List<Pago>): List<Aviso> {
        val hoy = LocalDate.now()
        return pagos.filter { it.esExigible(hoy) && !it.pagado }.map {
            Aviso(
                clave = "pago-${it.id}",
                tipo = TipoAviso.CARGO_NUEVO,
                nombre = Dinero.formatear(it.montoCentavos),
                detalle = formatearFecha(it.fechaLimite)
            )
        }
    }

    // Visitas realizadas de sus jardines que todavía no califica (referencia, módulo 11).
    private fun visitasPorCalificar(
        clienteId: Int,
        visitas: List<Visita>,
        jardines: List<Jardin>,
        calificaciones: List<Calificacion>
    ): List<Aviso> {
        val calificadas = calificaciones.map { it.visitaId }.toSet()
        val susJardines = jardines.filter { it.clienteId == clienteId }.associate { it.id to it.nombre }
        return visitas
            .filter { it.estado == EstadoVisita.REALIZADA && it.id !in calificadas && it.jardinId in susJardines }
            .map {
                Aviso(
                    clave = "calificar-${it.id}",
                    tipo = TipoAviso.POR_CALIFICAR,
                    nombre = susJardines[it.jardinId].orEmpty(),
                    detalle = formatearFecha(it.fecha)
                )
            }
    }

    private fun avisoDeMensaje(mensaje: Mensaje) = Aviso(
        clave = "mensaje-${mensaje.id}",
        tipo = TipoAviso.MENSAJE_NUEVO,
        nombre = mensaje.autorNombre,
        detalle = mensaje.texto
    )

    // Lo que escucha el Cliente, junto para pasarlo de una vez.
    private class FuentesDelCliente(
        val pagos: LiveData<List<Pago>>,
        val visitas: LiveData<List<Visita>>,
        val jardines: LiveData<List<Jardin>>,
        val calificaciones: LiveData<List<Calificacion>>,
        val mensajes: LiveData<List<Mensaje>>
    )
}
