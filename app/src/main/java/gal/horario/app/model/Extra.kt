package gal.horario.app

/** Sesión solta: só existe nunha data. Se `movedDate` != 0, é unha clase movida desde esa data e hora. */
data class Extra(
    val date: Int, val start: Int, val end: Int, val name: String, val room: String = "",
    val detail: String = "", val other: Boolean = false, val movedDate: Int = 0, val movedStart: Int = 0
) {
    val moved get() = movedDate != 0

    fun toItem() = Item(weekdayOf(date), start, end, name, detail, room, other, date = date, moved = moved)
    fun encode() = "$date;$start;$end;$name;$room;$detail;${if (other) 1 else 0};$movedDate;$movedStart"

    /** O cambio «anulada» que deixa oco na data orixinal. */
    fun cancellation() = Change(movedDate, movedStart, Change.CANCEL, name)

    companion object {
        fun decode(l: String): Extra? {
            val p = l.split(";")
            if (p.size < 5) return null
            fun number(i: Int) = p.getOrNull(i)?.toIntOrNull()
            return Extra(number(0) ?: return null, number(1) ?: return null, number(2) ?: return null, p[3], p[4],
                p.getOrElse(5) { "" }, number(6) == 1, number(7) ?: 0, number(8) ?: 0)
        }
    }
}

/** Se a sesión ten lugar nesa data: data propia, inicio e fin do horario e repetición cada x semanas. */
fun occursOn(item: Item, date: Int, term: Period) = (item.date == 0 || item.date == date) && date in term &&
    (item.every <= 1 || Math.floorMod(weekNumber(date) - weekNumber(item.anchor), item.every.toLong()) == 0L)

/** Horario sen límites de inicio nin fin. */
val ALWAYS = Period(0, 99999999)
