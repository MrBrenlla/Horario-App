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
    companion object { const val REFRESH = "gal.horario.app.REFRESH" }
    override fun onReceive(ctx: Context, i: Intent) {
        Refresh.all(ctx)
        if (i.action == REFRESH) android.widget.Toast.makeText(ctx, ctx.getString(R.string.widget_updated), android.widget.Toast.LENGTH_SHORT).show()
    }
}
