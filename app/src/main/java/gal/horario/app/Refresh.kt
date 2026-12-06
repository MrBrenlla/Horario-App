package gal.horario.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.widget.RemoteViews
import java.util.Calendar

object Refresh {
    private val PROVIDERS = listOf(ClockWidget::class.java to 0, ScheduleWidget::class.java to 1, NextWidget::class.java to 2)

    /** 0 = reloxo, 1 = horario semanal, 2 = seguinte clase. */
    fun kindOf(className: String?): Int = PROVIDERS.firstOrNull { it.first.name == className }?.second ?: 0

    fun all(ctx: Context) {
        try { Icon.sync(ctx) } catch (e: Exception) { }
        val m = AppWidgetManager.getInstance(ctx)
        var n = 0
        PROVIDERS.forEach { (cls, kind) ->
            val ids = m.getAppWidgetIds(ComponentName(ctx, cls))
            n += ids.size
            ids.forEach { update(ctx, m, it, kind) }
        }
        if (n == 0) cancel(ctx) else schedule(ctx)
    }

    /** Se algo falla ao debuxar, o widget mostra unha mensaxe en vez de quedar en branco. */
    fun update(ctx: Context, m: AppWidgetManager, id: Int, kind: Int) {
        try {
            draw(ctx, m, id, kind)
        } catch (e: Throwable) {
            try {
                val rv = RemoteViews(ctx.packageName, R.layout.widget_image)
                rv.setImageViewBitmap(R.id.img, errorBitmap(ctx))
                rv.setViewVisibility(R.id.refresh, View.GONE)
                rv.setContentDescription(R.id.img, "Non se puido debuxar o widget. Toca para abrir a app.")
                rv.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(ctx, id, Intent(ctx, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                m.updateAppWidget(id, rv)
            } catch (e2: Throwable) { }
        }
    }

    private fun draw(ctx: Context, m: AppWidgetManager, id: Int, kind: Int) {
        val o = m.getAppWidgetOptions(id)
        val d = ctx.resources.displayMetrics.density
        val land = ctx.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val wd = o.getInt(if (land) AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 200)
        val hd = o.getInt(if (land) AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 200)
        var w = (wd * d).toInt().coerceAtLeast(100)
        var h = (hd * d).toInt().coerceAtLeast(100)
        val s = Math.sqrt(380_000.0 / (w.toDouble() * h))
        if (s < 1) { w = (w * s).toInt(); h = (h * s).toInt() }
        Renderer.px = w / wd.toFloat()
        val cal = Calendar.getInstance()
        val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val sid = Data.widgetSchedule(ctx, id)
        val items = Data.items(ctx, sid)
        Renderer.configure(ctx, sid)
        val nd = Data.days(ctx, sid)
        val bmp = when (kind) {
            0 -> Renderer.clock(w, h, items, if (dow < nd) dow else 0, now, dow < nd, dow)
            1 -> Renderer.schedule(w, h, items, if (dow < nd) dow else -1, now)
            else -> Renderer.nextCard(w, h, items, dow, now)
        }
        val rv = RemoteViews(ctx.packageName, R.layout.widget_image)
        rv.setImageViewBitmap(R.id.img, bmp)
        rv.setContentDescription(R.id.img, describe(ctx, kind, sid, items, dow, now, nd))
        rv.setViewVisibility(R.id.refresh, if (kind == 0 && Data.showRefresh(ctx)) View.VISIBLE else View.GONE)
        rv.setInt(R.id.refresh, "setColorFilter", Renderer.iconTint())
        val open = PendingIntent.getActivity(ctx, id, Intent(ctx, MainActivity::class.java).putExtra("sid", sid),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        rv.setOnClickPendingIntent(R.id.root, open)
        val ref = PendingIntent.getBroadcast(ctx, 2, Intent(ctx, TickReceiver::class.java).setAction(TickReceiver.REFRESH),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        rv.setOnClickPendingIntent(R.id.refresh, ref)
        m.updateAppWidget(id, rv)
    }

    /** Texto para lectores de pantalla (TalkBack): o widget é unha imaxe e sen isto non se podería ler. */
    private fun describe(ctx: Context, kind: Int, sid: String, items: List<Item>, dow: Int, now: Int, nd: Int): String {
        val parts = mutableListOf<String>()
        if (kind == 1) parts.add("Horario ${Data.name(ctx, sid)}, ${items.size} sesións.")
        val today = if (dow < nd) items.filter { it.day == dow } else emptyList()
        val cur = today.firstOrNull { now >= it.start && now < it.end }
        if (cur != null) {
            val room = Data.roomLabel(cur.room)
            parts.add("Agora: ${cur.name}${if (room.isEmpty()) "" else ", $room"}, quedan ${cur.end - now} minutos.")
        } else if (kind != 1) parts.add("Agora non hai clase.")
        val nx = if (cur == null) Renderer.nextItem(items, dow, now) else null
        if (nx != null) {
            val (it0, k) = nx
            val room = Data.roomLabel(it0.room)
            val day = when (k) { 0 -> "hoxe"; 1 -> "mañá"; else -> Data.DAYS[it0.day] }
            parts.add("Seguinte: $day ás ${Data.fmt(it0.start)}, ${it0.name}${if (room.isEmpty()) "" else ", $room"}.")
        }
        return parts.joinToString(" ")
    }

    private fun errorBitmap(ctx: Context): Bitmap {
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

    // ---------- alarmas: unha ao comezo e ao final de cada clase ----------
    private fun pi(ctx: Context) = PendingIntent.getBroadcast(ctx, 1, Intent(ctx, TickReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    /** Milisegundos ata o momento no que convén redebuxar: cambio de clase, cambio de día, ou como máximo 30 min
     *  (5 min se hai unha clase en curso, para que o "quedan X min" non vaia moi atrasado). */
    private fun nextTrigger(ctx: Context): Long {
        val cal = Calendar.getInstance()
        val nowMs = cal.timeInMillis
        val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val into = cal.get(Calendar.SECOND) * 1000L + cal.get(Calendar.MILLISECOND)
        var wait = 30 * 60_000L
        val toMidnight = (24 * 60 - nowMin) * 60_000L - into + 60_000L
        if (toMidnight < wait) wait = toMidnight
        for ((sid, _) in Data.profiles(ctx)) {
            if (dow >= Data.days(ctx, sid)) continue
            val today = Data.parse(Data.load(ctx, sid)).filter { it.day == dow }
            val next = today.flatMap { listOf(it.start, it.end) }.filter { it > nowMin }.minOrNull()
            if (next != null) wait = minOf(wait, (next - nowMin) * 60_000L - into)
            if (today.any { nowMin >= it.start && nowMin < it.end }) wait = minOf(wait, 5 * 60_000L)
        }
        return nowMs + maxOf(wait, 60_000L)
    }

    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC, nextTrigger(ctx), pi(ctx))
    }

    fun cancel(ctx: Context) {
        (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi(ctx))
    }
}
