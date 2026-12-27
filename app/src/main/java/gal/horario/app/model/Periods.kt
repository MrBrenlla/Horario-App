package gal.horario.app

/** Un período sen clases; datas como aaaammdd, ambas incluídas. */
data class Period(val from: Int, val to: Int) {
    operator fun contains(date: Int) = date in from..to
}

fun parsePeriods(t: String): List<Period> = t.lines().mapNotNull { l ->
    val p = l.split("-").mapNotNull { it.trim().toIntOrNull() }
    if (p.size == 2) Period(minOf(p[0], p[1]), maxOf(p[0], p[1])) else null
}.sortedBy { it.from }
