package gal.horario.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.util.Log
import android.view.View
import android.widget.RemoteViews

object Refresh {
    private const val TAG = "Horario"

    /** Un fallo nunha tarefa secundaria non debe impedir actualizar os widgets. */
    private fun safely(what: String, block: () -> Unit) {
        try { block() } catch (e: Exception) { Log.w(TAG, "Fallou $what", e) }
    }

    private val PROVIDERS = listOf(ClockWidget::class.java to 0, ScheduleWidget::class.java to 1, NextWidget::class.java to 2)

    /** 0 = reloxo, 1 = horario semanal, 2 = seguinte clase. */
    fun kindOf(className: String?): Int = PROVIDERS.firstOrNull { it.first.name == className }?.second ?: 0

    fun all(ctx: Context) {
        safely("Icon.sync") { Icon.sync(ctx) }
        safely("Notify.schedule") { Notify.schedule(ctx) }
        safely("Quiet.update") { Quiet.update(ctx) }
        val m = AppWidgetManager.getInstance(ctx)
        var n = 0
        PROVIDERS.forEach { (cls, kind) ->
            val ids = m.getAppWidgetIds(ComponentName(ctx, cls))
            n += ids.size
            ids.forEach { update(ctx, m, it, kind) }
        }
        if (n == 0) Alarms.cancel(ctx) else Alarms.schedule(ctx)
    }

    /** Se algo falla ao debuxar, o widget mostra unha mensaxe en vez de quedar en branco. */
    fun update(ctx: Context, m: AppWidgetManager, id: Int, kind: Int) {
        try {
            draw(ctx, m, id, kind)
        } catch (e: Throwable) {
            Log.e(TAG, "Non se puido debuxar o widget $id", e)
            try {
                val rv = RemoteViews(ctx.packageName, R.layout.widget_image)
                rv.setImageViewBitmap(R.id.img, ErrorCard.bitmap(ctx))
                rv.setViewVisibility(R.id.refresh, View.GONE)
                rv.setContentDescription(R.id.img, ctx.getString(R.string.widget_error_desc))
                rv.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(ctx, id, Intent(ctx, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                m.updateAppWidget(id, rv)
            } catch (e2: Throwable) { Log.e(TAG, "Sen tarxeta de erro", e2) }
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
        Look.px = w / wd.toFloat()
        val (dow, now) = Moment.now()
        val off = Holidays.checker(ctx)
        val sid = Profiles.widgetSchedule(ctx, id)
        val rules = Rules(ctx, sid)
        val items = rules.withExtras(Profiles.items(ctx, sid), horizon = 6)
        Look.configure(ctx, sid)
        val days = Profiles.days(ctx, sid)
        val bmp = when (kind) {
            0 -> ClockRenderer.draw(w, h, items, if (dow in days) dow else days.firstOrNull { it > dow } ?: days.first(), now, dow in days, dow, rules.upcoming)
            1 -> ScheduleRenderer.draw(w, h, rules.week(items, dow), if (dow in days && !off(0)) dow else -1, now)
            else -> NextCardRenderer.draw(w, h, items, dow, now, rules.upcoming)
        }
        val rv = RemoteViews(ctx.packageName, R.layout.widget_image)
        rv.setImageViewBitmap(R.id.img, bmp)
        rv.setContentDescription(R.id.img, Describe.of(ctx, kind, sid, items, dow, now, days, rules.upcoming))
        rv.setViewVisibility(R.id.refresh, if (kind == 0 && Settings.showRefresh.get(ctx)) View.VISIBLE else View.GONE)
        rv.setInt(R.id.refresh, "setColorFilter", Look.iconTint())
        val open = PendingIntent.getActivity(ctx, id, Intent(ctx, MainActivity::class.java).putExtra("sid", sid),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        rv.setOnClickPendingIntent(R.id.root, open)
        val ref = PendingIntent.getBroadcast(ctx, 2, Intent(ctx, TickReceiver::class.java).setAction(TickReceiver.REFRESH),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        rv.setOnClickPendingIntent(R.id.refresh, ref)
        m.updateAppWidget(id, rv)
    }
}
