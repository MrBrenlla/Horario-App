package gal.horario.app

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.util.Calendar

/** Diálogo para crear ou editar unha materia: sesións, cor, tipo. */
class ClassEditor(app: MainActivity) : AppUi(app) {
    private fun chip(t: String, c: Int, fn: () -> Unit) = TextView(act).apply {
        text = t; textSize = 13f; setTextColor(Colors.textOn(c)); typeface = Fonts.bold
        background = round(c, 12); setPadding(dp(12), dp(7), dp(12), dp(7)); setOnClickListener { fn() }
    }

    fun open(idx: Int?) {
        Colors.useColors(act, sid)
        val old = idx?.let { items[it] }
        val group = if (old == null) emptyList<Item>() else items.filter { it.name == old.name && it.detail == old.detail }
        val slots = items.map { it.start to it.end }.distinct().sortedBy { it.first }
        val used = items.map { it.name to it.detail }.distinct().sortedBy { it.first.lowercase() }
        val sess = mutableListOf<Sess>()
        val colors = SubjectColorPicker(app)
        old?.let { colors.select(it.name) }
        var other = old?.other ?: false
        if (old == null) {
            val s0 = slots.firstOrNull()
            sess.add(Sess(day, s0?.first ?: 480, s0?.second ?: 530))
        } else group.sortedWith(compareBy({ it.day }, { it.start })).forEach { sess.add(Sess(it.day, it.start, it.end, it.room, it)) }
        val active = if (old == null) 0 else sess.indexOfFirst { it.day == old.day && it.st == old.start }.coerceAtLeast(0)

        val box = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(6), dp(20), 0) }
        val name = EditText(act).apply { hint = act.getString(term(R.string.subject)); setTextColor(INK); setHintTextColor(MUT); setSingleLine(); setText(old?.name ?: "") }
        val det = EditText(act).apply { hint = act.getString(term(R.string.details_hint)); setTextColor(INK); setHintTextColor(MUT); setSingleLine(); setText(old?.detail ?: "") }
        fun label(t: String, top: Int = 12) { box.addView(TextView(act).apply { text = t; textSize = 12f; setTextColor(MUT) }, lp(-1, -2, t = top, b = 4)) }
        fun hrow(v: List<View>) = HorizontalScrollView(act).apply {
            isHorizontalScrollBarEnabled = false
            addView(LinearLayout(act).apply { v.forEach { addView(it, lp(-2, -2, r = 6)) } })
        }
        val list = SessionList(app, sess, active)

        val tClase = TextView(act); val tOutra = TextView(act)
        fun paintType() {
            tClase.setTextColor(if (!other) DARK else INK); tClase.background = round(if (!other) INK else CARD, 12)
            tOutra.setTextColor(if (other) DARK else INK)
            tOutra.background = if (other) StripeDrawable(INK, Color.argb(70, 128, 128, 128), dp(12).toFloat(), dp(10).toFloat(), dp(3).toFloat())
                                else StripeDrawable(CARD, Color.argb(70, 128, 128, 128), dp(12).toFloat(), dp(10).toFloat(), dp(3).toFloat())
        }
        if (used.isNotEmpty()) {
            label(act.getString(term(R.string.used_subjects)), 0)
            box.addView(hrow(used.map { (n, d) -> chip(if (d.isEmpty()) n else "$n · $d", Colors.color(n)) {
                name.setText(n); det.setText(d); name.setSelection(n.length)
                other = items.firstOrNull { x -> x.name == n && x.detail == d }?.other ?: false
                colors.select(n); paintType() } }))
        }
        label(act.getString(term(R.string.subject)), if (used.isNotEmpty()) 12 else 0)
        box.addView(name); box.addView(det)
        label(act.getString(term(R.string.subject_type)))
        listOf(tClase to act.getString(term(R.string.type_class)), tOutra to act.getString(R.string.type_other)).forEach { (t, s) ->
            t.text = s; t.gravity = Gravity.CENTER; t.textSize = 14f; t.typeface = Fonts.bold
            t.setPadding(0, dp(11), 0, dp(11))
        }
        tClase.setOnClickListener { other = false; paintType() }
        tOutra.setOnClickListener { other = true; paintType() }
        val tRow = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        tRow.addView(tClase, lp(0, -2, wt = 1f)); tRow.addView(tOutra, lp(0, -2, l = 6, wt = 1f))
        box.addView(tRow)
        paintType()
        label(act.getString(term(R.string.subject_color)))
        box.addView(colors.view)
        label(act.getString(term(R.string.sessions_label)))
        box.addView(list.view)
        box.addView(TextView(act).apply {
            text = act.getString(R.string.add_session); textSize = 14f; setTextColor(INK); gravity = Gravity.CENTER; typeface = Fonts.bold
            background = round(CARD, 12); setPadding(0, dp(10), 0, dp(10))
            setOnClickListener { list.add() }
        })
        if (slots.isNotEmpty()) {
            label(act.getString(R.string.used_slots))
            box.addView(hrow(slots.map { (a2, b2) -> chip("${fmtTime(a2)}–${fmtTime(b2)}", Color.parseColor("#C9CEE8")) {
                list.applySlot(a2, b2) } }))
        }
        list.render()

        applyFont(box)
        val b = AlertDialog.Builder(act, dlg)
            .setTitle(if (old == null) act.getString(term(R.string.new_subject)) else act.getString(term(R.string.edit_subject)))
            .setView(ScrollView(act).apply { addView(box) })
            .setPositiveButton(act.getString(R.string.save), null).setNegativeButton(act.getString(R.string.cancel), null)
        if (idx != null) b.setNeutralButton(act.getString(term(R.string.delete_subject))) { _, _ ->
            val snap = items.toList(); items.removeAll(group.toSet()); commit(); app.editor.showUndo(act.getString(term(R.string.subject_deleted)), snap)
        }
        val d = b.create(); d.show()
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nm = name.text.toString().trim().replace(";", ",")
            val bad = sess.firstOrNull { it.en <= it.st }
            when {
                nm.isEmpty() -> toast(act.getString(term(R.string.need_name)))
                bad != null -> toast(act.getString(R.string.bad_times, act.resources.getStringArray(R.array.days_long)[bad.day]))
                else -> {
                    val dt = det.text.toString().trim().replace(";", ",")
                    items.removeAll(group.toSet())
                    val saved = sess.map { s -> s.origin to Item(s.day, s.st, s.en, nm, dt, s.room.trim().replace(";", ","), other) }
                    items.addAll(saved.map { it.second })
                    items = items.distinct().toMutableList()
                    colors.save(nm)
                    moveExtras(old?.name, nm, saved.mapNotNull { (before, after) -> before?.let { it to after } })
                    commit(); d.dismiss()
                }
            }
        }
    }

    /** Leva os cambios puntuais e as tarefas á materia xa editada. */
    private fun moveExtras(oldName: String?, newName: String, moves: List<Pair<Item, Item>>) {
        if (oldName == null) return
        Changes.save(act, sid, remapChanges(Changes.all(act, sid), moves))
        Tasks.save(act, sid, renameTasks(Tasks.all(act, sid), oldName, newName, items.any { it.name == oldName }))
    }
}
