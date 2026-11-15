package com.example.triplejardines7.modelo.comun

import com.google.firebase.firestore.ListenerRegistration

// Firestore entrega los números en 64 bits; aquí se pasan a Int, el único tipo entero de la app.
fun entero(valor: Any?): Int = (valor as? Number)?.toInt() ?: 0

// Las listas guardadas dentro de un documento (correos, teléfonos...) llegan como listas de mapas.
fun listaDeMapas(valor: Any?): List<Map<*, *>> = (valor as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()

// Escuchas abiertas de los repositorios. Se quitan al cerrar sesión: sin sesión, Firestore las negaría.
val escuchasAbiertas = mutableListOf<ListenerRegistration>()
