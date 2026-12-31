package gal.horario.app

import android.widget.*

/** Todos os exames que veñen, de todos os horarios, por orde de data. Tocar un quítao. */
class ExamsScreen(app: MainActivity) : Screen(app) {
    override fun render() {
        val v = view
        v.removeAllViews()
        val words = Terms.of(act, Settings.mainId(act))
        v.addView(back(act.getString(words.id(R.string.sec_exams)), Nav.HOME), lp(-1, -2, b = 14))
        val today = Holidays.dateIn(0)
        val schedules = Profiles.all(act)
        val exams = upcomingExams(schedules.map { (id, _) -> id to Changes.all(act, id) }, today)
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        if (exams.isEmpty()) col.addView(note(act.getString(R.string.nothing_pending)))
        exams.forEach { exam ->
            val schedule = if (schedules.size > 1) Profiles.name(act, exam.scheduleId) else ""
            col.addView(examCard(exam, daysUntil(today, exam.change.date), schedule), lp(-1, -2, b = 8))
        }
        v.addView(ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        applyFont(v)
    }

    private fun examCard(exam: Exam, days: Int, schedule: String) = card { remove(exam) }.apply {
        val e = exam.change
        val date = "${act.resources.getStringArray(R.array.days_short)[weekdayOf(e.date)]} ${Holidays.format(e.date)}"
        val left = when (days) {
            0 -> act.getString(R.string.due_today)
            1 -> act.getString(R.string.due_tomorrow)
            else -> act.resources.getQuantityString(R.plurals.due_in_days, days, days)
        }
        addView(TextView(act).apply { text = "$date · $left"; textSize = 12f; setTextColor(if (days <= 1) RED else MUT) })
        addView(TextView(act).apply { text = e.name; textSize = 20f; setTextColor(INK); typeface = Fonts.bold })
        addView(note(listOf(e.value, fmtTime(e.start), schedule).filter { it.isNotEmpty() }.joinToString(" · ")))
    }

    private fun remove(exam: Exam) {
        val e = exam.change
        confirm(R.string.confirm_delete, "${e.name} · ${Holidays.format(e.date)}", R.string.delete, {}) {
            Changes.save(act, exam.scheduleId, Changes.all(act, exam.scheduleId) - e)
            Refresh.all(act)
            render()
        }
    }
}
