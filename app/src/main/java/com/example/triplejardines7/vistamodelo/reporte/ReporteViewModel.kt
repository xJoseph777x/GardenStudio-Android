package com.example.triplejardines7.vistamodelo.reporte

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.AppModule
import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.reporte.PeriodoReporte
import com.example.triplejardines7.modelo.reporte.Reporte
import com.example.triplejardines7.modelo.reporte.calcularReporte
import com.example.triplejardines7.vistamodelo.Estado
import com.example.triplejardines7.vistamodelo.visita.formatearFecha
import java.time.LocalDate

// Seis indicadores del periodo de calendario elegido; al abrir, "Este mes".
// No tiene datos propios: los calcula con los de Registro de visitas, Visitas, Pagos e Inventario.
class ReporteViewModel : ViewModel() {

    private val registroRepositorio = AppModule.provideRegistroVisitaRepository()
    private val visitaRepositorio = AppModule.provideVisitaRepository()
    private val pagoRepositorio = AppModule.providePagoRepository()
    private val insumoRepositorio = AppModule.provideInsumoRepository()

    private val estado = MutableLiveData(Estado.CARGANDO)
    val isLoading: LiveData<Boolean> = estado.map { it == Estado.CARGANDO }
    val hasError: LiveData<Boolean> = estado.map { it == Estado.ERROR }
    val hasReporte: LiveData<Boolean> = estado.map { it == Estado.CON_DATOS }

    private val _periodo = MutableLiveData(PeriodoReporte.MES)
    val periodo: LiveData<PeriodoReporte> get() = _periodo

    // Fechas del periodo, para "Del ... al ...".
    val inicio: LiveData<String> = _periodo.map { formatearFecha(it.rango(LocalDate.now()).first) }
    val fin: LiveData<String> = _periodo.map { formatearFecha(it.rango(LocalDate.now()).second) }

    // El reporte se calcula de nuevo con cada registro, visita, pago o movimiento de inventario.
    private val reporte = MediatorLiveData<Reporte>().also { datos ->
        datos.addSource(registroRepositorio.registros) { calcular() }
        datos.addSource(visitaRepositorio.visitas) { calcular() }
        datos.addSource(pagoRepositorio.pagos) { calcular() }
        datos.addSource(insumoRepositorio.movimientos) { calcular() }
        datos.addSource(_periodo) { calcular() }
    }

    val jardinesAtendidos: LiveData<String> = reporte.map { it.jardinesAtendidos.toString() }
    val visitasRealizadas: LiveData<String> = reporte.map { it.visitasRealizadas.toString() }
    val ingresos: LiveData<String> = reporte.map { Dinero.formatear(it.ingresosCentavos) }
    val insumosConsumidos: LiveData<String> = reporte.map { it.insumosConsumidos.toString() }
    val jardinerosActivos: LiveData<String> = reporte.map { it.jardinerosActivos.toString() }
    val serviciosPendientes: LiveData<String> = reporte.map { it.serviciosPendientes.toString() }

    fun onPeriodoSeleccionado(periodo: PeriodoReporte) {
        if (_periodo.value != periodo) _periodo.value = periodo
    }

    private fun calcular() {
        val registros = registroRepositorio.registros.value ?: return
        val visitas = visitaRepositorio.visitas.value ?: return
        val pagos = pagoRepositorio.pagos.value ?: return
        val movimientos = insumoRepositorio.movimientos.value ?: return

        val (inicio, fin) = (_periodo.value ?: PeriodoReporte.MES).rango(LocalDate.now())
        reporte.value = calcularReporte(inicio, fin, registros, visitas, pagos, movimientos)
        estado.value = Estado.CON_DATOS
    }
}
