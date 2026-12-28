package gal.horario.app

import android.app.NotificationManager
import android.content.Context

/** Modo «só prioridade» mentres hai clase no horario principal. Só hai unha alarma: o seguinte cambio. */
object Quiet {
    fun update(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val alarm = Scheduler.intent(ctx, TickReceiver.QUIET)
        Scheduler.cancel(ctx, Scheduler.QUIET, alarm)
        if (!nm.isNotificationPolicyAccessGranted) return
        if (!Settings.mute.get(ctx)) { apply(ctx, nm, false); return }
        val sid = Settings.mainId(ctx)
        val rules = Rules(ctx, sid)
        val items = rules.withExtras(TxtFormat.parse(Profiles.load(ctx, sid))).filter { !it.other }
        val (dow, now) = Moment.now()
        val state = quietState(items, dow, now, Profiles.days(ctx, sid), rules.upcoming)
        apply(ctx, nm, state.inClass)
        val (minute, k) = state.change ?: return
        Scheduler.set(ctx, Scheduler.QUIET, alarm, Scheduler.timeAt(k, minute), exact = true)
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
