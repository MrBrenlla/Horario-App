package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.INK
import gal.horario.app.Look.MUT
import gal.horario.app.Look.lucent
import gal.horario.app.Look.system
import gal.horario.app.Look.nothing
import gal.horario.app.Look.px
import gal.horario.app.Look.days
import gal.horario.app.Look.RED

object NextCardRenderer {
    /** Tarxeta pequena: só a clase actual (co tempo que queda) ou a seguinte (coa súa hora). */
    fun draw(w: Int, h: Int, items: List<Item>, dow: Int, now: Int): Bitmap {
        val (b, c) = baseBitmap(w, h)
        val u = px
        val pad = 14f * u
        val today = if (dow in days && !Look.off) items.filter { it.day == dow } else emptyList()
        val cur = today.firstOrNull { now >= it.start && now < it.end }
        val nx = if (cur == null) Timeline.nextItem(items, dow, now, days, Look.offIn) else null
        val it0: Item? = cur ?: nx?.first
        if (it0 == null) {
            val tp = paint(INK).apply { typeface = Fonts.bold; textAlign = Paint.Align.CENTER }
            fit(tp, str(R.string.no_classes), w - 2 * pad, h * 0.2f)
            c.drawText(str(R.string.no_classes), w / 2f, h / 2f + tp.textSize * 0.35f, tp)
            return b
        }
        val lab = paint(MUT).apply { typeface = Fonts.regular; textSize = (h * 0.11f).coerceIn(9f * u, 12f * u) }
        val label = if (cur != null) str(R.string.label_now) else when (nx!!.second) {
            0 -> str(R.string.label_next)
            1 -> str(R.string.label_tomorrow)
            else -> str(R.string.label_next_day, (if (nx.second < 7) Look.res.getStringArray(R.array.days_short)[nx.first.day] else Holidays.short(nx.second)).uppercase())
        }
        var lx = pad
        if (cur != null && (nothing || lucent || system)) { c.drawCircle(pad + 3.5f * u, pad + lab.textSize * 0.45f, 3.5f * u, paint(RED)); lx = pad + 12f * u }
        c.drawText(label, lx, pad + lab.textSize * 0.85f, lab)
        val tsz = (h * 0.26f).coerceIn(14f * u, 34f * u)
        val tp = paint(INK).apply { typeface = if (nothing) Fonts.dot else Fonts.bold; textSize = tsz }
        val tt = if (cur != null) { val l = cur.end - now; if (l >= 60) str(R.string.hours_minutes, l / 60, l % 60) else str(R.string.minutes_short, l) } else fmtTime(it0.start)
        fit(tp, tt, w - 2 * pad, tsz)
        c.drawText(tt, pad, h - pad, tp)
        val top = pad + lab.textSize * 1.5f
        val bot = h - pad - tp.textSize * 1.3f
        if (bot - top > 14f * u) {
            c.drawRoundRect(RectF(pad, top, pad + 4f * u, bot), 2f * u, 2f * u, paint(Colors.color(it0.name)))
            val ip = paint(INK)
            cellText(c, ip, RectF(pad + 11f * u, top, w - pad, bot), it0.name,
                listOf(detailOf(it0), roomOf(it0)).filter { s -> s.isNotEmpty() }, minOf((bot - top) * 0.5f, 26f * u), true)
        }
        return b
    }
}
