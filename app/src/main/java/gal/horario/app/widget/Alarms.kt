package gal.horario.app

import android.content.Context

/** Alarmas que redebuxan os widgets. */
object Alarms {
    private fun nextTrigger(ctx: Context): Long {
        val (dow, now) = Moment.now()
        var wait = 30
        for ((sid, _) in Profiles.all(ctx)) {
            if (dow !in Profiles.days(ctx, sid)) continue
            val rules = Rules(ctx, sid)
            val today = Timeline.on(rules.withExtras(TxtFormat.parse(Profiles.load(ctx, sid))), dow, 0, rules.upcoming)
            wait = minOf(wait, redrawWait(today, now))
        }
        // tamén ao cambiar de día
        val midnight = Scheduler.timeAt(1, 1)
        return minOf(Scheduler.timeAt(0, now + maxOf(wait, 1)), midnight)
    }

    fun schedule(ctx: Context) = Scheduler.set(ctx, Scheduler.REDRAW, Scheduler.intent(ctx), nextTrigger(ctx), exact = false)
    fun cancel(ctx: Context) = Scheduler.cancel(ctx, Scheduler.REDRAW, Scheduler.intent(ctx))
}
