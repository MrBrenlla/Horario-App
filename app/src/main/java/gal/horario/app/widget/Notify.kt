package gal.horario.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/** Aviso uns minutos antes de cada clase do horario principal. Só hai unha alarma programada: a seguinte. */
object Notify {
    private const val CHANNEL = "class"

    private fun pi(ctx: Context, i: Intent) = PendingIntent.getBroadcast(ctx, 3, i,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    private fun intent(ctx: Context) = Intent(ctx, TickReceiver::class.java).setAction(TickReceiver.NOTIFY)

    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi(ctx, intent(ctx)))
        if (!Settings.notify.get(ctx)) return
        val sid = Settings.mainId(ctx)
        val items = TxtFormat.parse(Profiles.load(ctx, sid))
        val days = Profiles.days(ctx, sid)
        val off = Holidays.checker(ctx)
        val lead = Settings.notifyLead.get(ctx)
        val now = System.currentTimeMillis()
        for (k in 0..60) {
            if (off(k)) continue
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, k) }
            val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            if (dow !in days) continue
            fun at(start: Int) = (cal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, start / 60); set(Calendar.MINUTE, start % 60)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, -lead)
            }.timeInMillis
            val next = items.filter { it.day == dow && at(it.start) > now }.minByOrNull { it.start } ?: continue
            val same = items.filter { it.day == dow && it.start == next.start }
            val text = listOf(fmtTime(next.start), roomLabel(next.room, ctx.getString(R.string.room_format)), next.detail)
                .filter { it.isNotEmpty() }.joinToString(" · ")
            val p = pi(ctx, intent(ctx).putExtra("sid", sid).putExtra("title", same.joinToString(" / ") { it.name }).putExtra("text", text))
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at(next.start), p)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at(next.start), p)
            return
        }
    }

    fun show(ctx: Context, i: Intent) {
        if (!Settings.notify.get(ctx)) return
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(CHANNEL, ctx.getString(R.string.notify_section), NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(ctx, 3, Intent(ctx, MainActivity::class.java).putExtra("sid", i.getStringExtra("sid")),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        nm.notify(1, Notification.Builder(ctx, CHANNEL).setSmallIcon(R.drawable.ic_mono)
            .setContentTitle(i.getStringExtra("title")).setContentText(i.getStringExtra("text"))
            .setColor(Settings.accent.get(ctx)).setContentIntent(open).setAutoCancel(true)
            .setTimeoutAfter((Settings.notifyLead.get(ctx) + 15) * 60_000L).build())
    }
}
