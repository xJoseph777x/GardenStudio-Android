package com.example.triplejardines7.data.repository

import com.example.triplejardines7.domain.Jardin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Lógica v1: los jardines viven en memoria mientras la app está abierta (tarea 46).
// Consulta el repositorio de clientes para no guardar jardines de un cliente que no existe.
class InMemoryJardinRepository(
    private val clienteRepository: ClienteRepository
) : JardinRepository {

    private val mutex = Mutex()
    private val jardines = MutableStateFlow<List<Jardin>>(emptyList())

    private var siguienteJardinId = 1L

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // clienteId 1 = María López y 2 = Juan Pérez (datos de ejemplo de InMemoryClienteRepository).
        jardines.value = listOf(
            Jardin(
                clienteId = 1L,
                nombre = "Jardín Central",
                direccion = "Av. Madero 120, Centro",
                zona = "Centro",
                superficieM2 = 250.0,
                descripcion = "Pasto, dos jardineras y riego por aspersión"
            ),
            Jardin(
                clienteId = 1L,
                nombre = "Jardín Norte",
                direccion = "Calle Roble 45, Chapultepec",
                zona = "Norte",
                superficieM2 = 80.5
            ),
            Jardin(
                clienteId = 2L,
                nombre = "Jardín Sur",
                direccion = "Calle Pino 78, Las Américas",
                zona = "Sur"
            )
        ).map { it.copy(id = siguienteJardinId++) }.ordenados()
    }

    override fun observarJardines(clienteId: Long): Flow<List<Jardin>> =
        jardines.map { lista -> lista.filter { it.clienteId == clienteId } }

    override fun observarTodosLosJardines(): Flow<List<Jardin>> = jardines.asStateFlow()

    override suspend fun obtenerJardin(id: Long): Result<Jardin> {
        val jardin = jardines.value.find { it.id == id }
            ?: return Result.failure(NoSuchElementException("No existe el jardín $id"))
        return Result.success(jardin)
    }

    override suspend fun agregarJardin(jardin: Jardin): Result<Jardin> = mutex.withLock {
        // Se vuelven a revisar los obligatorios por si el alta llega sin pasar por la validación.
        if (jardin.nombre.isBlank() || jardin.direccion.isBlank() || jardin.zona.isBlank()) {
            return@withLock Result.failure(IllegalArgumentException("Faltan datos obligatorios"))
        }
        if (clienteRepository.obtenerCliente(jardin.clienteId).isFailure) {
            return@withLock Result.failure(
                NoSuchElementException("No existe el cliente ${jardin.clienteId}")
            )
        }
        val nuevo = jardin.copy(id = siguienteJardinId++)
        jardines.value = (jardines.value + nuevo).ordenados()
        Result.success(nuevo)
    }

    private fun List<Jardin>.ordenados(): List<Jardin> = sortedBy { it.nombre.lowercase() }
}
