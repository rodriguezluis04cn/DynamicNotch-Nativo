package com.dynamicnotch.nativeapp

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.widget.*

internal fun MainActivity.aTi() {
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

internal fun MainActivity.demo() {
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
    val card = tarjetaLayout()
        fila(card, "🔔", "Notification", "WhatsApp: Hola") { mostrar("💬  WhatsApp\nHola, ¿cómo estás?") }
    fila(card, "♪", "Music", "Reproduciendo ahora") { mostrar("♪  Canción demo\nArtista  ⏮  ⏸  ⏭") }
    fila(card, "⚡", "Charging", "Batería cargando") { mostrar("⚡  Cargando\n69%") }
    fila(card, "📞", "Call", "Llamada entrante") { mostrar("📞  Mamá\nAceptar    Rechazar") }
    fila(card, "◷", "Timer", "Cuenta regresiva") { mostrar("◷  Temporizador\n04:59") }
    fila(card, "☺", "Face ID", "Desbloqueo facial") { mostrar("☺  Face ID\n✓ Desbloqueado") }
    fila(card, "🔕", "Silent mode", "Modo silencio") { mostrar("🔕  Silencio\nActivado") }
    fila(card, "🎧", "AirPods", "Audífonos conectados") { mostrar("🎧  AirPods\n100%") }
    seccion("Island gestures")
    val gestos = tarjetaLayout()
    fila(gestos, "👆", "Tap", "Toca la isla para expandirla") { mostrar("👆  Tap\nIsla expandida") }
    fila(gestos, "👇", "Long press", "Mantén presionado") { mostrar("⚙  Opciones\n♪  🔔  ⚡") }
    fila(gestos, "↔", "Swipe", "Desliza para cambiar") { mostrar("♪  Siguiente\nCanción demo") }
}

internal fun MainActivity.ajustes() {
    contenido.addView(texto("Ajustes", 30f, Color.WHITE, true))
    contenido.addView(texto("General", 15f, gris).apply { setPadding(0, dp(4), 0, dp(18)) })
    val perfil = tarjetaLayout()
    val idMascota = resources.getIdentifier("mascota", "drawable", packageName)
    if (idMascota != 0) perfil.addView(ImageView(this).apply {
        setImageResource(idMascota)
        layoutParams = LinearLayout.LayoutParams(dp(72), dp(72))
    })
    perfil.addView(texto("Dynamic Island", 20f, Color.WHITE, true).apply { setPadding(0, dp(10), 0, 0) })
    perfil.addView(texto("Tema: " + prefs.getString("tema", "Classic"), 14f, gris))
    seccion("Island")
    val islaCard = tarjetaLayout()
    filaSwitch(islaCard, "●", "Activate island", "activa", false)
    filaSwitch(islaCard, "📳", "Vibration", "vibracion")
    filaSwitch(islaCard, "🔊", "Sound", "sonido")
    filaSwitch(islaCard, "✨", "Animation", "animacion")
    filaSwitch(islaCard, "🔒", "Hide on lock screen", "hideLock", false)
    filaSwitch(islaCard, "🎮", "Hide in games", "hideGames", false)
    seccion("Appearance")
    val apariencia = tarjetaLayout()
    filaSwitch(apariencia, "🌙", "Dark mode", "dark")
    fila(apariencia, "🌐", "Language", prefs.getString("idioma", "Español") ?: "Español") {
        val nuevo = if (prefs.getString("idioma", "Español") == "Español") "English" else "Español"
        prefs.edit().putString("idioma", nuevo).apply(); recreate()
    }
    slider(apariencia, "Island opacity", "opacidad", 30, 100, 100)
        seccion("Permissions")
    val per = tarjetaLayout()
    fila(per, "🔔", "Notification Access", "") {
        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }
    fila(per, "♿", "Accessibility", "") {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }
    fila(per, "▣", "Overlay", "") {
        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
    }
    fila(per, "🔋", "Battery", "Sin restricciones") {
        startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
    seccion("About")
    val about = tarjetaLayout()
    fila(about, "ℹ", "Version", "1.0") {
        Toast.makeText(this, "Dynamic Island 1.0", Toast.LENGTH_SHORT).show()
    }
    fila(about, "⭐", "Rate app", "¿Te gusta tu isla?") {
        Toast.makeText(this, "¡Gracias! ⭐⭐⭐⭐⭐", Toast.LENGTH_SHORT).show()
    }
    fila(about, "↗", "Share app", "Comparte con tus amigos") {
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Mira mi Dynamic Island")
        }, "Compartir"))
    }
    contenido.addView(Button(this).apply {
        text = "Reset settings"; setTextColor(Color.WHITE)
        background = redondo(Color.parseColor("#B3261E"), 20f)
        setPadding(dp(20), dp(14), dp(20), dp(14))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
        setOnClickListener {
            prefs.edit().clear().putInt("pestana", 3).apply()
            stopService(Intent(this@ajustes, NotchService::class.java))
            Toast.makeText(this@ajustes, "Ajustes reiniciados", Toast.LENGTH_SHORT).show()
            recreate()
        }
    })
}
