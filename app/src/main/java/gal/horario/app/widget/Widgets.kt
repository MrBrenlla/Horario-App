package gal.horario.app

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle

abstract class BaseWidget(private val kind: Int) : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, m: AppWidgetManager, ids: IntArray) {
        ids.forEach { Refresh.update(ctx, m, it, kind) }
        Alarms.schedule(ctx)
    }
    override fun onDeleted(ctx: Context, ids: IntArray) { ids.forEach { Profiles.clearWidget(ctx, it) } }
    override fun onAppWidgetOptionsChanged(ctx: Context, m: AppWidgetManager, id: Int, o: Bundle) {
        Refresh.update(ctx, m, id, kind)
    }
}

class ClockWidget : BaseWidget(0)
class ScheduleWidget : BaseWidget(1)
class NextWidget : BaseWidget(2)

class TickReceiver : BroadcastReceiver() {
    companion object { const val REFRESH = "gal.horario.app.REFRESH"; const val PINNED = "gal.horario.app.PINNED"; const val NOTIFY = "gal.horario.app.NOTIFY"; const val QUIET = "gal.horario.app.QUIET" }
    override fun onReceive(ctx: Context, i: Intent) {
        if (i.action == PINNED) {
            // widget colocado desde a app: lembrar o horario escollido
            val wid = i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            val sid = i.getStringExtra("sid")
            if (wid != AppWidgetManager.INVALID_APPWIDGET_ID && sid != null) Profiles.setWidgetSchedule(ctx, wid, sid)
        }
        if (i.action == NOTIFY) Notify.show(ctx, i)
        Refresh.all(ctx)
        if (i.action == REFRESH) android.widget.Toast.makeText(ctx, ctx.getString(R.string.widget_updated), android.widget.Toast.LENGTH_SHORT).show()
    }
}
