package com.example.triplejardines7.vista

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.widget.ImageView
import com.example.triplejardines7.R
import java.io.ByteArrayOutputStream
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Las fotos se guardan en Firestore como JPEG reducido (tarea 95), para que se vean en todos los teléfonos.
private const val LADO_FOTO_PX = 800
private const val CALIDAD_JPEG = 80

// Lee la foto elegida en la galería, la reduce a 800 px por el lado más largo y la pasa a JPEG.
// Sin librerías de imágenes: ImageDecoder (Android 9+), fuera del hilo principal. null si no se puede leer.
suspend fun comprimirFoto(context: Context, uri: Uri): ByteArray? =
    withContext(Dispatchers.IO) {
        try {
            val origen = ImageDecoder.createSource(context.contentResolver, uri)
            val foto = ImageDecoder.decodeBitmap(origen) { decoder, info, _ ->
                // En memoria normal (no de la GPU) para poder pasarla a JPEG.
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val lado = maxOf(info.size.width, info.size.height)
                if (lado > LADO_FOTO_PX) {
                    val escala = LADO_FOTO_PX.toFloat() / lado
                    decoder.setTargetSize(
                        (info.size.width * escala).toInt().coerceAtLeast(1),
                        (info.size.height * escala).toInt().coerceAtLeast(1)
                    )
                }
            }
            val salida = ByteArrayOutputStream()
            foto.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida)
            salida.toByteArray()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

// Muestra la foto en la vista; sin foto, mientras llega o si no se puede leer, muestra el logo.
// La etiqueta evita poner la foto en una fila que el RecyclerView ya reutilizó para otra.
fun ImageView.mostrarFoto(foto: ByteArray?, scope: CoroutineScope) {
    tag = foto
    setImageResource(R.drawable.logo)
    if (foto == null) return
    scope.launch {
        val imagen = withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(foto, 0, foto.size) }
        if (tag === foto && imagen != null) setImageBitmap(imagen)
    }
}
