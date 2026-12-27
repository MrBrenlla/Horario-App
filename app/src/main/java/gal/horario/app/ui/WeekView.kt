package gal.horario.app

import android.text.TextUtils
import android.view.View
import android.widget.*

/** A semana enteira: unha columna por día e cada sesión colocada segundo a súa hora. */
class WeekView(app: MainActivity) : AppUi(app) {
    private val perMinute = 1.1f

    fun build(): View {
        val (start, end) = scheduleRange(items)
        val names = act.resources.getStringArray(R.array.days_short)
        val rules = Rules(act, sid)
        val dow = Moment.now().dow
        val row = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        days.forEach { d ->
            val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
            col.addView(note(names[d]).apply { gravity = android.view.Gravity.CENTER; setTextColor(if (d == dow) RED else MUT) }, lp(-1, -2, b = 4))
            val frame = FrameLayout(act)
            items.withIndex().filter { it.value.day == d }.forEach { (idx, item) ->
                val changed = rules.changed((d - dow + 7) % 7, item)
                val shown = changed ?: item
                val block = TextView(act).apply {
                    val title = if (days.size > 3) abbreviate(shown.name) else shown.name
                    text = listOf(title, shown.room, if (shown.note.isEmpty()) "" else "●").filter { it.isNotEmpty() }.joinToString("\n")
                    textSize = 11f; setTextColor(Colors.textOn(Colors.color(item.name))); ellipsize = TextUtils.TruncateAt.END
                    background = round(Colors.color(item.name), 10); setPadding(dp(4), dp(3), dp(4), dp(3))
                    alpha = if (changed == null) 0.3f else 1f
                    setOnClickListener { SessionMenu(app).show(idx) }
                }
                val height = dp(((item.end - item.start) * perMinute).toInt())
                frame.addView(block, FrameLayout.LayoutParams(-1, height).apply { topMargin = dp(((item.start - start) * perMinute).toInt()) })
            }
            col.addView(frame, lp(-1, dp(((end - start) * perMinute).toInt())))
            row.addView(col, lp(0, -2, r = 3, wt = 1f))
        }
        return row
    }
}
