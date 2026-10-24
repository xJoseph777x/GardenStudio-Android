package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Contrato
import kotlinx.coroutines.flow.Flow

interface ContratoRepository {
    // Se actualiza sola con cada alta.
    fun observarContratos(): Flow<List<Contrato>>

    suspend fun obtenerContrato(id: Long): Result<Contrato>

    // Devuelve el contrato con su id y genera sus mensualidades. Falla si el cliente no existe o el
    // jardín no es de ese cliente.
    suspend fun agregarContrato(contrato: Contrato): Result<Contrato>
}
