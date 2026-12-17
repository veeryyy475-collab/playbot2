package com.playbot.overlay

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import com.playbot.storage.Prefs

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var joystick: VirtualJoystick? = null
    private lateinit var params: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = Prefs(this)
        val size = (prefs.joystickSize * resources.displayMetrics.density).toInt()
        params = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = resources.displayMetrics.heightPixels / 2
        }
        joystick = VirtualJoystick(this, prefs).apply {
            onMoveWindow = { dx, dy ->
                params.x += dx
                params.y += dy
                try { wm.updateViewLayout(this, params) } catch (_: Exception) { }
            }
        }
        wm.addView(joystick, params)
    }

    override fun onDestroy() {
        joystick?.let { try { wm.removeView(it) } catch (_: Exception) { } }
        joystick = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
