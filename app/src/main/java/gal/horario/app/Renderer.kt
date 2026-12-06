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
    private var nothing = false
    private var NBG = Color.parseColor("#1D1D1F")
    private var NCARD = Color.parseColor("#2C2C2F")
    private var title = ""
    /** Píxeles por dp no bitmap actual (para que o deseño Nothing teña tamaños constantes en dp). */
    var px = 3f
    private var nd = 5
    private var dark = true
    private var HL = Color.argb(38, 255, 255, 255)
    private var SH = Color.parseColor("#1D2137")
    private var RED = Color.parseColor("#D71921")
    private var radiusPct = -1
    private var bgCustom = 0
    private var bgAlpha = 100
    private var cshape = 0
    private var cmarks = 0
    private var showNext = true
    private var showRoom = true
    private var showDetail = true
    private var cellScale = 1f

    private fun mix(a: Int, b: Int, t: Float): Int = Color.rgb(
        (Color.red(a) * (1 - t) + Color.red(b) * t).toInt(),
        (Color.green(a) * (1 - t) + Color.green(b) * t).toInt(),
        (Color.blue(a) * (1 - t) + Color.blue(b) * t).toInt())
    private fun roomOf(i: Item) = if (showRoom) Data.roomLabel(i.room) else ""
    private fun detailOf(i: Item) = if (showDetail) i.detail else ""

    /** Escolle estilo (Lucent translúcido ou sólido) e claro/escuro segundo o sistema. */
    fun configure(ctx: Context, sid: String) {
        Fonts.init(ctx)
        val st = Data.style(ctx)
        lucent = st == 0
        nothing = st == 2
        title = Data.name(ctx, sid)
        RED = Data.accent(ctx); radiusPct = Data.radius(ctx); bgCustom = Data.bgColor(ctx); bgAlpha = Data.bgAlpha(ctx)
        cshape = Data.clockShape(ctx); cmarks = Data.clockMarks(ctx)
        showNext = Data.showNext(ctx); showRoom = Data.showRoom(ctx); showDetail = Data.showDetail(ctx)
        cellScale = Data.cellScale(ctx) / 100f
        nd = Data.days(ctx, sid)
        val night = Data.isNight(ctx)
        dark = if (nothing) night else (night || !lucent)
        if (lucent) {
            INK = Color.parseColor(if (dark) "#F5F5F3" else "#131316")
            MUT = Color.parseColor(if (dark) "#B4B4BC" else "#55555D")
            LINE = if (dark) Color.argb(110, 255, 255, 255) else Color.argb(100, 0, 0, 0)
            HL = if (dark) Color.argb(40, 255, 255, 255) else Color.argb(32, 0, 0, 0)
            SH = if (dark) Color.argb(200, 0, 0, 0) else Color.argb(200, 255, 255, 255)
        } else if (nothing) {
            NBG = Color.parseColor(if (dark) "#1D1D1F" else "#EDEDEE")
            NCARD = Color.parseColor(if (dark) "#2C2C2F" else "#DDDDE0")
            INK = Color.parseColor(if (dark) "#F4F4F4" else "#111113")
            MUT = Color.parseColor(if (dark) "#8E8E93" else "#6D6D72")
            LINE = Color.parseColor(if (dark) "#55555A" else "#B3B3B9")
            HL = if (dark) Color.argb(34, 255, 255, 255) else Color.argb(28, 0, 0, 0)
            if (bgCustom != 0) {
                NBG = bgCustom
                INK = Data.textOn(NBG)
                NCARD = mix(NBG, INK, 0.1f); MUT = mix(INK, NBG, 0.45f); LINE = mix(INK, NBG, 0.65f)
                HL = Color.argb(34, Color.red(INK), Color.green(INK), Color.blue(INK))
                dark = (0.299 * Color.red(NBG) + 0.587 * Color.green(NBG) + 0.114 * Color.blue(NBG)) < 140
            }
            SH = NBG
        } else {
            INK = Color.parseColor("#F4F0EA"); MUT = Color.parseColor("#A4AAC8"); LINE = Color.parseColor("#3B4268")
            HL = Color.argb(38, 255, 255, 255); SH = DARK
        }
    }

    fun iconTint(): Int = INK
    fun darkStyle(): Boolean = dark

    private fun paint(c: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c }
    fun nextItem(items: List<Item>, dow: Int, now: Int): Pair<Item, Int>? {
        for (k in 0..7) {
            val d = (dow + k) % 7
            if (d >= nd) continue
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
        val r = minOf(w, h) * (if (radiusPct >= 0) radiusPct / 100f else if (nothing) 0.16f else if (lucent) 0.11f else 0.09f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        if (nothing) {
            p.color = Color.argb(bgAlpha * 255 / 100, Color.red(NBG), Color.green(NBG), Color.blue(NBG))
            c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, p)
        } else if (lucent) {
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
        val line = nothing && cshape == 3
        val A0 = when (cshape) { 1 -> 0f; 2 -> -90f; else -> -150f }
        val SP = when (cshape) { 1 -> 360f; 2 -> 180f; else -> 300f }
        val cy = top + m * (if (cshape == 2 && !line) 0.62f else 0.5f)
        val rad = m * 0.35f; val sw = m * 0.085f
        val oval = RectF(cx - rad, cy - rad, cx + rad, cy + rad)
        fun ang(x: Int) = A0 + (x - S) / (E - S).toFloat() * SP
        val pa = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = sw; color = LINE }
        if (nothing) {
            // en Nothing, a pista e as clases debúxanse máis abaixo como puntos
        } else if (lucent) {
            val dp0 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = sw * 0.16f; color = LINE; strokeCap = Paint.Cap.ROUND
                pathEffect = DashPathEffect(floatArrayOf(0.1f, sw * 0.5f), 0f)
            }
            c.drawArc(oval, ang(S) - 90f, SP, false, dp0)
        } else c.drawArc(oval, ang(S) - 90f, SP, false, pa)
        val today = items.filter { it.day == day }.sortedBy { it.start }
        today.forEach {
            if (nothing) return@forEach
            pa.strokeWidth = if (nothing) sw * 0.8f else sw
            pa.color = if (nothing) (if (live && now >= it.start && now < it.end) RED else INK) else Data.color(it.name)
            val a0 = ang(it.start.coerceIn(S, E)); val a1 = ang(it.end.coerceIn(S, E))
            if (it.other) pa.pathEffect = DashPathEffect(floatArrayOf(sw * 0.3f, sw * 0.3f), 0f)
            c.drawArc(oval, a0 - 89f, a1 - a0 - 2f, false, pa)
            pa.pathEffect = null
        }
        val cur = if (live) today.firstOrNull { now >= it.start && now < it.end } else null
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
                        tick.color = if (slot == null) LINE else {
                            val bc = if (live && slot === cur && t < now) RED else INK
                            withAlpha(bc, if (live && slot.end <= now) 80 else 255)
                        }
                        c.drawLine(p[0] - p[2] * len / 2f, p[1] - p[3] * len / 2f, p[0] + p[2] * len / 2f, p[1] + p[3] * len / 2f, tick)
                    } else {
                        if (slot == null) { dot.color = LINE; c.drawCircle(p[0], p[1], dr * 0.45f, dot); continue }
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
        if (live && !nothing) {
            val a = Math.toRadians(ang(now.coerceIn(S, E)).toDouble())
            val x = cx + (rad * Math.sin(a)).toFloat(); val y = cy - (rad * Math.cos(a)).toFloat()
            val lp = paint(if (lucent) RED else INK).apply { style = Paint.Style.STROKE; strokeWidth = m * 0.012f; strokeCap = Paint.Cap.ROUND }
            if (!nothing) c.drawLine(cx + (x - cx) * 0.62f, cy + (y - cy) * 0.62f, x, y, lp)
            c.drawCircle(x, y, sw * (if (nothing) 0.6f else 0.42f), paint(if (lucent || nothing) RED else INK))
        }
        if (nothing) {
            val tp = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
            val sp = paint(MUT).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.regular }
            if (cur != null) {
                val left = cur.end - now
                val lt = if (left >= 60) "${left / 60}H ${"%02d".format(left % 60)}M" else "${left}M"
                fit(tp, cur.name, rad * 1.4f, rad * 0.26f)
                c.drawText(cur.name, cx, cy - rad * 0.28f, tp)
                val dp1 = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.dot }
                fit(dp1, lt, rad * 1.45f, rad * 0.55f)
                c.drawText(lt, cx, cy + rad * 0.42f, dp1)
                val rl = roomOf(cur)
                if (rl.isNotEmpty()) { sp.textSize = rad * 0.15f; c.drawText(rl, cx, cy + rad * 0.74f, sp) }
            } else {
                val ttl = when {
                    live && now < S -> "Antes de clase"
                    live && now >= E -> "Rematou"
                    live -> "Libre"
                    else -> "${today.size} clases"
                }
                fit(tp, ttl, rad * 1.5f, rad * 0.3f)
                sp.textSize = rad * 0.16f
                c.drawText(if (live) "Agora" else Data.DAYS[day], cx, cy - rad * 0.4f, sp)
                c.drawText(ttl, cx, cy + tp.textSize * 0.3f, tp)
            }
        } else {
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
            val info = listOf(roomOf(cur), "quedan ${cur.end - now} min").filter { s -> s.isNotEmpty() }.joinToString(" · ")
            fit(sp, info, rad * 1.4f, rad * 0.16f)
            c.drawText(info, cx, cy + rad * 0.27f, sp)
        }
        }
        val nextS = nextItem(items, dow, now)
        if (showNext && nextS != null) {
            val (ni, k) = nextS
            val pre = when (k) { 0 -> ""; 1 -> "Mañá "; else -> Data.SHORT[ni.day] + " " }
            val rl = roomOf(ni)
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
                val sub = listOf(detailOf(it), roomOf(it)).filter { s -> s.isNotEmpty() }.joinToString(" · ")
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
    private fun cellText(c: Canvas, ip: Paint, r: RectF, name: String, extras: List<String>, maxSize: Float, left: Boolean = false) {
        val tx = if (left) r.left else r.centerX()
        ip.textAlign = if (left) Paint.Align.LEFT else Paint.Align.CENTER
        val maxW = r.width() * 0.9f
        val availH = r.height() - 6f
        val bold = Fonts.bold
        var size = maxSize * cellScale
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
                    for (l in nl) { c.drawText(l, tx, y, ip); y += size * 1.15f }
                    y += gap - size * 0.95f + small * 0.95f
                    ip.typeface = Fonts.regular; ip.textSize = small
                    for (blk in ex) for (l in blk) { c.drawText(l, tx, y, ip); y += small * 1.15f }
                    return
                }
            }
            size -= 1f
        }
        ip.typeface = bold
        fit(ip, name, maxW, 8f)
        c.drawText(name, tx, r.centerY() + ip.textSize * 0.35f, ip)
    }

    /** Tarxeta pequena: só a clase actual (co tempo que queda) ou a seguinte (coa súa hora). */
    fun nextCard(w: Int, h: Int, items: List<Item>, dow: Int, now: Int): Bitmap {
        val (b, c) = base(w, h)
        val u = px
        val pad = 14f * u
        val today = if (dow < nd) items.filter { it.day == dow } else emptyList()
        val cur = today.firstOrNull { now >= it.start && now < it.end }
        val nx = if (cur == null) nextItem(items, dow, now) else null
        val it0: Item? = cur ?: nx?.first
        if (it0 == null) {
            val tp = paint(INK).apply { typeface = Fonts.bold; textAlign = Paint.Align.CENTER }
            fit(tp, "Sen clases", w - 2 * pad, h * 0.2f)
            c.drawText("Sen clases", w / 2f, h / 2f + tp.textSize * 0.35f, tp)
            return b
        }
        val lab = paint(MUT).apply { typeface = Fonts.regular; textSize = (h * 0.11f).coerceIn(9f * u, 12f * u) }
        val label = if (cur != null) "AGORA" else when (nx!!.second) {
            0 -> "SEGUINTE"
            1 -> "MAÑÁ"
            else -> "SEGUINTE · " + Data.SHORT[nx.first.day].uppercase()
        }
        var lx = pad
        if (cur != null && (nothing || lucent)) { c.drawCircle(pad + 3.5f * u, pad + lab.textSize * 0.45f, 3.5f * u, paint(RED)); lx = pad + 12f * u }
        c.drawText(label, lx, pad + lab.textSize * 0.85f, lab)
        val tsz = (h * 0.26f).coerceIn(14f * u, 34f * u)
        val tp = paint(INK).apply { typeface = if (nothing) Fonts.dot else Fonts.bold; textSize = tsz }
        val tt = if (cur != null) { val l = cur.end - now; if (l >= 60) "${l / 60}H ${"%02d".format(l % 60)}M" else "${l}M" } else Data.fmt(it0.start)
        fit(tp, tt, w - 2 * pad, tsz)
        c.drawText(tt, pad, h - pad, tp)
        val top = pad + lab.textSize * 1.5f
        val bot = h - pad - tp.textSize * 1.3f
        if (bot - top > 14f * u) {
            c.drawRoundRect(RectF(pad, top, pad + 4f * u, bot), 2f * u, 2f * u, paint(Data.color(it0.name)))
            val ip = paint(INK)
            cellText(c, ip, RectF(pad + 11f * u, top, w - pad, bot), it0.name,
                listOf(detailOf(it0), roomOf(it0)).filter { s -> s.isNotEmpty() }, minOf((bot - top) * 0.5f, 26f * u), true)
        }
        return b
    }

    /** Horario semanal en estilo Nothing: fondo plano, letra de puntos, vermello só para o activo. */
    private fun scheduleN(w: Int, h: Int, items: List<Item>, today: Int, now: Int): Bitmap {
        val (S, E) = Data.range(items)
        val (b, c) = base(w, h)
        val u = px
        val left = 12f * u; val right = w - 12f * u
        val lw = 20f * u
        val cw = (right - left - lw) / nd
        val gridTop = 74f * u; val gridBot = h - 12f * u
        fun y(x: Int) = gridTop + (x.coerceIn(S, E) - S) / (E - S).toFloat() * (gridBot - gridTop)

        // título (nome do horario) e hueco para o botón de recargar
        val t = title.uppercase()
        val ascii = t.all { ch -> ch.code < 128 }
        val tp = paint(INK).apply { typeface = if (ascii) Fonts.dot else Fonts.bold }
        fit(tp, t, w - left - 54f * u, if (ascii) 20f * u else 16f * u)
        c.drawText(t, left + 4f * u, 28f * u, tp)

        // días
        val letters = arrayOf("L", "M", "X", "X", "V", "S", "D")
        val dp1 = paint(MUT).apply { typeface = Fonts.dot; textSize = 20f * u; textAlign = Paint.Align.CENTER }
        for (d in 0 until nd) {
            val cx = left + lw + d * cw + cw / 2f
            if (d == today) { c.drawCircle(cx, 57f * u, 14f * u, paint(RED)); dp1.color = Color.WHITE } else dp1.color = MUT
            c.drawText(letters[d], cx, 64f * u, dp1)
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
        items.filter { it.day < nd }.forEach {
            val x0 = left + lw + it.day * cw + 1.5f * u
            val r = RectF(x0, y(it.start) + 1.5f * u, x0 + cw - 3f * u, y(it.end) - 1.5f * u)
            if (r.height() < 8f * u) return@forEach
            if (it.other) drawStripes(c, r, rad, Color.argb(110, mr, mg, mb), 7f * u, 2.4f * u)
            else c.drawRoundRect(r, rad, rad, cp)
            val tag = RectF(r.left + 4f * u, r.top + 6f * u, r.left + 7.5f * u, r.bottom - 6f * u)
            if (tag.height() > 4f * u) c.drawRoundRect(tag, 2f * u, 2f * u, paint(Data.color(it.name)))
            if (it.day == today && now >= it.start && now < it.end)
                c.drawRoundRect(r, rad, rad, paint(RED).apply { style = Paint.Style.STROKE; strokeWidth = 2f * u })
            ip.color = INK
            if (it.other) ip.setShadowLayer(3f * u, 0f, 0f, NBG) else ip.clearShadowLayer()
            cellText(c, ip, RectF(r.left + 9f * u, r.top, r.right, r.bottom),
                it.name, listOf(detailOf(it), roomOf(it)).filter { s -> s.isNotEmpty() },
                minOf(r.height() * 0.4f, cw * 0.2f))
        }

        // liña da hora actual
        if (today in 0 until nd && now in S..E) {
            val ly = y(now); val x0 = left + lw + today * cw
            val np = paint(RED).apply { strokeWidth = 1.8f * u }
            c.drawLine(x0, ly, x0 + cw, ly, np)
            c.drawCircle(x0, ly, 3.5f * u, np)
        }
        return b
    }

    fun schedule(w: Int, h: Int, items: List<Item>, today: Int, now: Int): Bitmap {
        if (nothing) return scheduleN(w, h, items, today, now)
        val (S, E) = Data.range(items)
        val (b, c) = base(w, h)
        val pad = w * 0.025f; val hh = h * 0.11f; val lw = w * 0.07f
        val cw = (w - lw - pad) / nd
        val top = pad + hh; val ht = h - top - pad
        fun y(x: Int) = top + (x.coerceIn(S, E) - S) / (E - S).toFloat() * ht
        val tp = paint(INK).apply { textAlign = Paint.Align.CENTER; typeface = Fonts.bold }
        val mp = paint(MUT).apply { textAlign = Paint.Align.CENTER }
        for (d in 0 until nd) {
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
        val ip = paint(DARK).apply { textAlign = Paint.Align.CENTER }
        items.filter { it.day < nd }.forEach {
            val x0 = lw + it.day * cw + 2
            val r = RectF(x0, y(it.start) + 1, x0 + cw - 4, y(it.end) - 1)
            cp.color = Data.color(it.name)
            if (lucent) {
                val col = cp.color
                val rr = Color.red(col); val gg = Color.green(col); val bb = Color.blue(col)
                if (it.other) drawStripes(c, r, 12f, Color.argb(170, rr, gg, bb), 18f, 6f)
                else { cp.color = Color.argb(if (dark) 125 else 135, rr, gg, bb); c.drawRoundRect(r, 12f, 12f, cp); cp.color = col }
            } else if (it.other) drawStripes(c, r, 10f, cp.color, 18f, 7f) else c.drawRoundRect(r, 10f, 10f, cp)
            if (r.height() > 14f) {
                ip.color = if (lucent || it.other) INK else Data.textOn(cp.color)
                if (it.other) ip.setShadowLayer(4f, 0f, 0f, SH) else ip.clearShadowLayer()
                cellText(c, ip, r, it.name, listOf(detailOf(it), roomOf(it)).filter { s -> s.isNotEmpty() },
                    minOf(r.height() * 0.45f, cw * 0.22f))
            }
        }
        if (today in 0 until nd && now in S..E) {
            val ly = y(now); val x0 = lw + today * cw
            val np = paint(if (lucent) RED else Color.WHITE).apply { strokeWidth = 3f }
            c.drawLine(x0, ly, x0 + cw, ly, np)
            c.drawCircle(x0, ly, 6f, np)
        }
        return b
    }
}
