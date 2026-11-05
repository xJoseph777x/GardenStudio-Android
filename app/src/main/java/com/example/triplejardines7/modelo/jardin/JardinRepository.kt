package com.example.triplejardines7.modelo.jardin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.cliente.ClienteRepository

class JardinRepository(private val clienteRepository: ClienteRepository) {

    private val listaJardines = MutableLiveData<List<Jardin>>()
    val jardines: LiveData<List<Jardin>> get() = listaJardines

    private var siguienteJardinId = 1

    init {
        // DATOS-EJEMPLO: borrar antes de publicar
        // clienteId 1 = María López y 2 = Juan Pérez (datos de ejemplo de ClienteRepository).
        listaJardines.value = listOf(
            Jardin(
                clienteId = 1,
                nombre = "Jardín Central",
                direccion = "Av. Madero 120, Centro",
                zona = "Centro",
                superficieCentesimasM2 = 25000,
                descripcion = "Pasto, dos jardineras y riego por aspersión"
            ),
            Jardin(
                clienteId = 1,
                nombre = "Jardín Norte",
                direccion = "Calle Roble 45, Chapultepec",
                zona = "Norte",
                superficieCentesimasM2 = 8050
            ),
            Jardin(
                clienteId = 2,
                nombre = "Jardín Sur",
                direccion = "Calle Pino 78, Las Américas",
                zona = "Sur"
            )
        ).map { it.copy(id = siguienteJardinId++) }.ordenados()
    }

    fun jardinesDelCliente(clienteId: Int): LiveData<List<Jardin>> =
        jardines.map { lista -> lista.filter { it.clienteId == clienteId } }

    fun buscarJardin(id: Int): Jardin? = jardines.value.orEmpty().find { it.id == id }

    fun agregarJardin(jardin: Jardin): Jardin {
        require(jardin.nombre.isNotBlank() && jardin.direccion.isNotBlank() && jardin.zona.isNotBlank()) {
            "Faltan datos obligatorios"
        }
        require(clienteRepository.buscarCliente(jardin.clienteId) != null) {
            "No existe el cliente ${jardin.clienteId}"
        }

        val nuevo = jardin.copy(id = siguienteJardinId++)
        listaJardines.value = (jardines.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    private fun List<Jardin>.ordenados(): List<Jardin> = sortedBy { it.nombre.lowercase() }
}
