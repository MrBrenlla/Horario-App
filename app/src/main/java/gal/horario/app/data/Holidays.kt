package gal.horario.app

import android.content.Context
import java.util.Calendar

/** Vacacións e festivos (globais para todos os horarios). */
object Holidays {
    private val pref = Pref("holidays", "")

    fun all(c: Context) = parsePeriods(pref.get(c))
    fun save(c: Context, l: Collection<Period>) = pref.set(c, l.distinct().joinToString("\n") { "${it.from}-${it.to}" })

    private fun day(offset: Int) = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
    fun key(cal: Calendar) = cal.get(Calendar.YEAR) * 10000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)

    fun dateIn(offset: Int) = key(day(offset))

    /** Función "non hai clase dentro de k días?" (0 = hoxe). */
    fun checker(c: Context): (Int) -> Boolean { val l = all(c); return { k -> val d = key(day(k)); l.any { d in it } } }

    /** "7/1": para sesións a unha semana ou máis. */
    fun short(offset: Int) = day(offset).let { "${it.get(Calendar.DAY_OF_MONTH)}/${it.get(Calendar.MONTH) + 1}" }
    /** Nome do día dunha sesión que cae dentro de `k` días: o da semana, ou a data se falta unha semana ou máis. */
    fun dayName(res: android.content.res.Resources, k: Int, day: Int, long: Boolean = false): String =
        if (k < 7) res.getStringArray(if (long) R.array.days_long else R.array.days_short)[day] else short(k)

    fun format(date: Int) = "${date % 100}/${date / 100 % 100}/${date / 10000}"
}
