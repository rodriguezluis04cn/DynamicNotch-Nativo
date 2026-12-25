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
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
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
    private lateinit var imgVentana: ImageView
    private lateinit var tituloV: TextView
    private lateinit var textoV: TextView
    private lateinit var progreso: ProgressBar
    private lateinit var tiempos: TextView
    private lateinit var botones: LinearLayout
    private lateinit var btn1: Button
    private lateinit var btn2: Button
    private lateinit var btn3: Button
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var prefs: SharedPreferences
    private var expandida = false
    private val handler = Handler(Looper.getMainLooper())
    private val reloj = object : Runnable {
        override fun run() { actualizar(false); handler.postDelayed(this, 1000) }
    }
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, clave ->
        if (clave != "cola") actualizar(true)
    }
    override fun onBind(intent: Intent?): IBinder? = null
    private fun cola(): MutableList<String> {
        val c = prefs.getString("cola", "") ?: ""
        return if (c.isEmpty()) mutableListOf() else c.split("\n").toMutableList()
    }
    private fun modo(): String = when {
        prefs.getBoolean("llamada", false) -> "llamada"
        cola().isNotEmpty() -> "noti"
        prefs.getBoolean("musica", false) -> "musica"
        else -> "nada"
    }
    private fun click() {
        if (modo() == "noti" && expandida) {
            val lista = cola(); lista.removeAt(0)
            prefs.edit().putString("cola", lista.joinToString("\n")).apply()
            if (lista.isEmpty()) expandida = false
        } else expandida = !expandida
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
        icono = ImageView(this); icono.visibility = View.GONE
        textoCapsula = TextView(this); textoCapsula.setTextColor(Color.WHITE); textoCapsula.textSize = 13f
        capsula = LinearLayout(this); capsula.orientation = LinearLayout.HORIZONTAL
        capsula.gravity = Gravity.CENTER_VERTICAL; capsula.setPadding(dp(12), dp(4), dp(16), dp(4))
        capsula.addView(icono, LinearLayout.LayoutParams(dp(28), dp(28)))
        val lpT = LinearLayout.LayoutParams(-2, -2); lpT.leftMargin = dp(30)
        capsula.addView(textoCapsula, lpT)
        circulo = FrameLayout(this); circulo.visibility = View.GONE
        fila = LinearLayout(this); fila.orientation = LinearLayout.HORIZONTAL; fila.gravity = Gravity.CENTER
        fila.addView(capsula)
        val lpC = LinearLayout.LayoutParams(-2, dp(38)); lpC.leftMargin = dp(6)
        fila.addView(circulo, lpC); fila.setOnClickListener { click() }
        imgVentana = ImageView(this)
        tituloV = TextView(this); tituloV.setTextColor(Color.WHITE); tituloV.textSize = 16f
        tituloV.typeface = Typeface.DEFAULT_BOLD
        textoV = TextView(this); textoV.setTextColor(Color.LTGRAY); textoV.textSize = 14f; textoV.maxLines = 3
        progreso = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        tiempos = TextView(this); tiempos.setTextColor(Color.LTGRAY); tiempos.textSize = 12f
        btn1 = Button(this); btn2 = Button(this); btn3 = Button(this)
        botones = LinearLayout(this); botones.orientation = LinearLayout.HORIZONTAL; botones.gravity = Gravity.CENTER
        botones.addView(btn1); botones.addView(btn2); botones.addView(btn3)
        val columna = LinearLayout(this); columna.orientation = LinearLayout.VERTICAL
        columna.addView(tituloV); columna.addView(textoV); columna.addView(progreso); columna.addView(tiempos)
        val arriba = LinearLayout(this); arriba.orientation = LinearLayout.HORIZONTAL; arriba.gravity = Gravity.CENTER_VERTICAL
        arriba.addView(imgVentana, LinearLayout.LayoutParams(dp(56), dp(56)))
        val lpCol = LinearLayout.LayoutParams(0, -2, 1f); lpCol.leftMargin = dp(12)
        arriba.addView(columna, lpCol)
        ventana = LinearLayout(this); ventana.orientation = LinearLayout.VERTICAL
        ventana.setPadding(dp(16), dp(14), dp(16), dp(14))
        ventana.addView(arriba); ventana.addView(botones); ventana.visibility = View.GONE
        ventana.setOnClickListener { click() }
        raiz = LinearLayout(this); raiz.orientation = LinearLayout.VERTICAL; raiz.gravity = Gravity.CENTER_HORIZONTAL
        raiz.addView(fila)
        val lpV = LinearLayout.LayoutParams(dp(340), -2); lpV.topMargin = dp(8)
        raiz.addView(ventana, lpV)
        params = WindowManager.LayoutParams(-2, -2,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                                                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT)
        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        wm.addView(raiz, params)
        prefs.registerOnSharedPreferenceChangeListener(listener)
        handler.post(reloj); actualizar(false)
    }
    private fun fondo(radio: Int): GradientDrawable {
        val f = GradientDrawable(); f.setColor(prefs.getInt("color", Color.BLACK))
        f.cornerRadius = dp(radio).toFloat(); return f
    }
    private fun fmt(ms: Long): String {
        val s = (ms / 1000).coerceAtLeast(0); return "%d:%02d".format(s / 60, s % 60)
    }
    private fun actualizar(animar: Boolean) {
        if (!::raiz.isInitialized) return
        capsula.background = fondo(prefs.getInt("radio", 19))
        circulo.background = fondo(19); ventana.background = fondo(24)
        circulo.removeAllViews(); circulo.visibility = View.GONE
        progreso.visibility = View.GONE; tiempos.visibility = View.GONE; botones.visibility = View.GONE
        ventana.visibility = if (expandida && modo() != "nada") View.VISIBLE else View.GONE
        when (modo()) {
            "llamada" -> {
                val nombre = prefs.getString("llamadaNombre", "") ?: ""
                val tiempo = fmt(System.currentTimeMillis() - prefs.getLong("llamadaInicio", System.currentTimeMillis()))
                icono.setImageBitmap(NotificacionService.fotoLlamada); icono.visibility = View.VISIBLE
                textoCapsula.text = "$nombre  $tiempo"
                capsula.layoutParams = LinearLayout.LayoutParams(dp(230), dp(38))
                imgVentana.setImageBitmap(NotificacionService.fotoLlamada)
                tituloV.text = nombre; textoV.text = tiempo
                botones.visibility = View.VISIBLE
                btn1.text = "✕ Colgar"; btn2.visibility = View.GONE; btn3.text = "✓ Contestar"
                btn3.visibility = if (NotificacionService.accionContestar != null) View.VISIBLE else View.GONE
                btn1.setOnClickListener { try { NotificacionService.accionColgar?.send() } catch (e: Exception) {} }
                btn3.setOnClickListener { try { NotificacionService.accionContestar?.send() } catch (e: Exception) {} }
            }
            "noti" -> {
                val lista = cola(); val p = lista[0].split("|")
                try { val logo = packageManager.getApplicationIcon(p[0])
                    icono.setImageDrawable(logo); icono.visibility = View.VISIBLE; imgVentana.setImageDrawable(logo)
                } catch (e: Exception) { icono.visibility = View.GONE }
                textoCapsula.text = "Ahora"
                capsula.layoutParams = LinearLayout.LayoutParams(dp(210), dp(38))
                tituloV.text = p.getOrElse(1) { "" }; textoV.text = p.getOrElse(2) { "" }
                val pendientes = lista.drop(1).take(3)
                if (pendientes.isNotEmpty()) {
                    circulo.visibility = View.VISIBLE
                    pendientes.forEachIndexed { i, item ->
                        val img = ImageView(this)
                        try { img.setImageDrawable(packageManager.getApplicationIcon(item.split("|")[0])) } catch (e: Exception) {}
                        val lp = FrameLayout.LayoutParams(dp(28), dp(28))
                        lp.leftMargin = dp(5 + i * 16); lp.gravity = Gravity.CENTER_VERTICAL
                        circulo.addView(img, lp)
                    }
                    circulo.layoutParams = LinearLayout.LayoutParams(dp(38 + (pendientes.size - 1) * 16), dp(38)).apply { leftMargin = dp(6) }
                }
            }
            "musica" -> {
                icono.setImageBitmap(NotificacionService.portada); icono.visibility = View.VISIBLE
                textoCapsula.text = if (prefs.getBoolean("sonando", false)) "♫♫♫" else "⏸"
                capsula.layoutParams = LinearLayout.LayoutParams(dp(210), dp(38))
                imgVentana.setImageBitmap(NotificacionService.portada)
                tituloV.text = prefs.getString("cancion", "")
                textoV.text = listOf(prefs.getString("artista", ""), prefs.getString("album", ""))
                    .filter { !it.isNullOrEmpty() }.joinToString(" • ")
                val dur = prefs.getLong("duracion", 0)
                var pos = prefs.getLong("posicion", 0)
                if (prefs.getBoolean("sonando", false))
                    pos += System.currentTimeMillis() - prefs.getLong("musicaTiempo", System.currentTimeMillis())
                progreso.visibility = View.VISIBLE; tiempos.visibility = View.VISIBLE
                progreso.max = 1000; progreso.progress = if (dur > 0) (pos * 1000 / dur).toInt() else 0
                tiempos.text = "${fmt(pos)} / -${fmt(dur - pos)}"
                botones.visibility = View.VISIBLE; btn2.visibility = View.VISIBLE; btn3.visibility = View.VISIBLE
                btn1.text = "⏮"; btn3.text = "⏭"
                btn2.text = if (prefs.getBoolean("sonando", false)) "⏸" else "▶"
                val tc = NotificacionService.controlador?.transportControls
                btn1.setOnClickListener { tc?.skipToPrevious() }
                btn3.setOnClickListener { tc?.skipToNext() }
                btn2.setOnClickListener { if (prefs.getBoolean("sonando", false)) tc?.pause() else tc?.play() }
            }
            else ->            else -> {
                expandida = false; icono.visibility = View.GONE; ventana.visibility = View.GONE
                textoCapsula.text = prefs.getString("texto", "") ?: ""
                capsula.layoutParams = LinearLayout.LayoutParams(dp(prefs.getInt("ancho", 130)), dp(prefs.getInt("alto", 36)))
            }
        }
        params.x = dp(prefs.getInt("x", 0)); params.y = dp(prefs.getInt("y", 6))
        try { wm.updateViewLayout(raiz, params) } catch (e: Exception) {}
        if (animar) {
            val o = if (expandida) ventana else fila
            o.scaleX = 0.85f; o.scaleY = 0.85f; o.alpha = 0.3f
            o.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(350)
                .setInterpolator(OvershootInterpolator()).start()
        }
    }
    override fun onDestroy() {
        handler.removeCallbacks(reloj)
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
        try { wm.removeView(raiz) } catch (e: Exception) {}
        super.onDestroy()
    }
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
