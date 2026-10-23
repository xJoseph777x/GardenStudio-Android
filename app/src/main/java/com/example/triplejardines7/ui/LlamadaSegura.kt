package com.example.triplejardines7.ui

import kotlin.coroutines.cancellation.CancellationException

// Los ViewModels llaman a los repositorios a través de esta función: si el repositorio
// lanza una excepción, llega como Result.failure y el estado pasa a Error en vez de quedarse en Loading.
// CancellationException se vuelve a lanzar porque es la cancelación normal de la corrutina.
suspend fun <T> llamadaSegura(llamada: suspend () -> Result<T>): Result<T> =
    try {
        llamada()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
