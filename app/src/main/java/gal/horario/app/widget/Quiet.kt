package gal.horario.app

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/** Modo «só prioridade» mentres hai clase no horario principal. Só hai unha alarma: o seguinte cambio. */
object Quiet {
    fun update(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val pi = PendingIntent.getBroadcast(ctx, 4, Intent(ctx, TickReceiver::class.java).setAction(TickReceiver.QUIET),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        am.cancel(pi)
        if (!nm.isNotificationPolicyAccessGranted) return
        val on = Settings.mute.get(ctx)
        val sid = Settings.mainId(ctx)
        val items = TxtFormat.parse(Profiles.load(ctx, sid)).filter { !it.other }
        val (dow, now) = Moment.now()
        val days = Profiles.days(ctx, sid)
        val rule = Rules(ctx, sid).upcoming
        val current = if (on) Timeline.current(items, dow, now, days, rule) else null
        apply(ctx, nm, current != null)
        if (!on) return
        val (minute, k) = if (current != null) current.end to 0
            else Timeline.nextItem(items, dow, now, days, rule)?.let { it.first.start to it.second } ?: return
        val at = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, k)
            set(Calendar.HOUR_OF_DAY, minute / 60); set(Calendar.MINUTE, minute % 60)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }

    private fun apply(ctx: Context, nm: NotificationManager, quiet: Boolean) {
        val mine = Settings.muted.get(ctx)
        if (quiet && !mine && nm.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL) {
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY); Settings.muted.set(ctx, true)
        } else if (!quiet && mine) {
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL); Settings.muted.set(ctx, false)
        }
    }
}
