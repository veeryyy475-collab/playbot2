package com.playbot.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import com.playbot.storage.Prefs
import kotlin.math.abs

class VirtualJoystick(context: Context, private val prefs: Prefs) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var lastRawX = 0f
    private var lastRawY = 0f
    private var movingWindow = false
    var onMoveWindow: ((Int, Int) -> Unit)? = null
    private val alphaValue get() = prefs.joystickAlpha

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        paint.color = 0xAA20232A.toInt(); paint.alpha = alphaValue
        canvas.drawRoundRect(RectF(w*.29f,h*.03f,w*.71f,h*.97f), w*.16f, w*.16f, paint)
        canvas.drawRoundRect(RectF(w*.03f,h*.29f,w*.97f,h*.71f), w*.16f, w*.16f, paint)
        paint.color = 0xFFE7E9EF.toInt(); paint.alpha = (alphaValue * .95f).toInt()
        canvas.drawCircle(cx, cy, w*.13f, paint)
        paint.color = 0xFF252832.toInt(); paint.textAlign = Paint.Align.CENTER; paint.textSize = w*.19f; paint.alpha = 255
        canvas.drawText("▲", cx, h*.25f, paint)
        canvas.drawText("▼", cx, h*.84f, paint)
        canvas.drawText("◀", w*.25f, cy+w*.065f, paint)
        canvas.drawText("▶", w*.75f, cy+w*.065f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastRawX = event.rawX; lastRawY = event.rawY
                movingWindow = event.x < width*.25f && event.y < height*.25f
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (movingWindow) {
                    val dx = (event.rawX-lastRawX).toInt(); val dy = (event.rawY-lastRawY).toInt()
                    if (abs(dx)+abs(dy) > 0) onMoveWindow?.invoke(dx,dy)
                    lastRawX = event.rawX; lastRawY = event.rawY
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> return true
        }
        return true
    }
}
