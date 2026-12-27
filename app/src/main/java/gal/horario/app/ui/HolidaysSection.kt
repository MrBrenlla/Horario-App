package gal.horario.app

import android.widget.*

/** Axustes › Vacacións e festivos. */
class HolidaysSection(app: MainActivity, private val render: () -> Unit) : AppUi(app) {
    fun addTo(col: LinearLayout) {
        col.addView(sectionHead(act.getString(R.string.holidays_section)), lp(-1, -2, b = 8))
        Holidays.all(act).forEach { p ->
            val dates = if (p.from == p.to) Holidays.format(p.from) else "${Holidays.format(p.from)} – ${Holidays.format(p.to)}"
            col.addView(note(dates), lp(-1, -2, b = 4))
        }
        col.addView(pill(act.getString(R.string.holidays_open)) {
            val current = Holidays.all(act).flatMap { datesBetween(it.from, it.to) }
            DateCalendar(app, current, R.string.save) { Holidays.save(act, toPeriods(it)); Refresh.all(act); render() }.show()
        }, lp(-2, -2, t = 4, b = 6))
        col.addView(note(act.getString(R.string.holidays_note)), lp(-1, -2, b = 24))
    }
}
