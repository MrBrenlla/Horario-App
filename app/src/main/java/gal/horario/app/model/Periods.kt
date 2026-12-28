package gal.horario.app

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

/** Un período sen clases; datas como aaaammdd, ambas incluídas. */
data class Period(val from: Int, val to: Int) {
    operator fun contains(date: Int) = date in from..to
}

fun parsePeriods(t: String): List<Period> = t.lines().mapNotNull { l ->
    val p = l.split("-").mapNotNull { it.trim().toIntOrNull() }
    if (p.size == 2) Period(minOf(p[0], p[1]), maxOf(p[0], p[1])) else null
}.sortedBy { it.from }

private fun calendarOf(date: Int): Calendar = GregorianCalendar(date / 10000, date / 100 % 100 - 1, date % 100, 12, 0)
/** Día da semana dunha data (0 = luns). */
fun weekdayOf(cal: Calendar) = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
fun weekdayOf(date: Int) = weekdayOf(calendarOf(date))
private fun Calendar.toDate() = get(Calendar.YEAR) * 10000 + (get(Calendar.MONTH) + 1) * 100 + get(Calendar.DAY_OF_MONTH)

/** Número de semana (de luns a domingo), para contar semanas entre datas. */
fun weekNumber(date: Int): Long {
    val utc = GregorianCalendar(TimeZone.getTimeZone("UTC"))
    utc.clear(); utc.set(date / 10000, date / 100 % 100 - 1, date % 100, 12, 0)
    return Math.floorDiv(Math.floorDiv(utc.timeInMillis, 86_400_000L) + 3, 7L) // o 1/1/1970 foi xoves
}

fun mondayOf(date: Int): Int = calendarOf(date).apply { add(Calendar.DAY_OF_MONTH, -weekdayOf(this)) }.toDate()

/** Todas as datas entre dúas (en calquera orde), ambas incluídas. */
fun datesBetween(a: Int, b: Int): List<Int> {
    val end = maxOf(a, b)
    val c = calendarOf(minOf(a, b))
    return generateSequence(c.toDate()) { c.add(Calendar.DAY_OF_MONTH, 1); c.toDate() }.takeWhile { it <= end }.toList()
}

/** Xunta os días seguidos en períodos. */
fun toPeriods(dates: Collection<Int>): List<Period> {
    val out = mutableListOf<Period>()
    dates.distinct().sorted().forEach { d ->
        val last = out.lastOrNull()
        if (last != null && datesBetween(last.to, d).size == 2) out[out.lastIndex] = Period(last.from, d) else out.add(Period(d, d))
    }
    return out
}
