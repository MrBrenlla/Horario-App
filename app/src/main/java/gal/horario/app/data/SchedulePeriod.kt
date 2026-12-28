package gal.horario.app

import android.content.Context

/** Inicio e fin de cada horario: fóra deles non hai clases nin avisos. */
object SchedulePeriod {
    private fun pref(sid: String) = Pref("p_$sid", "")
    fun get(c: Context, sid: String): Period = parsePeriods(pref(sid).get(c)).firstOrNull() ?: ALWAYS
    fun set(c: Context, sid: String, p: Period) = pref(sid).set(c, if (p == ALWAYS) "" else "${p.from}-${p.to}")
}
