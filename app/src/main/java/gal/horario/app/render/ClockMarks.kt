package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.INK
import gal.horario.app.Look.LINE
import gal.horario.app.Look.lucent
import gal.horario.app.Look.nothing
import gal.horario.app.Look.RED
import gal.horario.app.Look.cshape
import gal.horario.app.Look.cmarks

// Anel, marcas e agulla do reloxo.

/** Pista do anel (os aspectos Lucent e Cores). */
internal fun ClockScene.track() {
    if (useMarks) return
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
        if (!useMarks) {
            val g = Paint(pa).apply { color = RED; strokeWidth = sw * 0.25f; pathEffect = DashPathEffect(floatArrayOf(sw * 0.2f, sw * 0.3f), 0f) }
            c.drawArc(oval, ang(from) - 90f, ang(next.start) - ang(from), false, g)
        }
    }
    today.forEach {
        if (useMarks) return@forEach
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
    if (!useMarks) return
    val size = m * 0.0105f // radio dun punto; o resto das marcas escálase con el
    when (cmarks) {
        2 -> markArcs(size)
        1 -> forEachStep { i -> dash(i, size) }
        else -> forEachStep { i -> dot(i, size) }
    }
    if (live && now in S..E) markNow(size)
}

/** Posición e dirección cara fóra (x, y, dx, dy) dun punto do percorrido, de 0 a 1. */
private fun ClockScene.posAt(f: Float): FloatArray {
    if (line) {
        val half = rad * 1.15f
        return floatArrayOf(cx - half + 2f * half * f, top + m * 0.93f, 0f, -1f)
    }
    val a = Math.toRadians((A0 + SP * f).toDouble())
    val sin = Math.sin(a).toFloat(); val cos = Math.cos(a).toFloat()
    return floatArrayOf(cx + rad * sin, cy - rad * cos, sin, -cos)
}

private fun ClockScene.frac(t: Int) = (t - S).toFloat() / (E - S)

/** Cor dunha marca: acento no xa pasado da sesión en curso; apagada se a sesión rematou. */
private fun ClockScene.markColor(slot: Item, t: Int): Int {
    val base = if (live && slot === cur && t < now) RED else tone(slot)
    val alpha = if (live && slot.end <= now) 80 else 255
    return Color.argb(alpha, Color.red(base), Color.green(base), Color.blue(base))
}

/** Un punto do percorrido: a súa posición, o minuto que representa e a sesión que o ocupa. */
private class Mark(val p: FloatArray, val t: Int, val slot: Item?)

private fun ClockScene.forEachStep(draw: (Mark) -> Unit) {
    val n = if (cshape == 1) 72 else 60
    for (i in 0 until n) {
        val f = if (cshape == 1 && !line) i.toFloat() / n else i.toFloat() / (n - 1)
        val t = S + (((i + 0.5f) / n) * (E - S)).toInt()
        draw(Mark(posAt(f), t, today.firstOrNull { t >= it.start && t < it.end }))
    }
}

private fun ClockScene.stroke(color: Int, width: Float) =
    paint(color).apply { style = Paint.Style.STROKE; strokeWidth = width }

private fun ClockScene.dash(mark: Mark, size: Float) {
    val slot = mark.slot
    val half = size * (if (slot == null) 0.7f else if (slot.other) 1f else 1.7f)
    val color = if (slot != null) markColor(slot, mark.t) else if (inGap(mark.t)) RED else LINE
    val tick = stroke(color, size * 0.9f).apply { strokeCap = Paint.Cap.ROUND }
    radial(mark.p, half, tick)
}

private fun ClockScene.radial(p: FloatArray, half: Float, paint: Paint) =
    c.drawLine(p[0] - p[2] * half, p[1] - p[3] * half, p[0] + p[2] * half, p[1] + p[3] * half, paint)

private fun ClockScene.dot(mark: Mark, size: Float) {
    val slot = mark.slot
    val p = mark.p
    when {
        slot == null -> c.drawCircle(p[0], p[1], size * 0.45f, paint(if (inGap(mark.t)) RED else LINE))
        slot.other -> c.drawCircle(p[0], p[1], size * 0.85f, stroke(markColor(slot, mark.t), size * 0.55f))
        else -> c.drawCircle(p[0], p[1], size, paint(markColor(slot, mark.t)))
    }
}

private fun ClockScene.markArcs(size: Float) {
    val seg = stroke(INK, size * 1.8f)
    today.forEach { s ->
        val alpha = if (live && s.end <= now) 80 else 255
        seg.pathEffect = if (s.other) DashPathEffect(floatArrayOf(size * 1.6f, size * 1.6f), 0f) else null
        fun part(t0: Int, t1: Int, color: Int) {
            if (t1 <= t0) return
            seg.color = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
            if (line) {
                val a = posAt(frac(t0)); val b = posAt(frac(t1))
                c.drawLine(a[0], a[1], b[0], b[1], seg)
            } else c.drawArc(oval, A0 + SP * frac(t0) - 90f, SP * (frac(t1) - frac(t0)), false, seg)
        }
        if (live && s === cur) { part(s.start, now, RED); part(now, s.end, tone(s)) } else part(s.start, s.end, tone(s))
    }
}

private fun ClockScene.markNow(size: Float) {
    val p = posAt(frac(now))
    if (cmarks == 1) radial(p, size * 2.8f, stroke(RED, size * 0.9f).apply { strokeCap = Paint.Cap.ROUND })
    else c.drawCircle(p[0], p[1], size * 2.1f, stroke(RED, size * 0.6f))
}

/** Agulla e punto da hora actual (os aspectos Lucent e Cores). */
internal fun ClockScene.hand() {
    if (live && !useMarks) {
        val a = Math.toRadians(ang(now.coerceIn(S, E)).toDouble())
        val x = cx + (rad * Math.sin(a)).toFloat(); val y = cy - (rad * Math.cos(a)).toFloat()
        val lp = paint(RED).apply { style = Paint.Style.STROKE; strokeWidth = m * 0.012f; strokeCap = Paint.Cap.ROUND }
        if (!nothing) c.drawLine(cx + (x - cx) * 0.62f, cy + (y - cy) * 0.62f, x, y, lp)
        c.drawCircle(x, y, sw * (if (nothing) 0.6f else 0.42f), paint(RED))
    }
}

/** Cor dunha sesión nas marcas: monocromo no minimalista, a da materia no resto. */
private fun ClockScene.tone(s: Item) = if (nothing) INK else Colors.color(s.name)
