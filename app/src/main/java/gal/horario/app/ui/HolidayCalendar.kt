package gal.horario.app

import android.app.AlertDialog
import android.view.Gravity
import android.widget.*
import java.util.Calendar

/**
 * Calendario mensual para marcar os días sen clases: un toque marca ou desmarca;
 * mantendo premido aplícase o mesmo a todo o tramo desde o último día tocado.
 */
class HolidayCalendar(app: MainActivity, private val onSave: (List<Period>) -> Unit) : AppUi(app) {
    private val selected = Holidays.all(act).flatMap { datesBetween(it.from, it.to) }.toMutableSet()
    private val month = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
    private val today = Holidays.key(Calendar.getInstance())
    private var anchor: Int? = null
    private val box = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(18), dp(14), dp(14)) }

    fun show() {
        val d = AlertDialog.Builder(act, dlg).setView(ScrollView(act).apply { addView(box) })
            .setPositiveButton(act.getString(R.string.save)) { _, _ -> onSave(toPeriods(selected)) }
            .setNegativeButton(act.getString(R.string.cancel), null).create()
        draw()
        d.window?.setBackgroundDrawable(round(BG, 28))
        d.show()
    }

    private fun cell(t: String, color: Int = INK) = TextView(act).apply {
        text = t; textSize = 14f; setTextColor(color); gravity = Gravity.CENTER
    }

    private fun row() = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }

    private fun move(months: Int) { month.add(Calendar.MONTH, months); draw() }

    private fun draw() {
        box.removeAllViews()
        val names = act.resources.getStringArray(R.array.months)
        val head = row().apply { gravity = Gravity.CENTER_VERTICAL }
        head.addView(pill("‹") { move(-1) })
        val title = cell("${names[month.get(Calendar.MONTH)]} ${month.get(Calendar.YEAR)}").apply { textSize = 18f }
        head.addView(title, lp(0, -2, wt = 1f))
        head.addView(pill("›") { move(1) })
        box.addView(head, lp(-1, -2, b = 12))

        val week = row()
        act.resources.getStringArray(R.array.days_short).forEach { week.addView(cell(it, MUT), lp(0, -2, wt = 1f)) }
        box.addView(week, lp(-1, -2, b = 4))

        // sempre 6 filas, para que o diálogo non cambie de alto ao pasar de mes
        val blanks = Moment.dayOfWeek(month)
        val length = month.getActualMaximum(Calendar.DAY_OF_MONTH)
        val base = month.get(Calendar.YEAR) * 10000 + (month.get(Calendar.MONTH) + 1) * 100
        for (r in 0 until 6) {
            val line = row()
            for (c in 0 until 7) {
                val day = r * 7 + c - blanks + 1
                line.addView(if (day in 1..length) dayCell(base + day, day) else cell(""), lp(0, dp(40), wt = 1f))
            }
            box.addView(line)
        }
        applyFont(box)
        title.typeface = Fonts.title
    }

    private fun dayCell(date: Int, day: Int) = cell("").apply {
        fun paint() {
            val on = date in selected
            setTextColor(if (on) Colors.textOn(RED) else INK)
            background = if (on) round(RED, 20) else if (date == today) round(CARD2, 20) else null
        }
        text = "$day"; paint()
        setOnClickListener {
            if (!selected.remove(date)) selected.add(date)
            anchor = date; paint()
        }
        setOnLongClickListener {
            val from = anchor ?: date
            val range = datesBetween(from, date)
            if (from == date || from in selected) selected.addAll(range) else selected.removeAll(range.toSet())
            anchor = date; draw(); true
        }
    }
}
