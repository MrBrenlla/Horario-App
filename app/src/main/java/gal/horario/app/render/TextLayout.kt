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

/** Por debaixo disto (en dp) un nome lese mal e pásase ás siglas. */
private const val MIN_DP = 9f

private val SKIP = setOf("de", "da", "do", "das", "dos", "e", "a", "o", "as", "os", "en", "á", "ás", "para", "con", "la", "el", "y", "of", "the", "and")
private val NUMBER = Regex("[0-9]+|[IVX]+")

/** "Lingua Galega e Literatura" -> "LGL"; "Matemáticas II" -> "Mat. II". */
fun abbreviate(name: String): String {
    // sesións coincidentes: cada nome por separado
    if (" / " in name) return name.split(" / ").joinToString("/") { abbreviate(it) }
    val all = name.split(" ", "-").filter { it.isNotEmpty() }
    val numbers = all.filter { NUMBER.matches(it) }
    val words = all.filter { !NUMBER.matches(it) && it.lowercase() !in SKIP }
    val short = when {
        words.size > 1 -> words.joinToString("") { it.take(1).uppercase() }
        words.size == 1 && words[0].length > 4 -> words[0].take(3) + "."
        else -> words.joinToString("")
    }
    return (listOf(short) + numbers).filter { it.isNotEmpty() }.joinToString(" ")
}

/** O nome enteiro se cabe nunha liña cunha letra lexible; se non, as siglas. */
fun shortName(p: Paint, name: String, maxW: Float, size: Float): String {
    p.textSize = minOf(MIN_DP * Look.px, size)
    return if (p.measureText(name) <= maxW) name else abbreviate(name)
}

/** Escribe nome + extras na cela, usando todo o alto. Se o nome enteiro obriga a unha letra moi pequena, pon as siglas. */
fun cellText(c: Canvas, ip: Paint, r: RectF, name: String, extras: List<String>, maxSize: Float, left: Boolean = false) {
    val tx = if (left) r.left else r.centerX()
    ip.textAlign = if (left) Paint.Align.LEFT else Paint.Align.CENTER
    val maxW = r.width() * 0.9f
    val top = maxSize * cellScale
    val min = minOf(MIN_DP * Look.px, top)
    val abbr = abbreviate(name)
    if (block(c, ip, r, tx, name, extras, top, min)) return
    if (block(c, ip, r, tx, abbr, extras, top, min)) return
    if (block(c, ip, r, tx, abbr, extras, top, 6f)) return
    if (block(c, ip, r, tx, abbr, emptyList(), top, 6f)) return
    ip.typeface = Fonts.bold
    fit(ip, abbr, maxW, 8f)
    c.drawText(abbr, tx, r.centerY() + ip.textSize * 0.35f, ip)
}

/** Debuxa coa letra máis grande (entre `top` e `min`) na que caiba sen cortar palabras; false se ningunha vale. */
private fun block(c: Canvas, ip: Paint, r: RectF, tx: Float, name: String, extras: List<String>, top: Float, min: Float): Boolean {
    val maxW = r.width() * 0.9f
    var size = top
    while (size >= min) {
        val small = size * 0.7f
        ip.typeface = Fonts.bold; ip.textSize = size
        val nl = wrap(ip, name, maxW)
        ip.typeface = Fonts.regular; ip.textSize = small
        val el = extras.map { e -> wrap(ip, e, maxW) }
        if (nl != null && el.all { l -> l != null }) {
            val ex = el.filterNotNull()
            val gap = if (ex.isNotEmpty()) size * 0.15f else 0f
            val total = nl.size * size * 1.15f + gap + ex.sumOf { l -> l.size } * small * 1.15f
            if (total <= r.height() - 6f) {
                var y = r.centerY() - total / 2f + size * 0.95f
                ip.typeface = Fonts.bold; ip.textSize = size
                for (l in nl) { c.drawText(l, tx, y, ip); y += size * 1.15f }
                y += gap - size * 0.95f + small * 0.95f
                ip.typeface = Fonts.regular; ip.textSize = small
                for (blk in ex) for (l in blk) { c.drawText(l, tx, y, ip); y += small * 1.15f }
                return true
            }
        }
        size -= 1f
    }
    return false
}
