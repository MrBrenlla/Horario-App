package gal.horario.app

import android.app.AlertDialog
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.view.View
import android.widget.*

/** «Engadir widget» desde a app: escoller tipo (e horario, se hai varios) e pedirlle ao lanzador que o coloque. */
class PinWidget(app: MainActivity) : AppUi(app) {
    private val manager get() = AppWidgetManager.getInstance(act)

    fun show() {
        if (!manager.isRequestPinAppWidgetSupported) { unsupported(); return }
        sheet("Widgets") { col, close ->
            listOf(
                Triple(R.string.w_clock, R.drawable.preview_clock, ClockWidget::class.java),
                Triple(R.string.w_sched, R.drawable.preview_schedule, ScheduleWidget::class.java),
                Triple(R.string.w_next, R.drawable.preview_next, NextWidget::class.java)
            ).forEach { (title, preview, cls) ->
                val card = card { close(); chooseSchedule(cls) }
                card.addView(ImageView(act).apply { setImageResource(preview); adjustViewBounds = true }, lp(-1, dp(110), b = 8))
                card.addView(label(act.getString(title)))
                col.addView(card, lp(-1, -2, b = 10))
            }
        }
    }

    private fun chooseSchedule(cls: Class<*>) {
        val all = Profiles.all(act)
        if (all.size == 1) { pin(cls, all.first().first); return }
        sheet(act.getString(R.string.schedule)) { col, close ->
            all.forEach { (id, name) ->
                val card = card { close(); pin(cls, id) }
                card.addView(label(name))
                col.addView(card, lp(-1, -2, b = 10))
            }
        }
    }

    private fun pin(cls: Class<*>, id: String) {
        // O lanzador engade o id do widget novo a este intent, por iso ten que ser mutable.
        val done = PendingIntent.getBroadcast(act, 100 + (id.toIntOrNull() ?: 0),
            Intent(act, TickReceiver::class.java).setAction(TickReceiver.PINNED).putExtra("sid", id),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        if (!manager.requestPinAppWidget(ComponentName(act, cls), null, done)) unsupported()
    }

    private fun unsupported() = Toast.makeText(act, act.getString(R.string.widget_help), Toast.LENGTH_LONG).show()

}
