package com.example.triplejardines7.modelo.pago

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.contrato.contratosDeEjemplo
import com.example.triplejardines7.modelo.comun.clienteConSesion
import com.example.triplejardines7.modelo.comun.consultaDelCliente
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.WriteBatch
import java.time.LocalDate

// Los cargos se guardan en la colección "pagos" de Firestore; cada documento se llama como su id.
class PagoRepository(private val clienteRepository: ClienteRepository) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("pagos")

    // Todos los cargos, también los futuros; del más reciente al más antiguo por fecha límite.
    private val listaPagos = MutableLiveData<List<Pago>>()
    val pagos: LiveData<List<Pago>> get() = listaPagos

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += consultaDelCliente(coleccion, "clienteId").addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("PagoRepository", "No se pudieron leer los pagos", error)
                falloAlCargar.value = true
            } else {
                recibirPagos(resultado)
            }
        }
    }

    fun buscarPago(id: Int): Pago? = pagos.value.orEmpty().find { it.id == id }

    // Servicio adicional del formulario de pagos: se guarda solo.
    fun crearCargos(cargos: List<Pago>): List<Pago> {
        val lote = baseDeDatos.batch()
        val nuevos = crearCargos(cargos, lote)
        lote.commit().addOnFailureListener { Log.e("PagoRepository", "No se pudo guardar el cargo", it) }
        return nuevos
    }

    // Cargos nuevos (mensualidades de un contrato o compra de un pedido), anotados en el lote de quien
    // los pide para guardarse juntos. Todo o nada. Devuelve los cargos con su id.
    fun crearCargos(cargos: List<Pago>, lote: WriteBatch): List<Pago> {
        for (cargo in cargos) {
            require(cargo.montoCentavos > 0) { "El monto debe ser mayor que 0" }
            require(clienteRepository.buscarCliente(cargo.clienteId) != null) {
                "No existe el cliente ${cargo.clienteId}"
            }
        }

        // Ids nuevos: desde el mayor que ya existe + 1.
        val primerId = (pagos.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1
        val nuevos = cargos.mapIndexed { i, cargo -> cargo.copy(id = primerId + i) }
        for (cargo in nuevos) {
            lote.set(coleccion.document(cargo.id.toString()), aDocumento(cargo))
        }
        // Se muestran enseguida; Firestore los sube cuando hay internet.
        listaPagos.value = (pagos.value.orEmpty() + nuevos).ordenados()
        return nuevos
    }

    // Liquida un cargo sin pagar. La fecha de pago no puede ser futura.
    fun registrarPago(pagoId: Int, fechaPago: LocalDate): Pago {
        val actual = buscarPago(pagoId) ?: throw NoSuchElementException("No existe el cargo $pagoId")
        check(!actual.pagado) { "El cargo $pagoId ya está pagado" }
        require(!fechaPago.isAfter(LocalDate.now())) { "La fecha de pago no puede ser futura" }

        val pagado = actual.copy(fechaPago = fechaPago)
        coleccion.document(pagado.id.toString()).set(aDocumento(pagado))
            .addOnFailureListener { Log.e("PagoRepository", "No se pudo registrar el pago", it) }
        listaPagos.value = pagos.value.orEmpty().map { if (it.id == pagoId) pagado else it }.ordenados()
        return pagado
    }

    // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez.
    private fun recibirPagos(resultado: QuerySnapshot) {
        // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez (datos de ejemplo),
        // o el Cliente con sesión todavía no tiene (lista vacía; el Cliente nunca escribe ejemplos).
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        if (resultado.isEmpty && clienteConSesion == null) {
            escribirDatosDeEjemplo()
            return
        }
        listaPagos.value = resultado.documents.map { desdeDocumento(it) }.ordenados()
    }

    private fun aDocumento(pago: Pago): Map<String, Any?> = mapOf(
        "id" to pago.id,
        "clienteId" to pago.clienteId,
        "tipo" to pago.tipo.name,
        "montoCentavos" to pago.montoCentavos,
        "fechaLimite" to pago.fechaLimite.toString(),
        "fechaPago" to pago.fechaPago?.toString(),
        "concepto" to pago.concepto,
        "contratoId" to pago.contratoId,
        "pedidoId" to pago.pedidoId
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Pago = Pago(
        id = entero(documento.get("id")),
        clienteId = entero(documento.get("clienteId")),
        tipo = TipoPago.valueOf(documento.getString("tipo") ?: TipoPago.SERVICIO_ADICIONAL.name),
        montoCentavos = entero(documento.get("montoCentavos")),
        fechaLimite = LocalDate.parse(documento.getString("fechaLimite")),
        fechaPago = documento.getString("fechaPago")?.let { LocalDate.parse(it) },
        concepto = documento.getString("concepto"),
        contratoId = documento.get("contratoId")?.let { entero(it) },
        pedidoId = documento.get("pedidoId")?.let { entero(it) }
    )

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        // Mensualidades de los contratos de ejemplo (contratosDeEjemplo): pagadas a tiempo hasta el mes
        // pasado, menos la última del contrato 2 (Juan Pérez), que queda vencida.
        // Además, la compra del pedido 1 (María López, entregado y pagado) y un servicio adicional
        // de Ana Gómez (clienteId 3) vencido hace 2 días.
        val hoy = LocalDate.now()
        val inicioMes = hoy.withDayOfMonth(1)
        val mensualidades = contratosDeEjemplo(hoy).flatMap { contrato ->
            val cargos = contrato.mensualidades()
            val ultimaPasada = cargos.lastOrNull { it.fechaLimite.isBefore(inicioMes) }
            cargos.map { cargo ->
                val queda = contrato.id == 2 && cargo == ultimaPasada
                if (cargo.fechaLimite.isBefore(inicioMes) && !queda) cargo.copy(fechaPago = cargo.fechaLimite) else cargo
            }
        }
        val otros = listOf(
            Pago(
                clienteId = 1, tipo = TipoPago.COMPRA_PLANTAS, montoCentavos = 64650,
                fechaLimite = hoy.minusDays(5).plusDays(7), fechaPago = hoy.minusDays(4), pedidoId = 1
            ),
            Pago(
                clienteId = 3, tipo = TipoPago.SERVICIO_ADICIONAL, montoCentavos = 120000,
                fechaLimite = hoy.minusDays(2), concepto = "Retiro de árbol seco"
            )
        )
        val lote = baseDeDatos.batch()
        val ejemplos = (mensualidades + otros).mapIndexed { i, pago -> pago.copy(id = i + 1) }
        for (pago in ejemplos) {
            lote.set(coleccion.document(pago.id.toString()), aDocumento(pago))
        }
        lote.commit()
    }

    private fun List<Pago>.ordenados(): List<Pago> =
        sortedWith(compareByDescending<Pago> { it.fechaLimite }.thenByDescending { it.id })
}
