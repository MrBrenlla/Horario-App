package gal.horario.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/** Único sitio que programa alarmas. Cada tipo ten o seu código e só unha alarma pendente. */
object Scheduler {
    const val REDRAW = 1
    const val NOTIFY = 3
    const val QUIET = 4

    private fun manager(c: Context) = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private fun pending(c: Context, code: Int, i: Intent) =
        PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    fun intent(c: Context, action: String? = null) = Intent(c, TickReceiver::class.java).setAction(action)

    /** `exact` esperta o teléfono á hora exacta, se o sistema o permite. */
    fun set(c: Context, code: Int, i: Intent, at: Long, exact: Boolean) {
        val am = manager(c)
        val type = if (exact) AlarmManager.RTC_WAKEUP else AlarmManager.RTC
        if (exact && (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())) am.setExactAndAllowWhileIdle(type, at, pending(c, code, i))
        else am.setAndAllowWhileIdle(type, at, pending(c, code, i))
    }

    fun cancel(c: Context, code: Int, i: Intent) = manager(c).cancel(pending(c, code, i))

    /** Momento (ms) dun minuto do día, dentro de `k` días. */
    fun timeAt(k: Int, minute: Int): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, k)
        set(Calendar.HOUR_OF_DAY, minute / 60); set(Calendar.MINUTE, minute % 60)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
