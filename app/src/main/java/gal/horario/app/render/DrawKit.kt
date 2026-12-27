package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.showRoom
import gal.horario.app.Look.showDetail

/** Pequenas axudas de debuxo compartidas. */
fun mix(a: Int, b: Int, t: Float): Int = Color.rgb(
    (Color.red(a) * (1 - t) + Color.red(b) * t).toInt(),
    (Color.green(a) * (1 - t) + Color.green(b) * t).toInt(),
    (Color.blue(a) * (1 - t) + Color.blue(b) * t).toInt())
fun roomOf(i: Item) = if (showRoom) roomLabel(i.room, str(term(R.string.room_format))) else ""
fun detailOf(i: Item) = listOf(i.note, if (showDetail) i.detail else "").filter { it.isNotEmpty() }.joinToString(" · ")

fun paint(c: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c; typeface = Fonts.regular }

fun fit(p: Paint, t: String, maxW: Float, size: Float) {
    p.textSize = size
    while (p.measureText(t) > maxW && p.textSize > 7f) p.textSize -= 1f
}

/** Texto de recursos para os widgets. */
fun str(id: Int, vararg args: Any): String = if (args.isEmpty()) Look.res.getString(id) else Look.res.getString(id, *args)

/** O recurso segundo a linguaxe do horario (ver [Terms]). */
fun term(res: Int) = Look.terms.id(res)
