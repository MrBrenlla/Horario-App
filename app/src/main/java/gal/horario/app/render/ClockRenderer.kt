package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.INK
import gal.horario.app.Look.MUT
import gal.horario.app.Look.LINE
import gal.horario.app.Look.lucent
import gal.horario.app.Look.system
import gal.horario.app.Look.nothing
import gal.horario.app.Look.title
import gal.horario.app.Look.days
import gal.horario.app.Look.HL
import gal.horario.app.Look.RED
import gal.horario.app.Look.cshape
import gal.horario.app.Look.cmarks
import gal.horario.app.Look.showNext

/** Widget Reloxo do día. A pista/marcas, o centro, a liña "Seguinte" e a lista debúxanse en ClockMarks, ClockCenter e ClockList. */
object ClockRenderer {
    fun draw(w: Int, h: Int, items: List<Item>, day: Int, now: Int, live: Boolean, dow: Int,
             rule: Rule = { _, i -> i }): Bitmap =
        ClockScene(w, h, items, day, now, live, dow, rule).render()
}

internal class ClockScene(
    val w: Int, val h: Int, val items: List<Item>, val day: Int, val now: Int, val live: Boolean, val dow: Int,
    val rule: Rule
) {
    private val range = scheduleRange(items)
    val S = range.first
    val E = range.second
    private val bc = baseBitmap(w, h)
    val b: Bitmap = bc.first
    val c: Canvas = bc.second
        val tall = h > w * 1.3f
        val wide = w > h * 1.45f
        val m = when { tall -> w.toFloat(); wide -> h / 1.16f; else -> minOf(w.toFloat(), h / 1.16f) }
        val top = if (tall) 0f else (h - m * 1.16f) / 2f
        val cx = if (wide) m / 2f else w / 2f
        val line = nothing && cshape == 3
        val A0 = when (cshape) { 1 -> 0f; 2 -> -90f; else -> -150f }
        val SP = when (cshape) { 1 -> 360f; 2 -> 180f; else -> 300f }
        val cy = top + m * (if (cshape == 2 && !line) 0.62f else 0.5f)
        val rad = m * 0.35f; val sw = m * 0.085f
        val oval = RectF(cx - rad, cy - rad, cx + rad, cy + rad)
        fun ang(x: Int) = A0 + (x - S) / (E - S).toFloat() * SP
        val pa = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = sw; color = LINE }
        private val planned = items.filter { it.day == day }
        val today = (if (live) planned.mapNotNull { rule(0, it) } else planned).sortedBy { it.start }
        val holiday = live && today.isEmpty() && planned.isNotEmpty()
        val gap = if (live) Timeline.gap(today, now) else null
        val cur: Item? = if (live) today.firstOrNull { now >= it.start && now < it.end } else null

    fun render(): Bitmap {
        track(); arcs(); marks(); hand(); center(); nextStrip(); list()
        return b
    }
}
