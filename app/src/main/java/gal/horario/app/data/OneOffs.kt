package gal.horario.app

import android.content.Context

/** Sesións soltas de cada horario (as pasadas descártanse ao gardar). */
object Extras {
    private fun pref(sid: String) = Pref("e_$sid", "")
    fun all(c: Context, sid: String) = pref(sid).get(c).lines().mapNotNull { Extra.decode(it) }
    fun save(c: Context, sid: String, l: List<Extra>) =
        pref(sid).set(c, l.filter { it.date >= Holidays.dateIn(0) }.distinct().joinToString("\n") { it.encode() })
}
