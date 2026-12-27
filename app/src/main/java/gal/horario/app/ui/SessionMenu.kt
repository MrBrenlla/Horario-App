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
            col.option(act.getString(R.string.edit_subject)) { close(); app.classEditor.open(idx) }
            col.option(act.getString(R.string.one_day_change)) { close(); dates(item) }
            col.option(act.getString(R.string.tasks)) { close(); tasks(item.name) }
        }
    }

    /** As próximas catro datas desta sesión; os cambios xa feitos quítanse tocándoos. */
    private fun dates(item: Item) {
        val dow = Moment.now().dow
        val names = act.resources.getStringArray(R.array.days_short)
        sheet(act.getString(R.string.one_day_change)) { col, close ->
            val changes = Changes.all(act, sid)
            (0..27).filter { (dow + it) % 7 == item.day }.forEach { k ->
                val date = Holidays.dateIn(k)
                val title = "${names[item.day]} ${Holidays.short(k)}"
                col.option(title) { close(); actions(item, date, title) }
                changes.filter { it.date == date && it.start == item.start && it.name == item.name }.forEach { ch ->
                    val what = if (ch.type == Change.CANCEL) act.getString(R.string.no_class_day) else ch.value
                    col.addView(pill("$what   ✕") { Changes.save(act, sid, changes - ch); saved(); close() }, lp(-2, -2, b = 8))
                }
            }
        }
    }

    private fun actions(item: Item, date: Int, title: String) {
        fun add(type: Int, value: String) {
            val others = Changes.all(act, sid).filterNot { it.date == date && it.start == item.start && it.name == item.name && it.type == type }
            Changes.save(act, sid, others + Change(date, item.start, type, item.name, value.replace(";", ",")))
            saved()
        }
        sheet(title) { col, close ->
            col.option(act.getString(R.string.no_class_day)) { close(); add(Change.CANCEL, "") }
            col.option(act.getString(R.string.other_room)) { close(); ask(act.getString(R.string.other_room), item.room) { add(Change.ROOM, it) } }
            col.option(act.getString(R.string.exam)) { close(); ask(act.getString(R.string.exam), act.getString(R.string.exam)) { add(Change.EXAM, it) } }
        }
    }

    private fun tasks(subject: String) {
        sheet(act.getString(R.string.tasks)) { col, close ->
            val all = Tasks.all(act, sid)
            all.filter { it.subject == subject }.forEach { t ->
                col.option("✓   ${t.text}") { Tasks.save(act, sid, all - t); saved(); close(); tasks(subject) }
            }
            col.option(act.getString(R.string.add_task)) {
                close()
                ask(act.getString(R.string.add_task), "") { Tasks.save(act, sid, all + Task(subject, it.replace("\n", " "))); saved() }
            }
        }
    }
}
