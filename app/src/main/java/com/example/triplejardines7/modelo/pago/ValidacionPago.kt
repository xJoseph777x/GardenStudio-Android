package com.example.triplejardines7.modelo.pago

import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.comun.ErrorCampo
import java.time.LocalDate

enum class CampoPago {
    CLIENTE,
    TIPO,
    CARGO,
    CONCEPTO,
    MONTO,
    FECHA
}

// Datos del alta de pago tal como se llenan en el formulario
data class DatosPago(
    val clienteId: Int?,
    val tipo: TipoPago?,
    val cargoId: Int?,
    val concepto: String,
    val monto: String,
    val fechaPago: LocalDate?
) {

    val esServicioAdicional: Boolean get() = tipo == TipoPago.SERVICIO_ADICIONAL

    fun validar(hoy: LocalDate): Map<CampoPago, ErrorCampo> {
        val errores = mutableMapOf<CampoPago, ErrorCampo>()

        if (clienteId == null) errores[CampoPago.CLIENTE] = ErrorCampo.OBLIGATORIO
        if (tipo == null) errores[CampoPago.TIPO] = ErrorCampo.OBLIGATORIO

        if (esServicioAdicional) {
            if (concepto.isBlank()) errores[CampoPago.CONCEPTO] = ErrorCampo.OBLIGATORIO
            if (monto.isBlank()) {
                errores[CampoPago.MONTO] = ErrorCampo.OBLIGATORIO
            } else if ((Dinero.leerPesos(monto) ?: 0) <= 0) {
                errores[CampoPago.MONTO] = ErrorCampo.FORMATO_INVALIDO
            }
        } else if (tipo != null && cargoId == null) {
            errores[CampoPago.CARGO] = ErrorCampo.OBLIGATORIO
        }

        if (fechaPago == null) {
            errores[CampoPago.FECHA] = ErrorCampo.OBLIGATORIO
        } else if (fechaPago.isAfter(hoy)) {
            errores[CampoPago.FECHA] = ErrorCampo.FECHA_FUTURA
        }

        return errores
    }

    fun aServicioPagado(): Pago {
        val fecha = fechaPago ?: LocalDate.MIN
        return Pago(
            clienteId = clienteId ?: 0,
            tipo = TipoPago.SERVICIO_ADICIONAL,
            montoCentavos = Dinero.leerPesos(monto) ?: 0,
            fechaLimite = fecha,
            fechaPago = fecha,
            concepto = concepto.trim()
        )
    }
}
