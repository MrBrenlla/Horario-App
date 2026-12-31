package gal.horario.app


/** «Pendente» do horario aberto, en dous bloques: o que altera o horario e o que hai que preparar. Tocar quita. */
class AgendaSheet(app: MainActivity) : AppUi(app) {
    fun show() {
        sheet(act.getString(R.string.pending)) { col, close ->
            val entries = agenda(Changes.all(act, sid), Extras.all(act, sid), Holidays.dateIn(0))
            val notes = Tasks.all(act, sid)
            fun header(title: Int) = col.addView(sectionHead(act.getString(title)), lp(-1, -2, t = 8, b = 8))
            fun dated(e: AgendaEntry) = col.option(if (e is AgendaEntry.Added) "${describe(e)}   ›" else "${describe(e)}   ✕") {
                close()
                when (e) {
                    is AgendaEntry.Added -> ExtraForm(app, e.extra) { app.editor.render(); show() }.show()
                    is AgendaEntry.Changed -> confirm(R.string.confirm_delete, describe(e), R.string.delete, ::show) {
                        Changes.save(act, sid, Changes.all(act, sid) - e.change); saved(); show()
                    }
                }
            }

            fun section(title: Int, belongs: (AgendaEntry) -> Boolean) {
                val list = entries.filter(belongs)
                if (list.isNotEmpty()) { header(term(title)); list.forEach { dated(it) } }
            }
            fun changeOf(type: Int): (AgendaEntry) -> Boolean = { it is AgendaEntry.Changed && it.change.type == type }

            section(R.string.sec_exams, changeOf(Change.EXAM))
            if (notes.isNotEmpty()) header(R.string.sec_notes)
            notes.forEach { n ->
                col.option("✓   ${n.subject}: ${n.text}") {
                    close()
                    confirm(R.string.confirm_done, "${n.subject}: ${n.text}", R.string.done, ::show) { Tasks.save(act, sid, notes - n); saved(); show() }
                }
            }
            section(R.string.sec_cancelled, changeOf(Change.CANCEL))
            section(R.string.sec_moved) { it is AgendaEntry.Added && it.extra.moved }
            section(R.string.sec_rooms, changeOf(Change.ROOM))
            section(R.string.sec_single) { it is AgendaEntry.Added && !it.extra.moved }
            if (entries.isEmpty() && notes.isEmpty()) col.addView(note(act.getString(R.string.nothing_pending)), lp(-1, -2, b = 8))
        }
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
