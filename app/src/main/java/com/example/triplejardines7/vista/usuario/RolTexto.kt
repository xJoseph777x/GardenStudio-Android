package com.example.triplejardines7.vista.usuario

import androidx.annotation.StringRes
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.usuario.Rol

// Texto visible de los roles (los ViewModels no usan Context).
@StringRes
fun Rol.textoRes(): Int = when (this) {
    Rol.ADMINISTRADOR -> R.string.rol_administrador
    Rol.JARDINERO -> R.string.rol_jardinero
    Rol.VENDEDOR -> R.string.rol_vendedor
    Rol.CLIENTE -> R.string.rol_cliente
}
