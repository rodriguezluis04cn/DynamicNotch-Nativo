package com.dynamicnotch.nativeapp

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class NotchService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var island: TextView
    private var expanded = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        island = TextView(this).apply {
            text = "●"
            setTextColor(Color.WHITE)
            textSize = 14f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 100f
            }
            setOnClickListener {
                expanded = !expanded
                text = if (expanded) "Hola 👋 DynamicNotch" else "●"
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            110,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 30
        }

        island.setPadding(70, 0, 70, 0)
        windowManager.addView(island, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::island.isInitialized) {
            windowManager.removeView(island)
        }
    }
}
