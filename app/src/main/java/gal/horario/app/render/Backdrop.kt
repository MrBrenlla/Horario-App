package gal.horario.app

import android.graphics.*
import gal.horario.app.Look.lucent
import gal.horario.app.Look.nothing
import gal.horario.app.Look.NBG
import gal.horario.app.Look.dark
import gal.horario.app.Look.radiusPct
import gal.horario.app.Look.bgAlpha
import gal.horario.app.Look.system
import gal.horario.app.Look.systemRadius
import gal.horario.app.Look.px
import gal.horario.app.Look.contrast
import gal.horario.app.Look.INK
import gal.horario.app.Look.RED

/** Fondo do widget segundo o aspecto (Nothing, Lucent, Cores ou Sistema). */
fun baseBitmap(w: Int, h: Int): Pair<Bitmap, Canvas> {
    val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(b)
    val r = if (system && radiusPct < 0) minOf(systemRadius * px, minOf(w, h) / 2f)
        else minOf(w, h) * (if (radiusPct >= 0) radiusPct / 100f else if (nothing) 0.16f else if (lucent) 0.11f else 0.09f)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    fun faded(color: Int, alpha: Int) = Color.argb(alpha * bgAlpha / 100, Color.red(color), Color.green(color), Color.blue(color))
    p.color = faded(NBG, if (lucent) (if (dark) 120 else 165) else 255)
    if (!nothing && !system && !lucent) // aspecto Cores: degradado cara ao acento
        p.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), faded(mix(NBG, RED, 0.22f), 255), faded(NBG, 255), Shader.TileMode.CLAMP)
    c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, p)
    if (lucent || contrast) {
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = if (contrast) 2f * px else 2f
            color = if (contrast) INK else Color.argb(60, Color.red(INK), Color.green(INK), Color.blue(INK))
        }
        val inset = border.strokeWidth / 2f
        c.drawRoundRect(inset, inset, w - inset, h - inset, r, r, border)
    }
    return b to c
}
