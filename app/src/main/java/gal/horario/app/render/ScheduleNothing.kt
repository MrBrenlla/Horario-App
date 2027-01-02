package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.INK
import gal.horario.app.Look.MUT
import gal.horario.app.Look.LINE
import gal.horario.app.Look.NBG
import gal.horario.app.Look.NCARD
import gal.horario.app.Look.title
import gal.horario.app.Look.px
import gal.horario.app.Look.days
import gal.horario.app.Look.RED

/** Horario semanal en estilo Nothing: fondo plano, letra de puntos, vermello só para o activo. */
object ScheduleNothing {
    /** Horario semanal en estilo Nothing: fondo plano, letra de puntos, vermello só para o activo. */
    fun draw(w: Int, h: Int, items: List<Item>, today: Int, now: Int): Bitmap {
        val (S, E) = scheduleRange(items)
        val (b, c) = baseBitmap(w, h)
        val u = px
        val left = 12f * u; val right = w - 12f * u
        val lw = 20f * u
        val cw = (right - left - lw) / days.size
        val gridTop = 74f * u; val gridBot = h - 12f * u
        fun y(x: Int) = gridTop + (x.coerceIn(S, E) - S) / (E - S).toFloat() * (gridBot - gridTop)

        // título (nome do horario) e hueco para o botón de recargar
        val t = title.uppercase()
        val ascii = t.all { ch -> ch.code < 128 }
        val tp = paint(INK).apply { typeface = if (ascii) Fonts.dot else Fonts.bold }
        fit(tp, t, w - left - 54f * u, if (ascii) 20f * u else 16f * u)
        c.drawText(t, left + 4f * u, 28f * u, tp)

        // días
        val letters = Look.res.getStringArray(R.array.days_short)
        val dp1 = paint(MUT).apply { typeface = Fonts.dot; textSize = 14f * u; textAlign = Paint.Align.CENTER }
        for ((col, d) in days.withIndex()) {
            val cx = left + lw + col * cw + cw / 2f
            if (d == today) { c.drawCircle(cx, 57f * u, 14f * u, paint(RED)); dp1.color = Colors.textOn(RED) } else dp1.color = MUT
            c.drawText(letters[d], cx, 62f * u, dp1)
        }

        // horas
        val hp = paint(MUT).apply { textAlign = Paint.Align.CENTER; textSize = 10f * u; typeface = Fonts.regular }
        val gl = paint(LINE).apply { strokeWidth = 2f * u; strokeCap = Paint.Cap.ROUND; pathEffect = DashPathEffect(floatArrayOf(0.1f, 6f * u), 0f) }
        for (hr in ((S + 59) / 60)..(E / 60)) {
            c.drawLine(left + lw, y(hr * 60), right, y(hr * 60), gl)
            c.drawText("$hr", left + lw / 2f, y(hr * 60) + 3.5f * u, hp)
        }

        // celas
        val cp = paint(NCARD)
        val ip = paint(INK).apply { textAlign = Paint.Align.CENTER }
        val rad = minOf(cw * 0.16f, 10f * u)
        val mr = Color.red(MUT); val mg = Color.green(MUT); val mb = Color.blue(MUT)
        items.filter { it.day in days }.groupBy { it.day }.values.flatMap { placements(it) }.forEach { (it, lane, lanes) ->
            val laneWidth = cw / lanes // as coincidentes repártense a columna
            val x0 = left + lw + days.indexOf(it.day) * cw + lane * laneWidth + 1.5f * u
            val r = RectF(x0, y(it.start) + 1.5f * u, x0 + laneWidth - 3f * u, y(it.end) - 1.5f * u)
            if (r.height() < 8f * u) return@forEach
            if (it.other) drawStripes(c, r, rad, Color.argb(110, mr, mg, mb), 7f * u, 2.4f * u)
            else c.drawRoundRect(r, rad, rad, cp)
            val tag = RectF(r.left + 4f * u, r.top + 6f * u, r.left + 7.5f * u, r.bottom - 6f * u)
            if (tag.height() > 4f * u) c.drawRoundRect(tag, 2f * u, 2f * u, paint(Colors.color(it.name)))
            if (it.day == today && now >= it.start && now < it.end)
                c.drawRoundRect(r, rad, rad, paint(RED).apply { style = Paint.Style.STROKE; strokeWidth = 2f * u })
            ip.color = INK
            if (it.other) ip.setShadowLayer(3f * u, 0f, 0f, NBG) else ip.clearShadowLayer()
            cellText(c, ip, RectF(r.left + 9f * u, r.top, r.right, r.bottom),
                it.name, listOf(detailOf(it), roomOf(it)).filter { s -> s.isNotEmpty() },
                minOf(r.height() * 0.4f, laneWidth * 0.2f))
        }

        // liña da hora actual
        if (today in days && now in S..E) {
            val ly = y(now); val x0 = left + lw + days.indexOf(today) * cw
            val np = paint(RED).apply { strokeWidth = 1.8f * u }
            c.drawLine(x0, ly, x0 + cw, ly, np)
            c.drawCircle(x0, ly, 3.5f * u, np)
        }
        return b
    }
}
