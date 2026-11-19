package com.example.triplejardines7.modelo.contrato

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.triplejardines7.modelo.cliente.ClienteRepository
import com.example.triplejardines7.modelo.comun.entero
import com.example.triplejardines7.modelo.jardin.JardinRepository
import com.example.triplejardines7.modelo.pago.PagoRepository
import com.example.triplejardines7.modelo.registro.TipoServicio
import com.example.triplejardines7.modelo.visita.VisitaRepository
import com.example.triplejardines7.modelo.comun.clienteConSesion
import com.example.triplejardines7.modelo.comun.consultaDelCliente
import com.example.triplejardines7.modelo.comun.escuchasAbiertas
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// DATOS-EJEMPLO: borrar antes de publicar
// Contratos de ejemplo, con fechas relativas a hoy: vigente, por vencer y vencido. Los usa también
// PagoRepository para crear sus mensualidades de ejemplo (una sola fuente).
// clienteId 1 = María López y 2 = Juan Pérez; jardinId 1 = Jardín Central, 2 = Jardín Norte y 3 = Jardín Sur.
internal fun contratosDeEjemplo(hoy: LocalDate): List<Contrato> {
    val inicioVigente = hoy.minusMonths(5).withDayOfMonth(1)
    val finPorVencer = hoy.plusDays(20)
    val finVencido = hoy.minusMonths(2)
    return listOf(
        Contrato(
            id = 1, clienteId = 1, jardinId = 1,
            tipoServicio = TipoServicio.MANTENIMIENTO_GENERAL, visitasPorMes = 4,
            fechaInicio = inicioVigente, fechaFin = inicioVigente.plusYears(1).minusDays(1),
            mensualidadCentavos = 150000
        ),
        Contrato(
            id = 2, clienteId = 2, jardinId = 3,
            tipoServicio = TipoServicio.RIEGO, visitasPorMes = 2,
            fechaInicio = finPorVencer.plusDays(1).minusYears(1), fechaFin = finPorVencer,
            mensualidadCentavos = 80000
        ),
        Contrato(
            id = 3, clienteId = 1, jardinId = 2,
            tipoServicio = TipoServicio.PODA, visitasPorMes = 1,
            fechaInicio = finVencido.minusYears(1).plusDays(1), fechaFin = finVencido,
            mensualidadCentavos = 60000
        )
    )
}

