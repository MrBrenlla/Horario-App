package gal.horario.app

import android.widget.LinearLayout

/** Accións sobre unha sesión: editar a materia, cambios dun día concreto e tarefas. */
class SessionMenu(app: MainActivity) : AppUi(app) {
    private fun LinearLayout.option(text: String, tap: () -> Unit) {
        val c = card(tap); c.addView(label(text)); addView(c, lp(-1, -2, b = 8))
    }

    private fun saved() { Refresh.all(act); app.editor.render() }

    fun show(idx: Int) {
        val item = items[idx]
        sheet(item.name) { col, close ->
            col.option(act.getString(term(R.string.edit_subject))) { close(); app.classEditor.open(idx) }
            col.option(act.getString(R.string.one_day_change)) { close(); dates(item) }
            col.option(act.getString(R.string.tasks)) { close(); tasks(item.name) }
        }
    }

    /** Escolle no calendario as datas (de calquera día da materia) e despois o cambio para todas. */
    private fun dates(item: Item) {
        val sessions = items.filter { it.name == item.name && it.detail == item.detail }
        val today = Holidays.dateIn(0)
        val holidays = Holidays.all(act)
        val changed = Changes.all(act, sid).filter { it.name == item.name }.map { it.date }.toSet()
        fun usable(date: Int) = date >= today && holidays.none { date in it } &&
            sessions.any { it.day == weekdayOf(date) && occursOn(it, date, ALWAYS) }
        DateCalendar(app, emptySet(), R.string.go_on, changed, ::usable) { chosen ->
            if (chosen.isEmpty()) toast(act.getString(R.string.no_date_selected)) else actions(item, sessions, chosen)
        }.show()
    }

    private fun actions(item: Item, sessions: List<Item>, dates: Set<Int>) {
        fun apply(type: Int?, value: String = "") {
            Changes.save(act, sid, bulkChange(Changes.all(act, sid), sessions, dates, type, value.replace(";", ",")))
            // quitar os cambios tamén devolve as clases movidas
            if (type == null) Extras.all(act, sid).filter { it.movedDate in dates && it.name == item.name }
                .forEach { Extras.remove(act, sid, it) }
            saved()
        }
        sheet(act.resources.getQuantityString(R.plurals.selected_dates, dates.size, dates.size)) { col, close ->
            col.option(act.getString(term(R.string.no_class_day))) { close(); apply(Change.CANCEL) }
            col.option(act.getString(term(R.string.other_room))) { close(); ask(act.getString(term(R.string.other_room)), item.room) { apply(Change.ROOM, it) } }
            col.option(act.getString(term(R.string.exam))) { close(); ask(act.getString(term(R.string.exam)), act.getString(term(R.string.exam))) { apply(Change.EXAM, it) } }
            if (dates.size == 1) col.option(act.getString(R.string.move_session)) { close(); move(item, sessions, dates.first()) }
            col.option(act.getString(R.string.remove_changes)) { close(); apply(null) }
        }
    }

    /** Leva a clase desa data a outra data e hora. */
    private fun move(item: Item, sessions: List<Item>, date: Int) {
        val thatDay = sessions.filter { it.day == weekdayOf(date) && occursOn(it, date, ALWAYS) }
        val source = thatDay.firstOrNull { it == item } ?: thatDay.firstOrNull() ?: return
        ExtraForm(app, movedFrom = date to source) { app.editor.render() }.show()
    }

    private fun tasks(subject: String) {
        sheet(act.getString(R.string.tasks)) { col, close ->
            val all = Tasks.all(act, sid)
            all.filter { it.subject == subject }.forEach { t ->
                col.option("✓   ${t.text}") {
                    close()
                    confirm(R.string.confirm_done, t.text, R.string.done, { tasks(subject) }) { Tasks.save(act, sid, all - t); saved(); tasks(subject) }
                }
            }
            col.option(act.getString(R.string.add_task)) {
                close()
                ask(act.getString(R.string.add_task), "") { Tasks.save(act, sid, all + Task(subject, it.replace("\n", " "))); saved() }
            }
        }
    }
}
