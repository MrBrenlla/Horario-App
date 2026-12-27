package gal.horario.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.PowerManager
import android.content.Context
import android.content.Intent
import android.widget.*

/** Aviso de optimización de batería: só se hai widgets ou avisos que o sistema poida frear. */
class BatterySection(app: MainActivity, private val render: () -> Unit) : AppUi(app) {
    fun addTo(col: LinearLayout) {
        // aforro de batería: só se o sistema pode frear a app e hai algo que frear
        val on = Settings.notify.get(act) || Settings.mute.get(act)
        val widgets = listOf(ClockWidget::class.java, ScheduleWidget::class.java, NextWidget::class.java)
            .any { AppWidgetManager.getInstance(act).getAppWidgetIds(ComponentName(act, it)).isNotEmpty() }
        val power = act.getSystemService(Context.POWER_SERVICE) as PowerManager
        if ((on || widgets) && !power.isIgnoringBatteryOptimizations(act.packageName)) {
            col.addView(note(act.getString(R.string.battery_note)), lp(-1, -2, t = 8, b = 6))
            col.addView(pill(act.getString(R.string.battery_button)) {
                try { act.startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                catch (e: Exception) { toast(act.getString(R.string.io_error)) }
            }, lp(-2, -2))
        }
    }
}
