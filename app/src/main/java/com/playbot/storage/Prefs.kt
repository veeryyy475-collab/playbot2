package com.playbot.storage

import android.content.Context

class Prefs(context: Context) {
    private val p = context.getSharedPreferences("playbot_settings", Context.MODE_PRIVATE)
    var darkTheme: Boolean
        get() = p.getBoolean("dark_theme", true)
        set(value) { p.edit().putBoolean("dark_theme", value).apply() }
    var overlayEnabled: Boolean
        get() = p.getBoolean("overlay_enabled", false)
        set(value) { p.edit().putBoolean("overlay_enabled", value).apply() }
    var joystickSize: Int
        get() = p.getInt("joystick_size", 160)
        set(value) { p.edit().putInt("joystick_size", value.coerceIn(110, 260)).apply() }
    var joystickAlpha: Int
        get() = p.getInt("joystick_alpha", 190)
        set(value) { p.edit().putInt("joystick_alpha", value.coerceIn(60, 255)).apply() }
}
