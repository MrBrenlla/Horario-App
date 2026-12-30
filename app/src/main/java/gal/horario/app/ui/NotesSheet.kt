package gal.horario.app

/** Exames (nunha data e hora concretas) e notas (sen data) dunha materia. Tocar un quítao. */
class NotesSheet(app: MainActivity, private val item: Item) : AppUi(app) {
    private fun saved() { Refresh.all(act); app.editor.render(); show() }

    fun show() {
        val changes = Changes.all(act, sid)
        val exams = changes.filter { it.name == item.name && it.type == Change.EXAM && it.date >= Holidays.dateIn(0) }
            .sortedWith(compareBy({ it.date }, { it.start }))
        val notes = Tasks.all(act, sid)
        sheet(act.getString(term(R.string.pending_exams))) { col, close ->
            exams.forEach { e ->
                val text = "${Holidays.format(e.date)} · ${fmtTime(e.start)}\n${e.value}"
                col.option("$text   ✕") {
                    close()
                    confirm(R.string.confirm_delete, text, R.string.delete, ::show) { Changes.save(act, sid, changes - e); saved() }
                }
            }
            notes.filter { it.subject == item.name }.forEach { n ->
                col.option("✓   ${n.text}") {
                    close()
                    confirm(R.string.confirm_done, n.text, R.string.done, ::show) { Tasks.save(act, sid, notes - n); saved() }
                }
            }
            col.option(act.getString(R.string.add_task)) {
                close()
                ask(act.getString(R.string.add_task), "") { Tasks.save(act, sid, notes + Task(item.name, it.replace("\n", " "))); saved() }
            }
            col.option(act.getString(term(R.string.add_exam))) { close(); addExam(exams.map { it.date }.toSet()) }
        }
    }

    private fun addExam(marked: Set<Int>) {
        SubjectDates(app, item).choose(marked) { sessions, dates ->
            val title = act.getString(term(R.string.exam))
            ask(title, title) {
                Changes.save(act, sid, bulkChange(Changes.all(act, sid), sessions, dates, Change.EXAM, it.replace(";", ",")))
                saved()
            }
        }
    }
}
