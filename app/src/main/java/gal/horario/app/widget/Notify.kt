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
        val lead = Settings.notifyLead.get(ctx)
        val now = System.currentTimeMillis()
        val last = Settings.lastNotified.get(ctx)
        // Conta a hora da clase, non a do aviso: se o aviso aínda non saíu, reprográmase para xa en vez de perderse.
        val rule = Rules(ctx, sid).upcoming
        val (next, k) = Timeline.find(items, Moment.now().dow, Profiles.days(ctx, sid), rule) { k, i ->
            startOf(k, i.start) > now && key(sid, k, i.start) != last
        } ?: return
        val same = Timeline.on(items, Moment.now().dow, k, rule).filter { it.start == next.start }
        val text = listOf(fmtTime(next.start), roomLabel(next.room, ctx.getString(R.string.room_format)), next.detail, next.note)
            .filter { it.isNotEmpty() }.joinToString(" · ")
        val p = pi(ctx, intent(ctx).putExtra("sid", sid).putExtra("key", key(sid, k, next.start))
            .putExtra("title", same.joinToString(" / ") { it.name }).putExtra("text", text))
        val at = maxOf(startOf(k, next.start) - lead * 60_000L, now + 1_000L)
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
    }

    private fun dayIn(k: Int) = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, k) }
    private fun startOf(k: Int, start: Int) = dayIn(k).apply {
        set(Calendar.HOUR_OF_DAY, start / 60); set(Calendar.MINUTE, start % 60)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    private fun key(sid: String, k: Int, start: Int) = "$sid-${Holidays.key(dayIn(k))}-$start"

    fun show(ctx: Context, i: Intent) {
        if (!Settings.notify.get(ctx)) return
        i.getStringExtra("key")?.let { Settings.lastNotified.set(ctx, it) }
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
