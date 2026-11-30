package com.example.triplejardines7.modelo.comun

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

// Firestore entrega los números en 64 bits
fun entero(valor: Any?): Int = (valor as? Number)?.toInt() ?: 0

fun listaDeMapas(valor: Any?): List<Map<*, *>> = (valor as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()

// Escuchas abiertas de los repositorios.
val escuchasAbiertas = mutableListOf<ListenerRegistration>()

var clienteConSesion: Int? = null

// Lo que escucha un repositorio
fun consultaDelCliente(coleccion: CollectionReference, campoCliente: String): Query =
    clienteConSesion?.let { coleccion.whereEqualTo(campoCliente, it) } ?: coleccion
