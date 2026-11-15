package com.example.triplejardines7.modelo.cliente

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.comun.Correo
import com.example.triplejardines7.modelo.comun.Nombres
import com.example.triplejardines7.modelo.comun.Sexo
import com.example.triplejardines7.modelo.comun.Telefono
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.listaDeMapas
import com.example.triplejardines7.modelo.comun.clienteConSesion
import com.example.triplejardines7.modelo.comun.consultaDelCliente
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import java.time.LocalDate

// Los clientes se guardan en la colección "clientes" de Firestore; cada documento se llama como su id.
class ClienteRepository {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("clientes")
    private val contador = baseDeDatos.collection("contadores").document("clientes")

    private val listaClientes = MutableLiveData<List<Cliente>>()
    val clientes: LiveData<List<Cliente>> get() = listaClientes

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        // Con MetadataChanges.INCLUDE también avisa cuando el servidor confirma lo que ya estaba en caché.
        escuchasAbiertas += consultaDelCliente(coleccion, "id").addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("ClienteRepository", "No se pudieron leer los clientes", error)
                falloAlCargar.value = true
            } else {
                recibirClientes(resultado)
            }
        }
    }

    fun buscarCliente(id: Int): Cliente? = clientes.value.orEmpty().find { it.id == id }

    fun agregarCliente(cliente: Cliente): Cliente {
        require(
            cliente.nombres.nombre.isNotBlank() &&
                cliente.nombres.apellidoPaterno.isNotBlank() &&
                cliente.direccion.isNotBlank() &&
                cliente.telefonos.isNotEmpty()
        ) { "Faltan datos obligatorios" }

        val existentes = clientes.value.orEmpty()
        val nuevo = clienteConIds(cliente, contadorDeClientes(existentes))
        val lote = baseDeDatos.batch()
        lote.set(coleccion.document(nuevo.id.toString()), clienteADocumento(nuevo))
        lote.set(contador, contadorDeClientes(existentes + nuevo))
        lote.commit()
            .addOnFailureListener { Log.e("ClienteRepository", "No se pudo guardar el cliente", it) }
        // Se muestra enseguida; Firestore lo sube cuando hay internet.
        listaClientes.value = (existentes + nuevo).ordenados()
        return nuevo
    }

    private fun recibirClientes(resultado: QuerySnapshot) {
        // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez (datos de ejemplo),
        // o el Cliente con sesión todavía no tiene (lista vacía; el Cliente nunca escribe ejemplos).
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        if (resultado.isEmpty && clienteConSesion == null) {
            escribirDatosDeEjemplo()
            return
        }
        listaClientes.value = resultado.documents.map { clienteDesdeDocumento(it) }.ordenados()
    }

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        // Se escriben una sola vez, con los ids 1 a 3 (María = 1, ligada al usuario "maria").
        val ejemplos = listOf(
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
        )
        val lote = baseDeDatos.batch()
        var guardados = emptyList<Cliente>()
        for (cliente in ejemplos) {
            val nuevo = clienteConIds(cliente, contadorDeClientes(guardados))
            guardados = guardados + nuevo
            lote.set(coleccion.document(nuevo.id.toString()), clienteADocumento(nuevo))
        }
        lote.set(contador, contadorDeClientes(guardados))
        lote.commit()
    }

    private fun List<Cliente>.ordenados(): List<Cliente> =
        sortedBy { it.nombres.nombreCompleto.lowercase() }
}

// Últimos ids usados. Se guardan también en "contadores/clientes", para que quien se registra en el
// Login saque sus ids sin leer los clientes de los demás (tarea 94).
fun contadorDeClientes(clientes: List<Cliente>): Map<String, Int> = mapOf(
    "ultimoId" to (clientes.maxOfOrNull { it.id } ?: 0),
    "ultimoCorreoId" to (clientes.flatMap { it.correos }.maxOfOrNull { it.id } ?: 0),
    "ultimoTelefonoId" to (clientes.flatMap { it.telefonos }.maxOfOrNull { it.id } ?: 0)
)

// Ids nuevos: el último usado + 1. También los usa AuthRepository al crear una cuenta (tarea 93).
fun clienteConIds(cliente: Cliente, contador: Map<String, Int>): Cliente {
    val id = (contador["ultimoId"] ?: 0) + 1
    val primerCorreoId = (contador["ultimoCorreoId"] ?: 0) + 1
    val primerTelefonoId = (contador["ultimoTelefonoId"] ?: 0) + 1
    return cliente.copy(
        id = id,
        correos = cliente.correos.mapIndexed { i, correo -> correo.copy(id = primerCorreoId + i, personaId = id) },
        telefonos = cliente.telefonos.mapIndexed { i, tel -> tel.copy(id = primerTelefonoId + i, personaId = id) }
    )
}

fun clienteADocumento(cliente: Cliente): Map<String, Any?> = mapOf(
    "id" to cliente.id,
    "nombre" to cliente.nombres.nombre,
    "apellidoPaterno" to cliente.nombres.apellidoPaterno,
    "apellidoMaterno" to cliente.nombres.apellidoMaterno,
    "curp" to cliente.curp,
    "rfc" to cliente.rfc,
    "fechaNacimiento" to cliente.fechaNacimiento?.toString(),
    "sexo" to cliente.sexo?.name,
    "direccion" to cliente.direccion,
    "codigoPostal" to cliente.codigoPostal,
    "correos" to cliente.correos.map { mapOf("id" to it.id, "correoElectronico" to it.correoElectronico) },
    "telefonos" to cliente.telefonos.map { mapOf("id" to it.id, "numeroTelefono" to it.numeroTelefono) }
)

fun clienteDesdeDocumento(documento: DocumentSnapshot): Cliente {
    val id = entero(documento.get("id"))
    return Cliente(
        id = id,
        nombres = Nombres(
            documento.getString("nombre").orEmpty(),
            documento.getString("apellidoPaterno").orEmpty(),
            documento.getString("apellidoMaterno").orEmpty()
        ),
        curp = documento.getString("curp"),
        rfc = documento.getString("rfc"),
        fechaNacimiento = documento.getString("fechaNacimiento")?.let { LocalDate.parse(it) },
        sexo = documento.getString("sexo")?.let { Sexo.valueOf(it) },
        direccion = documento.getString("direccion").orEmpty(),
        codigoPostal = documento.getString("codigoPostal"),
        correos = listaDeMapas(documento.get("correos")).map {
            Correo(entero(it["id"]), id, (it["correoElectronico"] as? String).orEmpty())
        },
        telefonos = listaDeMapas(documento.get("telefonos")).map {
            Telefono(entero(it["id"]), id, (it["numeroTelefono"] as? String).orEmpty())
        }
    )
}
