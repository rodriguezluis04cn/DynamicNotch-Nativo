package com.dynamicnotch.nativeapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {

    private val prefs by lazy { getSharedPreferences("isla", MODE_PRIVATE) }
    private var activa = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val raiz = LinearLayout(this)
        raiz.orientation = LinearLayout.VERTICAL
        raiz.setPadding(48, 48, 48, 48)
        scroll.addView(raiz)

        val titulo = TextView(this)
        titulo.text = "DynamicNotch"
        titulo.textSize = 28f
        raiz.addView(titulo)

        fun boton(texto: String, accion: () -> Unit) {
            val b = Button(this)
            b.text = texto
            b.setOnClickListener { accion() }
            raiz.addView(b)
        }

        boton("1. Permitir sobre otras apps") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        boton("2. Permitir leer notificaciones") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        boton("3. Activar / Desactivar isla") {
            activa = !activa
            if (activa) startForegroundService(Intent(this, NotchService::class.java))
            else stopService(Intent(this, NotchService::class.java))
        }

        fun deslizador(nombre: String, clave: String, min: Int, max: Int, defecto: Int) {
            val etiqueta = TextView(this)
            val valor = prefs.getInt(clave, defecto)
            etiqueta.text = "$nombre: $valor"
            etiqueta.textSize = 16f
            raiz.addView(etiqueta)

            val barra = SeekBar(this)
            barra.max = max - min
            barra.progress = valor - min
            barra.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    val v = p + min
                    etiqueta.text = "$nombre: $v"
                    prefs.edit().putInt(clave, v).apply()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
            raiz.addView(barra)
        }

        deslizador("Ancho", "ancho", 60, 300, 130)
        deslizador("Alto", "alto", 20, 80, 32)
        deslizador("Radio", "radio", 0, 40, 16)
        deslizador("Posición X", "x", -100, 100, 0)
        deslizador("Posición Y", "y", -100, 100, 6)

        boton("Color negro") { prefs.edit().putInt("color", Color.BLACK).apply() }
        boton("Color azul") { prefs.edit().putInt("color", Color.BLUE).apply() }
        boton("Color rojo") { prefs.edit().putInt("color", Color.RED).apply() }

        setContentView(scroll)
    }
}
