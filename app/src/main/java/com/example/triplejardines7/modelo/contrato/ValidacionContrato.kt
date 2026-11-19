package com.example.triplejardines7.modelo.contrato

import com.example.triplejardines7.modelo.comun.Dinero
import com.example.triplejardines7.modelo.comun.ErrorCampo
import com.example.triplejardines7.modelo.insumo.leerCantidad
import com.example.triplejardines7.modelo.registro.TipoServicio
import java.time.LocalDate
import java.time.LocalTime

enum class CampoContrato {
    CLIENTE,
    JARDIN,
    SERVICIO,
    VISITAS,
    JARDINERO,
    HORA,
    FECHA_INICIO,
    FECHA_FIN,
    MENSUALIDAD
}

// Visitas al mes permitidas.
private val VISITAS_POR_MES = 1..31

// Datos del alta de contrato tal como se llenan en el formulario. Todos son obligatorios.
// El jardinero y la hora no son del contrato: son los de sus visitas (tarea 96).
// FORMATO_INVALIDO: visitas fuera de 1 a 31, fin que no es posterior al inicio o mensualidad no válida.
data class DatosContrato(
    val clienteId: Int?,
    val jardinId: Int?,
    val tipoServicio: TipoServicio?,
    val visitas: String,
    val jardineroId: Int?,
    val hora: LocalTime?,
    val fechaInicio: LocalDate?,
    val fechaFin: LocalDate?,
    val mensualidad: String
) {

    // Errores por campo; vacío si los datos son válidos.
    fun validar(): Map<CampoContrato, ErrorCampo> {
        val errores = mutableMapOf<CampoContrato, ErrorCampo>()

        if (clienteId == null) errores[CampoContrato.CLIENTE] = ErrorCampo.OBLIGATORIO
        if (jardinId == null) errores[CampoContrato.JARDIN] = ErrorCampo.OBLIGATORIO
        if (tipoServicio == null) errores[CampoContrato.SERVICIO] = ErrorCampo.OBLIGATORIO

        if (visitas.isBlank()) {
            errores[CampoContrato.VISITAS] = ErrorCampo.OBLIGATORIO
        } else if (leerCantidad(visitas)?.let { it in VISITAS_POR_MES } != true) {
            errores[CampoContrato.VISITAS] = ErrorCampo.FORMATO_INVALIDO
        }

        if (jardineroId == null) errores[CampoContrato.JARDINERO] = ErrorCampo.OBLIGATORIO
        if (hora == null) errores[CampoContrato.HORA] = ErrorCampo.OBLIGATORIO

        if (fechaInicio == null) errores[CampoContrato.FECHA_INICIO] = ErrorCampo.OBLIGATORIO
        if (fechaFin == null) {
            errores[CampoContrato.FECHA_FIN] = ErrorCampo.OBLIGATORIO
        } else if (fechaInicio != null && !fechaFin.isAfter(fechaInicio)) {
            errores[CampoContrato.FECHA_FIN] = ErrorCampo.FORMATO_INVALIDO
        }

        if (mensualidad.isBlank()) {
            errores[CampoContrato.MENSUALIDAD] = ErrorCampo.OBLIGATORIO
        } else if ((Dinero.leerPesos(mensualidad) ?: 0) <= 0) {
            errores[CampoContrato.MENSUALIDAD] = ErrorCampo.FORMATO_INVALIDO
        }

        return errores
    }

    // Llamar solo con datos válidos (validar() vacío).
    fun aContrato(): Contrato = Contrato(
        clienteId = clienteId ?: 0,
        jardinId = jardinId ?: 0,
        tipoServicio = tipoServicio ?: TipoServicio.MANTENIMIENTO_GENERAL,
        visitasPorMes = leerCantidad(visitas) ?: 1,
        fechaInicio = fechaInicio ?: LocalDate.MIN,
        fechaFin = fechaFin ?: LocalDate.MIN,
        mensualidadCentavos = Dinero.leerPesos(mensualidad) ?: 0
    )
}
