package com.dynamicnotch.nativeapp

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificacionService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val titulo = extras.getCharSequence("android.title")?.toString() ?: ""
        val texto = extras.getCharSequence("android.text")?.toString() ?: ""

        getSharedPreferences("isla", MODE_PRIVATE).edit()
            .putString("notiApp", sbn.packageName)
            .putString("notiTitulo", titulo)
            .putString("notiTexto", texto)
            .apply()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
    }
}
