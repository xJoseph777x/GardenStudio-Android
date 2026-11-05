package com.example.triplejardines7.modelo.cliente

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.Correo
import com.example.triplejardines7.modelo.comun.Nombres
import com.example.triplejardines7.modelo.comun.Telefono

class ClienteRepository {

    private val listaClientes = MutableLiveData<List<Cliente>>()
    val clientes: LiveData<List<Cliente>> get() = listaClientes

    private var siguienteClienteId = 1
    private var siguienteCorreoId = 1
    private var siguienteTelefonoId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        listaClientes.value = listOf(
            Cliente(
                nombres = Nombres("María", "López", "Hernández"),
                rfc = "LOHM850101AB1",
                direccion = "Av. Madero 120, Centro",
                codigoPostal = "58000",
                correos = listOf(Correo(correoElectronico = "maria.lopez@correo.com")),
                telefonos = listOf(Telefono(numeroTelefono = "4431234567"))
            ),
            Cliente(
                nombres = Nombres("Juan", "Pérez"),
                direccion = "Calle Roble 45, Chapultepec",
                telefonos = listOf(Telefono(numeroTelefono = "4437654321"))
            ),
            Cliente(
                nombres = Nombres("Ana", "Gómez", "Ruiz"),
                direccion = "Calle Pino 78, Las Américas",
                codigoPostal = "58270",
                telefonos = listOf(Telefono(numeroTelefono = "4439876543"))
            )
        ).map { conIds(it) }.ordenados()
    }

    fun buscarCliente(id: Int): Cliente? = clientes.value.orEmpty().find { it.id == id }

    fun agregarCliente(cliente: Cliente): Cliente {
        require(
            cliente.nombres.nombre.isNotBlank() &&
                cliente.nombres.apellidoPaterno.isNotBlank() &&
                cliente.direccion.isNotBlank() &&
                cliente.telefonos.isNotEmpty()
        ) { "Faltan datos obligatorios" }

        val nuevo = conIds(cliente)
        listaClientes.value = (clientes.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    private fun conIds(cliente: Cliente): Cliente {
        val id = siguienteClienteId++
        return cliente.copy(
            id = id,
            correos = cliente.correos.map { it.copy(id = siguienteCorreoId++, personaId = id) },
            telefonos = cliente.telefonos.map { it.copy(id = siguienteTelefonoId++, personaId = id) }
        )
    }

    private fun List<Cliente>.ordenados(): List<Cliente> =
        sortedBy { it.nombres.nombreCompleto.lowercase() }
}
