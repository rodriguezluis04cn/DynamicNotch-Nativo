package com.dynamicnotch.nativeapp

import android.app.PendingIntent
import android.content.ComponentName
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificacionService : NotificationListenerService() {

    companion object {
        var controlador: MediaController? = null
        var portada: Bitmap? = null
        var fotoLlamada: Bitmap? = null
        var accionContestar: PendingIntent? = null
        var accionColgar: PendingIntent? = null
    }

    private val callback = object : MediaController.Callback() {
        override fun onMetadataChanged(m: MediaMetadata?) { guardarMusica() }
        override fun onPlaybackStateChanged(s: PlaybackState?) { guardarMusica() }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        val msm = getSystemService(MediaSessionManager::class.java)
        val comp = ComponentName(this, NotificacionService::class.java)
        try {
            msm.addOnActiveSessionsChangedListener({ sesiones ->
                conectar(sesiones?.firstOrNull())
            }, comp)
            conectar(msm.getActiveSessions(comp).firstOrNull())
        } catch (e: Exception) {}
    }

    private fun conectar(c: MediaController?) {
        controlador?.unregisterCallback(callback)
        controlador = c
        c?.registerCallback(callback)
        guardarMusica()
    }

    private fun guardarMusica() {
        val prefs = getSharedPreferences("isla", MODE_PRIVATE)
        val c = controlador
        val m = c?.metadata
        if (c == null || m == null) {
            prefs.edit().putBoolean("musica", false).apply(); return
        }
        portada = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: m.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val estado = c.playbackState
        prefs.edit()
            .putBoolean("musica", true)
            .putString("cancion", m.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "")
            .putString("artista", m.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: "")
            .putString("album", m.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: "")
            .putLong("duracion", m.getLong(MediaMetadata.METADATA_KEY_DURATION))
            .putLong("posicion", estado?.position ?: 0)
            .putBoolean("sonando", estado?.state == PlaybackState.STATE_PLAYING)
            .putLong("musicaTiempo", System.currentTimeMillis())
            .apply()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val n = sbn.notification
        val prefs = getSharedPreferences("isla", MODE_PRIVATE)
        val extras = n.extras
        val titulo = extras.getCharSequence("android.title")?.toString() ?: ""
        val texto = extras.getCharSequence("android.text")?.toString() ?: ""

        if (n.category == "call") {
            fotoLlamada = extras.getParcelable("android.largeIcon", Bitmap::class.java)
            accionContestar = null; accionColgar = null
            n.actions?.forEach { a ->
                val t = a.title.toString().lowercase()
                if (t.contains("contestar") || t.contains("answer") || t.contains("aceptar"))
                    accionContestar = a.actionIntent
                if (t.contains("colgar") || t.contains("rechazar") || t.contains("decline") || t.contains("hang"))
                    accionColgar = a.actionIntent
            }
            prefs.edit().putBoolean("llamada", true)
                .putString("llamadaNombre", titulo.ifEmpty { texto })
                .putLong("llamadaInicio", sbn.postTime)
                .putLong("llamadaTiempo", System.currentTimeMillis()).apply()
            return
        }
        if (n.category == "transport" || sbn.isOngoing) return
        if (titulo.isEmpty() && texto.isEmpty()) return

        val limpio = { s: String -> s.replace("|", " ").replace("\n", " ") }
        val item = "${sbn.packageName}|${limpio(titulo)}|${limpio(texto)}"
        val cola = prefs.getString("cola", "") ?: ""
        val lista = if (cola.isEmpty()) mutableListOf() else cola.split("\n").toMutableList()
        if (!lista.contains(item)) lista.add(item)
        prefs.edit().putString("cola", lista.joinToString("\n"))
            .putLong("notiTiempo", System.currentTimeMillis()).apply()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.notification.category == "call") {
            getSharedPreferences("isla", MODE_PRIVATE).edit()
                .putBoolean("llamada", false)
                .putLong("llamadaTiempo", System.currentTimeMillis()).apply()
        }
    }
}
