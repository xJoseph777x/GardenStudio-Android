package com.example.triplejardines7.modelo.cliente

import com.example.triplejardines7.modelo.comun.Correo
import com.example.triplejardines7.modelo.comun.Nombres
import com.example.triplejardines7.modelo.comun.Persona
import com.example.triplejardines7.modelo.comun.Sexo
import com.example.triplejardines7.modelo.comun.Telefono
import com.example.triplejardines7.modelo.comun.TipoPersona
import java.time.LocalDate

// Cliente de la empresa (módulo 3). Es una Persona; no es un Usuario (decisión del 23/10/2026).
data class Cliente(
    override val id: Int = 0,
    override val nombres: Nombres,
    override val curp: String? = null,
    override val rfc: String? = null,
    override val fechaNacimiento: LocalDate? = null,
    override val sexo: Sexo? = null,
    override val direccion: String,
    override val codigoPostal: String? = null,
    override val correos: List<Correo> = emptyList(),
    override val telefonos: List<Telefono> = emptyList()
) : Persona {
    override val tipoPersona: TipoPersona
        get() = TipoPersona.CLIENTE
}
