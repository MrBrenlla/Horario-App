package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.INK
import gal.horario.app.Look.MUT
import gal.horario.app.Look.LINE
import gal.horario.app.Look.DARK
import gal.horario.app.Look.lucent
import gal.horario.app.Look.contrast
import gal.horario.app.Look.nothing
import gal.horario.app.Look.days
import gal.horario.app.Look.dark
import gal.horario.app.Look.SH
import gal.horario.app.Look.RED

/** Horario semanal: elixe o debuxante segundo o aspecto. */
object ScheduleRenderer {
    fun draw(w: Int, h: Int, items: List<Item>, today: Int, now: Int): Bitmap =
        if (nothing) ScheduleNothing.draw(w, h, items, today, now) else ScheduleClassic.draw(w, h, items, today, now)
}

/** Horario semanal nos aspectos Lucent e Cores. */
object ScheduleClassic {
    fun draw(w: Int, h: Int, items: List<Item>, today: Int, now: Int): Bitmap {
        val (S, E) = scheduleRange(items)
        val (b, c) = baseBitmap(w, h)
        val pad = w * 0.025f; val hh = h * 0.11f; val lw = w * 0.07f
        val cw = (w - lw - pad) / days.size
        val top = pad + hh; val ht = h - top - pad
        fun y(x: Int) = top + (x.coerceIn(S, E) - S) / (E - S).toFloat() * ht
        val tp = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
        val mp = paint(MUT).apply { textAlign = Paint.Align.CENTER }
        for ((col, d) in days.withIndex()) {
            val x0 = lw + col * cw
            if (d == today) c.drawRoundRect(x0 + 2, pad, x0 + cw - 2, pad + hh - 4, 12f, 12f, paint(if (lucent) RED else INK))
            tp.color = if (d == today) (if (lucent) Colors.textOn(RED) else DARK) else INK
            fit(tp, Look.res.getStringArray(R.array.days_short)[d], cw * 0.8f, hh * 0.45f)
            c.drawText(Look.res.getStringArray(R.array.days_short)[d], x0 + cw / 2, pad + hh * 0.62f, tp)
        }
        val lp = paint(LINE).apply {
            strokeWidth = if (lucent || contrast) 3f else 1f
            if (lucent) { strokeCap = Paint.Cap.ROUND; pathEffect = DashPathEffect(floatArrayOf(0.1f, 9f), 0f) }
        }
        mp.textSize = hh * 0.34f
        for (hr in ((S + 59) / 60)..(E / 60)) {
            c.drawLine(lw, y(hr * 60), w - pad, y(hr * 60), lp)
            c.drawText("$hr", lw / 2, y(hr * 60) + mp.textSize * 0.35f, mp)
        }
        val cp = Paint(Paint.ANTI_ALIAS_FLAG)
        val ip = paint(DARK).apply { textAlign = Paint.Align.CENTER }
        items.filter { it.day in days }.groupBy { it.day }.values.flatMap { placements(it) }.forEach { (it, lane, lanes) ->
            val laneWidth = cw / lanes // as coincidentes repártense a columna
            val x0 = lw + days.indexOf(it.day) * cw + lane * laneWidth + 2
            val r = RectF(x0, y(it.start) + 1, x0 + laneWidth - 4, y(it.end) - 1)
            cp.color = Colors.color(it.name)
            if (lucent) {
                val col = cp.color
                val rr = Color.red(col); val gg = Color.green(col); val bb = Color.blue(col)
                if (it.other) drawStripes(c, r, 12f, Color.argb(170, rr, gg, bb), 18f, 6f)
                else { cp.color = Color.argb(if (dark) 125 else 135, rr, gg, bb); c.drawRoundRect(r, 12f, 12f, cp); cp.color = col }
            } else if (it.other) drawStripes(c, r, 10f, cp.color, 18f, 7f) else c.drawRoundRect(r, 10f, 10f, cp)
            // contorno para que ningunha cor se confunda co fondo
            if (contrast) c.drawRoundRect(r, 10f, 10f, paint(INK).apply { style = Paint.Style.STROKE; strokeWidth = 2f })
            if (r.height() > 14f) {
                ip.color = if (lucent || it.other) INK else Colors.textOn(cp.color)
                if (it.other) ip.setShadowLayer(4f, 0f, 0f, SH) else ip.clearShadowLayer()
                cellText(c, ip, r, it.name, listOf(detailOf(it), roomOf(it)).filter { s -> s.isNotEmpty() },
                    minOf(r.height() * 0.45f, laneWidth * 0.22f))
            }
        }
        if (today in days && now in S..E) {
            val ly = y(now); val x0 = lw + days.indexOf(today) * cw
            val np = paint(RED).apply { strokeWidth = 3f }
            c.drawLine(x0, ly, x0 + cw, ly, np)
            c.drawCircle(x0, ly, 6f, np)
        }
        return b
    }
}
