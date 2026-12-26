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

/** Fondo do widget segundo o aspecto (Nothing, Lucent, Cores ou Sistema). */
fun baseBitmap(w: Int, h: Int): Pair<Bitmap, Canvas> {
    val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(b)
    val r = if (system && radiusPct < 0) minOf(systemRadius * px, minOf(w, h) / 2f)
        else minOf(w, h) * (if (radiusPct >= 0) radiusPct / 100f else if (nothing) 0.16f else if (lucent) 0.11f else 0.09f)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    if (nothing) {
        p.color = Color.argb(bgAlpha * 255 / 100, Color.red(NBG), Color.green(NBG), Color.blue(NBG))
        c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, p)
    } else if (system) {
        p.color = NBG
        c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, p)
        if (contrast) {
            p.style = Paint.Style.STROKE; p.strokeWidth = 2f * px; p.color = INK
            c.drawRoundRect(px, px, w - px, h - px, r, r, p)
        }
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
