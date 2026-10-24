package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.RegistroVisita
import kotlinx.coroutines.flow.Flow

interface RegistroVisitaRepository {
    // Todos los registros, del más reciente al más antiguo; se actualiza sola con cada registro.
    fun observarRegistros(): Flow<List<RegistroVisita>>

    // Descuenta los insumos, marca la visita como Realizada y guarda el registro.
    // Falla con ExistenciaInsuficienteException si un insumo no alcanza (entonces no cambia nada).
    suspend fun registrarVisita(registro: RegistroVisita): Result<RegistroVisita>
}
