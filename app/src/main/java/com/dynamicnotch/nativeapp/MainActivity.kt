package com.dynamicnotch.nativeapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val textView = findViewById<TextView>(R.id.textView)
        textView.text = "Tócame para activar la isla"

        textView.setOnClickListener {
            if (Settings.canDrawOverlays(this)) {
                startService(Intent(this, NotchService::class.java))
                Toast.makeText(this, "Isla activada, sal de la app", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Activa el permiso y vuelve", Toast.LENGTH_LONG).show()
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        }
    }
}
