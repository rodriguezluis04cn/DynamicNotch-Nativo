package com.dynamicnotch.nativeapp

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class NotchService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private var expanded = false
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun pill(): GradientDrawable {
        val prefs = getSharedPreferences("isla", MODE_PRIVATE)
        val radio = if (prefs.getBoolean("bordes", true)) prefs.getInt("radio", 40) else 0
        return GradientDrawable().apply {
            setColor(Color.BLACK)
            alpha = (prefs.getInt("opacidad", 100) * 255 / 100)
            cornerRadius = dp(radio).toFloat()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("isla", MODE_PRIVATE)
        val ancho = prefs.getInt("ancho", 190)
        val alto = prefs.getInt("alto", 52)

        val mainPill = TextView(this).apply {
            text = "●          ♪"; setTextColor(Color.WHITE); textSize = 16f
            gravity = Gravity.CENTER; background = pill()
            layoutParams = LinearLayout.LayoutParams(dp(ancho), dp(alto))
        }
        val sidePill = TextView(this).apply {
            text = "●●"; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            background = pill(); visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(dp(78), dp(alto)).apply { leftMargin = dp(8) }
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            addView(mainPill); addView(sidePill)
        }
        val panel = TextView(this).apply {
            text = "Hola 👋\nDynamicNotch"; setTextColor(Color.WHITE); textSize = 20f
            gravity = Gravity.CENTER; background = pill(); visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(dp(320), dp(140)).apply { topMargin = dp(8) }
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            addView(row); addView(panel)
        }
        mainPill.setOnClickListener {
            expanded = !expanded
            panel.visibility = if (expanded) View.VISIBLE else View.GONE
        }
        val xExtra = if (prefs.getBoolean("camara", false)) prefs.getInt("camaraX", 0) else 0
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = dp(prefs.getInt("x", 0) + xExtra)
            y = dp(prefs.getInt("y", 6))
        }
        wm.addView(root, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::root.isInitialized) wm.removeView(root)
    }
}
