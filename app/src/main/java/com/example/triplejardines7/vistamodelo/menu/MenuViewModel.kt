package com.example.triplejardines7.vistamodelo.menu

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.usuario.Rol
import com.example.triplejardines7.modelo.usuario.Usuario
import com.example.triplejardines7.vistamodelo.Event

// Un destino por tarjeta del menú (navegarModuloX() de MainMenu en la referencia).
enum class MenuDestino {
    DASHBOARD,
    CLIENTES,
    CATALOGO,
    INVENTARIO,
    AGENDA,
    REGISTRO_VISITA,
    PEDIDOS,
    PAGOS,
    CONTRATOS,
    RANKING,
    PORTAFOLIO,
    REPORTES,
    PERFIL_CLIENTE,
    USUARIOS,
    MENSAJES
}

// Tarjetas de cada rol (según la referencia, sección 1.3).
fun Rol.destinosMenu(): Set<MenuDestino> = when (this) {
    Rol.ADMINISTRADOR -> MenuDestino.entries.toSet() - MenuDestino.PERFIL_CLIENTE
    Rol.JARDINERO -> setOf(MenuDestino.AGENDA, MenuDestino.REGISTRO_VISITA, MenuDestino.INVENTARIO, MenuDestino.CATALOGO)
    Rol.VENDEDOR -> setOf(
        MenuDestino.DASHBOARD,
        MenuDestino.CLIENTES,
        MenuDestino.CATALOGO,
        MenuDestino.PEDIDOS,
        MenuDestino.PAGOS,
        MenuDestino.CONTRATOS,
        MenuDestino.MENSAJES
    )
    Rol.CLIENTE -> setOf(MenuDestino.PERFIL_CLIENTE, MenuDestino.CATALOGO, MenuDestino.PORTAFOLIO)
}

// Saludo y solo las tarjetas del rol del usuario con sesión.
// Sin sesión (la app se reabrió aquí) o al cerrar sesión, regresa al Login.
class MenuViewModel : ViewModel() {

    private val repositorio = AppModule.provideAuthRepository()

    private val _sinSesionEvent = MutableLiveData<Event<Unit>>()
    val sinSesionEvent: LiveData<Event<Unit>> get() = _sinSesionEvent

    private val _usuario = MediatorLiveData<Usuario?>().also { usuario ->
        usuario.addSource(repositorio.sesion) {
            usuario.value = it
            if (it == null) _sinSesionEvent.value = Event(Unit)
        }
    }
    val nombre: LiveData<String> = _usuario.map { it?.nombres?.nombreCompleto.orEmpty() }
    val rol: LiveData<Rol?> = _usuario.map { it?.rol }

    private val destinos: LiveData<Set<MenuDestino>> = _usuario.map { it?.rol?.destinosMenu().orEmpty() }
    val verDashboard = visible(MenuDestino.DASHBOARD)
    val verClientes = visible(MenuDestino.CLIENTES)
    val verCatalogo = visible(MenuDestino.CATALOGO)
    val verInventario = visible(MenuDestino.INVENTARIO)
    val verAgenda = visible(MenuDestino.AGENDA)
    val verRegistroVisita = visible(MenuDestino.REGISTRO_VISITA)
    val verPedidos = visible(MenuDestino.PEDIDOS)
    val verPagos = visible(MenuDestino.PAGOS)
    val verContratos = visible(MenuDestino.CONTRATOS)
    val verRanking = visible(MenuDestino.RANKING)
    val verPortafolio = visible(MenuDestino.PORTAFOLIO)
    val verReportes = visible(MenuDestino.REPORTES)
    val verPerfilCliente = visible(MenuDestino.PERFIL_CLIENTE)
    val verUsuarios = visible(MenuDestino.USUARIOS)
    val verMensajes = visible(MenuDestino.MENSAJES)

    private val _navigationEvent = MutableLiveData<Event<MenuDestino>>()
    val navigationEvent: LiveData<Event<MenuDestino>> get() = _navigationEvent

    fun navegarModulo(destino: MenuDestino) {
        if (destinos.value?.contains(destino) != true) return
        _navigationEvent.value = Event(destino)
    }

    // La sesión pasa a null y el menú manda al Login.
    fun cerrarSesion() {
        repositorio.cerrarSesion()
    }

    private fun visible(destino: MenuDestino): LiveData<Boolean> = destinos.map { destino in it }
}
