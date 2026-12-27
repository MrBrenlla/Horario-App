package gal.horario.app

import android.app.DatePickerDialog
import android.widget.*
import java.util.Calendar

/** Axustes › Vacacións e festivos. */
class HolidaysSection(app: MainActivity, private val render: () -> Unit) : AppUi(app) {
    fun addTo(col: LinearLayout) {
        col.addView(sectionHead(act.getString(R.string.holidays_section)), lp(-1, -2, b = 8))
        val all = Holidays.all(act)
        all.forEach { p ->
            val dates = if (p.from == p.to) Holidays.format(p.from) else "${Holidays.format(p.from)} – ${Holidays.format(p.to)}"
            col.addView(pill("$dates   ✕") { saveHolidays(all - p) }, lp(-2, -2, b = 6))
        }
        col.addView(pill(act.getString(R.string.holidays_add)) {
            pickDate(R.string.holidays_from, Calendar.getInstance()) { a ->
                pickDate(R.string.holidays_to, a) { b ->
                    val x = Holidays.key(a); val y = Holidays.key(b)
                    saveHolidays(all + Period(minOf(x, y), maxOf(x, y)))
                }
            }
        }, lp(-2, -2, b = 6))
        col.addView(note(act.getString(R.string.holidays_note)), lp(-1, -2, b = 24))
    }

    private fun pickDate(title: Int, start: Calendar, ok: (Calendar) -> Unit) =
        DatePickerDialog(act, dlg, { _, y, m, d -> ok(Calendar.getInstance().apply { set(y, m, d) }) },
            start.get(Calendar.YEAR), start.get(Calendar.MONTH), start.get(Calendar.DAY_OF_MONTH))
            .apply { setMessage(act.getString(title)) }.show()

    private fun saveHolidays(l: List<Period>) { Holidays.save(act, l); Refresh.all(act); render() }

}
