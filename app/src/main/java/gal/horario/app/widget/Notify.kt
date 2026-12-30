package gal.horario.app

import android.app.*
import android.content.Context
import android.content.Intent

/** Aviso uns minutos antes de cada clase do horario principal. Só hai unha alarma programada: a seguinte. */
object Notify {
    private const val CHANNEL = "class"

    private fun intent(ctx: Context) = Scheduler.intent(ctx, TickReceiver.NOTIFY)

    fun schedule(ctx: Context) {
        Scheduler.cancel(ctx, Scheduler.NOTIFY, intent(ctx))
        if (!Settings.notify.get(ctx)) return
        val sid = Settings.mainId(ctx)
        val rules = Rules(ctx, sid)
        val items = rules.withExtras(TxtFormat.parse(Profiles.load(ctx, sid)))
        val lead = Settings.notifyLead.get(ctx)
        val last = Settings.lastNotified.get(ctx)
        val rule = rules.upcoming
        val (dow, now) = Moment.now()
        val (next, k) = nextNotice(items, dow, now, Profiles.days(ctx, sid), rule) { k, start -> key(sid, k, start) == last } ?: return
        val same = Timeline.on(items, dow, k, rule).filter { it.start == next.start }
        val text = listOf(fmtTime(next.start), roomLabel(next.room, ctx.getString(Terms.of(ctx, sid).id(R.string.room_format))), next.detail, next.note)
            .filter { it.isNotEmpty() }.joinToString(" · ")
        val alarm = intent(ctx).putExtra("sid", sid).putExtra("key", key(sid, k, next.start))
            .putExtra("title", same.joinToString(" / ") { it.name }).putExtra("text", text)
        val at = maxOf(Scheduler.timeAt(k, next.start - lead), System.currentTimeMillis() + 1_000L)
        Scheduler.set(ctx, Scheduler.NOTIFY, alarm, at, exact = true)
    }

    private fun key(sid: String, k: Int, start: Int) = "$sid-${Holidays.dateIn(k)}-$start"

    fun show(ctx: Context, i: Intent) {
        if (!Settings.notify.get(ctx)) return
        i.getStringExtra("key")?.let { Settings.lastNotified.set(ctx, it) }
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(CHANNEL, ctx.getString(R.string.notify_section), NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(ctx, 3, Intent(ctx, MainActivity::class.java).putExtra("sid", i.getStringExtra("sid")),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        nm.notify(1, Notification.Builder(ctx, CHANNEL).setSmallIcon(R.drawable.ic_mono)
            .setContentTitle(i.getStringExtra("title")).setContentText(i.getStringExtra("text"))
            .setColor(ThemeColors.accent(ctx, Settings.look(ctx), Settings.isNight(ctx))).setContentIntent(open).setAutoCancel(true)
            .setTimeoutAfter((Settings.notifyLead.get(ctx) + 15) * 60_000L).build())
    }
}
