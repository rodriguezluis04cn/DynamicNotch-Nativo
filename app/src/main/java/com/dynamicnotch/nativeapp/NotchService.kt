package com.dynamicnotch.nativeapp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class NotchService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var raiz: LinearLayout
    private lateinit var fila: LinearLayout
    private lateinit var capsula: LinearLayout
    private lateinit var icono: ImageView
    private lateinit var textoCapsula: TextView
    private lateinit var circulo: FrameLayout
    private lateinit var ventana: LinearLayout
    private lateinit var iconoVentana: ImageView
    private lateinit var tituloVentana: TextView
    private lateinit var textoVentana: TextView
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var prefs: SharedPreferences
    private var expandida = false

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, clave ->
        if (clave == "notiTiempo") actualizar(true)
        else if (clave != "cola") actualizar(false)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun cola(): MutableList<String> {
        val c = prefs.getString("cola", "") ?: ""
        return if (c.isEmpty()) mutableListOf() else c.split("\n").toMutableList()
    }

    private fun click() {
        val lista = cola()
        if (lista.isEmpty()) return
        if (!expandida) {
            expandida = true
        } else {
            lista.removeAt(0)
            prefs.edit().putString("cola", lista.joinToString("\n")).apply()
            if (lista.isEmpty()) expandida = false
        }
        actualizar(true)
    }

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences("isla", MODE_PRIVATE)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val canal = NotificationChannel("isla", "Isla", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        startForeground(1, Notification.Builder(this, "isla")
            .setContentTitle("DynamicNotch").setContentText("Isla activa")
            .setSmallIcon(android.R.drawable.ic_dialog_info).build())

        icono = ImageView(this)
        icono.visibility = View.GONE
        textoCapsula = TextView(this)
        textoCapsula.setTextColor(Color.WHITE)
        textoCapsula.textSize = 13f

        capsula = LinearLayout(this)
        capsula.orientation = LinearLayout.HORIZONTAL
        capsula.gravity = Gravity.CENTER_VERTICAL
        capsula.setPadding(dp(12), dp(4), dp(16), dp(4))
        capsula.addView(icono, LinearLayout.LayoutParams(dp(28), dp(28)))
        val lpT = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lpT.leftMargin = dp(30)
        capsula.addView(textoCapsula, lpT)

        circul
