package com.example.triplejardines7.vista.aviso

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.triplejardines7.R
import com.example.triplejardines7.modelo.aviso.AvisosDelUsuario
import com.example.triplejardines7.modelo.aviso.TipoAviso

// Avisos con notificaciones de Android (tarea 98).
private const val CANAL_AVISOS = "avisos"
private const val ARCHIVO_AVISOS = "avisos"
private const val MAXIMO_AVISOS_SUELTOS = 3
private const val ID_RESUMEN = 1

fun crearCanalDeAvisos(context: Context) {
    val canal = NotificationChannel(
        CANAL_AVISOS,
        context.getString(R.string.avisos_canal),
        NotificationManager.IMPORTANCE_DEFAULT
    )
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
}

// Avisa solo lo que no se le había avisado a este usuario en este teléfono. Las claves ya avisadas se
// guardan en el teléfono. La primera vez, lo que ya existía se guarda sin avisar.
fun mostrarAvisosNuevos(context: Context, delUsuario: AvisosDelUsuario) {
    val guardadas = context.getSharedPreferences(ARCHIVO_AVISOS, Context.MODE_PRIVATE)
    val llave = "usuario-${delUsuario.usuarioId}"
    val claves = delUsuario.avisos.map { it.clave }.toSet()
    val yaAvisadas = guardadas.getStringSet(llave, null)?.toSet()
    if (yaAvisadas == null) {
        guardadas.edit { putStringSet(llave, claves) }
        return
    }

    val nuevos = delUsuario.avisos.filter { it.clave !in yaAvisadas }
    if (nuevos.isEmpty()) return
    // Se suman: si un dato se va y vuelve (por ejemplo, desde la caché) no se avisa otra vez.
    guardadas.edit { putStringSet(llave, yaAvisadas + claves) }
    if (nuevos.size > MAXIMO_AVISOS_SUELTOS) {
        notificar(context, ID_RESUMEN, context.getString(R.string.avisos_resumen_titulo, nuevos.size),
            context.getString(R.string.avisos_resumen_texto))
    } else {
        for (aviso in nuevos) {
            notificar(context, aviso.clave.hashCode(), context.getString(aviso.tipo.tituloRes(), aviso.nombre),
                context.getString(aviso.tipo.textoRes(), aviso.detalle))
        }
    }
}

// Sin permiso (Android 13 o más nuevo) no se avisa: la app funciona igual.
private fun notificar(context: Context, id: Int, titulo: String, texto: String) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) return

    // Al tocarla se abre la app donde estaba, como el icono.
    val abrirApp = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
    val alTocar = PendingIntent.getActivity(context, 0, abrirApp, PendingIntent.FLAG_IMMUTABLE)
    val notificacion = NotificationCompat.Builder(context, CANAL_AVISOS)
        .setSmallIcon(R.drawable.ic_aviso)
        .setContentTitle(titulo)
        .setContentText(texto)
        .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
        .setContentIntent(alTocar)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(id, notificacion)
}

@StringRes
private fun TipoAviso.tituloRes(): Int = when (this) {
    TipoAviso.VISITA_NUEVA -> R.string.aviso_visita_titulo
    TipoAviso.CARGO_NUEVO -> R.string.aviso_cargo_titulo
    TipoAviso.POR_CALIFICAR -> R.string.aviso_calificar_titulo
    TipoAviso.MENSAJE_NUEVO -> R.string.aviso_mensaje_titulo
}

@StringRes
private fun TipoAviso.textoRes(): Int = when (this) {
    TipoAviso.VISITA_NUEVA -> R.string.aviso_visita_texto
    TipoAviso.CARGO_NUEVO -> R.string.aviso_cargo_texto
    TipoAviso.POR_CALIFICAR -> R.string.aviso_calificar_texto
    TipoAviso.MENSAJE_NUEVO -> R.string.aviso_mensaje_texto
}
