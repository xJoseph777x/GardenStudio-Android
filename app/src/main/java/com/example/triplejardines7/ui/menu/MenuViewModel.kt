package com.example.triplejardines7.ui.menu

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.triplejardines7.data.repository.AuthRepository
import com.example.triplejardines7.domain.Rol
import com.example.triplejardines7.domain.Usuario
import com.example.triplejardines7.ui.Event
import kotlinx.coroutines.launch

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
    USUARIOS
}

// Tarjetas de cada rol (tarea 63, según la referencia, sección 1.3).
fun Rol.destinosMenu(): Set<MenuDestino> = when (this) {
    Rol.ADMINISTRADOR -> MenuDestino.entries.toSet() - MenuDestino.PERFIL_CLIENTE
    Rol.JARDINERO -> setOf(MenuDestino.AGENDA, MenuDestino.REGISTRO_VISITA, MenuDestino.INVENTARIO, MenuDestino.CATALOGO)
    Rol.VENDEDOR -> setOf(
        MenuDestino.DASHBOARD,
        MenuDestino.CLIENTES,
        MenuDestino.CATALOGO,
        MenuDestino.PEDIDOS,
        MenuDestino.PAGOS,
        MenuDestino.CONTRATOS
    )
    Rol.CLIENTE -> setOf(MenuDestino.PERFIL_CLIENTE, MenuDestino.CATALOGO, MenuDestino.PORTAFOLIO)
}

// Menú principal (fase 4): saludo y solo las tarjetas del rol del usuario con sesión.
// Sin sesión (la app se reabrió aquí) o al cerrar sesión, regresa al Login.
class MenuViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _usuario = MutableLiveData<Usuario?>(null)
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

    private val _navigationEvent = MutableLiveData<Event<MenuDestino>>()
    val navigationEvent: LiveData<Event<MenuDestino>> get() = _navigationEvent

    private val _sinSesionEvent = MutableLiveData<Event<Unit>>()
    val sinSesionEvent: LiveData<Event<Unit>> get() = _sinSesionEvent

    init {
        viewModelScope.launch {
            authRepository.observarSesion().collect { usuario ->
                _usuario.value = usuario
                if (usuario == null) _sinSesionEvent.value = Event(Unit)
            }
        }
    }

    fun navegarModulo(destino: MenuDestino) {
        if (destinos.value?.contains(destino) != true) return
        _navigationEvent.value = Event(destino)
    }

    // La sesión pasa a null y el colector de arriba manda al Login.
    fun cerrarSesion() {
        authRepository.cerrarSesion()
    }

    private fun visible(destino: MenuDestino): LiveData<Boolean> = destinos.map { destino in it }
}
