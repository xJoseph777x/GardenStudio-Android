package com.example.triplejardines7.ui.menu

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.triplejardines7.ui.Event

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
    PERFIL_CLIENTE
}

// Sin usuario ni rol todavía: se muestran todas las tarjetas (el filtro por rol llega en la fase 4).
class MenuViewModel : ViewModel() {

    private val _navigationEvent = MutableLiveData<Event<MenuDestino>>()
    val navigationEvent: LiveData<Event<MenuDestino>> get() = _navigationEvent

    fun navegarModulo(destino: MenuDestino) {
        _navigationEvent.value = Event(destino)
    }
}
