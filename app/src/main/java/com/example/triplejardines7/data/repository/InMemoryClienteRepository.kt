package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Cliente
import com.example.triplejardines7.domain.Correo
import com.example.triplejardines7.domain.Nombres
import com.example.triplejardines7.domain.Telefono
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Lógica v1: los clientes viven en memoria mientras la app está abierta (tarea 46).
// En la versión 2 se cambia por RoomClienteRepository sin tocar las pantallas.
class InMemoryClienteRepository : ClienteRepository {

    private val mutex = Mutex()
    private val clientes = MutableStateFlow<List<Cliente>>(emptyList())

    private var siguienteClienteId = 1L
    private var siguienteCorreoId = 1L
    private var siguienteTelefonoId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // Ids 1 a 3: coinciden con los clienteId de los jardines temporales.
        clientes.value = listOf(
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

    override fun observarClientes(): Flow<List<Cliente>> = clientes.asStateFlow()

    override suspend fun obtenerCliente(id: Long): Result<Cliente> {
        val cliente = clientes.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el cliente $id"))
        return Result.success(cliente)
    }

    override suspend fun agregarCliente(cliente: Cliente): Result<Cliente> = mutex.withLock {
        // Se vuelven a revisar los obligatorios por si el alta llega sin pasar por la validación.
        if (cliente.nombres.nombre.isBlank() ||
            cliente.nombres.apellidoPaterno.isBlank() ||
            cliente.direccion.isBlank() ||
            cliente.telefonos.isEmpty()
        ) {
            return@withLock Result.failure(IllegalArgumentException("Faltan datos obligatorios"))
        }
        val nuevo = conIds(cliente)
        clientes.value = (clientes.value + nuevo).ordenados()
        Result.success(nuevo)
    }

    // Asigna el id del cliente y los de sus correos y teléfonos (como lo hará Room).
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
