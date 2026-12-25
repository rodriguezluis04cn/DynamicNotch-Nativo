package com.dynamicnotch.nativeapp

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val prefs by lazy { getSharedPreferences("isla", MODE_PRIVATE) }
    private lateinit var contenido: FrameLayout

    private fun fondo(color: Int, radio: Float = 24f) = GradientDrawable().apply {
        setColor(color); cornerRadius = radio
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val raiz = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(245,245,247)) }
        contenido = FrameLayout(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        raiz.addView(contenido)

        val barra = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; setBackgroundColor(Color.WHITE); setPadding(8,12,8,12)
        }
        listOf("⌂\nHome", "♡\nA ti", "▶\nDemo", "⚙\nAjustes").forEachIndexed { i, texto ->
            barra.addView(Button(this).apply {
                text = texto; textSize = 12f; setTextColor(Color.BLACK); background = fondo(Color.WHITE, 16f)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                setOnClickListener { mostrar(i) }
            })
        }
        raiz.addView(barra)
        setContentView(raiz)
        mostrar(0)
    }

    private fun mostrar(tab: Int) {
        contenido.removeAllViews()
        contenido.addView(when(tab) {
            0 -> home()
            1 -> simple("A ti", "Recomendaciones para ti")
            2 -> simple("Demo", "Prueba la Dynamic Island")
            else -> simple("Ajustes", "Ajustes generales")
        })
    }

    private fun simple(titulo: String, sub: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(48,64,48,48)
        addView(TextView(this@MainActivity).apply { text = titulo; textSize = 28f; setTextColor(Color.BLACK) })
        addView(TextView(this@MainActivity).apply { text = sub; textSize = 16f; setTextColor(Color.GRAY) })
    }

    private fun titulo(texto: String) = TextView(this).apply {
        text = texto; textSize = 17f; setTextColor(Color.BLACK); setPadding(0,28,0,10)
    }

    private fun tarjeta(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; background = fondo(Color.WHITE); setPadding(36,28,36,28)
        layoutParams = LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = 20 }
    }

    private fun interruptor(padre: LinearLayout, texto: String, clave: String, defecto: Boolean, alCambiar: (() -> Unit)? = null) {
        val fila = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        fila.addView(TextView(this).apply { text = texto; textSize = 16f; setTextColor(Color.BLACK); layoutParams = LinearLayout.LayoutParams(0,-2,1f) })
        fila.addView(Switch(this).apply {
            isChecked = prefs.getBoolean(clave, defecto)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean(clave, v).apply(); alCambiar?.invoke() }
        })
        padre.addView(fila)
    }

    private fun deslizador(padre: LinearLayout, texto: String, clave: String, min: Int, max: Int, defecto: Int) {
        val etiqueta = TextView(this).apply { textSize = 15f; setTextColor(Color.BLACK) }
        val valor = prefs.getInt(clave, defecto)
        etiqueta.text = "$texto: $valor"
        padre.addView(etiqueta)
        padre.addView(SeekBar(this).apply {
            this.max = max - min; progress = valor - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    etiqueta.text = "$texto: ${p + min}"
                    prefs.edit().putInt(clave, p + min).apply()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) { aplicarSiActiva() }
            })
        })
    }

    private fun home(): ScrollView {
        val lista = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40,56,40,40) }
        lista.addView(TextView(this).apply { text = "Hola 👋"; textSize = 30f; setTextColor(Color.BLACK) })
        lista.addView(TextView(this).apply {
            text = "Configura tu Dynamic Island a tu gusto"; textSize = 16f; setTextColor(Color.GRAY); setPadding(0,6,0,24)
        })
        lista.addView(TextView(this).apply {
            text = "●          ♪"; gravity = Gravity.CENTER; setTextColor(Color.WHITE); textSize = 18f
            background = fondo(Color.BLACK, 60f); setPadding(0,28,0,28)
            layoutParams = LinearLayout.LayoutParams(520,-2).apply { gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = 28 }
        })

        lista.addView(titulo("Dynamic Island"))
        val c1 = tarjeta()
        interruptor(c1, "Activar Dynamic Island", "activa", false) {
            if (prefs.getBoolean("activa", false)) aplicar() else stopService(Intent(this, NotchService::class.java))
        }
        lista.addView(c1)

        lista.addView(titulo("Permisos necesarios"))
        val c2 = tarjeta()
        c2.addView(Button(this).apply { text = "Mostrar sobre otras apps: Permitir"; setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) } })
        c2.addView(Button(this).apply { text = "Acceso a notificaciones: Permitir"; setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } })
        lista.addView(c2)

        lista.addView(titulo("Personalización de píldora"))
        val c3 = tarjeta()
        deslizador(c3, "Ancho", "ancho", 120, 300, 190)
        deslizador(c3, "Alto", "alto", 36, 80, 52)
        deslizador(c3, "Posición X", "x", -150, 150, 0)
        deslizador(c3, "Posición Y", "y", 0, 100, 6)
        interruptor(c3, "Bordes redondeados", "bordes", true) { aplicarSiActiva() }
        deslizador(c3, "Radio de bordes", "radio", 0, 50, 40)
        interruptor(c3, "Posición de cámara", "camara", false) { aplicarSiActiva() }
        deslizador(c3, "Posición de cámara X", "camaraX", -150, 150, 0)
        c3.addView(Button(this).apply { text = "Restablecer valores predeterminados"; setOnClickListener {
            prefs.edit().clear().apply(); recreate() } })
        lista.addView(c3)

        lista.addView(titulo("Actividades"))
        val c4 = tarjeta()
        interruptor(c4, "♪  Música", "actMusica", true)
        interruptor(c4, "◷  Temporizador", "actTemporizador", true)
        interruptor(c4, "◔  Cronómetro", "actCronometro", true)
        interruptor(c4, "🔔  Notificaciones", "actNotificaciones", true)
        lista.addView(c4)

        lista.addView(titulo("Estilo de píldora"))
        val c5 = tarjeta()
        deslizador(c5, "Opacidad", "opacidad", 30, 100, 100)
        deslizador(c5, "Grosor del borde", "grosorBorde", 0, 6, 0)
        interruptor(c5, "Mostrar título", "mostrarTitulo", true)
        interruptor(c5, "Mostrar contenido", "mostrarContenido", true)
        deslizador(c5, "Tamaño del icono", "tamIcono", 12, 40, 20)
        deslizador(c5, "Espaciado interno", "espaciado", 0, 32, 12)
        lista.addView(c5)

        return ScrollView(this).apply { addView(lista) }
    }

    private fun aplicarSiActiva() { if (prefs.getBoolean("activa", false)) aplicar() }

    private fun aplicar() {
        if (Settings.canDrawOverlays(this)) {
            stopService(Intent(this, NotchService::class.java))
            startService(Intent(this, NotchService::class.java))
        } else {
            Toast.makeText(this, "Primero permite Mostrar sobre otras apps", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
    }
}
