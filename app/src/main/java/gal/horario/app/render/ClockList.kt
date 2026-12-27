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

// Lista lateral das clases de hoxe.

/** Lista das clases de hoxe (só nos widgets altos ou anchos). */
internal fun ClockScene.list() {
    if (tall || wide) {
        val pad = m * 0.06f
        val rg = if (tall) RectF(pad, m * 1.16f, w - pad, h - pad) else RectF(m * 0.98f, pad, w - pad, h - pad)
        val shown = if (live) today.filter { it.end > now } else today
        val ts = m * 0.07f; val rowH = ts * 2.3f
        val max = (rg.height() / rowH).toInt()
        val np = paint(MUT).apply { textSize = ts }
        if (shown.isEmpty()) c.drawText(str(term(R.string.no_more_today)), rg.left + 6f, rg.top + ts * 1.4f, np)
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
