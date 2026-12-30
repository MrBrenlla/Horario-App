package gal.horario.app

import android.content.Context

/** Sesións soltas de cada horario (as pasadas descártanse ao gardar). */
object Extras {
    private fun pref(sid: String) = Pref("e_$sid", "")
    fun all(c: Context, sid: String) = pref(sid).get(c).lines().mapNotNull { Extra.decode(it) }
    /** Engade ou substitúe unha sesión. Se é unha clase movida, deixa anulada a data orixinal. */
    fun put(c: Context, sid: String, old: Extra?, new: Extra) {
        val others = all(c, sid).filterNot { it == old || (new.moved && it.moved && it.cancellation() == new.cancellation()) }
        save(c, sid, others + new)
        if (new.moved) Changes.save(c, sid, Changes.all(c, sid) + new.cancellation())
    }

    /** Quita a sesión; se era unha clase movida, volve á súa data orixinal. */
    fun remove(c: Context, sid: String, extra: Extra) {
        save(c, sid, all(c, sid) - extra)
        if (extra.moved) Changes.save(c, sid, Changes.all(c, sid) - extra.cancellation())
    }

    fun save(c: Context, sid: String, l: List<Extra>) =
        pref(sid).set(c, l.filter { it.date >= Holidays.dateIn(0) }.distinct().joinToString("\n") { it.encode() })
}
