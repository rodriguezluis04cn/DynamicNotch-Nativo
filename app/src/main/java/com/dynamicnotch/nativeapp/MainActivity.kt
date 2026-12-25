package com.dynamicnotch.nativeapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val prefs by lazy { getSharedPreferences("isla", MODE_PRIVATE) }
    private var activo = false
    private var pestana = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val fondo = Color.parseColor("#0B0B10")
        val tarjeta = Color.parseColor("#1A1A22")
        val acento = Color.parseColor("#7C5CFF")

        val raiz = LinearLayout(this)
        raiz.orientation = LinearLayout.VERTICAL
        raiz.setBackgroundColor(fondo)

        val scroll = ScrollView(this)
        val contenido = LinearLayout(this)
        contenido.orientation = LinearLayout.VERTICAL
        contenido.setPadding(48, 64, 48, 48)
        scroll.addView(contenido)
        raiz.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        fun redondeado(color: Int, radio: Float): GradientDrawable {
            val d = GradientDrawable()
            d.setColor(color)
            d.cornerRadius = radio
            return d
        }

        fun titulo(texto: String, tam: Float = 30f) {
            val t = TextView(this)
            t.text = texto
            t.textSize = tam
            t.setTextColor(Color.WHITE)
            t.setPadding(0, 0, 0, 32)
            contenido.addView(t)
        }

        fun texto(texto: String) {
            val t = TextView(this)
            t.text = texto
            t.textSize = 16f
            t.setTextColor(Color.parseColor("#B8B8C4"))
            t.setPadding(0, 0, 0, 24)
            contenido.addView(t)
        }

        fun boton(texto: String, accion: () -> Unit) {
            val b = Button(this)
            b.text = texto
            b.setTextColor(Color.WHITE)
            b.background = redondeado(tarjeta, 36f)
            b.setPadding(32, 28, 32, 28)
            val p = LinearLayout.LayoutParams(-1, -2)
            p.setMargins(0, 0, 0, 24)
            contenido.addView(b, p)
            b.setOnClickListener { accion() }
        }

        fun tarjeta(tit: String, desc: String, accion: () -> Unit) {
            val caja = LinearLayout(this)
            caja.orientation = LinearLayout.VERTICAL
            caja.background = redondeado(tarjeta, 40f)
            caja.setPadding(40, 36, 40, 36)
            val t = TextView(this)
            t.text = tit
            t.textSize = 19f
            t.setTextColor(Color.WHITE)
            caja.addView(t)
            val d = TextView(this)
            d.text = desc
            d.textSize = 15f
            d.setTextColor(Color.parseColor("#B8B8C4"))
            d.setPadding(0, 12, 0, 0)
            caja.addView(d)
            val p = LinearLayout.LayoutParams(-1, -2)
            p.setMargins(0, 0, 0, 24)
            contenido.addView(caja, p)
            caja.setOnClickListener { accion() }
        }

        fun deslizador(nombre: String, clave: String, min: Int, max: Int, defecto: Int) {
            val valor = prefs.getInt(clave, defecto)
            val etiqueta = TextView(this)
            etiqueta.text = "$nombre: $valor"
            etiqueta.textSize = 16f
            etiqueta.setTextColor(Color.WHITE)
            etiqueta.setPadding(0, 16, 0, 0)
            contenido.addView(etiqueta)
            val barra = SeekBar(this)
            barra.max = max - min
            barra.progress = valor - min
            contenido.addView(barra)
            barra.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, prog: Int, fromUser: Boolean) {
                    val v = prog + min
                    etiqueta.text = "$nombre: $v"
                    prefs.edit().putInt(clave, v).apply()
                    sendBroadcast(Intent("com.dynamicnotch.ACTUALIZAR"))
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        fun aplicarPreset(ancho: Int, alto: Int, radio: Int, color: Int, nombre: String) {
            prefs.edit()
                .putInt("ancho", ancho)
                .putInt("alto", alto)
                .putInt("radio", radio)
                .putInt("color", color)
                .apply()
            sendBroadcast(Intent("com.dynamicnotch.ACTUALIZAR"))
            Toast.makeText(this, "Preset $nombre aplicado", Toast.LENGTH_SHORT).show()
        }

        lateinit var mostrar: () -> Unit

        mostrar = {
            contenido.removeAllViews()
            when (pestana) {
                0 -> {
                    titulo("DynamicNotch")
                    texto("Tu cápsula flotante para música, notificaciones y más.")
                    boton("1. Permitir sobre otras apps") {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    }
                    boton("2. Permitir leer notificaciones") {
                        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }
                    boton(if (activo) "3. Desactivar isla" else "3. Activar isla") {
                        activo = !activo
                        if (activo) startForegroundService(Intent(this, NotchService::class.java))
                        else stopService(Intent(this, NotchService::class.java))
                        mostrar()
                    }
                }
                1 -> {
                    titulo("A ti")
                    texto("Recomendado para ti según tu uso.")
                    tarjeta("🎵 Música en la cápsula", "Activa el permiso de notificaciones y reproduce algo para verlo en la isla.") { pestana = 0; mostrar() }
                    tarjeta("✨ Prueba los presets", "Tamaños y colores listos en la pestaña Demo.") { pestana = 2; mostrar() }
                    tarjeta("🎛️ Ajusta la posición", "Sube la cápsula con la posición Y en Ajustes, hasta -100.") { pestana = 3; mostrar() }
                }
                2 -> {
                    titulo("Demo")
                    texto("Toca un preset y mira la cápsula cambiar al instante.")
                    boton("Compacta") { aplicarPreset(120, 36, 24, Color.BLACK, "Compacta") }
                    boton("Grande") { aplicarPreset(220, 52, 32, Color.BLACK, "Grande") }
                    boton("Morada") { aplicarPreset(160, 44, 28, acento, "Morada") }
                    boton("Azul") { aplicarPreset(160, 44, 28, Color.parseColor("#1565C0"), "Azul") }
                    boton("Volver a negro") { aplicarPreset(160, 44, 28, Color.BLACK, "Negra") }
                }
                else -> {
                    titulo("Ajustes")
                    deslizador("Ancho", "ancho", 80, 320, 160)
                    deslizador("Alto", "alto", 28, 80, 44)
                    deslizador("Radio esquinas", "radio", 0, 60, 28)
                    deslizador("Posición X", "x", -200, 200, 0)
                    deslizador("Posición Y", "y", -100, 100, 0)
                    boton("Cambiar color") {
                        val colores = intArrayOf(Color.BLACK, Color.parseColor("#1565C0"), Color.parseColor("#6A1B9A"), Color.parseColor("#00695C"), Color.parseColor("#AD1457"))
                        val actual = prefs.getInt("color", Color.BLACK)
                        var idx = colores.indexOf(actual)
                        idx = if (idx < 0) 0 else (idx + 1) % colores.size
                        prefs.edit().putInt("color", colores[idx]).apply()
                        sendBroadcast(Intent("com.dynamicnotch.ACTUALIZAR"))
                    }
                }
            }
        }

        val barraNav = LinearLayout(this)
        barraNav.orientation = LinearLayout.HORIZONTAL
        barraNav.setBackgroundColor(Color.parseColor("#121218"))
        barraNav.setPadding(16, 16, 16, 32)
        val nombres = arrayOf("Inicio", "A ti", "Demo", "Ajustes")
        val botonesNav = mutableListOf<Button>()
        for (i in nombres.indices) {
            val b = Button(this)
            b.text = nombres[i]
            b.setTextColor(Color.WHITE)
            b.background = redondeado(if (i == 0) acento else Color.TRANSPARENT, 36f)
            barraNav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
            botonesNav.add(b)
            b.setOnClickListener {
                pestana = i
                for (j in botonesNav.indices) {
                    botonesNav[j].background = redondeado(if (j == i) acento else Color.TRANSPARENT, 36f)
                }
                mostrar()
            }
        }
        raiz.addView(barraNav)

        setContentView(raiz)
        mostrar()
    }
}
