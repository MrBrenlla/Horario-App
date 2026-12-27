package gal.horario.app

import android.content.Context

/** Cambios puntuais de cada horario (os pasados descártanse ao gardar). */
object Changes {
    private fun pref(sid: String) = Pref("x_$sid", "")
    fun all(c: Context, sid: String) = pref(sid).get(c).lines().mapNotNull { Change.decode(it) }
    fun save(c: Context, sid: String, l: List<Change>) =
        pref(sid).set(c, l.filter { it.date >= Holidays.dateIn(0) }.distinct().joinToString("\n") { it.encode() })
}
