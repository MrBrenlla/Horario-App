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

/** Widget Reloxo do día. A pista/marcas, o centro, a liña "Seguinte" e a lista debúxanse en métodos separados. */
object ClockRenderer {
    fun draw(w: Int, h: Int, items: List<Item>, day: Int, now: Int, live: Boolean, dow: Int,
             rule: Rule = { _, i -> i }): Bitmap =
        ClockScene(w, h, items, day, now, live, dow, rule).render()
}

private class ClockScene(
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

    /** Pista do anel (os aspectos Lucent e Cores). */
    private fun track() {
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
    private fun arcs() {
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

    /** Aspecto Nothing: puntos, raias ou arcos segundo Axustes › Personalizar. */
    private fun marks() {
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
    private fun hand() {
        if (live && !nothing) {
            val a = Math.toRadians(ang(now.coerceIn(S, E)).toDouble())
            val x = cx + (rad * Math.sin(a)).toFloat(); val y = cy - (rad * Math.cos(a)).toFloat()
            val lp = paint(if (lucent) RED else INK).apply { style = Paint.Style.STROKE; strokeWidth = m * 0.012f; strokeCap = Paint.Cap.ROUND }
            if (!nothing) c.drawLine(cx + (x - cx) * 0.62f, cy + (y - cy) * 0.62f, x, y, lp)
            c.drawCircle(x, y, sw * (if (nothing) 0.6f else 0.42f), paint(if (lucent || nothing || system) RED else INK))
        }
    }

    /** Texto do centro: materia actual, tempo que queda, aula. */
    /** Parte xa pasada do oco libre actual. */
    private fun inGap(t: Int) = gap != null && t >= gap.first && t < now

    /** Recreo ou oco: conta atrás ata a seguinte sesión. */
    private fun gapCenter(next: Item) {
        val p = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
        fit(p, str(R.string.free), rad * 1.4f, rad * 0.24f)
        c.drawText(str(R.string.free), cx, cy - rad * 0.32f, p)
        val left = next.start - now
        val time = if (left >= 60) str(R.string.hours_minutes, left / 60, left % 60) else str(R.string.minutes_short, left)
        val big = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = if (nothing) Fonts.dot else Fonts.bold }
        fit(big, time, rad * 1.45f, rad * 0.5f)
        c.drawText(time, cx, cy + rad * 0.2f, big)
        val sp = paint(MUT).apply { textAlign = Paint.Align.CENTER }
        val name = shortName(sp, next.name, rad * 1.4f, rad * 0.17f)
        fit(sp, name, rad * 1.4f, rad * 0.17f)
        c.drawText(name, cx, cy + rad * 0.52f, sp)
    }

    private fun center() {
        gap?.let { gapCenter(it.second); return }
        if (nothing) {
            val tp = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
            val sp = paint(MUT).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.regular }
            if (cur != null) {
                val left = cur.end - now
                val lt = if (left >= 60) str(R.string.hours_minutes, left / 60, left % 60) else str(R.string.minutes_short, left)
                val name = shortName(tp, cur.name, rad * 1.4f, rad * 0.26f)
                fit(tp, name, rad * 1.4f, rad * 0.26f)
                c.drawText(name, cx, cy - rad * 0.28f, tp)
                val dp1 = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.dot }
                fit(dp1, lt, rad * 1.45f, rad * 0.55f)
                c.drawText(lt, cx, cy + rad * 0.42f, dp1)
                val rl = roomOf(cur)
                if (rl.isNotEmpty()) { sp.textSize = rad * 0.15f; c.drawText(rl, cx, cy + rad * 0.74f, sp) }
            } else {
                val ttl = when {
                    holiday -> str(R.string.no_classes)
                    live && now < S -> str(R.string.before_class)
                    live && now >= E -> str(R.string.finished)
                    live -> str(R.string.free)
                    else -> Look.res.getQuantityString(R.plurals.classes, today.size, today.size)
                }
                fit(tp, ttl, rad * 1.5f, rad * 0.3f)
                sp.textSize = rad * 0.16f
                c.drawText(if (live) str(R.string.now) else Look.res.getStringArray(R.array.days_long)[day], cx, cy - rad * 0.4f, sp)
                c.drawText(ttl, cx, cy + tp.textSize * 0.3f, tp)
            }
        } else {
        val tp = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
        val sp = paint(MUT).apply { textAlign = Paint.Align.CENTER }
        val title = when {
            cur != null -> shortName(tp, cur.name, rad * 1.5f, rad * 0.3f)
            holiday -> str(R.string.no_classes)
            live && now < S -> str(R.string.before_class)
            live && now >= E -> str(R.string.finished)
            live -> str(R.string.free)
            else -> Look.res.getQuantityString(R.plurals.classes, today.size, today.size)
        }
        fit(tp, title, rad * 1.5f, rad * 0.3f)
        sp.textSize = rad * 0.16f
        c.drawText(if (live) str(R.string.now) else Look.res.getStringArray(R.array.days_long)[day], cx, cy - rad * 0.5f, sp)
        c.drawText(title, cx, cy - rad * 0.1f + tp.textSize * 0.3f, tp)
        if (cur != null) {
            val info = listOf(roomOf(cur), str(R.string.minutes_left, cur.end - now)).filter { s -> s.isNotEmpty() }.joinToString(" · ")
            fit(sp, info, rad * 1.4f, rad * 0.16f)
            c.drawText(info, cx, cy + rad * 0.27f, sp)
        }
        }
    }

    /** Liña "Seguinte · ..." debaixo do reloxo. */
    private fun nextStrip() {
        val nextS = Timeline.nextItem(items, dow, now, days, rule)
        if (showNext && nextS != null) {
            val (ni, k) = nextS
            val pre = when (k) { 0 -> ""; 1 -> str(R.string.tomorrow_short) + " "; else -> Holidays.dayName(Look.res, k, ni.day) + " " }
            val rl = roomOf(ni)
            fun line(n: String) = str(R.string.next_line, "$pre${fmtTime(ni.start)} $n") + (if (rl.isEmpty()) "" else " · $rl")
            val np2 = paint(INK).apply { textAlign = Paint.Align.CENTER }
            val maxW = (if (wide) m else w.toFloat()) * 0.94f
            val full = line(ni.name)
            val txt = if (shortName(np2, full, maxW, m * 0.065f) == full) full else line(abbreviate(ni.name))
            fit(np2, txt, maxW, m * 0.065f)
            c.drawText(txt, cx, top + m * 1.1f, np2)
        }

    }

    /** Lista das clases de hoxe (só nos widgets altos ou anchos). */
    private fun list() {
        if (tall || wide) {
            val pad = m * 0.06f
            val rg = if (tall) RectF(pad, m * 1.16f, w - pad, h - pad) else RectF(m * 0.98f, pad, w - pad, h - pad)
            val shown = if (live) today.filter { it.end > now } else today
            val ts = m * 0.07f; val rowH = ts * 2.3f
            val max = (rg.height() / rowH).toInt()
            val np = paint(MUT).apply { textSize = ts }
            if (shown.isEmpty()) c.drawText(str(R.string.no_more_today), rg.left + 6f, rg.top + ts * 1.4f, np)
            var y = rg.top
            shown.take(max).forEach {
                val isCur = live && now >= it.start && now < it.end
                if (isCur) c.drawRoundRect(rg.left, y, rg.right, y + rowH - 4f, 14f, 14f, paint(HL))
                c.drawRoundRect(rg.left + 8f, y + rowH * 0.18f, rg.left + 14f, y + rowH - rowH * 0.18f - 4f, 4f, 4f, paint(Colors.color(it.name)))
                val base = y + rowH / 2f + ts * 0.3f
                np.textSize = ts * 0.78f
                c.drawText(fmtTime(it.start), rg.left + 32f, base, np)
                val nx = rg.left + 32f + ts * 3.1f
                val nm = paint(INK).apply { typeface = (if (it.other) Fonts.boldItalic else Fonts.bold) }
                val name = shortName(nm, it.name, rg.right - nx - 6f, ts)
                fit(nm, name, rg.right - nx - 6f, ts)
                c.drawText(name, nx, base, nm)
                val sub = listOf(detailOf(it), roomOf(it)).filter { s -> s.isNotEmpty() }.joinToString(" · ")
                if (sub.isNotEmpty()) {
                    val dx = nx + nm.measureText(name) + ts * 0.5f
                    val room = rg.right - dx - 6f
                    if (room > ts * 2) {
                        val dp = paint(MUT)
                        fit(dp, sub, room, ts * 0.72f)
                        c.drawText(sub, dx, base, dp)
                    }
                }
                y += rowH
            }
        }
    }
}
