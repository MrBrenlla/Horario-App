package gal.horario.app

import android.content.Context

/** Texto de accesibilidade dos widgets (TalkBack). */
object Describe {
    /** Texto para lectores de pantalla (TalkBack): o widget é unha imaxe e sen isto non se podería ler. */
    fun of(ctx: Context, kind: Int, sid: String, items: List<Item>, dow: Int, now: Int, nd: Int): String {
        val parts = mutableListOf<String>()
        if (kind == 1) parts.add("Horario ${Profiles.name(ctx, sid)}, ${items.size} sesións.")
        val today = if (dow < nd) items.filter { it.day == dow } else emptyList()
        val cur = today.firstOrNull { now >= it.start && now < it.end }
        if (cur != null) {
            val room = roomLabel(cur.room)
            parts.add("Agora: ${cur.name}${if (room.isEmpty()) "" else ", $room"}, quedan ${cur.end - now} minutos.")
        } else if (kind != 1) parts.add("Agora non hai clase.")
        val nx = if (cur == null) Timeline.nextItem(items, dow, now, nd) else null
        if (nx != null) {
            val (it0, k) = nx
            val room = roomLabel(it0.room)
            val day = when (k) { 0 -> "hoxe"; 1 -> "mañá"; else -> Days.LONG[it0.day] }
            parts.add("Seguinte: $day ás ${fmtTime(it0.start)}, ${it0.name}${if (room.isEmpty()) "" else ", $room"}.")
        }
        return parts.joinToString(" ")
    }

}
