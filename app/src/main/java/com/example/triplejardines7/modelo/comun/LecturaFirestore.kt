package com.example.triplejardines7.modelo.comun

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

// Firestore entrega los números en 64 bits; aquí se pasan a Int, el único tipo entero de la app.
fun entero(valor: Any?): Int = (valor as? Number)?.toInt() ?: 0

// Las listas guardadas dentro de un documento (correos, teléfonos...) llegan como listas de mapas.
fun listaDeMapas(valor: Any?): List<Map<*, *>> = (valor as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()

// Escuchas abiertas de los repositorios. Se quitan al cerrar sesión: sin sesión, Firestore las negaría.
val escuchasAbiertas = mutableListOf<ListenerRegistration>()

// Cliente con sesión (tarea 94): sus repositorios solo piden sus documentos, porque las reglas
// niegan cualquier consulta que pueda traer datos de otros clientes. null si entra el personal.
// Lo pone AuthRepository al entrar; los repositorios se crean después.
var clienteConSesion: Int? = null

// Lo que escucha un repositorio: la colección completa para el personal, solo lo suyo para el Cliente.
fun consultaDelCliente(coleccion: CollectionReference, campoCliente: String): Query =
    clienteConSesion?.let { coleccion.whereEqualTo(campoCliente, it) } ?: coleccion
