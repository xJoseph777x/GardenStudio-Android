package com.example.triplejardines7.vista

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.widget.ImageView
import androidx.core.net.toUri
import com.example.triplejardines7.R
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Fotos guardadas como URI del teléfono (regla de datos). Sin librerías de imágenes:
// ImageDecoder (Android 9+) decodifica la foto reducida al tamaño de la vista, fuera del hilo principal.
suspend fun cargarFoto(context: Context, uri: String, tamanoPx: Int): Bitmap? =
    withContext(Dispatchers.IO) {
        try {
            val origen = ImageDecoder.createSource(context.contentResolver, uri.toUri())
            ImageDecoder.decodeBitmap(origen) { decoder, info, _ ->
                val lado = maxOf(info.size.width, info.size.height)
                if (tamanoPx in 1 until lado) {
                    val escala = tamanoPx.toFloat() / lado
                    decoder.setTargetSize(
                        (info.size.width * escala).toInt().coerceAtLeast(1),
                        (info.size.height * escala).toInt().coerceAtLeast(1)
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

// Muestra la foto en la vista; sin foto, o si no se puede leer, muestra el logo (imagen provisional).
// La etiqueta evita poner la foto en una fila que el RecyclerView ya reutilizó para otra planta.
fun ImageView.mostrarFoto(uri: String?, scope: CoroutineScope) {
    tag = uri
    setImageResource(R.drawable.logo)
    if (uri == null) return
    val tamanoPx = maxOf(width, height, resources.displayMetrics.widthPixels / 2)
    scope.launch {
        val foto = cargarFoto(context, uri, tamanoPx)
        if (tag == uri && foto != null) setImageBitmap(foto)
    }
}
