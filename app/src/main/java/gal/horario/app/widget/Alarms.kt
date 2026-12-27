package gal.horario.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/** Alarmas que redebuxan os widgets ao comezo e ao final de cada clase. */
object Alarms {
    private fun pi(ctx: Context) = PendingIntent.getBroadcast(ctx, 1, Intent(ctx, TickReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    /** Milisegundos ata o momento no que convén redebuxar: cambio de clase, cambio de día, ou como máximo 30 min
     *  (5 min se hai unha clase en curso, para que o "quedan X min" non vaia moi atrasado). */
    private fun nextTrigger(ctx: Context): Long {
        val cal = Calendar.getInstance()
        val nowMs = cal.timeInMillis
        val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val into = cal.get(Calendar.SECOND) * 1000L + cal.get(Calendar.MILLISECOND)
        var wait = 30 * 60_000L
        val toMidnight = (24 * 60 - nowMin) * 60_000L - into + 60_000L
        if (toMidnight < wait) wait = toMidnight
        for ((sid, _) in Profiles.all(ctx)) {
            if (dow !in Profiles.days(ctx, sid)) continue
            val today = Timeline.on(TxtFormat.parse(Profiles.load(ctx, sid)), dow, 0, Rules(ctx, sid).upcoming)
            val next = today.flatMap { listOf(it.start, it.end) }.filter { it > nowMin }.minOrNull()
            if (next != null) wait = minOf(wait, (next - nowMin) * 60_000L - into)
            // tamén nos ocos entre clases, pola conta atrás
            if (today.isNotEmpty() && nowMin >= today.first().start && nowMin < today.maxOf { it.end }) wait = minOf(wait, 5 * 60_000L)
        }
        return nowMs + maxOf(wait, 60_000L)
    }

    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC, nextTrigger(ctx), pi(ctx))
    }

    fun cancel(ctx: Context) {
        (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi(ctx))
    }
}
