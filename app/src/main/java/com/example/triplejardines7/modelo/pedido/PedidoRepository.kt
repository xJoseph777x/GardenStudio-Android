package com.example.triplejardines7.modelo.pedido

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.comun.listaDeMapas
import com.example.triplejardines7.modelo.insumo.InsumoRepository
import com.example.triplejardines7.modelo.pago.DIAS_PARA_PAGAR_PEDIDO
import com.example.triplejardines7.modelo.pago.Pago
import com.example.triplejardines7.modelo.pago.PagoRepository
import com.example.triplejardines7.modelo.pago.TipoPago
import com.example.triplejardines7.modelo.planta.PlantaRepository
import com.example.triplejardines7.modelo.comun.clienteConSesion
import com.example.triplejardines7.modelo.comun.consultaDelCliente
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.WriteBatch
import java.time.LocalDate
import java.time.Period

// Los pedidos se guardan en la colección "pedidos" de Firestore; cada documento se llama como su id.
// Al despachar un pedido descuenta el inventario y crea el cargo de la compra (módulo de Pagos).
class PedidoRepository(
    private val clienteRepository: ClienteRepository,
    private val plantaRepository: PlantaRepository,
    private val insumoRepository: InsumoRepository,
    private val pagoRepository: PagoRepository
) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("pedidos")

    // Del más reciente al más antiguo.
    private val listaPedidos = MutableLiveData<List<Pedido>>()
    val pedidos: LiveData<List<Pedido>> get() = listaPedidos

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += consultaDelCliente(coleccion, "clienteId").addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("PedidoRepository", "No se pudieron leer los pedidos", error)
                falloAlCargar.value = true
            } else {
                recibirPedidos(resultado)
            }
        }
    }

    fun buscarPedido(id: Int): Pedido? = pedidos.value.orEmpty().find { it.id == id }

    // Devuelve el pedido Pendiente con su id, la fecha de hoy y el precio actual de cada planta.
    fun agregarPedido(pedido: Pedido): Pedido {
        val lineas = pedido.detalle.unidas()
        require(lineas.isNotEmpty()) { "El pedido no tiene plantas" }
        require(clienteRepository.buscarCliente(pedido.clienteId) != null) {
            "No existe el cliente ${pedido.clienteId}"
        }

        // El precio se congela con el del catálogo al crear el pedido.
        val conPrecio = lineas.map { linea ->
            val planta = plantaRepository.buscarPlanta(linea.plantaId)
            requireNotNull(planta) { "No existe la planta ${linea.plantaId}" }
            linea.copy(precioUnitarioCentavos = planta.precioCentavos)
        }
        val nuevo = pedido.copy(
            // Id nuevo: el mayor que ya existe + 1.
            id = (pedidos.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1,
            fecha = LocalDate.now(),
            detalle = conPrecio,
            estado = EstadoPedido.PENDIENTE
        )
        guardar(nuevo)
        return nuevo
    }

    // Pendiente → Despachado (descuenta el inventario; lanza PlantaInsuficienteException si no alcanza)
    // → Entregado.
    fun avanzarEstado(pedidoId: Int): Pedido {
        val actual = buscarPedidoOFalla(pedidoId)
        val siguiente = checkNotNull(actual.estado.siguiente()) { "El pedido $pedidoId ya no avanza" }
        val avanzado = actual.copy(estado = siguiente)

        if (siguiente != EstadoPedido.DESPACHADO) {
            guardar(avanzado)
            return avanzado
        }

        // Al despachar: inventario, cargo de la compra y pedido se guardan juntos (todo o nada).
        val plantas = actual.detalle.groupBy { it.plantaId }
            .mapValues { (_, lineas) -> lineas.sumOf { it.cantidad } }
        val lote = baseDeDatos.batch()
        insumoRepository.venderPlantas(plantas, actual.id, lote)
        crearCargoDeLaCompra(actual, lote)
        lote.set(coleccion.document(avanzado.id.toString()), aDocumento(avanzado))
        lote.commit().addOnFailureListener { Log.e("PedidoRepository", "No se pudo despachar el pedido", it) }
        mostrar(avanzado)
        return avanzado
    }

    // Solo pedidos pendientes.
    fun cancelarPedido(pedidoId: Int): Pedido {
        val actual = buscarPedidoOFalla(pedidoId)
        check(actual.estado.sePuedeCancelar) { "El pedido $pedidoId ya no se puede cancelar" }

        val cancelado = actual.copy(estado = EstadoPedido.CANCELADO)
        guardar(cancelado)
        return cancelado
    }

    // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez.
    private fun recibirPedidos(resultado: QuerySnapshot) {
        // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez (datos de ejemplo),
        // o el Cliente con sesión todavía no tiene (lista vacía; el Cliente nunca escribe ejemplos).
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        if (resultado.isEmpty && clienteConSesion == null) {
            escribirDatosDeEjemplo()
            return
        }
        listaPedidos.value = resultado.documents.map { desdeDocumento(it) }.ordenados()
    }

    // Cargo de la compra con fecha límite a 7 días.
    private fun crearCargoDeLaCompra(pedido: Pedido, lote: WriteBatch) {
        val cargo = Pago(
            clienteId = pedido.clienteId,
            tipo = TipoPago.COMPRA_PLANTAS,
            montoCentavos = pedido.totalCentavos,
            fechaLimite = LocalDate.now().plus(Period.ofDays(DIAS_PARA_PAGAR_PEDIDO)),
            pedidoId = pedido.id
        )
        pagoRepository.crearCargos(listOf(cargo), lote)
    }

    private fun buscarPedidoOFalla(id: Int): Pedido =
        buscarPedido(id) ?: throw NoSuchElementException("No existe el pedido $id")

    private fun guardar(pedido: Pedido) {
        coleccion.document(pedido.id.toString()).set(aDocumento(pedido))
            .addOnFailureListener { Log.e("PedidoRepository", "No se pudo guardar el pedido", it) }
        mostrar(pedido)
    }

    // Se muestra enseguida; Firestore lo sube cuando hay internet.
    private fun mostrar(pedido: Pedido) {
        listaPedidos.value = (pedidos.value.orEmpty().filter { it.id != pedido.id } + pedido).ordenados()
    }

    private fun aDocumento(pedido: Pedido): Map<String, Any?> = mapOf(
        "id" to pedido.id,
        "clienteId" to pedido.clienteId,
        "fecha" to pedido.fecha.toString(),
        "detalle" to pedido.detalle.map {
            mapOf(
                "plantaId" to it.plantaId,
                "cantidad" to it.cantidad,
                "precioUnitarioCentavos" to it.precioUnitarioCentavos
            )
        },
        "estado" to pedido.estado.name
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Pedido = Pedido(
        id = entero(documento.get("id")),
        clienteId = entero(documento.get("clienteId")),
        fecha = LocalDate.parse(documento.getString("fecha")),
        detalle = listaDeMapas(documento.get("detalle")).map {
            DetallePedido(entero(it["plantaId"]), entero(it["cantidad"]), entero(it["precioUnitarioCentavos"]))
        },
        estado = EstadoPedido.valueOf(documento.getString("estado") ?: EstadoPedido.PENDIENTE.name)
    )

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        // clienteId 1 a 3 = María López, Juan Pérez y Ana Gómez (ClienteRepository).
        // plantaId 1 a 4 = Bugambilia, Lavanda, Crisantemo (agotada) y Helecho (PlantaRepository).
        // El pedido entregado no tiene movimiento en el inventario de ejemplo.
        val hoy = LocalDate.now()
        val ejemplos = listOf(
            Pedido(
                id = 1,
                clienteId = 1,
                fecha = hoy.minusDays(5),
                detalle = listOf(DetallePedido(1, 2, 18000), DetallePedido(2, 3, 9550)),
                estado = EstadoPedido.ENTREGADO
            ),
            Pedido(id = 2, clienteId = 2, fecha = hoy.minusDays(1), detalle = listOf(DetallePedido(4, 2, 12000))),
            Pedido(id = 3, clienteId = 3, fecha = hoy, detalle = listOf(DetallePedido(3, 5, 7500)))
        )
        val lote = baseDeDatos.batch()
        for (pedido in ejemplos) {
            lote.set(coleccion.document(pedido.id.toString()), aDocumento(pedido))
        }
        lote.commit()
    }

    private fun List<Pedido>.ordenados(): List<Pedido> =
        sortedWith(compareByDescending<Pedido> { it.fecha }.thenByDescending { it.id })
}
