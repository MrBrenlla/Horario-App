package gal.horario.app

import android.view.Gravity
import android.widget.*

/** «Non se repite todas as semanas»: ao activalo escóllese cada cantas e cal é a primeira. */
class RepeatPicker(app: MainActivity, private var weeks: Int, private var first: Int) : AppUi(app) {
    val view = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
    val every get() = weeks
    val anchor get() = if (weeks > 1) first else 0

    init { draw() }

    private fun draw() {
        view.removeAllViews()
        view.addView(toggle(act.getString(R.string.repeat_toggle), weeks > 1) { on ->
            weeks = if (on) 2 else 1
            if (on && first == 0) first = mondayOf(Holidays.dateIn(0))
            draw()
        })
        if (weeks > 1) {
            val row = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(pill("−") { if (weeks > 2) { weeks--; draw() } })
            row.addView(TextView(act).apply {
                text = act.getString(R.string.repeat_every, weeks); textSize = 15f; setTextColor(INK); gravity = Gravity.CENTER
            }, lp(0, -2, wt = 1f))
            row.addView(pill("+") { if (weeks < MAX_WEEKS) { weeks++; draw() } })
            view.addView(row, lp(-1, -2, t = 4, b = 6))
            view.addView(pill(act.getString(R.string.repeat_first, Holidays.format(first))) {
                DateCalendar(app, listOf(first), R.string.ok, single = true) { chosen ->
                    chosen.firstOrNull()?.let { first = mondayOf(it); draw() }
                }.show()
            }, lp(-2, -2))
        }
        applyFont(view)
    }

    private companion object { const val MAX_WEEKS = 12 }
}
