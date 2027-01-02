package gal.horario.app

import android.app.AlertDialog
import android.widget.*

/** Diálogo para crear ou editar unha materia: sesións, cor, tipo. */
class ClassEditor(app: MainActivity) : AppUi(app) {
    fun open(idx: Int?) {
        Colors.useColors(act, sid)
        val old = idx?.let { items[it] }
        val group = if (old == null) emptyList<Item>() else items.filter { it.name == old.name && it.detail == old.detail }
        val form = ClassForm(app, old, group)
        val builder = AlertDialog.Builder(act, dlg)
            .setTitle(act.getString(term(if (old == null) R.string.new_subject else R.string.edit_subject)))
            .setView(ScrollView(act).apply { addView(form.view) })
            .setPositiveButton(act.getString(R.string.save), null).setNegativeButton(act.getString(R.string.cancel), null)
        if (old != null) builder.setNeutralButton(act.getString(term(R.string.delete_subject))) { _, _ -> delete(group) }
        val dialog = builder.create()
        dialog.show()
        // asígnase despois de amosar para que un erro non peche o diálogo
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val error = form.error()
            if (error != null) toast(error) else { save(form, old, group); dialog.dismiss() }
        }
    }

    private fun delete(group: List<Item>) {
        val snapshot = items.toList()
        items.removeAll(group.toSet())
        commit()
        app.editor.showUndo(act.getString(term(R.string.subject_deleted)), snapshot)
    }

    private fun save(form: ClassForm, old: Item?, group: List<Item>) {
        val saved = form.result()
        items.removeAll(group.toSet())
        items.addAll(saved.map { it.second })
        items = items.distinct().toMutableList()
        form.saveColor()
        moveExtras(old?.name, form.subject, saved.mapNotNull { (before, after) -> before?.let { it to after } })
        commit()
    }

    /** Leva os cambios puntuais e as tarefas á materia xa editada. */
    private fun moveExtras(oldName: String?, newName: String, moves: List<Pair<Item, Item>>) {
        if (oldName == null) return
        Changes.save(act, sid, remapChanges(Changes.all(act, sid), moves))
        val stillUsed = items.any { it.name == oldName }
        Tasks.save(act, sid, renameTasks(Tasks.all(act, sid), oldName, newName, stillUsed))
        Extras.save(act, sid, remapExtras(Extras.all(act, sid), moves, oldName, newName, stillUsed))
    }
}
