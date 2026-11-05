package com.example.triplejardines7.modelo.pedido

import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.LocalDate

enum class CampoPedido {
    CLIENTE,
    PLANTAS
}

// Datos del alta de pedido tal como se eligen en el formulario.
// Obligatorios: cliente y al menos una planta con cantidad mayor que 0.
data class DatosPedido(
    val clienteId: Int?,
    val detalle: List<DetallePedido>
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(): Map<CampoPedido, ErrorCampo> {
        val errores = mutableMapOf<CampoPedido, ErrorCampo>()
        if (clienteId == null) errores[CampoPedido.CLIENTE] = ErrorCampo.OBLIGATORIO
        if (detalle.none { it.cantidad > 0 }) errores[CampoPedido.PLANTAS] = ErrorCampo.OBLIGATORIO
        return errores
    }

    // Llamar solo con datos válidos (validar() vacío). La misma planta se junta en una línea.
    fun aPedido(fecha: LocalDate): Pedido = Pedido(
        clienteId = clienteId ?: 0,
        fecha = fecha,
        detalle = detalle.unidas()
    )
}

// Junta las líneas de la misma planta (con el primer precio) y quita las que no son mayores que 0.
fun List<DetallePedido>.unidas(): List<DetallePedido> =
    groupBy { it.plantaId }
        .map { (_, lineas) -> lineas.first().copy(cantidad = lineas.sumOf { it.cantidad }) }
        .filter { it.cantidad > 0 }
