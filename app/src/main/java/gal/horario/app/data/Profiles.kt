package gal.horario.app

import android.content.Context

/**
 * Os horarios gardados. Claves en Prefs, por id de horario: `n_` nome, `t_` clases (txt), `d_` días (5/7),
 * `c_`/`k_` cores (ver Colors), `w_<idWidget>` horario de cada widget. `ids` = lista, `active` = predeterminado.
 */
object Profiles {
    private fun P(c: Context) = Prefs.sp(c)

    /** Primeira vez: o horario que xa había gardado pasa a ser o horario 1. */
    private fun ensure(c: Context) {
        val p = P(c)
        if (p.contains("ids")) return
        p.edit().putString("ids", "1").putString("active", "1").putString("n_1", c.getString(R.string.default_schedule_1))
            .putString("t_1", p.getString("t", "")).putString("c_1", p.getString("c", "")).apply()
    }

    private fun idList(c: Context): List<String> { ensure(c); return (P(c).getString("ids", "1") ?: "1").split(",").filter { it.isNotEmpty() } }

    /** Horario que mostran os widgets que non teñen unha escolla propia (por exemplo, os colocados en versións antigas). */
    fun defaultId(c: Context): String { val l = idList(c); val a = P(c).getString("active", "1") ?: "1"; return if (a in l) a else l.first() }

    /** Lista de (id, nome). */
    fun all(c: Context): List<Pair<String, String>> = idList(c).map { it to (P(c).getString("n_$it", null) ?: c.getString(R.string.default_schedule)) }
    fun name(c: Context, id: String): String = P(c).getString("n_$id", null) ?: c.getString(R.string.default_schedule)
    fun rename(c: Context, id: String, name: String) { P(c).edit().putString("n_$id", name).apply() }

    /** Cada widget lembra que horario mostra. Se non ten escolla ou o horario xa non existe, usa o predeterminado. */
    fun widgetSchedule(c: Context, wid: Int): String {
        val s = P(c).getString("w_$wid", null)
        return if (s != null && s in idList(c)) s else defaultId(c)
    }
    fun setWidgetSchedule(c: Context, wid: Int, id: String) { P(c).edit().putString("w_$wid", id).apply() }
    fun clearWidget(c: Context, wid: Int) { P(c).edit().remove("w_$wid").apply() }

    fun summary(c: Context, id: String): String {
        val l = TxtFormat.parse(load(c, id)); val r = c.getString(if (days(c, id) == 7) R.string.range_full else R.string.range_week)
        if (l.isEmpty()) return c.getString(R.string.empty_summary, r)
        val m = l.map { it.name.lowercase() }.distinct().size
        return listOf(c.resources.getQuantityString(R.plurals.sessions, l.size, l.size), c.resources.getQuantityString(R.plurals.subjects, m, m), r).joinToString(" · ")
    }

    /** Crea un horario (baleiro ou copia doutro). Devolve o seu id. */
    fun add(c: Context, name: String, copyFrom: String?): String {
        val l = idList(c); val p = P(c)
        val id = ((l.mapNotNull { it.toIntOrNull() }.maxOrNull() ?: 0) + 1).toString()
        p.edit().putString("ids", (l + id).joinToString(",")).putString("n_$id", name)
            .putString("t_$id", if (copyFrom != null) p.getString("t_$copyFrom", "") else "")
            .putString("c_$id", if (copyFrom != null) p.getString("c_$copyFrom", "") else "")
            .putInt("d_$id", if (copyFrom != null) p.getInt("d_$copyFrom", 5) else 5)
            .putString("k_$id", if (copyFrom != null) p.getString("k_$copyFrom", "") else "").apply()
        return id
    }

    fun delete(c: Context, id: String) {
        val l = idList(c); if (l.size <= 1) return
        val rest = l - id
        val e = P(c).edit().putString("ids", rest.joinToString(",")).remove("n_$id").remove("t_$id").remove("c_$id").remove("d_$id").remove("k_$id")
        if (defaultId(c) == id) e.putString("active", rest.first())
        e.apply()
    }

    /** Días do horario: 5 (luns a venres) ou 7 (luns a domingo). */
    fun days(c: Context, id: String): Int = P(c).getInt("d_$id", 5)
    fun setDays(c: Context, id: String, n: Int) { P(c).edit().putInt("d_$id", n).apply() }

    /** Texto txt bruto do horario. */
    fun load(c: Context, id: String): String { ensure(c); return P(c).getString("t_$id", "") ?: "" }
    fun save(c: Context, id: String, t: String) { ensure(c); P(c).edit().putString("t_$id", t).apply() }

    /** As sesións do horario (e deixa cargadas as súas cores para Colors.color). */
    fun items(c: Context, id: String): List<Item> { Colors.load(c, id); val l = TxtFormat.parse(load(c, id)); Colors.assign(c, id, l); return l }
    fun saveItems(c: Context, id: String, l: List<Item>) { save(c, id, TxtFormat.serialize(l)); Colors.load(c, id); Colors.assign(c, id, l) }
}
