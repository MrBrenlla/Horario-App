package gal.horario.app

/** Escolle datas dunha materia e, se ese día ten varias horas, a cales afecta. */
class SubjectDates(app: MainActivity, private val item: Item) : AppUi(app) {
    private val sessions = items.filter { it.name == item.name && it.detail == item.detail }

    fun choose(marked: Set<Int>, onChosen: (List<Item>, Set<Int>) -> Unit) {
        val today = Holidays.dateIn(0)
        val holidays = Holidays.all(act)
        fun usable(date: Int) = date >= today && holidays.none { date in it } &&
            sessions.any { it.day == weekdayOf(date) && occursOn(it, date, ALWAYS) }
        DateCalendar(app, emptySet(), R.string.go_on, marked, ::usable) { dates ->
            val slots = slotsOn(sessions, dates)
            when {
                dates.isEmpty() -> toast(act.getString(R.string.no_date_selected))
                slots.size == 1 -> onChosen(slots, dates)
                else -> pickSlots(slots, slots.toSet()) { onChosen(it, dates) }
            }
        }.show()
    }

    private fun pickSlots(slots: List<Item>, selected: Set<Item>, onChosen: (List<Item>) -> Unit) {
        val names = act.resources.getStringArray(R.array.days_short)
        sheet(act.getString(R.string.which_hours)) { col, close ->
            slots.forEach { s ->
                val mark = if (s in selected) "✓" else "○"
                col.option("$mark   ${names[s.day]} ${fmtTime(s.start)}–${fmtTime(s.end)}") {
                    close(); pickSlots(slots, if (s in selected) selected - s else selected + s, onChosen)
                }
            }
            col.option(act.getString(R.string.go_on)) {
                if (selected.isEmpty()) { close(); pickSlots(slots, selected, onChosen); toast(act.getString(R.string.no_hour_selected)) }
                else { close(); onChosen(slots.filter { it in selected }) }
            }
        }
    }
}
