package gal.horario.app

import android.content.Context

/** Texto de accesibilidade dos widgets (TalkBack). */
object Describe {
    /** Texto para lectores de pantalla (TalkBack): o widget é unha imaxe e sen isto non se podería ler. */
    fun of(ctx: Context, kind: Int, sid: String, items: List<Item>, dow: Int, now: Int, days: List<Int>, rule: Rule): String {
        val parts = mutableListOf<String>()
        if (kind == 1) parts.add(ctx.getString(R.string.a11y_schedule, Profiles.name(ctx, sid), ctx.resources.getQuantityString(R.plurals.sessions, items.size, items.size)))
        val cur = Timeline.current(items, dow, now, days, rule)
        if (cur != null) {
            val room = roomLabel(cur.room, ctx.getString(Terms.of(ctx, sid).id(R.string.room_format)))
            parts.add(ctx.getString(R.string.a11y_now, Timeline.names(Timeline.on(items, dow, 0, rule), cur, now) + (if (room.isEmpty()) "" else ", $room"), ctx.resources.getQuantityString(R.plurals.minutes, cur.end - now, cur.end - now)))
        } else if (kind != 1) parts.add(ctx.getString(Terms.of(ctx, sid).id(R.string.a11y_no_class)))
        val nx = if (cur == null) Timeline.nextItem(items, dow, now, days, rule) else null
        if (nx != null) {
            val (it0, k) = nx
            val room = roomLabel(it0.room, ctx.getString(Terms.of(ctx, sid).id(R.string.room_format)))
            val day = when (k) { 0 -> ctx.getString(R.string.today); 1 -> ctx.getString(R.string.tomorrow); else -> Holidays.dayName(ctx.resources, k, it0.day, long = true) }
            parts.add(ctx.getString(R.string.a11y_next, day, fmtTime(it0.start), Timeline.names(Timeline.on(items, dow, k, rule), it0) + (if (room.isEmpty()) "" else ", $room")))
        }
        return parts.joinToString(" ")
    }

}
