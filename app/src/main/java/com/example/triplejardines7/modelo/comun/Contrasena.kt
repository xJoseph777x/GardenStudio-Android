package com.example.triplejardines7.modelo.comun

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Locale

// Contraseñas con hash y sal (regla de datos): SHA-256 de la sal + la contraseña. Sin Android:
// MessageDigest y SecureRandom son de Java.
object Contrasena {
    const val LONGITUD_MINIMA = 6
    private const val BYTES_SAL = 16

    private val aleatorio = SecureRandom()

    // Sal nueva para cada usuario, en Base64.
    fun nuevaSal(): String {
        val bytes = ByteArray(BYTES_SAL)
        aleatorio.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hash(contrasena: String, sal: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((sal + contrasena).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(Locale.ROOT, it) }
    }

    // Comparación en tiempo constante (MessageDigest.isEqual).
    fun coincide(contrasena: String, sal: String, hashGuardado: String): Boolean =
        MessageDigest.isEqual(
            hash(contrasena, sal).toByteArray(Charsets.UTF_8),
            hashGuardado.toByteArray(Charsets.UTF_8)
        )
}
