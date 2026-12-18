package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.cellScale

/** Parte o texto en liñas só nos espazos. Se algunha palabra non cabe de ancho, devolve null. */
fun wrap(p: Paint, text: String, maxW: Float): List<String>? {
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
fun cellText(c: Canvas, ip: Paint, r: RectF, name: String, extras: List<String>, maxSize: Float, left: Boolean = false) {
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