// Los contratos se guardan en la colección "contratos" de Firestore; cada documento se llama como su id.
// Al crear un contrato genera sus mensualidades en el repositorio de pagos y sus visitas en la Agenda.
class ContratoRepository(
    private val clienteRepository: ClienteRepository,
    private val jardinRepository: JardinRepository,
    private val pagoRepository: PagoRepository,
    private val visitaRepository: VisitaRepository
) {

    private val baseDeDatos = FirebaseFirestore.getInstance()
    private val coleccion = baseDeDatos.collection("contratos")

    // Del más reciente al más antiguo.
    private val listaContratos = MutableLiveData<List<Contrato>>()
    val contratos: LiveData<List<Contrato>> get() = listaContratos

    private val falloAlCargar = MutableLiveData(false)
    val errorAlCargar: LiveData<Boolean> get() = falloAlCargar

    init {
        escuchasAbiertas += consultaDelCliente(coleccion, "clienteId").addSnapshotListener(MetadataChanges.INCLUDE) { resultado, error ->
            if (resultado == null) {
                Log.e("ContratoRepository", "No se pudieron leer los contratos", error)
                falloAlCargar.value = true
            } else {
                recibirContratos(resultado)
            }
        }
    }

    // Devuelve el contrato con su id y guarda sus mensualidades y sus visitas (con ese jardinero y esa
    // hora, tarea 96) en el mismo lote. Lanza IllegalArgumentException si los datos no son válidos, si el
    // cliente no existe o si el jardín no es de ese cliente; DemasiadasVisitasException si no caben en el
    // lote; HorarioOcupadoException si el jardinero ya tiene visita a esa hora en alguna de las fechas.
    fun agregarContrato(contrato: Contrato, jardineroId: Int, hora: LocalTime): Contrato {
        require(contrato.fechaFin.isAfter(contrato.fechaInicio)) { "La vigencia no es válida" }
        require(contrato.mensualidadCentavos > 0) { "La mensualidad debe ser mayor que 0" }
        require(contrato.visitasPorMes in 1..31) { "Las visitas al mes deben ser de 1 a 31" }
        require(clienteRepository.buscarCliente(contrato.clienteId) != null) {
            "No existe el cliente ${contrato.clienteId}"
        }
        val jardin = jardinRepository.buscarJardin(contrato.jardinId)
        requireNotNull(jardin) { "No existe el jardín ${contrato.jardinId}" }
        require(jardin.clienteId == contrato.clienteId) { "El jardín no es de ese cliente" }

        // Id nuevo: el mayor que ya existe + 1.
        val nuevo = contrato.copy(id = (contratos.value.orEmpty().maxOfOrNull { it.id } ?: 0) + 1)
        val mensualidades = nuevo.mensualidades()
        val visitas = nuevo.visitas(jardineroId, hora, LocalDateTime.now())
        if (1 + mensualidades.size + visitas.size > MAXIMO_ESCRITURAS_LOTE) throw DemasiadasVisitasException()

        // Primero las visitas: si el horario está ocupado no se anota nada.
        val lote = baseDeDatos.batch()
        visitaRepository.programarVisitas(visitas, lote)
        pagoRepository.crearCargos(mensualidades, lote)
        lote.set(coleccion.document(nuevo.id.toString()), aDocumento(nuevo))
        lote.commit().addOnFailureListener { Log.e("ContratoRepository", "No se pudo guardar el contrato", it) }
        // Se muestra enseguida; Firestore lo sube cuando hay internet.
        listaContratos.value = (contratos.value.orEmpty() + nuevo).ordenados()
        return nuevo
    }

    // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez.
    private fun recibirContratos(resultado: QuerySnapshot) {
        // Vacía en la caché: se espera al servidor. Vacía en el servidor: primera vez (datos de ejemplo),
        // o el Cliente con sesión todavía no tiene (lista vacía; el Cliente nunca escribe ejemplos).
        if (resultado.isEmpty && resultado.metadata.isFromCache) return
        if (resultado.isEmpty && clienteConSesion == null) {
            escribirDatosDeEjemplo()
            return
        }
        listaContratos.value = resultado.documents.map { desdeDocumento(it) }.ordenados()
    }

    private fun aDocumento(contrato: Contrato): Map<String, Any?> = mapOf(
        "id" to contrato.id,
        "clienteId" to contrato.clienteId,
        "jardinId" to contrato.jardinId,
        "tipoServicio" to contrato.tipoServicio.name,
        "visitasPorMes" to contrato.visitasPorMes,
        "fechaInicio" to contrato.fechaInicio.toString(),
        "fechaFin" to contrato.fechaFin.toString(),
        "mensualidadCentavos" to contrato.mensualidadCentavos
    )

    private fun desdeDocumento(documento: DocumentSnapshot): Contrato = Contrato(
        id = entero(documento.get("id")),
        clienteId = entero(documento.get("clienteId")),
        jardinId = entero(documento.get("jardinId")),
        tipoServicio = TipoServicio.valueOf(documento.getString("tipoServicio") ?: TipoServicio.PODA.name),
        visitasPorMes = entero(documento.get("visitasPorMes")),
        fechaInicio = LocalDate.parse(documento.getString("fechaInicio")),
        fechaFin = LocalDate.parse(documento.getString("fechaFin")),
        mensualidadCentavos = entero(documento.get("mensualidadCentavos"))
    )

    private fun escribirDatosDeEjemplo() {
        // DATOS-EJEMPLO: borrar antes de publicar
        val lote = baseDeDatos.batch()
        for (contrato in contratosDeEjemplo(LocalDate.now())) {
            lote.set(coleccion.document(contrato.id.toString()), aDocumento(contrato))
        }
        lote.commit()
    }

    private fun List<Contrato>.ordenados(): List<Contrato> =
        sortedWith(compareByDescending<Contrato> { it.fechaInicio }.thenByDescending { it.id })
}
