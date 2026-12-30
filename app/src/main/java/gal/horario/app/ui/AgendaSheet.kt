package gal.horario.app

import android.widget.LinearLayout

/** «Pendente» do horario aberto, en dous bloques: o que altera o horario e o que hai que preparar. Tocar quita. */
class AgendaSheet(app: MainActivity) : AppUi(app) {
    fun show() {
        sheet(act.getString(R.string.pending)) { col, close ->
            val (exams, sessions) = agenda(Changes.all(act, sid), Extras.all(act, sid), Holidays.dateIn(0))
                .partition { it is AgendaEntry.Changed && it.change.type == Change.EXAM }
            val notes = Tasks.all(act, sid)

            fun header(title: Int) = col.addView(sectionHead(act.getString(title)), lp(-1, -2, t = 8, b = 8))
            fun dated(e: AgendaEntry) = col.entry(if (e is AgendaEntry.Added) "${describe(e)}   ›" else "${describe(e)}   ✕") {
                close()
                when (e) {
                    is AgendaEntry.Added -> ExtraForm(app, e.extra) { app.editor.render(); show() }.show()
                    is AgendaEntry.Changed -> confirm(R.string.confirm_delete, describe(e), R.string.delete, ::show) {
                        Changes.save(act, sid, Changes.all(act, sid) - e.change); saved(); show()
                    }
                }
            }

            if (sessions.isNotEmpty()) { header(R.string.pending_sessions); sessions.forEach { dated(it) } }
            if (exams.isNotEmpty() || notes.isNotEmpty()) header(term(R.string.pending_exams))
            exams.forEach { dated(it) }
            notes.forEach { n ->
                col.entry("✓   ${n.subject}: ${n.text}") {
                    close()
                    confirm(R.string.confirm_done, "${n.subject}: ${n.text}", R.string.done, ::show) { Tasks.save(act, sid, notes - n); saved(); show() }
                }
            }
            if (sessions.isEmpty() && exams.isEmpty() && notes.isEmpty()) col.addView(note(act.getString(R.string.nothing_pending)), lp(-1, -2, b = 8))
        }
    }

    private fun LinearLayout.entry(text: String, tap: () -> Unit) {
        val c = card(tap); c.addView(label(text)); addView(c, lp(-1, -2, b = 8))
    }

    private fun day(date: Int) = "${act.resources.getStringArray(R.array.days_short)[weekdayOf(date)]} ${Holidays.format(date)}"

    private fun describe(e: AgendaEntry) = when (e) {
        is AgendaEntry.Added -> "${day(e.date)} · ${fmtTime(e.start)}\n${e.extra.name}" +
            if (e.extra.moved) "\n" + act.getString(R.string.moved_from, Holidays.format(e.extra.movedDate)) else ""
        is AgendaEntry.Changed -> {
            val c = e.change
            val what = when (c.type) {
                Change.CANCEL -> act.getString(term(R.string.no_class_day))
                Change.ROOM -> roomLabel(c.value, act.getString(term(R.string.room_format)))
                else -> c.value
            }
            "${day(e.date)} · ${fmtTime(e.start)}\n${c.name}: $what"
        }
    }

    private fun saved() { Refresh.all(act); app.editor.render() }
}
