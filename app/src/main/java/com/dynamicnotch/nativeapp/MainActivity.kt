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
        when (pestana) { 0 -> home(); 1 -> aTi(); 2 -> demo(); else -> ajustes() }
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
        val idMascota = resources.getIdentifier("mascota",
