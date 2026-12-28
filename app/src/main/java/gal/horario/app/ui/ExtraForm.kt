package gal.horario.app

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.widget.*

/** Formulario para engadir unha sesión solta. */
class ExtraForm(app: MainActivity, private val onSaved: () -> Unit) : AppUi(app) {
    private var date = 0
    private var start = 9 * 60
    private var end = 10 * 60

    private fun field(hint: Int) = EditText(act).apply {
        this.hint = act.getString(hint); setSingleLine(); setTextColor(INK); setHintTextColor(MUT)
    }

    private fun time(title: Int, current: () -> Int, set: (Int) -> Unit): TextView {
        lateinit var view: TextView
        fun paint() { view.text = "${act.getString(title)}: ${fmtTime(current())}" }
        view = pill("") {
            TimePickerDialog(act, dlg, { _, h, m -> set(h * 60 + m); paint() }, current() / 60, current() % 60, true).show()
        }
        paint()
        return view
    }

    private fun dateButton(): TextView {
        lateinit var view: TextView
        view = pill(act.getString(R.string.pick_date)) {
            val holidays = Holidays.all(act)
            // só datas futuras, lectivas e de días que amosa o horario
            val usable = { d: Int -> d >= Holidays.dateIn(0) && weekdayOf(d) in days && holidays.none { d in it } }
            DateCalendar(app, listOfNotNull(date.takeIf { it != 0 }), R.string.ok, enabled = usable, single = true) { chosen ->
                date = chosen.firstOrNull() ?: 0
                view.text = if (date == 0) act.getString(R.string.pick_date) else Holidays.format(date)
            }.show()
        }
        return view
    }

    fun show() {
        val name = field(term(R.string.subject))
        val room = field(term(R.string.session_room_hint))
        val box = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        box.addView(name)
        box.addView(dateButton(), lp(-2, -2, t = 8, b = 8))
        box.addView(time(R.string.start, { start }) { start = it }, lp(-2, -2, b = 8))
        box.addView(time(R.string.end, { end }) { end = it }, lp(-2, -2, b = 8))
        box.addView(room)
        applyFont(box)
        val dialog = AlertDialog.Builder(act, dlg).setTitle(act.getString(R.string.extra_title)).setView(ScrollView(act).apply { addView(box) })
            .setPositiveButton(act.getString(R.string.save), null).setNegativeButton(act.getString(R.string.cancel), null).create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            fun clean(e: EditText) = e.text.toString().trim().replace(";", ",")
            when {
                clean(name).isEmpty() -> toast(act.getString(term(R.string.need_name)))
                date == 0 -> toast(act.getString(R.string.no_date_selected))
                end <= start -> toast(act.getString(R.string.end_before_start))
                else -> {
                    Extras.save(act, sid, Extras.all(act, sid) + Extra(date, start, end, clean(name), clean(room)))
                    dialog.dismiss(); onSaved()
                }
            }
        }
    }
}
