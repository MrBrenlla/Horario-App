package gal.horario.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.*

object Renderer {
    private var INK = Color.parseColor("#F4F0EA")
    private var MUT = Color.parseColor("#A4AAC8")
    private var LINE = Color.parseColor("#3B4268")
    private val DARK = Color.parseColor("#1D2137")
    private var lucent = false
    private var dark = true
    private var HL = Color.argb(38, 255, 255, 255)
    private var SH = Color.parseColor("#1D2137")
    private val RED = Color.parseColor("#D71921")

    /** Escolle estilo (Lucent translúcido ou sólido) e claro/escuro segundo o sistema. */
    fun configure(ctx: Context) {
        Fonts.init(ctx)
        lucent = Data.style(ctx) == 0
        val night = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        dark = night || !lucent
        if (lucent) {
            INK = Color.parseColor(if (dark) "#F5F5F3" else "#131316")
            MUT = Color.parseColor(if (dark) "#B4B4BC" else "#55555D")
            LINE = if (dark) Color.argb(110, 255, 255, 255) else Color.argb(100, 0, 0, 0)
            HL = if (dark) Color.argb(40, 255, 255, 255) else Color.argb(32, 0, 0, 0)
            SH = if (dark) Color.argb(200, 0, 0, 0) else Color.argb(200, 255, 255, 255)
        } else {
            INK = Color.parseColor("#F4F0EA"); MUT = Color.parseColor("#A4AAC8"); LINE = Color.parseColor("#3B4268")
            HL = Color.argb(38, 255, 255, 255); SH = DARK
        }
    }

    private fun paint(c: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c }
    private fun nextItem(items: List<Item>, dow: Int, now: Int): Pair<Item, Int>? {
        for (k in 0..7) {
            val d = (dow + k) % 7
            if (d > 4) continue
            val c = items.filter { it.day == d && (k > 0 || it.start > now) }.minByOrNull { it.start }
            if (c != null) return c to k
        }
        return null
    }

