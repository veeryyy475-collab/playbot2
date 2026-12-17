package com.playbot

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.playbot.overlay.OverlayService
import com.playbot.storage.Prefs

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private var dark = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dark = Prefs(this).darkTheme
        buildUi()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateStatus()
    }

    private fun buildUi() {
        val prefs = Prefs(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
        }
        applyTheme()

        val brand = TextView(this).apply {
            text = "◈  Playbot"
            textSize = 28f
            gravity = Gravity.START
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        root.addView(brand, matchWrap())

        val spacer = View(this)
        root.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))

        val launch = Button(this).apply {
            text = if (prefs.overlayEnabled) "ОСТАНОВИТЬ" else "ЗАПУСТИТЬ"
            textSize = 18f
            setOnClickListener { toggleOverlay() }
        }
        root.addView(launch, LinearLayout.LayoutParams(-1, dp(58)))

        val settings = Button(this).apply {
            text = "Настройки"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"))
                startActivity(intent)
            }
        }
        root.addView(settings, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(14) })

        val theme = Button(this).apply {
            text = "Тема: ${if (dark) "чёрная" else "белая"}"
            setOnClickListener {
                dark = !dark
                prefs.darkTheme = dark
                buildUi()
            }
        }
        root.addView(theme, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })

        val save = Button(this).apply {
            text = "Сохранить настройки"
            setOnClickListener {
                prefs.overlayEnabled = prefs.overlayEnabled
                Toast.makeText(this@MainActivity, "Настройки сохранены", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(save, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })

        status = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, 0)
        }
        root.addView(status, matchWrap())
        val bottom = View(this)
        root.addView(bottom, LinearLayout.LayoutParams(1, 0, 1f))
        setContentView(root)
        updateStatus()
    }

    private fun toggleOverlay() {
        if (Prefs(this).overlayEnabled) {
            stopService(Intent(this, OverlayService::class.java))
            Prefs(this).overlayEnabled = false
            Toast.makeText(this, "Крестик выключен", Toast.LENGTH_SHORT).show()
        } else if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this, "Разреши Playbot отображаться поверх других приложений", Toast.LENGTH_LONG).show()
        } else {
            startService(Intent(this, OverlayService::class.java))
            Prefs(this).overlayEnabled = true
        }
        buildUi()
    }

    private fun updateStatus() {
        val overlay = if (Settings.canDrawOverlays(this)) "Разрешение поверх окон: есть" else "Разрешение поверх окон: нет"
        status.text = "$overlay\nСервис касаний включается отдельно в настройках специальных возможностей Android."
    }

    private fun applyTheme() {
        root.setBackgroundColor(if (dark) Color.rgb(16,17,20) else Color.rgb(247,247,250))
        root.setTextColorCompat(if (dark) Color.WHITE else Color.BLACK)
    }

    private fun LinearLayout.setTextColorCompat(color: Int) {
        for (i in 0 until childCount) (getChildAt(i) as? TextView)?.setTextColor(color)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}
