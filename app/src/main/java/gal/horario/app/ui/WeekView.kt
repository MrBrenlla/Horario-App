package gal.horario.app

import android.text.TextUtils
import android.view.View
import android.widget.*

/** A semana enteira: unha columna por día e cada sesión colocada segundo a súa hora. */
class WeekView(app: MainActivity) : AppUi(app) {
    private val perMinute = 1.1f

    fun build(): View {
        val rules = Rules(act, sid)
        val all = rules.withExtras(items, horizon = 6)
        val (start, end) = scheduleRange(all)
        val names = act.resources.getStringArray(R.array.days_short)
        val dow = Moment.now().dow
        val row = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        days.forEach { d ->
            val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
            col.addView(note(names[d]).apply { gravity = android.view.Gravity.CENTER; setTextColor(if (d == dow) RED else MUT) }, lp(-1, -2, b = 4))
            val frame = FrameLayout(act)
            overlapGroups(all.filter { it.day == d }).forEach { group ->
                val lanes = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
                group.lanes.forEach { lane ->
                    val space = FrameLayout(act)
                    lane.forEach { item ->
                        val params = FrameLayout.LayoutParams(-1, height(item.end - item.start))
                        params.topMargin = height(item.start - group.start)
                        space.addView(block(item, rules.changed((d - dow + 7) % 7, item), group.lanes.size), params)
                    }
                    lanes.addView(space, lp(0, -1, r = 1, wt = 1f))
                }
                val params = FrameLayout.LayoutParams(-1, height(group.end - group.start))
                params.topMargin = height(group.start - start)
                frame.addView(lanes, params)
            }
            col.addView(frame, lp(-1, height(end - start)))
            row.addView(col, lp(0, -2, r = 3, wt = 1f))
        }
        return row
    }

    private fun height(minutes: Int) = dp((minutes * perMinute).toInt())

    private fun block(item: Item, changed: Item?, lanes: Int) = TextView(act).apply {
        val shown = changed ?: item
        val title = if (days.size > 3 || lanes > 1) abbreviate(shown.name) else shown.name
        val mark = if (item.date == 0) "" else if (item.moved) "⇄" else "★"
        text = listOf(mark, title, shown.room, if (shown.note.isEmpty()) "" else "●").filter { it.isNotEmpty() }.joinToString("\n")
        textSize = 11f; setTextColor(Colors.textOn(Colors.color(item.name))); ellipsize = TextUtils.TruncateAt.END
        background = round(Colors.color(item.name), 10).apply { if (item.date != 0) setStroke(dp(2), INK, dp(4).toFloat(), dp(3).toFloat()) }; setPadding(dp(4), dp(3), dp(4), dp(3))
        alpha = if (changed == null) 0.3f else 1f
        setOnClickListener {
            if (item.date == 0) SessionMenu(app).show(items.indexOf(item))
            else Extras.all(act, sid).firstOrNull { it.toItem() == item }?.let { ExtraForm(app, it) { app.editor.render() }.show() }
        }
    }
}
