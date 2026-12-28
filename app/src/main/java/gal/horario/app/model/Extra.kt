package gal.horario.app

/** Sesión solta: só existe nunha data (recuperación, reunión...). */
data class Extra(val date: Int, val start: Int, val end: Int, val name: String, val room: String = "") {
    fun toItem() = Item(weekdayOf(date), start, end, name, "", room, date = date)
    fun encode() = "$date;$start;$end;$name;$room"

    companion object {
        fun decode(l: String): Extra? {
            val p = l.split(";", limit = 5)
            if (p.size < 5) return null
            return Extra(p[0].toIntOrNull() ?: return null, p[1].toIntOrNull() ?: return null, p[2].toIntOrNull() ?: return null, p[3], p[4])
        }
    }
}

/** Se a sesión ten lugar nesa data: data propia, inicio e fin do horario e repetición cada x semanas. */
fun occursOn(item: Item, date: Int, term: Period) = (item.date == 0 || item.date == date) && date in term &&
    (item.every <= 1 || Math.floorMod(weekNumber(date) - weekNumber(item.anchor), item.every.toLong()) == 0L)

/** Horario sen límites de inicio nin fin. */
val ALWAYS = Period(0, 99999999)