    private fun fit(p: Paint, t: String, maxW: Float, size: Float) {
        p.textSize = size
        while (p.measureText(t) > maxW && p.textSize > 7f) p.textSize -= 1f
    }
    private fun base(w: Int, h: Int): Pair<Bitmap, Canvas> {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val r = minOf(w, h) * (if (lucent) 0.11f else 0.09f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        if (lucent) {
            p.color = if (dark) Color.argb(120, 16, 16, 20) else Color.argb(165, 246, 246, 244)
            c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, p)
            val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 2f
                color = if (dark) Color.argb(70, 255, 255, 255) else Color.argb(45, 0, 0, 0)
            }
            c.drawRoundRect(1f, 1f, w - 1f, h - 1f, r, r, bp)
        } else {
            p.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), Color.parseColor("#363C63"), Color.parseColor("#1F2339"), Shader.TileMode.CLAMP)
            c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, p)
        }
        return b to c
    }

    fun clock(w: Int, h: Int, items: List<Item>, day: Int, now: Int, live: Boolean, dow: Int): Bitmap {
        val (S, E) = Data.range(items)
        val (b, c) = base(w, h)
        val tall = h > w * 1.3f
        val wide = w > h * 1.45f
        val m = when { tall -> w.toFloat(); wide -> h / 1.16f; else -> minOf(w.toFloat(), h / 1.16f) }
        val top = if (tall) 0f else (h - m * 1.16f) / 2f
        val cx = if (wide) m / 2f else w / 2f
        val cy = top + m / 2f
        val rad = m * 0.35f; val sw = m * 0.085f
        val oval = RectF(cx - rad, cy - rad, cx + rad, cy + rad)
        fun ang(x: Int) = -150f + (x - S) / (E - S).toFloat() * 300f
        val pa = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = sw; color = LINE }
        if (lucent) {
            val dp0 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = sw * 0.16f; color = LINE; strokeCap = Paint.Cap.ROUND
                pathEffect = DashPathEffect(floatArrayOf(0.1f, sw * 0.5f), 0f)
            }
            c.drawArc(oval, ang(S) - 90f, 300f, false, dp0)
        } else c.drawArc(oval, ang(S) - 90f, 300f, false, pa)
        val today = items.filter { it.day == day }.sortedBy { it.start }
        today.forEach {
            pa.color = Data.color(it.name)
            val a0 = ang(it.start.coerceIn(S, E)); val a1 = ang(it.end.coerceIn(S, E))
            if (it.other) pa.pathEffect = DashPathEffect(floatArrayOf(sw * 0.3f, sw * 0.3f), 0f)
            c.drawArc(oval, a0 - 89f, a1 - a0 - 2f, false, pa)
            pa.pathEffect = null
        }
        val cur = if (live) today.firstOrNull { now >= it.start && now < it.end } else null
        if (live) {
            val a = Math.toRadians(ang(now.coerceIn(S, E)).toDouble())
            val x = cx + (rad * Math.sin(a)).toFloat(); val y = cy - (rad * Math.cos(a)).toFloat()
            val lp = paint(if (lucent) RED else INK).apply { style = Paint.Style.STROKE; strokeWidth = m * 0.012f; strokeCap = Paint.Cap.ROUND }
            c.drawLine(cx + (x - cx) * 0.62f, cy + (y - cy) * 0.62f, x, y, lp)
            c.drawCircle(x, y, sw * 0.42f, paint(if (lucent) RED else INK))
        }
        val tp = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
        val sp = paint(MUT).apply { textAlign = Paint.Align.CENTER }
        val title = when {
            cur != null -> cur.name
            live && now < S -> "Antes de clase"
            live && now >= E -> "Rematou"
            live -> "Libre"
            else -> "${today.size} clases"
        }
        fit(tp, title, rad * 1.5f, rad * 0.3f)
        sp.textSize = rad * 0.16f
        c.drawText(if (live) "Agora" else Data.DAYS[day], cx, cy - rad * 0.5f, sp)
        c.drawText(title, cx, cy - rad * 0.1f + tp.textSize * 0.3f, tp)
        if (cur != null) {
            val info = listOf(Data.roomLabel(cur.room), "quedan ${cur.end - now} min").filter { s -> s.isNotEmpty() }.joinToString(" · ")
            fit(sp, info, rad * 1.4f, rad * 0.16f)
            c.drawText(info, cx, cy + rad * 0.27f, sp)
        }
        val nextS = nextItem(items, dow, now)
        if (nextS != null) {
            val (ni, k) = nextS
            val pre = when (k) { 0 -> ""; 1 -> "Mañá "; else -> Data.SHORT[ni.day] + " " }
            val rl = Data.roomLabel(ni.room)
            val txt = "Seguinte · $pre${Data.fmt(ni.start)} ${ni.name}" + (if (rl.isEmpty()) "" else " · $rl")
            val np2 = paint(INK).apply { textAlign = Paint.Align.CENTER }
            fit(np2, txt, (if (wide) m else w.toFloat()) * 0.94f, m * 0.065f)
            c.drawText(txt, cx, top + m * 1.1f, np2)
        }

        if (tall || wide) {
            val pad = m * 0.06f
            val rg = if (tall) RectF(pad, m * 1.16f, w - pad, h - pad) else RectF(m * 0.98f, pad, w - pad, h - pad)
            val shown = if (live) today.filter { it.end > now } else today
            val ts = m * 0.07f; val rowH = ts * 2.3f
            val max = (rg.height() / rowH).toInt()
            val np = paint(MUT).apply { textSize = ts }
            if (shown.isEmpty()) c.drawText("Sen máis clases hoxe", rg.left + 6f, rg.top + ts * 1.4f, np)
            var y = rg.top
            shown.take(max).forEach {
                val isCur = live && now >= it.start && now < it.end
                if (isCur) c.drawRoundRect(rg.left, y, rg.right, y + rowH - 4f, 14f, 14f, paint(HL))
                c.drawRoundRect(rg.left + 8f, y + rowH * 0.18f, rg.left + 14f, y + rowH - rowH * 0.18f - 4f, 4f, 4f, paint(Data.color(it.name)))
                val base = y + rowH / 2f + ts * 0.3f
                np.textSize = ts * 0.78f
                c.drawText(Data.fmt(it.start), rg.left + 32f, base, np)
                val nx = rg.left + 32f + ts * 3.1f
                val nm = paint(INK).apply { typeface = (if (it.other) Fonts.boldItalic else Fonts.bold) }
                fit(nm, it.name, rg.right - nx - 6f, ts)
                c.drawText(it.name, nx, base, nm)
                val sub = listOf(it.detail, Data.roomLabel(it.room)).filter { s -> s.isNotEmpty() }.joinToString(" · ")
                if (sub.isNotEmpty()) {
                    val dx = nx + nm.measureText(it.name) + ts * 0.5f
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
        return b
    }

    /** Parte o texto en liñas só nos espazos. Se algunha palabra non cabe de ancho, devolve null. */
    private fun wrap(p: Paint, text: String, maxW: Float): List<String>? {
        val words = text.split(" ").filter { s -> s.isNotEmpty() }
        val lines = mutableListOf<String>()
        var cur = ""
        for (w in words) {
            if (p.measureText(w) > maxW) return null
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (p.measureText(t) <= maxW) cur = t else { lines.add(cur); cur = w }
        }
        if (cur.isNotEmpty()) lines.add(cur)
        return lines
    }

    /** Escribe nome + extras na cela, usando todo o alto: a letra máis grande na que caiba sen cortar palabras. */
    private fun cellText(c: Canvas, ip: Paint, r: RectF, name: String, extras: List<String>, maxSize: Float) {
        val maxW = r.width() * 0.9f
        val availH = r.height() - 6f
        val bold = Fonts.bold
        var size = maxSize
        while (size >= 6f) {
            val small = size * 0.7f
            ip.typeface = bold; ip.textSize = size
            val nl = wrap(ip, name, maxW)
            ip.typeface = Fonts.regular; ip.textSize = small
            val el = extras.map { e -> wrap(ip, e, maxW) }
            if (nl != null && el.all { l -> l != null }) {
                val ex = el.filterNotNull()
                val gap = if (ex.isNotEmpty()) size * 0.15f else 0f
                val total = nl.size * size * 1.15f + gap + ex.sumOf { l -> l.size } * small * 1.15f
                if (total <= availH) {
                    var y = r.centerY() - total / 2f + size * 0.95f
                    ip.typeface = bold; ip.textSize = size
                    for (l in nl) { c.drawText(l, r.centerX(), y, ip); y += size * 1.15f }
                    y += gap - size * 0.95f + small * 0.95f
                    ip.typeface = Fonts.regular; ip.textSize = small
                    for (blk in ex) for (l in blk) { c.drawText(l, r.centerX(), y, ip); y += small * 1.15f }
                    return
                }
            }
            size -= 1f
        }
        ip.typeface = bold
        fit(ip, name, maxW, 8f)
        c.drawText(name, r.centerX(), r.centerY() + ip.textSize * 0.35f, ip)
    }

    fun schedule(w: Int, h: Int, items: List<Item>, today: Int, now: Int): Bitmap {
        val (S, E) = Data.range(items)
        val (b, c) = base(w, h)
        val pad = w * 0.025f; val hh = h * 0.11f; val lw = w * 0.07f
        val cw = (w - lw - pad) / 5f
        val top = pad + hh; val ht = h - top - pad
        fun y(x: Int) = top + (x.coerceIn(S, E) - S) / (E - S).toFloat() * ht
        val tp = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
        val mp = paint(MUT).apply { textAlign = Paint.Align.CENTER }
        for (d in 0..4) {
            val x0 = lw + d * cw
            if (d == today) c.drawRoundRect(x0 + 2, pad, x0 + cw - 2, pad + hh - 4, 12f, 12f, paint(if (lucent) RED else INK))
            tp.color = if (d == today) (if (lucent) Color.WHITE else DARK) else INK
            fit(tp, Data.SHORT[d], cw * 0.8f, hh * 0.45f)
            c.drawText(Data.SHORT[d], x0 + cw / 2, pad + hh * 0.62f, tp)
        }
        val lp = paint(LINE).apply {
            strokeWidth = if (lucent) 3f else 1f
            if (lucent) { strokeCap = Paint.Cap.ROUND; pathEffect = DashPathEffect(floatArrayOf(0.1f, 9f), 0f) }
        }
        mp.textSize = hh * 0.34f
        for (hr in ((S + 59) / 60)..(E / 60)) {
            c.drawLine(lw, y(hr * 60), w - pad, y(hr * 60), lp)
            c.drawText("$hr", lw / 2, y(hr * 60) + mp.textSize * 0.35f, mp)
        }
        val cp = Paint(Paint.ANTI_ALIAS_FLAG)
        val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f }
        val ip = paint(DARK).apply { textAlign = Paint.Align.CENTER }
        items.forEach {
            val x0 = lw + it.day * cw + 2
            val r = RectF(x0, y(it.start) + 1, x0 + cw - 4, y(it.end) - 1)
            cp.color = Data.color(it.name)
            if (lucent) {
                val col = cp.color
                val rr = Color.red(col); val gg = Color.green(col); val bb = Color.blue(col)
                if (it.other) drawStripes(c, r, 12f, Color.argb(170, rr, gg, bb), 18f, 6f)
                else { cp.color = Color.argb(if (dark) 80 else 95, rr, gg, bb); c.drawRoundRect(r, 12f, 12f, cp); cp.color = col }
                bp.color = Color.argb(if (it.other) 150 else 215, rr, gg, bb)
                c.drawRoundRect(r, 12f, 12f, bp)
            } else if (it.other) drawStripes(c, r, 10f, cp.color, 18f, 7f) else c.drawRoundRect(r, 10f, 10f, cp)
            if (r.height() > 14f) {
                ip.color = if (lucent || it.other) INK else Data.textOn(cp.color)
                if (it.other) ip.setShadowLayer(4f, 0f, 0f, SH) else ip.clearShadowLayer()
                cellText(c, ip, r, it.name, listOf(it.detail, Data.roomLabel(it.room)).filter { s -> s.isNotEmpty() },
                    minOf(r.height() * 0.45f, cw * 0.22f))
            }
        }
        if (today in 0..4 && now in S..E) {
            val ly = y(now); val x0 = lw + today * cw
            val np = paint(if (lucent) RED else Color.WHITE).apply { strokeWidth = 3f }
            c.drawLine(x0, ly, x0 + cw, ly, np)
            c.drawCircle(x0, ly, 6f, np)
        }
        return b
    }
}
