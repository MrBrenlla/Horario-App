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

// Textos do centro do reloxo e liña «Seguinte».

/** Recreo ou oco: conta atrás ata a seguinte sesión. */
private fun ClockScene.gapCenter(next: Item) {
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

/** Texto do centro: materia actual, tempo que queda, aula. */
internal fun ClockScene.center() {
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
                holiday -> str(term(R.string.no_classes))
                live && now < S -> str(term(R.string.before_class))
                live && now >= E -> str(R.string.finished)
                live -> str(R.string.free)
                else -> Look.res.getQuantityString(term(R.plurals.classes), today.size, today.size)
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
        holiday -> str(term(R.string.no_classes))
        live && now < S -> str(term(R.string.before_class))
        live && now >= E -> str(R.string.finished)
        live -> str(R.string.free)
        else -> Look.res.getQuantityString(term(R.plurals.classes), today.size, today.size)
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
internal fun ClockScene.nextStrip() {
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
