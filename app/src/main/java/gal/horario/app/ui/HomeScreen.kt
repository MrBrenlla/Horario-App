package gal.horario.app

import android.view.Gravity
import android.view.View
import android.widget.*

/** Pantalla de inicio: a lista de horarios. */
class HomeScreen(app: MainActivity) : Screen(app) {
    /** Tarxetas «Agora» (se hai clase) e «Seguinte» do horario principal, coas súas notas. */
    private fun nowCards(): List<View> {
        val id = Settings.mainId(act)
        val rules = Rules(act, id)
        val its = rules.withExtras(TxtFormat.parse(Profiles.load(act, id)))
        val (dow, now) = Moment.now()
        val ds = Profiles.days(act, id)
        val rule = rules.scheduled
        val notes = Tasks.all(act, id)
        // se coinciden varias, unha tarxeta para cada unha
        val current = Timeline.current(its, dow, now, ds, rule)?.let { first ->
            Timeline.together(Timeline.on(its, dow, 0, rule), first, now).map { classCard(id, it, act.getString(R.string.label_now), true, notes) }
        }
        val next = Timeline.nextItem(its, dow, now, ds, rule)?.let { (first, k) ->
            Timeline.together(Timeline.on(its, dow, k, rule), first).map { classCard(id, it, nextLabel(k, it.day), false, notes) }
        }
        return current.orEmpty() + next.orEmpty()
    }

    private fun nextLabel(k: Int, day: Int) = when (k) {
        0 -> act.getString(R.string.label_next)
        1 -> act.getString(R.string.label_tomorrow)
        else -> act.getString(R.string.label_next_day, Holidays.dayName(act.resources, k, day).uppercase())
    }

    private fun classCard(id: String, item: Item, label: String, live: Boolean, notes: List<Task>) = LinearLayout(act).apply {
        orientation = LinearLayout.VERTICAL; background = round(CARD, 24)
        setPadding(dp(20), dp(16), dp(20), dp(16)); setOnClickListener { openSchedule(id) }
        addView(TextView(act).apply { text = "● $label"; textSize = 12f; setTextColor(if (live) RED else MUT) })
        addView(TextView(act).apply { text = item.name; textSize = 22f; setTextColor(INK); typeface = Fonts.bold })
        val sub = listOf("${fmtTime(item.start)}–${fmtTime(item.end)}", roomLabel(item.room, act.getString(Terms.of(act, id).id(R.string.room_format))), item.detail)
        addView(TextView(act).apply { text = sub.filter { it.isNotEmpty() }.joinToString(" · "); textSize = 13f; setTextColor(MUT) })
        // item.note leva aquí o exame, se o hai; despois van todas as notas da materia
        (listOf(item.note) + notes.filter { it.subject == item.name }.map { it.text }).filter { it.isNotEmpty() }.forEach { n ->
            addView(TextView(act).apply { text = "• $n"; textSize = 14f; setTextColor(INK) }, lp(-1, -2, t = 4))
        }
    }

    override fun render() {
        val v = view
        v.removeAllViews()
        val head = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(TextView(act).apply {
            text = android.text.SpannableString(act.getString(R.string.home_title) + " ●").apply { setSpan(android.text.style.ForegroundColorSpan(RED), length - 1, length, 0) }
            textSize = 30f; setTextColor(INK); typeface = Fonts.title
        }, lp(0, -2, wt = 1f))
        val words = Terms.of(act, Settings.mainId(act))
        head.addView(pill(act.getString(words.id(R.string.sec_exams))) { go(Nav.EXAMS) }.apply { tag = "exams" }, lp(-2, -2, r = 6))
        head.addView(pill(act.getString(R.string.settings)) { go(Nav.SETTINGS) }.apply { tag = "settings" })
        v.addView(head, lp(-1, -2, b = 6))
        nowCards().forEach { v.addView(it, lp(-1, -2, t = 6, b = 4)) }
        v.addView(note(act.getString(R.string.home_note)), lp(-1, -2, b = 14))
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        Profiles.all(act).forEach { (id, name) ->
            val card = LinearLayout(act).apply {
                orientation = LinearLayout.VERTICAL; background = round(CARD, 24)
                setPadding(dp(20), dp(18), dp(20), dp(18)); setOnClickListener { openSchedule(id) }
            }
            card.addView(TextView(act).apply { text = name; textSize = 20f; setTextColor(INK); typeface = Fonts.bold })
            card.addView(TextView(act).apply { text = Profiles.summary(act, id); textSize = 13f; setTextColor(MUT) }, lp(-1, -2, t = 2))
            if (col.childCount == 0) card.tag = "schedule"
            col.addView(card, lp(-1, -2, b = 10))
        }
        v.addView(ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        v.addView(bigButton(act.getString(R.string.new_schedule)) {
            NewScheduleForm(app).show()
        }.apply { tag = "new" }, lp(-1, -2, t = 10))
        v.addView(pill(act.getString(R.string.add_widget)) { PinWidget(app).show() }.apply {
            tag = "widget"; gravity = Gravity.CENTER; textSize = 15f; setPadding(0, dp(14), 0, dp(14)); background = round(CARD, 28)
        }, lp(-1, -2, t = 8))
        applyFont(v)
    }
}
