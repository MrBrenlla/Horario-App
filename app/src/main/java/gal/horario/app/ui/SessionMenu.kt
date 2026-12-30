package gal.horario.app

/** Accións sobre unha sesión: editar a materia, cambios nunhas datas e notas e exames. */
class SessionMenu(app: MainActivity) : AppUi(app) {
    private fun saved() { Refresh.all(act); app.editor.render() }

    fun show(idx: Int) {
        val item = items[idx]
        sheet(item.name) { col, close ->
            col.option(act.getString(term(R.string.edit_subject)), act.getString(term(R.string.edit_detail))) { close(); app.classEditor.open(idx) }
            col.option(act.getString(R.string.one_day_change), act.getString(R.string.change_detail)) { close(); changeDates(item) }
            col.option(act.getString(term(R.string.pending_exams)), act.getString(term(R.string.exams_detail))) { close(); NotesSheet(app, item).show() }
        }
    }

    private fun changeDates(item: Item) {
        val changed = Changes.all(act, sid).filter { it.name == item.name && it.type != Change.EXAM }.map { it.date }.toSet()
        SubjectDates(app, item).choose(changed) { sessions, dates -> actions(item, sessions, dates) }
    }

    private fun actions(item: Item, sessions: List<Item>, dates: Set<Int>) {
        fun apply(type: Int?, value: String = "") {
            Changes.save(act, sid, bulkChange(Changes.all(act, sid), sessions, dates, type, value.replace(";", ",")))
            // quitar os cambios tamén devolve as clases movidas
            if (type == null) Extras.all(act, sid)
                .filter { e -> e.movedDate in dates && e.name == item.name && sessions.any { it.start == e.movedStart } }
                .forEach { Extras.remove(act, sid, it) }
            saved()
        }
        sheet(act.resources.getQuantityString(R.plurals.selected_dates, dates.size, dates.size)) { col, close ->
            col.option(act.getString(term(R.string.no_class_day))) { close(); apply(Change.CANCEL) }
            col.option(act.getString(term(R.string.other_room))) {
                close(); ask(act.getString(term(R.string.other_room)), item.room) { apply(Change.ROOM, it) }
            }
            // só se pode mover unha clase de cada vez
            val source = slotsOn(sessions, dates).singleOrNull()
            if (dates.size == 1 && source != null) col.option(act.getString(R.string.move_session)) {
                close(); ExtraForm(app, movedFrom = dates.first() to source) { app.editor.render() }.show()
            }
            col.option(act.getString(R.string.remove_changes)) { close(); apply(null) }
        }
    }
}
