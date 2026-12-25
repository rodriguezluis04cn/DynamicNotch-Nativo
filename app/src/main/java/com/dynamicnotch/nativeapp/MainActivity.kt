package com.dynamicnotch.nativeapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("isla", MODE_PRIVATE) }
    private lateinit var contenido: LinearLayout
    private var pestana = 0
    private val fondo = Color.parseColor("#0B0B10")
    private val tarjeta = Color.parseColor("#1A1A22")
    private val acento = Color.parseColor("#7C5CFF")
    private val gris = Color.parseColor("#9A9AA5")
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun redondo(color: Int, radio: Float) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radio.toInt()).toFloat()
    }
    private fun texto(t: String, tam: Float = 16f, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply {
            text = t; textSize = tam; setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    private fun tarjetaLayout(): LinearLayout {
        val l = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = redondo(tarjeta, 20f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        }
        contenido.addView(l); return l
    }
    private fun fila(padre: LinearLayout, icono: String, titulo: String, sub: String, accion: () -> Unit) {
        val f = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(12)); setOnClickListener { accion() }
        }
        f.addView(texto(icono, 22f).apply { layoutParams = LinearLayout.LayoutParams(dp(44), -2) })
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        col.addView(texto(titulo, 17f))
        if (sub.isNotEmpty()) col.addView(texto(sub, 13f, gris))
        f.addView(col); f.addView(texto("›", 26f, gris)); padre.addView(f)
    }
    private fun filaSwitch(padre: LinearLayout, icono: String, titulo: String, clave: String, defecto: Boolean = true) {
        val f = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, dp(10))
        }
        f.addView(texto(icono, 22f).apply { layoutParams = LinearLayout.LayoutParams(dp(44), -2) })
        f.addView(texto(titulo, 17f).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        f.addView(Switch(this).apply {
            isChecked = prefs.getBoolean(clave, defecto)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean(clave, v).apply() }
        })
        padre.addView(f)
    }
    private fun slider(padre: LinearLayout, titulo: String, clave: String, min: Int, max: Int, defecto: Int) {
        val label = texto("$titulo: ${prefs.getInt(clave, defecto)}", 16f)
        padre.addView(label)
        padre.addView(SeekBar(this).apply {
            this.max = max - min; progress = prefs.getInt(clave, defecto) - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    label.text = "$titulo: ${p + min}"
                    prefs.edit().putInt(clave, p + min).apply()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) { reiniciarIsla() }
            })
        })
    }
    private fun reiniciarIsla() {
        if (prefs.getBoolean("activa", false) && Settings.canDrawOverlays(this)) {
            stopService(Intent(this, NotchService::class.java))
            startService(Intent(this, NotchService::class.java))
        }
    }
    private fun seccion(t: String) {
        contenido.addView(texto(t, 20f, Color.WHITE, true).apply { setPadding(0, dp(6), 0, dp(10)) })
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pestana = prefs.getInt("pestana", 0)
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setBackgroundColor(fondo)
        }
        val scroll = ScrollView(this)
        contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(24), dp(20), dp(24))
        }
        scroll.addView(contenido)
        raiz.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setBackgroundColor(Color.parseColor("#14141B"))
            setPadding(dp(8), dp(10), dp(8), dp(14))
        }
        listOf("⌂\nHome", "♥\nA ti", "▶\nDemo", "⚙\nAjustes").forEachIndexed { i, t ->
            nav.addView(Button(this).apply {
                text = t; textSize = 13f; setTextColor(Color.WHITE)
                background = redondo(if (i == pestana) acento else Color.TRANSPARENT, 16f)
                setOnClickListener { prefs.edit().putInt("pestana", i).apply(); recreate() }
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            })
        }
        raiz.addView(nav); setContentView(raiz)
        when (pestana) { 0 -> home(); 1 -> aTi(); 2 -> demo(); else -> simple("Ajustes") }
    }
    private fun simple(t: String) {
        contenido.addView(texto(t, 30f, Color.WHITE, true))
        contenido.addView(texto("Esta pestaña la hacemos después, paso a paso.", 15f, gris))
    }
    private fun home() {
        contenido.addView(texto("Dynamic Island", 30f, Color.WHITE, true))
        contenido.addView(texto("Tu isla, a tu gusto", 15f, gris).apply { setPadding(0, dp(4), 0, dp(18)) })
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#2B1B5E"), Color.parseColor("#0E3A4A"))).apply {
                cornerRadius = dp(24).toFloat()
            }
            setPadding(dp(20), dp(22), dp(20), dp(22))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) }
        }
        hero.addView(texto("●          ♪", 16f).apply {
            gravity = Gravity.CENTER; background = redondo(Color.BLACK, 30f)
            setPadding(dp(28), dp(12), dp(28), dp(12))
        })
        val idMascota = resources.getIdentifier("mascota", "drawable", packageName)
        if (idMascota != 0) hero.addView(ImageView(this).apply {
            setImageResource(idMascota)
            layoutParams = LinearLayout.LayoutParams(dp(110), dp(110)).apply { topMargin = dp(14) }
        })
        hero.addView(Button(this).apply {
            text = "Try now"; setTextColor(Color.WHITE); background = redondo(acento, 24f)
            setPadding(dp(36), dp(10), dp(36), dp(10))
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(14) }
            setOnClickListener { Toast.makeText(this@MainActivity, "Probando isla…", Toast.LENGTH_SHORT).show(); reiniciarIsla() }
        })
        contenido.addView(hero)
        val act = tarjetaLayout()
        val fAct = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        }
        fAct.addView(texto("Activate", 19f, Color.WHITE, true).apply {
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        fAct.addView(Switch(this).apply {
            isChecked = prefs.getBoolean("activa", false)
            setOnCheckedChangeListener { _, v ->
                prefs.edit().putBoolean("activa", v).apply()
                if (v && Settings.canDrawOverlays(this@MainActivity))
                    startService(Intent(this@MainActivity, NotchService::class.java))
                else if (v) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
                else stopService(Intent(this@MainActivity, NotchService::class.java))
            }
        })
        act.addView(fAct)
        seccion("Permissions")
        val per = tarjetaLayout()
        fila(per, "🔔", "Notification Access", "Para mostrar tus notificaciones") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        fila(per, "♿", "Accessibility", "Para detectar apps y música") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        fila(per, "▣", "Overlay", "Para dibujar la isla encima") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        seccion("Quick settings")
        val quick = tarjetaLayout()
        fila(quick, "↔", "Island size", "Ancho, alto y esquinas") { detalle("size") }
        fila(quick, "◎", "Island position", "Posición X / Y") { detalle("position") }
        fila(quick, "◷", "Island time", "Cuánto dura abierta") { detalle("time") }
        filaSwitch(quick, "♪", "Music control", "music")
        filaSwitch(quick, "🔒", "Hide on lock screen", "hideLock", false)
        seccion("Recommended apps")
        val apps = tarjetaLayout()
        listOf("💬" to "WhatsApp", "💭" to "Messenger", "📷" to "Instagram", "✈" to "Telegram",
            "✉" to "Gmail", "▶" to "YouTube", "♫" to "Spotify", "♪" to "TikTok").forEach {
            filaSwitch(apps, it.first, it.second, "app_" + it.second.lowercase())
        }
    }
    private fun aTi() {
        contenido.addView(texto("A ti", 30f, Color.WHITE, true))
        contenido.addView(texto("Temas y actividades para tu isla", 15f, gris).apply {
            setPadding(0, dp(4), 0, dp(18))
        })
        seccion("Themes")
        val temas = listOf(
            Triple("Classic", "●          ♪", "#000000"),
            Triple("Purple", "♥          ♪", "#2B1B5E"),
            Triple("Ocean", "●          ~", "#0E3A4A"),
            Triple("Sunset", "☀          ♪", "#5E2B1B"),
            Triple("Forest", "❀          ♪", "#14351F"),
            Triple("Pink", "♥          ♪", "#4A1430")
        )
        temas.forEach { tema ->
            val card = tarjetaLayout()
            card.addView(texto(tema.second, 16f).apply {
                gravity = Gravity.CENTER
                background = redondo(Color.parseColor(tema.third), 30f)
                setPadding(dp(28), dp(14), dp(28), dp(14))
            })
            val filaTema = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(12), 0, 0)
            }
            val aplicado = prefs.getString("tema", "Classic") == tema.first
            filaTema.addView(texto(tema.first + if (aplicado) "  ✓" else "", 18f, Color.WHITE, true).apply {
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            })
            filaTema.addView(Button(this).apply {
                text = if (aplicado) "Applied" else "Apply"
                setTextColor(Color.WHITE)
                background = redondo(if (aplicado) Color.parseColor("#2E7D32") else acento, 20f)
                setPadding(dp(24), dp(8), dp(24), dp(8))
                setOnClickListener {
                    prefs.edit().putString("tema", tema.first)
                        .putString("temaColor", tema.third).apply()
                    reiniciarIsla(); recreate()
                }
            })
            card.addView(filaTema)
        }
        seccion("Custom theme")
        val custom = tarjetaLayout()
        custom.addView(texto("Color de la isla", 17f))
        val colores = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(12), 0, dp(4))
        }
        listOf("#000000", "#7C5CFF", "#2196F3", "#00BCD4", "#4CAF50", "#FF9800", "#E91E63", "#F44336").forEach { hex ->
            colores.addView(Button(this).apply {
                text = if (prefs.getString("temaColor", "#000000") == hex) "✓" else ""
                setTextColor(Color.WHITE); background = redondo(Color.parseColor(hex), 22f)
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply { rightMargin = dp(8) }
                setOnClickListener {
                    prefs.edit().putString("tema", "Custom").putString("temaColor", hex).apply()
                    reiniciarIsla(); recreate()
                }
            })
        }
        custom.addView(colores)
        slider(custom, "Corner radius", "radio", 0, 40, 26)
        seccion("Live activities")
        val live = tarjetaLayout()
        filaSwitch(live, "♪", "Music", "liveMusic")
        filaSwitch(live, "◷", "Timer", "liveTimer")
        filaSwitch(live, "⚡", "Charging", "liveCharging")
        filaSwitch(live, "☺", "Face ID", "liveFace")
        filaSwitch(live, "🔕", "Silent mode", "liveSilent")
        filaSwitch(live, "🎧", "AirPods", "liveAirpods")
        filaSwitch(live, "📞", "Call", "liveCall")
        seccion("Island style")
        val estilo = tarjetaLayout()
        listOf("Classic pill", "Compact", "Wide", "Minimal").forEach { nombre ->
            fila(estilo, "▬", nombre,
                if (prefs.getString("estilo", "Classic pill") == nombre) "Seleccionado ✓" else "") {
                prefs.edit().putString("estilo", nombre).apply(); reiniciarIsla(); recreate()
            }
        }
    }
    private fun demo() {
        contenido.addView(texto("Demo", 30f, Color.WHITE, true))
        contenido.addView(texto("Toca una actividad y mira la isla", 15f, gris).apply {
            setPadding(0, dp(4), 0, dp(18))
        })
        val colorIsla = try { Color.parseColor(prefs.getString("temaColor", "#000000")) }
            catch (e: Exception) { Color.BLACK }
        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#2B1B5E"), Color.parseColor("#0E3A4A"))).apply {
                cornerRadius = dp(24).toFloat()
            }
            setPadding(dp(20), dp(26), dp(20), dp(26))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) }
        }
        val isla = texto("●          ♪", 16f).apply {
            gravity = Gravity.CENTER; background = redondo(colorIsla, 30f)
            setPadding(dp(30), dp(12), dp(30), dp(12))
        }
        preview.addView(isla)
        preview.addView(texto("Vista previa", 13f, gris).apply { setPadding(0, dp(16), 0, 0) })
        contenido.addView(preview)
        fun mostrar(t: String) {
            isla.text = t; isla.textSize = 17f
            isla.setPadding(dp(26), dp(20), dp(26), dp(20))
            isla.postDelayed({
                isla.text = "●          ♪"; isla.textSize = 16f
                isla.setPadding(dp(30), dp(12), dp(30), dp(12))
            }, prefs.getInt("tiempo", 5) * 1000L)
        }
        seccion("Try activities")
        val demos = listOf(
            "🔔" to Triple("Notification", "💬 WhatsApp\nHola, ¿cómo estás?", "💬  WhatsApp\nHola, ¿cómo estás?"),
            "♪" to Triple("Music", "Reproduciendo ahora", "♪  Canción demo\nArtista  ⏮  ⏸  ⏭"),
            "⚡" to Triple("Charging", "Batería cargando", "⚡  Cargando\n69%"),
            "📞" to Triple("Call", "Llamada entrante", "📞  Mamá\n📞 Aceptar    ✕ Rechazar"),
            "◷" to Triple("Timer", "Cuenta regresiva", "◷  Temporizador\n04:59"),
            "☺" to Triple("Face ID", "Desbloqueo facial", "☺  Face ID\n✓ Desbloqueado"),
            "🔕" to Triple("Silent mode", "Modo silencio", "🔕  Silencio\nActivado"),
            "🎧" to Triple("AirPods", "Audífonos conectados", "🎧  AirPods\n100%  ●")
        )
        val card = tarjetaLayout()
        demos.forEach { d ->
            fila(card, d.first, d.second.first, d.second.second) { mostrar(d.second.third) }
        }
        seccion("Island gestures")
        val gestos = tarjetaLayout()
        fila(gestos, "👆", "Tap", "Toca la isla para expandirla") { mostrar("👆  Tap\nIsla expandida") }
        fila(gestos, "👇", "Long press", "Mantén presionado para opciones") { mostrar("⚙  Opciones\n♪  🔔  ⚡") }
        fila(gestos, "↔", "Swipe", "Desliza para cambiar actividad") { mostrar("♪  Siguiente\nCanción demo") }
    }
    private fun detalle(tipo: String) {
        contenido.removeAllViews()
        contenido.addView(Button(this).apply {
            text = "‹  Volver"; setTextColor(Color.WHITE); background = redondo(tarjeta, 16f)
            setOnClickListener { contenido.removeAllViews(); home() }
        })
        val titulos = mapOf("size" to "Island size", "position" to "Island position", "time" to "Island time")
        contenido.addView(texto(titulos[tipo] ?: "", 28f, Color.WHITE, true).apply {
            setPadding(0, dp(18), 0, dp(14))
        })
        val card = tarjetaLayout()
        when (tipo) {
            "size" -> {
                slider(card, "Width", "ancho", 120, 300, 190)
                slider(card, "Height", "alto", 36, 80, 52)
                slider(card, "Corner radius", "radio", 0, 40, 26)
            }
            "position" -> {
                slider(card, "Position X", "x", -150, 150, 0)
                slider(card, "Position Y", "y", 0, 100, 6)
                card.addView(Button(this).apply {
                    text = "Reset"; setTextColor(Color.WHITE); background = redondo(acento, 18f)
                    setOnClickListener {
                        prefs.edit().putInt("x", 0).putInt("y", 6).apply(); reiniciarIsla(); detalle("position")
                    }
                })
            }
            else -> listOf(2, 3, 5, 8, 10).forEach { seg ->
                fila(card, "◷", "$seg segundos", if (prefs.getInt("tiempo", 5) == seg) "Seleccionado ✓" else "") {
                    prefs.edit().putInt("tiempo", seg).apply(); detalle("time")
                }
            }
        }
    }
}
