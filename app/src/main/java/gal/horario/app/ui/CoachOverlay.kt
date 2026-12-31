package gal.horario.app

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.widget.FrameLayout

/** Capa que escurece a pantalla agás un oco sobre o control explicado. Intercepta todos os toques. */
class CoachOverlay(act: Activity, private val accent: Int) : FrameLayout(act) {
    private var hole = RectF()
    private var onHole: (() -> Unit)? = null
    private val dim = Paint().apply { color = Color.argb(200, 0, 0, 0) }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = accent }
    private val radius = 20f * resources.displayMetrics.density

    init { setWillNotDraw(false); isClickable = true; padForSystemBars() }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); requestApplyInsets() }

    fun focus(area: RectF, tap: (() -> Unit)?) {
        hole = area; onHole = tap
        ring.strokeWidth = 2f * resources.displayMetrics.density
        invalidate()
    }

    override fun onDraw(c: Canvas) {
        val path = Path().apply {
            fillType = Path.FillType.EVEN_ODD
            addRect(0f, 0f, width.toFloat(), height.toFloat(), Path.Direction.CW)
            addRoundRect(hole, radius, radius, Path.Direction.CW)
        }
        c.drawPath(path, dim)
        c.drawRoundRect(hole, radius, radius, ring)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_UP && hole.contains(e.x, e.y)) onHole?.invoke()
        return true
    }
}
