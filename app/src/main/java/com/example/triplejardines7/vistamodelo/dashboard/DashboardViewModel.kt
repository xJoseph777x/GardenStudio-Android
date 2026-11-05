package com.example.triplejardines7.vistamodelo.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.dashboard.ResumenDia
import com.example.triplejardines7.modelo.dashboard.calcularResumenDia
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.Event
import java.time.LocalDate

// Acceso directo de cada tarjeta a su módulo (mejora aprobada de la referencia).
enum class DashboardDestino {
    AGENDA,
    POR_REGISTRAR,
    PAGOS,
    INVENTARIO,
    PEDIDOS
}

// Seis indicadores de hoy.
// No tiene datos propios: los calcula con los de Visitas, Pagos, Inventario, Pedidos y Valoración.
class DashboardViewModel : ViewModel() {

    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val pagoRepositorio = AppModule.providePagoRepository()
    private val insumoRepositorio = AppModule.provideInsumoRepository()
    private val pedidoRepositorio = AppModule.providePedidoRepository()
    private val calificacionRepositorio = AppModule.provideCalificacionRepository()

    // El resumen se calcula de nuevo con cada cambio de los otros módulos.
    private val resumen = MediatorLiveData<ResumenDia>().also { datos ->
        datos.addSource(visitaRepositorio.visitas) { calcular() }
        datos.addSource(pagoRepositorio.pagos) { calcular() }
        datos.addSource(insumoRepositorio.insumos) { calcular() }
        datos.addSource(pedidoRepositorio.pedidos) { calcular() }
        datos.addSource(calificacionRepositorio.calificaciones) { calcular() }
    }

    // El estado sale del resumen: así la pantalla lo recibe en la misma suscripción que el resumen.
    private val estado: LiveData<Estado> = resumen.map { Estado.CON_DATOS }
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasResumen: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    val visitasHoy: LiveData<String> = resumen.map { it.visitasHoy.toString() }
    val jardinesPendientes: LiveData<String> = resumen.map { it.jardinesPendientes.toString() }
    val pagosVencidos: LiveData<String> = resumen.map { it.pagosVencidos.toString() }
    val insumosBajos: LiveData<String> = resumen.map { it.insumosBajos.toString() }
    val serviciosProximos: LiveData<String> = resumen.map { it.serviciosProximos.toString() }
    val actividadesPendientes: LiveData<String> = resumen.map { it.actividadesPendientes.toString() }
    val pedidosPendientes: LiveData<Int> = resumen.map { it.pedidosPendientes }
    val visitasPorCalificar: LiveData<Int> = resumen.map { it.visitasPorCalificar }

    private val _navigationEvent = MutableLiveData<Event<DashboardDestino>>()
    val navigationEvent: LiveData<Event<DashboardDestino>> get() = _navigationEvent

    // Visitas de hoy y servicios próximos: la Agenda.
    fun onVisitasHoy() = navegar(DashboardDestino.AGENDA)

    fun onServiciosProximos() = navegar(DashboardDestino.AGENDA)

    // Jardines con visitas atrasadas: "Visitas por registrar" (decisión del 23/10/2026).
    fun onJardinesPendientes() = navegar(DashboardDestino.POR_REGISTRAR)

    fun onPagosVencidos() = navegar(DashboardDestino.PAGOS)

    fun onInsumosBajos() = navegar(DashboardDestino.INVENTARIO)

    fun onActividadesPendientes() = navegar(DashboardDestino.PEDIDOS)

    private fun navegar(destino: DashboardDestino) {
        _navigationEvent.value = Event(destino)
    }

    private fun calcular() {
        val visitas = visitaRepositorio.visitas.value ?: return
        val pagos = pagoRepositorio.pagos.value ?: return
        val insumos = insumoRepositorio.insumos.value ?: return
        val pedidos = pedidoRepositorio.pedidos.value ?: return
        val calificaciones = calificacionRepositorio.calificaciones.value ?: return

        resumen.value = calcularResumenDia(LocalDate.now(), visitas, pagos, insumos, pedidos, calificaciones)
    }
}
