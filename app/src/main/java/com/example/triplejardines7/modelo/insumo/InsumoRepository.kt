package com.example.triplejardines7.modelo.insumo

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.pedido.PlantaInsuficienteException
import com.example.triplejardines7.modelo.planta.PlantaRepository
import com.example.triplejardines7.modelo.registro.ExistenciaInsuficienteException
import com.example.triplejardines7.modelo.registro.InsumoUtilizado
import com.example.triplejardines7.modelo.registro.unidos
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.WriteBatch
import java.time.LocalDateTime

// Los insumos y sus movimientos se guardan en las colecciones "insumos" y "movimientos" de Firestore.
// usuarioActual da el id del usuario con sesión, que queda en cada movimiento.
class InsumoRepository(
    private val plantaRepository: PlantaRepository,
    private val usuarioActual: () -> Int?
) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccionInsumos = baseDeDatos.collection("insumos")
    private val coleccionMovimientos = baseDeDatos.collection("movimientos")

    private val listaInsumos = MutableLiveData<List<Insumo>>()
    val insumos: LiveData<List<Insumo>> get() = listaInsumos

    // Del más reciente al más antiguo.
    private val listaMovimientos = MutableLiveData<List<MovimientoInsumo>>()
    val movimientos: LiveData<List<MovimientoInsumo>> get() = listaMovimientos

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    // Existencia de cada planta del catálogo (id de la planta a existencia).
    val existenciaPorPlanta: LiveData<Map<Int, Int>> = insumos.map { lista ->
        lista.mapNotNull { insumo -> insumo.plantaId?.let { it to insumo.existencia } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, existencias) -> existencias.sum() }
    }

    init {
        escuchasAbiertas += coleccionInsumos.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) avisarFallo(error) else recibirInsumos(resultado)
        }
        escuchasAbiertas += coleccionMovimientos.addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) avisarFallo(error) else recibirMovimientos(resultado)
        }
    }

    fun buscarInsumo(id: Int): Insumo? = insumos.value.orEmpty().find { it.id == id }

    // Suma de la existencia de los insumos ligados a la planta.
    fun existenciaDePlanta(plantaId: Int): Int =
        insumos.value.orEmpty().filter { it.plantaId == plantaId }.sumOf { it.existencia }

    // La existencia inicial queda como entrada.
    fun agregarInsumo(insumo: Insumo): Insumo {
        require(insumo.nombre.isNotBlank() && insumo.existencia >= 0 && insumo.minimo >= 0) {
            "Datos del insumo no válidos"
        }
        require((insumo.tipo == TipoInsumo.PLANTA) == (insumo.plantaId != null)) {
            "Solo los insumos de tipo planta se ligan a una planta"
        }
        require(insumo.plantaId == null || plantaRepository.buscarPlanta(insumo.plantaId) != null) {
            "No existe la planta ${insumo.plantaId}"
        }

        val nuevo = insumo.copy(id = (insumos.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1)
        val entrada = if (nuevo.existencia > 0) {
            listOf(movimiento(siguienteMovimientoId(), nuevo.id, TipoMovimiento.ENTRADA, nuevo.existencia))
        } else {
            emptyList()
        }
        guardar(listOf(nuevo), entrada)
        return nuevo
    }

    // Compra: suma la cantidad.
    fun registrarEntrada(insumoId: Int, cantidad: Int): Insumo {
        require(cantidad > 0) { "La entrada debe ser mayor que 0" }
        val actual = buscarInsumoOFalla(insumoId)
        return cambiarExistencia(actual, TipoMovimiento.ENTRADA, actual.existencia + cantidad)
    }

    // Merma o corrección: la existencia pasa a la contada y el movimiento guarda la diferencia.
    fun registrarAjuste(insumoId: Int, existenciaContada: Int): Insumo {
        require(existenciaContada >= 0) { "La existencia no puede ser negativa" }
        val actual = buscarInsumoOFalla(insumoId)
        return cambiarExistencia(actual, TipoMovimiento.AJUSTE, existenciaContada)
    }

    // Insumos usados en una visita: todo o nada. Lanza ExistenciaInsuficienteException si alguno no alcanza.
    // Se anota en el lote del registro de la visita, que lo guarda junto con la visita.
    fun gastarInsumos(consumos: List<InsumoUtilizado>, visitaId: Int, lote: WriteBatch) {
        val unidos = consumos.unidos()
        for (consumo in unidos) {
            val insumo = buscarInsumoOFalla(consumo.insumoId)
            if (insumo.existencia < consumo.cantidad) throw ExistenciaInsuficienteException(insumo.id)
        }

        val primerId = siguienteMovimientoId()
        val cambiados = unidos.map { consumo ->
            val insumo = buscarInsumoOFalla(consumo.insumoId)
            insumo.copy(existencia = insumo.existencia - consumo.cantidad)
        }
        val consumosGuardados = unidos.mapIndexed { i, consumo ->
            movimiento(primerId + i, consumo.insumoId, TipoMovimiento.CONSUMO, -consumo.cantidad, visitaId = visitaId)
        }
        anotar(lote, cambiados, consumosGuardados)
    }

    // Plantas de un pedido despachado (planta → cantidad): se descuentan de los insumos ligados a cada
    // planta, en orden, hasta cubrir la cantidad. Todo o nada; lanza PlantaInsuficienteException.
    // Se anota en el lote del pedido, que lo guarda junto con el pedido y su cargo.
    fun venderPlantas(plantas: Map<Int, Int>, pedidoId: Int, lote: WriteBatch) {
        val descuentos = mutableMapOf<Int, Int>()
        for ((plantaId, cantidad) in plantas) {
            if (cantidad <= 0) continue
            var faltan = cantidad
            insumos.value.orEmpty()
                .filter { it.plantaId == plantaId }
                .sortedBy { it.id }
                .forEach { insumo ->
                    val toma = minOf(insumo.existencia, faltan)
                    if (toma > 0) {
                        descuentos[insumo.id] = toma
                        faltan -= toma
                    }
                }
            if (faltan > 0) throw PlantaInsuficienteException(plantaId)
        }

        val primerId = siguienteMovimientoId()
        val cambiados = descuentos.map { (insumoId, cantidad) ->
            val insumo = buscarInsumoOFalla(insumoId)
            insumo.copy(existencia = insumo.existencia - cantidad)
        }
        val ventas = descuentos.toList().mapIndexed { i, (insumoId, cantidad) ->
            movimiento(primerId + i, insumoId, TipoMovimiento.VENTA, -cantidad, pedidoId = pedidoId)
        }
        anotar(lote, cambiados, ventas)
    }

    private fun avisarFallo(error: Exception?) {
        Log.e("InsumoRepository", "No se pudo leer el inventario", error)
        falloAlCargar.value = true
    }

    private fun recibirInsumos(resultado: QuerySnapshot) {
        if (resultado.isEmpty) {
            // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez.
            if (!resultado.metadata.isFromCache) escribirDatosDeEjemplo()
            return
        }
        listaInsumos.value = resultado.documents.map { insumoDesdeDocumento(it) }.ordenados()
    }

    // Los movimientos no tienen datos de ejemplo propios: los escribe escribirDatosDeEjemplo con los insumos.
    private fun recibirMovimientos(resultado: QuerySnapshot) {
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        listaMovimientos.value = resultado.documents.map { movimientoDesdeDocumento(it) }.masRecientesPrimero()
    }

    private fun buscarInsumoOFalla(id: Int): Insumo =
        buscarInsumo(id) ?: throw NoSuchElementException("No existe el insumo $id")

    private fun cambiarExistencia(actual: Insumo, tipo: TipoMovimiento, nuevaExistencia: Int): Insumo {
        val diferencia = nuevaExistencia - actual.existencia
        require(diferencia != 0) { "El movimiento no cambia la existencia" }

        val actualizado = actual.copy(existencia = nuevaExistencia)
        guardar(listOf(actualizado), listOf(movimiento(siguienteMovimientoId(), actual.id, tipo, diferencia)))
        return actualizado
    }

    // Guarda juntos (todo o nada) los insumos que cambiaron y sus movimientos.
    private fun guardar(cambiados: List<Insumo>, nuevos: List<MovimientoInsumo>) {
        val lote = baseDeDatos.batch()
        anotar(lote, cambiados, nuevos)
        lote.commit().addOnFailureListener { Log.e("InsumoRepository", "No se pudo guardar el inventario", it) }
    }

    // Anota en el lote los insumos que cambiaron y sus movimientos, y los muestra enseguida.
    private fun anotar(lote: WriteBatch, cambiados: List<Insumo>, nuevos: List<MovimientoInsumo>) {
        for (insumo in cambiados) {
            lote.set(coleccionInsumos.document(insumo.id.toString()), insumoADocumento(insumo))
        }
        for (movimiento in nuevos) {
            lote.set(coleccionMovimientos.document(movimiento.id.toString()), movimientoADocumento(movimiento))
        }

        val idsCambiados = cambiados.map { it.id }
        listaInsumos.value = (insumos.value.orEmpty().filter { it.id !in idsCambiados } + cambiados).ordenados()
        listaMovimientos.value = (movimientos.value.orEmpty() + nuevos).masRecientesPrimero()
    }

    // Id nuevo: el mayor que ya existe + 1.
    private fun siguienteMovimientoId(): Int = (movimientos.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1

    private fun movimiento(
        id: Int,
        insumoId: Int,
        tipo: TipoMovimiento,
        cantidad: Int,
        visitaId: Int? = null,
        pedidoId: Int? = null
    ) = MovimientoInsumo(
        id = id,
        insumoId = insumoId,
        tipo = tipo,
        cantidad = cantidad,
        fechaHora = LocalDateTime.now(),
        usuarioId = usuarioActual(),
        visitaId = visitaId,
        pedidoId = pedidoId
    )

    private fun insumoADocumento(insumo: Insumo): Map<String, Any?> = mapOf(
        "id" to insumo.id,
        "nombre" to insumo.nombre,
        "tipo" to insumo.tipo.name,
        "unidad" to insumo.unidad.name,
        "existencia" to insumo.existencia,
        "minimo" to insumo.minimo,
        "plantaId" to insumo.plantaId
    )

    private fun insumoDesdeDocumento(documento: DocumentSnapshot): Insumo = Insumo(
        id = entero(documento.get("id")),
        nombre = documento.getString("nombre").orEmpty(),
        tipo = TipoInsumo.valueOf(documento.getString("tipo") ?: TipoInsumo.OTRO.name),
        unidad = UnidadInsumo.valueOf(documento.getString("unidad") ?: UnidadInsumo.PIEZA.name),
        existencia = entero(documento.get("existencia")),
        minimo = entero(documento.get("minimo")),
        plantaId = documento.get("plantaId")?.let { entero(it) }
    )

    private fun movimientoADocumento(movimiento: MovimientoInsumo): Map<String, Any?> = mapOf(
        "id" to movimiento.id,
        "insumoId" to movimiento.insumoId,
        "tipo" to movimiento.tipo.name,
        "cantidad" to movimiento.cantidad,
        "fechaHora" to movimiento.fechaHora.toString(),
        "usuarioId" to movimiento.usuarioId,
        "visitaId" to movimiento.visitaId,
        "pedidoId" to movimiento.pedidoId
    )

    private fun movimientoDesdeDocumento(documento: DocumentSnapshot): MovimientoInsumo = MovimientoInsumo(
        id = entero(documento.get("id")),
        insumoId = entero(documento.get("insumoId")),
        tipo = TipoMovimiento.valueOf(documento.getString("tipo") ?: TipoMovimiento.AJUSTE.name),
        cantidad = entero(documento.get("cantidad")),
        fechaHora = LocalDateTime.parse(documento.getString("fechaHora")),
        usuarioId = documento.get("usuarioId")?.let { entero(it) },
        visitaId = documento.get("visitaId")?.let { entero(it) },
        pedidoId = documento.get("pedidoId")?.let { entero(it) }
    )

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        // plantaId 1 a 4 = Bugambilia, Lavanda, Crisantemo y Helecho (datos de ejemplo de PlantaRepository).
        val hoy = LocalDateTime.now().withSecond(0).withNano(0)
        val ejemplos = listOf(
            Insumo(1, "Bugambilia", TipoInsumo.PLANTA, UnidadInsumo.PIEZA, existencia = 12, minimo = 5, plantaId = 1),
            Insumo(2, "Lavanda", TipoInsumo.PLANTA, UnidadInsumo.PIEZA, existencia = 3, minimo = 5, plantaId = 2),
            Insumo(3, "Crisantemo", TipoInsumo.PLANTA, UnidadInsumo.PIEZA, existencia = 0, minimo = 4, plantaId = 3),
            Insumo(4, "Helecho", TipoInsumo.PLANTA, UnidadInsumo.PIEZA, existencia = 8, minimo = 3, plantaId = 4),
            Insumo(5, "Maceta de barro 30 cm", TipoInsumo.MACETA, UnidadInsumo.PIEZA, existencia = 20, minimo = 10),
            Insumo(6, "Tierra preparada", TipoInsumo.TIERRA, UnidadInsumo.BULTO, existencia = 6, minimo = 10),
            Insumo(7, "Fertilizante triple 17", TipoInsumo.FERTILIZANTE, UnidadInsumo.KG, existencia = 15, minimo = 5),
            Insumo(8, "Tijeras de podar", TipoInsumo.HERRAMIENTA, UnidadInsumo.PIEZA, existencia = 4, minimo = 2)
        )
        // La entrada inicial de cada insumo y, en tres de ellos, un ajuste (merma) un día después.
        val movimientosEjemplo = listOf(
            MovimientoInsumo(1, 1, TipoMovimiento.ENTRADA, 12, hoy.minusDays(12)),
            MovimientoInsumo(2, 2, TipoMovimiento.ENTRADA, 5, hoy.minusDays(10)),
            MovimientoInsumo(3, 2, TipoMovimiento.AJUSTE, -2, hoy.minusDays(9)),
            MovimientoInsumo(4, 3, TipoMovimiento.ENTRADA, 4, hoy.minusDays(9)),
            MovimientoInsumo(5, 3, TipoMovimiento.AJUSTE, -4, hoy.minusDays(8)),
            MovimientoInsumo(6, 4, TipoMovimiento.ENTRADA, 8, hoy.minusDays(8)),
            MovimientoInsumo(7, 5, TipoMovimiento.ENTRADA, 20, hoy.minusDays(7)),
            MovimientoInsumo(8, 6, TipoMovimiento.ENTRADA, 8, hoy.minusDays(6)),
            MovimientoInsumo(9, 6, TipoMovimiento.AJUSTE, -2, hoy.minusDays(5)),
            MovimientoInsumo(10, 7, TipoMovimiento.ENTRADA, 15, hoy.minusDays(5)),
            MovimientoInsumo(11, 8, TipoMovimiento.ENTRADA, 4, hoy.minusDays(4))
        )
        guardar(ejemplos, movimientosEjemplo)
    }

    private fun List<Insumo>.ordenados(): List<Insumo> = sortedBy { it.nombre.lowercase() }

    private fun List<MovimientoInsumo>.masRecientesPrimero(): List<MovimientoInsumo> =
        sortedWith(compareByDescending<MovimientoInsumo> { it.fechaHora }.thenByDescending { it.id })
}
