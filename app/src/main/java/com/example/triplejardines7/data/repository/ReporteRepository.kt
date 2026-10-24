package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.PeriodoReporte
import com.example.triplejardines7.domain.Reporte
import kotlinx.coroutines.flow.Flow

// GestorReportes del UML: no guarda datos, consulta los de los otros módulos.
interface ReporteRepository {
    // Indicadores del periodo que contiene a hoy; se actualiza solo con cada registro, pago,
    // consumo o visita.
    fun observarReporte(periodo: PeriodoReporte): Flow<Reporte>
}
