package com.example.triplejardines7.vista.contrato

import androidx.annotation.AttrRes
import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.contrato.EstadoContrato

// Texto y color del estado del contrato (los ViewModels no usan Context; lo resuelve la vista).
@StringRes
fun EstadoContrato.textoRes(): Int = when (this) {
    EstadoContrato.VIGENTE -> R.string.estado_contrato_vigente
    EstadoContrato.POR_VENCER -> R.string.estado_contrato_por_vencer
    EstadoContrato.VENCIDO -> R.string.estado_contrato_vencido
}

@AttrRes
fun EstadoContrato.colorAttr(): Int = when (this) {
    EstadoContrato.VIGENTE -> com.google.android.material.R.attr.colorPrimary
    EstadoContrato.POR_VENCER -> com.google.android.material.R.attr.colorError
    EstadoContrato.VENCIDO -> com.google.android.material.R.attr.colorOnSurfaceVariant
}
