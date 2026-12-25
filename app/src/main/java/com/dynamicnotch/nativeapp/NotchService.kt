package com.dynamicnotch.nativeapp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class NotchService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var vista: TextView
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var prefs: SharedPreferences
    private var expandida = false

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        actualizar()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences("isla", MODE_PRIVATE)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val canal = NotificationChannel("isla", "Isla", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        val noti = Notification.Builder(this, "isla")
            .setContentTitle("DynamicNotch")
            .setContentText("Isla activa")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        startForeground(1, noti)

        vista = TextView(this)
        vista.setTextColor(Color.WHITE)
        vista.textSize = 13f
        vista.gravity = Gravity.CENTER
        vista.setPadding(dp(14), dp(4), dp(14), dp(4))
        vista.setOnClickListener {
            expandida = !expandida
            actualizar()
        }

        params = WindowManager.LayoutParams(
            dp(prefs.getInt("ancho", 130)),
            dp(prefs.getInt("alto", 32)),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        params.x = dp(prefs.getInt("x", 0))
        params.y = dp(prefs.getInt("y", 6))

        wm.addView(vista, params)
        prefs.registerOnSharedPreferenceChangeListener(listener)
        actualizar()
    }

    private fun actualizar() {
        if (!::vista.isInitialized) return
        val fondo = GradientDrawable()
        fondo.setColor(prefs.getInt("color", Color.BLACK))
        fondo.cornerRadius = dp(prefs.getInt("radio", 16)).toFloat()
        vista.background = fondo

        if (expandida) {
            val titulo = prefs.getString("notiTitulo", "") ?: ""
            val texto = prefs.getString("notiTexto", "") ?: ""
            vista.text = if (titulo.isEmpty()) "Sin notificaciones" else "$titulo\n$texto"
            params.width = dp(320)
            params.height = dp(80)
        } else {
            vista.text = prefs.getString("texto", "") ?: ""
            params.width = dp(prefs.getInt("ancho", 130))
            params.height = dp(prefs.getInt("alto", 32))
        }
        params.x = dp(prefs.getInt("x", 0))
        params.y = dp(prefs.getInt("y", 6))
        try { wm.updateViewLayout(vista, params) } catch (e: Exception) {}
    }

    override fun onDestroy() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
        try { wm.removeView(vista) } catch (e: Exception) {}
        super.onDestroy()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
