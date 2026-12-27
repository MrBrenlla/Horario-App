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

// Anel, marcas e agulla do reloxo.

/** Pista do anel (os aspectos Lucent e Cores). */
internal fun ClockScene.track() {
    if (nothing) {
        // en Nothing, a pista e as clases debúxanse máis abaixo como puntos
    } else if (lucent) {
        val dp0 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = sw * 0.16f; color = LINE; strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(0.1f, sw * 0.5f), 0f)
        }
        c.drawArc(oval, ang(S) - 90f, SP, false, dp0)
    } else c.drawArc(oval, ang(S) - 90f, SP, false, pa)
}

/** Arcos das clases (os aspectos Lucent e Cores). */
internal fun ClockScene.arcs() {
    gap?.let { (from, next) ->
        if (!nothing) {
            val g = Paint(pa).apply { color = RED; strokeWidth = sw * 0.25f; pathEffect = DashPathEffect(floatArrayOf(sw * 0.2f, sw * 0.3f), 0f) }
            c.drawArc(oval, ang(from) - 90f, ang(next.start) - ang(from), false, g)
        }
    }
    today.forEach {
        if (nothing) return@forEach
        pa.strokeWidth = if (nothing) sw * 0.8f else sw
        pa.color = if (nothing) (if (live && now >= it.start && now < it.end) RED else INK) else Colors.color(it.name)
        val a0 = ang(it.start.coerceIn(S, E)); val a1 = ang(it.end.coerceIn(S, E))
        if (it.other) pa.pathEffect = DashPathEffect(floatArrayOf(sw * 0.3f, sw * 0.3f), 0f)
        c.drawArc(oval, a0 - 89f, a1 - a0 - 2f, false, pa)
        pa.pathEffect = null
    }
}

/** Parte xa pasada do oco libre actual. */
private fun ClockScene.inGap(t: Int) = gap != null && t >= gap.first && t < now

/** Aspecto Nothing: puntos, raias ou arcos segundo Axustes › Personalizar. */
internal fun ClockScene.marks() {
    if (nothing) {
        val n = if (cshape == 1) 72 else 60
        val dr = m * 0.0105f
        val dot = paint(INK)
        val hollow = paint(INK).apply { style = Paint.Style.STROKE; strokeWidth = dr * 0.55f }
        val tick = paint(INK).apply { style = Paint.Style.STROKE; strokeWidth = dr * 0.9f; strokeCap = Paint.Cap.ROUND }
        val lineY = top + m * 0.93f
        val lineHalf = rad * 1.15f
        fun posAt(f: Float): FloatArray =
            if (line) floatArrayOf(cx - lineHalf + 2f * lineHalf * f, lineY, 0f, -1f)
            else {
                val a = Math.toRadians((A0 + SP * f).toDouble())
                val s0 = Math.sin(a).toFloat(); val c0 = Math.cos(a).toFloat()
                floatArrayOf(cx + rad * s0, cy - rad * c0, s0, -c0)
            }
        fun frac(t: Int) = (t - S).toFloat() / (E - S)
        fun withAlpha(col: Int, al: Int) = Color.argb(al, Color.red(col), Color.green(col), Color.blue(col))
        if (cmarks == 2) {
            val seg = paint(INK).apply { style = Paint.Style.STROKE; strokeWidth = dr * 1.8f }
            today.forEach { s ->
                val al = if (live && s.end <= now) 80 else 255
                seg.pathEffect = if (s.other) DashPathEffect(floatArrayOf(dr * 1.6f, dr * 1.6f), 0f) else null
                fun part(t0: Int, t1: Int, col: Int) {
                    if (t1 <= t0) return
                    seg.color = withAlpha(col, al)
                    if (line) { val p0 = posAt(frac(t0)); val p1 = posAt(frac(t1)); c.drawLine(p0[0], p0[1], p1[0], p1[1], seg) }
                    else { val a0 = A0 + SP * frac(t0); val a1 = A0 + SP * frac(t1); c.drawArc(oval, a0 - 90f, a1 - a0, false, seg) }
                }
                if (live && s === cur) { part(s.start, now, RED); part(now, s.end, INK) } else part(s.start, s.end, INK)
            }
        } else {
            for (i in 0 until n) {
                val f = if (cshape == 1 && !line) i.toFloat() / n else i.toFloat() / (n - 1)
                val t = S + (((i + 0.5f) / n) * (E - S)).toInt()
                val p = posAt(f)
                val slot = today.firstOrNull { s -> t >= s.start && t < s.end }
                if (cmarks == 1) {
                    val len = if (slot == null) dr * 1.4f else if (slot.other) dr * 2.0f else dr * 3.4f
                    tick.color = if (slot == null) (if (inGap(t)) RED else LINE) else {
                        val bc = if (live && slot === cur && t < now) RED else INK
                        withAlpha(bc, if (live && slot.end <= now) 80 else 255)
                    }
                    c.drawLine(p[0] - p[2] * len / 2f, p[1] - p[3] * len / 2f, p[0] + p[2] * len / 2f, p[1] + p[3] * len / 2f, tick)
                } else {
                    if (slot == null) { dot.color = if (inGap(t)) RED else LINE; c.drawCircle(p[0], p[1], dr * 0.45f, dot); continue }
                    val bc = if (live && slot === cur && t < now) RED else INK
                    val col = withAlpha(bc, if (live && slot.end <= now) 80 else 255)
                    if (slot.other) { hollow.color = col; c.drawCircle(p[0], p[1], dr * 0.85f, hollow) }
                    else { dot.color = col; c.drawCircle(p[0], p[1], dr, dot) }
                }
            }
        }
        if (live && now in S..E) {
            val p = posAt(frac(now))
            if (cmarks == 1) {
                tick.color = RED
                c.drawLine(p[0] - p[2] * dr * 2.8f, p[1] - p[3] * dr * 2.8f, p[0] + p[2] * dr * 2.8f, p[1] + p[3] * dr * 2.8f, tick)
            } else {
                val mk = paint(RED).apply { style = Paint.Style.STROKE; strokeWidth = dr * 0.6f }
                c.drawCircle(p[0], p[1], dr * 2.1f, mk)
            }
        }
    }
}

/** Agulla e punto da hora actual (os aspectos Lucent e Cores). */
internal fun ClockScene.hand() {
    if (live && !nothing) {
        val a = Math.toRadians(ang(now.coerceIn(S, E)).toDouble())
        val x = cx + (rad * Math.sin(a)).toFloat(); val y = cy - (rad * Math.cos(a)).toFloat()
        val lp = paint(if (lucent) RED else INK).apply { style = Paint.Style.STROKE; strokeWidth = m * 0.012f; strokeCap = Paint.Cap.ROUND }
        if (!nothing) c.drawLine(cx + (x - cx) * 0.62f, cy + (y - cy) * 0.62f, x, y, lp)
        c.drawCircle(x, y, sw * (if (nothing) 0.6f else 0.42f), paint(if (lucent || nothing || system) RED else INK))
    }
}
