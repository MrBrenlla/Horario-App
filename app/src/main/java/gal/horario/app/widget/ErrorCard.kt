package gal.horario.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

/** Imaxe de reserva se un widget non se pode debuxar. */
object ErrorCard {
    fun bitmap(ctx: Context): Bitmap {
        val d = ctx.resources.displayMetrics.density
        val w = (200 * d).toInt(); val h = (100 * d).toInt()
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.parseColor("#1D1D1F")
        c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), 24f * d, 24f * d, p)
        p.color = Color.WHITE; p.textSize = 14f * d; p.textAlign = Paint.Align.CENTER
        c.drawText("Non se puido debuxar", w / 2f, h / 2f - 4f * d, p)
        p.color = Color.parseColor("#9C9CA4"); p.textSize = 11f * d
        c.drawText("Toca para abrir a app", w / 2f, h / 2f + 16f * d, p)
        return b
    }

}
