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

    /** "Lu–Ve" se son seguidos (tres ou máis); se non, "Lu, Mé, Ve". */
    private fun range(c: Context, d: List<Int>): String {
        val n = c.resources.getStringArray(R.array.days_short)
        return if (d.size > 2 && d.last() - d.first() == d.size - 1) "${n[d.first()]}–${n[d.last()]}" else d.joinToString(", ") { n[it] }
    }
    fun summary(c: Context, id: String): String {
        val l = TxtFormat.parse(load(c, id)); val r = range(c, days(c, id))
        if (l.isEmpty()) return c.getString(R.string.empty_summary, r)
        val m = l.map { it.name.lowercase() }.distinct().size
        return listOf(c.resources.getQuantityString(R.plurals.sessions, l.size, l.size), c.resources.getQuantityString(Terms.of(c, id).id(R.plurals.subjects), m, m), r).joinToString(" · ")
    }

    /** Crea un horario (baleiro ou copia doutro). Devolve o seu id. */
    fun add(c: Context, name: String, copyFrom: String?): String {
        val l = idList(c); val p = P(c)
        val id = ((l.mapNotNull { it.toIntOrNull() }.maxOrNull() ?: 0) + 1).toString()
        p.edit().putString("ids", (l + id).joinToString(",")).putString("n_$id", name)
            .putString("t_$id", if (copyFrom != null) p.getString("t_$copyFrom", "") else "")
            .putString("c_$id", if (copyFrom != null) p.getString("c_$copyFrom", "") else "")
            .putInt("m_$id", if (copyFrom != null) mask(c, copyFrom) else WEEK)
            .putString("x_$id", if (copyFrom != null) p.getString("x_$copyFrom", "") else "")
            .putBoolean("g_$id", copyFrom != null && isGeneric(c, copyFrom))
            .putString("e_$id", if (copyFrom != null) p.getString("e_$copyFrom", "") else "")
            .putString("p_$id", if (copyFrom != null) p.getString("p_$copyFrom", "") else "")
            .putString("q_$id", if (copyFrom != null) p.getString("q_$copyFrom", "") else "")
            .putString("k_$id", if (copyFrom != null) p.getString("k_$copyFrom", "") else "").apply()
        return id
    }

    fun delete(c: Context, id: String) {
        val l = idList(c); if (l.size <= 1) return
        val rest = l - id
        val e = P(c).edit().putString("ids", rest.joinToString(",")).remove("n_$id").remove("t_$id").remove("c_$id").remove("d_$id").remove("m_$id").remove("x_$id").remove("q_$id").remove("g_$id").remove("e_$id").remove("p_$id").remove("k_$id")
        if (defaultId(c) == id) e.putString("active", rest.first())
        e.apply()
    }

    /** Luns a venres, como máscara de bits (bit 0 = luns). */
    private const val WEEK = 0b0011111
    private fun mask(c: Context, id: String): Int {
        val p = P(c)
        // "d_" era o formato antigo: 5 ou 7 días
        val m = p.getInt("m_$id", if (p.getInt("d_$id", 5) == 7) 0b1111111 else WEEK) and 0b1111111
        return if (m == 0) WEEK else m
    }
    /** Días que amosa o horario, ordenados (0 = luns). Sempre hai polo menos un. */
    fun days(c: Context, id: String): List<Int> { val m = mask(c, id); return (0..6).filter { m and (1 shl it) != 0 } }
    fun setDays(c: Context, id: String, days: Collection<Int>) {
        if (days.isEmpty()) return
        P(c).edit().putInt("m_$id", days.fold(0) { m, d -> m or (1 shl d) }).apply()
    }

    /** Linguaxe xenérica (actividade, espazo) en lugar da educativa (materia, aula). */
    fun isGeneric(c: Context, id: String) = P(c).getBoolean("g_$id", false)
    fun setGeneric(c: Context, id: String, v: Boolean) { P(c).edit().putBoolean("g_$id", v).apply() }

    fun config(c: Context, id: String) =
        ScheduleConfig(days(c, id).toSet(), isGeneric(c, id), SchedulePeriod.get(c, id), Settings.mainId(c) == id)

    fun configure(c: Context, id: String, config: ScheduleConfig) {
        setDays(c, id, config.days); setGeneric(c, id, config.generic); SchedulePeriod.set(c, id, config.period)
        if (config.main) Settings.mainSchedule.set(c, id)
    }

    /** Texto txt bruto do horario. */
    fun load(c: Context, id: String): String { ensure(c); return P(c).getString("t_$id", "") ?: "" }
    fun save(c: Context, id: String, t: String) { ensure(c); P(c).edit().putString("t_$id", t).apply() }

    /** As sesións do horario (e deixa cargadas as súas cores para Colors.color). */
    fun items(c: Context, id: String): List<Item> { Colors.load(c, id); val l = TxtFormat.parse(load(c, id)); Colors.assign(c, id, withExtras(c, id, l)); return l }
    fun saveItems(c: Context, id: String, l: List<Item>) { save(c, id, TxtFormat.serialize(l)); Colors.load(c, id); Colors.assign(c, id, withExtras(c, id, l)) }

    /** As sesións soltas tamén teñen cor: hai que contalas ao repartilas. */
    private fun withExtras(c: Context, id: String, l: List<Item>) = l + Extras.all(c, id).map { it.toItem() }
}
