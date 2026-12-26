package com.dynamicnotch.nativeapp

import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import kotlin.math.abs

class NotchService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var raiz: LinearLayout
    private lateinit var fila: LinearLayout
    private lateinit var capsula: LinearLayout
    private lateinit var circulo: FrameLayout
    private lateinit var ventana: LinearLayout
    private lateinit var icono: ImageView
    private lateinit var barras: LinearLayout
    private lateinit var textoCapsula: TextView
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
    private val prefs by lazy { getSharedPreferences("isla", MODE_PRIVATE) }
    private var expandida = false
    private val handler = Handler(Looper.getMainLooper()); private var indiceCapsula = 0; private var indiceCirculo = 1; private var viendoCirculo = false
    private val reloj = object : Runnable {
        
        
        override fun run() { actualizar(false); handler.postDelayed(this, 1000) }
    }
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, k ->
        if (k == "expandir") { expandida = true; actualizar(true) } else actualizar(true)
    }
    override fun onBind(i: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
nm.createNotificationChannel(android.app.NotificationChannel("capsula", "Capsula", android.app.NotificationManager.IMPORTANCE_LOW))
startForeground(1, android.app.Notification.Builder(this, "capsula").setContentTitle("Mi Isla activa").setSmallIcon(android.R.drawable.ic_dialog_info).build())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        crear()
        prefs.registerOnSharedPreferenceChangeListener(listener)
        handler.post(reloj)
        actualizar(true)
    }
    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        if (::raiz.isInitialized) actualizar(true)
        return START_STICKY
    }
    private fun cola(): List<String> =
        (prefs.getString("cola", "") ?: "").split("\n").filter { it.isNotBlank() }
    private fun modo(): String = when {
        prefs.getBoolean("llamada", false) -> "llamada"
        cola().isNotEmpty() -> "noti"
        prefs.getString("cancion", "")?.isNotEmpty() == true -> "musica"
        else -> "nada"
    }
    private fun fondo(radio: Int): GradientDrawable {
        val c = try { Color.parseColor(prefs.getString("temaColor", "#000000")) }
            catch (e: Exception) { Color.BLACK }
        val f = GradientDrawable(); f.setColor(c)
        f.cornerRadius = dp(radio).toFloat(); return f
    }
    private fun cristal(): GradientDrawable {
        val g = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(
            Color.argb(238, 255, 255, 255), Color.argb(205, 232, 240, 248)))
        g.cornerRadius = dp(34).toFloat()
        g.setStroke(dp(1), Color.argb(190, 255, 255, 255))
        return g
    }
    private fun fmt(ms: Long): String {
        val s = (ms / 1000).coerceAtLeast(0)
        return "%d:%02d".format(s / 60, s % 60)
    }
    private fun texto(t: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = t; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
                          private fun boton(): Button = Button(this).apply {
        setTextColor(Color.BLACK); textSize = 15f
        background = GradientDrawable().apply {
            setColor(Color.argb(160, 255, 255, 255)); cornerRadius = dp(18).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f).apply {
            leftMargin = dp(4); rightMargin = dp(4)
        }
    }
    private fun crear() {
        icono = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(28), dp(28))
        }
        textoCapsula = texto("", 14f, Color.WHITE, true).apply {
            setPadding(dp(8), 0, dp(4), 0)
        }
        barras = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(6), 0, dp(2), 0); visibility = View.GONE; repeat(4) { addView(View(context).apply { background = GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = dp(2).toFloat() }; layoutParams = LinearLayout.LayoutParams(dp(3), dp(12)).apply { leftMargin = dp(2) } }) } }
        capsula = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.START or Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(5), dp(12), dp(5))
            addView(icono); addView(textoCapsula)
            ; addView(barras)
            setOnClickListener { val l = cola(); if (expandida && !viendoCirculo && modo() == "noti" && l.size > 1) { indiceCapsula++; if (indiceCapsula >= l.size) { indiceCapsula = 0; expandida = false } } else { viendoCirculo = false; expandida = !expandida }; actualizar(true) }
        }
        circulo = FrameLayout(this).apply { setOnClickListener { val l = cola(); if (l.isNotEmpty()) { if (expandida && viendoCirculo) { indiceCirculo++; if (indiceCirculo >= l.size) { viendoCirculo = false; expandida = false; indiceCirculo = indiceCapsula + 1 } } else { viendoCirculo = true; expandida = true; if (indiceCirculo <= indiceCapsula || indiceCirculo >= l.size) indiceCirculo = indiceCapsula + 1; if (indiceCirculo >= l.size) indiceCirculo = 0 } }; actualizar(true) } }
        fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            addView(capsula); addView(circulo)
        }
        imgVentana = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
        }
        tituloV = texto("", 18f, Color.BLACK, true)
        textoV = texto("", 14f, Color.DKGRAY)
        val textos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            addView(tituloV); addView(textoV)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val cabecera = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            addView(imgVentana); addView(textos)
        }
        progreso = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        tiempos = texto("", 12f, Color.DKGRAY)
        btn1 = boton(); btn2 = boton(); btn3 = boton()
        botones = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(12), 0, 0)
            addView(btn1); addView(btn2); addView(btn3)
        }
        ventana = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            layoutParams = LinearLayout.LayoutParams(dp(340), -2).apply { topMargin = dp(8) }
            addView(cabecera); addView(progreso); addView(tiempos); addView(botones)
            setOnClickListener { expandida = false; actualizar(true) }
        }
        raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            addView(fila); addView(ventana)
        }
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var movio = false
        raiz.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY
                    startX = prefs.getInt("x", 0); startY = prefs.getInt("y", 0); movio = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - downX).toInt(); val dy = (e.rawY - downY).toInt()
                    if (abs(dx) > dp(8) || abs(dy) > dp(8)) movio = true
                    if (movio) {
                        params.x = startX + dx; params.y = (startY + dy).coerceAtLeast(-dp(40))
                        try { wm.updateViewLayout(raiz, params) } catch (ex: Exception) {}
                    }
                }
                MotionEvent.ACTION_UP -> if (movio) {
                    prefs.edit().putInt("x", params.x).putInt("y", params.y).apply()
                } else if (modo() != "nada") { expandida = !expandida; actualizar(true) }
            }
            true
        }
        val tipo = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        params = WindowManager.LayoutParams(-2, -2, tipo,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = prefs.getInt("x2", 0); y = prefs.getInt("y2", 0)
        }
        try { wm.addView(raiz, params) } catch (e: Exception) {}
    }
        private fun animarCapsula() {
        capsula.animate().cancel()
        when (modo()) {
            icono.animate().cancel(); icono.scaleX = 0.6f; icono.scaleY = 0.6f; icono.animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(OvershootInterpolator(2f)).start(); circulo.animate().cancel(); circulo.scaleX = 0.6f; circulo.scaleY = 0.6f; circulo.animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(OvershootInterpolator(2f)).start()
            "llamada" -> capsula.animate().scaleX(1.06f).scaleY(1.06f).setDuration(450)
                .withEndAction {
                    capsula.animate().scaleX(1f).scaleY(1f).setDuration(450).start()
                }.start()
            "musica" -> if (prefs.getBoolean("sonando", false))
                capsula.animate().translationY(-dp(3).toFloat()).setDuration(300)
                    .withEndAction {
                        capsula.animate().translationY(0f).setDuration(300).start()
                    }.start()
            "noti" -> {
                capsula.translationX = dp(30).toFloat(); capsula.alpha = 0f
                capsula.animate().translationX(0f).alpha(1f).setDuration(400)
                    .setInterpolator(OvershootInterpolator()).start()
            }
        }
    }
    private fun actualizar(animar: Boolean) {
        if (!::raiz.isInitialized) return
        capsula.background = fondo(prefs.getInt("radio", 19))
        animarBarras(false)
        circulo.background = fondo(19); ventana.background = cristal()
        circulo.removeAllViews(); circulo.visibility = View.GONE
        progreso.visibility = View.GONE; tiempos.visibility = View.GONE
        botones.visibility = View.GONE
        ventana.visibility = if (expandida && modo() != "nada") View.VISIBLE else View.GONE
        if (ventana.visibility == View.VISIBLE) { if (ventana.tag != true) { ventana.tag = true; ventana.pivotY = 0f; if (ventana.width > 0) ventana.pivotX = ventana.width / 2f; ventana.alpha = 0f; ventana.scaleX = 0.85f; ventana.scaleY = 0.85f; ventana.translationY = -dp(14).toFloat(); ventana.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f).setDuration(380).setInterpolator(android.view.animation.OvershootInterpolator(1.2f)).start() } } else ventana.tag = false
        when (modo()) {
            "llamada" -> {
                val nombre = prefs.getString("llamadaNombre", "") ?: ""
                val tiempo = fmt(System.currentTimeMillis() -
                    prefs.getLong("llamadaInicio", System.currentTimeMillis()))
                icono.setImageBitmap(NotificacionService.fotoLlamada)
                icono.visibility = View.VISIBLE
                textoCapsula.text = "$nombre  $tiempo"
                capsula.layoutParams = LinearLayout.LayoutParams(dp(230), dp(38))
                imgVentana.setImageBitmap(NotificacionService.fotoLlamada)
                tituloV.text = nombre; textoV.text = tiempo
                redondo(icono); redondo(imgVentana); girar(icono, false); girar(imgVentana, false)
                botones.visibility = View.VISIBLE
                btn1.text = "✕ Colgar"; btn2.visibility = View.GONE
                btn3.text = "✓ Contestar"
                btn3.visibility = if (NotificacionService.accionContestar != null)
                    View.VISIBLE else View.GONE
                btn1.setOnClickListener {
                    try { NotificacionService.accionColgar?.send() } catch (e: Exception) {}
                }
                btn3.setOnClickListener {
                    try { NotificacionService.accionContestar?.send() } catch (e: Exception) {}
                }
            }
            "noti" -> {
                val lista = cola(); val p = lista[0].split("|")
                try {
                    val logo = packageManager.getApplicationIcon(p[0])
                    icono.setImageDrawable(logo); icono.visibility = View.VISIBLE
                    imgVentana.setImageDrawable(logo)
                    redondo(icono); redondo(imgVentana); girar(icono, false); girar(imgVentana, false)
                } catch (e: Exception) { icono.visibility = View.GONE }
                textoCapsula.text = "Ahora"
                capsula.layoutParams = LinearLayout.LayoutParams(dp(210), dp(38))
                tituloV.text = p.getOrElse(1) { "" }
                textoV.text = p.getOrElse(2) { "" }
                val pendientes = lista.drop(1).take(3)
                if (pendientes.isNotEmpty()) {
                    circulo.visibility = View.VISIBLE
                    pendientes.forEachIndexed { i, item ->
                        val img = ImageView(this)
                        try {
                            img.setImageDrawable(packageManager.getApplicationIcon(
                                item.split("|")[0]))
                            redondo(img)
                        } catch (e: Exception) {}
                        val lp = FrameLayout.LayoutParams(dp(28), dp(28))
                        lp.leftMargin = dp(5 + i * 16); lp.gravity = Gravity.CENTER_VERTICAL
                        circulo.addView(img, lp)
                    }
                    circulo.layoutParams = LinearLayout.LayoutParams(
                        dp(38 + pendientes.size * 16), dp(38)).apply { leftMargin = dp(6) }
                }
            }
                        "musica" -> {
                icono.setImageBitmap(NotificacionService.portada)
                icono.visibility = View.VISIBLE
                textoCapsula.text = if (prefs.getBoolean("sonando", false)) "♪ ♪ ♪" else "⏸"
                capsula.layoutParams = LinearLayout.LayoutParams(dp(210), dp(38))
                imgVentana.setImageBitmap(NotificacionService.portada)
                redondo(icono); redondo(imgVentana); girar(icono, sonando); girar(imgVentana, sonando)
                tituloV.text = prefs.getString("cancion", "")
                animarBarras(sonando)
                textoV.text = listOf(prefs.getString("artista", ""),
                                     textoCapsula.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); textoCapsula.maxLines = 1; textoCapsula.ellipsize = android.text.TextUtils.TruncateAt.END
                    prefs.getString("album", ""))
                    .filter { !it.isNullOrEmpty() }.joinToString(" • ")
                val dur = prefs.getLong("duracion", 0)
                var pos = prefs.getLong("posicion", 0)
                if (prefs.getBoolean("sonando", false))
                    pos += System.currentTimeMillis() -
                        prefs.getLong("musicaInicio", System.currentTimeMillis())
                progreso.visibility = View.VISIBLE; tiempos.visibility = View.VISIBLE
                progreso.max = 1000
                progreso.progress = if (dur > 0) (pos * 1000 / dur).toInt() else 0
                tiempos.text = "${fmt(pos)} / -${fmt(dur - pos)}"
                botones.visibility = View.VISIBLE; btn2.visibility = View.VISIBLE
                btn3.visibility = View.VISIBLE
                btn1.text = "⏮"; btn3.text = "⏭"
                btn2.text = if (prefs.getBoolean("sonando", false)) "⏸" else "▶"
                val tc = NotificacionService.controlador?.transportControls
                btn1.setOnClickListener { tc?.skipToPrevious() }
                btn3.setOnClickListener { tc?.skipToNext() }
                btn2.setOnClickListener {
                    if (prefs.getBoolean("sonando", false)) tc?.pause() else tc?.play()
                }
            }
            else -> {
                expandida = false; icono.visibility = View.GONE
                ventana.visibility = View.GONE
                girar(icono, false); girar(imgVentana, false)
                textoCapsula.text = prefs.getString("texto", "") ?: ""
                capsula.layoutParams = LinearLayout.LayoutParams(
                    dp(prefs.getInt("ancho", 150)), dp(38))
            }
        }
        params.x = prefs.getInt("x2", 0); params.y = prefs.getInt("y2", 0)
        try { wm.updateViewLayout(raiz, params) } catch (e: Exception) {}
        if (animar) {
            val o = if (expandida) ventana else fila
            o.scaleX = 0.85f; o.scaleY = 0.85f; o.alpha = 0.3f
            o.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(350)
                .setInterpolator(OvershootInterpolator()).start()
            animarCapsula()
        }
    }
    override fun onDestroy() {
        handler.removeCallbacks(reloj)
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
        try { wm.removeView(raiz) } catch (e: Exception) {}
        super.onDestroy()
    }
        private fun redondo(v: View) {
        v.clipToOutline = true
        v.outlineProvider = object : android.view.ViewOutlineProvider() {
            override fun getOutline(view: View, o: android.graphics.Outline) {
                o.setOval(0, 0, view.width, view.height)
            }
        }
    }
    private fun girar(v: View, on: Boolean) {
        val actual = v.tag as? android.animation.ObjectAnimator
        if (on) {
            if (actual != null) return
            val a = android.animation.ObjectAnimator.ofFloat(v, "rotation", v.rotation, v.rotation + 360f)
            a.duration = 9000
            a.repeatCount = android.animation.ValueAnimator.INFINITE
            a.interpolator = android.view.animation.LinearInterpolator()
            v.tag = a; a.start()
        } else {
            actual?.cancel(); v.tag = null; v.rotation = 0f
        }
    }private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
    private fun animarBarras(activo: Boolean) { barras.visibility = if (activo) View.VISIBLE else View.GONE; for (i in 0 until barras.childCount) { val b = barras.getChildAt(i); (b.tag as? android.animation.ObjectAnimator)?.cancel(); if (activo) { val a = android.animation.ObjectAnimator.ofFloat(b, "scaleY", 0.3f, 1f, 0.5f, 0.9f); a.duration = 350L + i * 90; a.repeatCount = android.animation.ValueAnimator.INFINITE; a.repeatMode = android.animation.ValueAnimator.REVERSE; b.tag = a; a.start() } } }
