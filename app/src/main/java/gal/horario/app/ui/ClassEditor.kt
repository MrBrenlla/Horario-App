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

    private class Sess(var day: Int, var st: Int, var en: Int, var room: String = "")

    private fun pickTime(cur: Int, fn: (Int) -> Unit) =
        TimePickerDialog(act, dlg, { _, h, m -> fn(h * 60 + m) }, cur / 60, cur % 60, true).show()

    fun open(idx: Int?) {
        Colors.useColors(act, sid)
        val old = idx?.let { items[it] }
        val group = if (old == null) emptyList<Item>() else items.filter { it.name == old.name && it.detail == old.detail }
        val slots = items.map { it.start to it.end }.distinct().sortedBy { it.first }
        val used = items.map { it.name to it.detail }.distinct().sortedBy { it.first.lowercase() }
        val sess = mutableListOf<Sess>()
        var pickedCustom: Int? = old?.let { Colors.customColor(it.name) }
        var picked: Int? = old?.let { if (pickedCustom != null) null else Colors.shape(it.name) }
        var other = old?.other ?: false
        var refresh: () -> Unit = {}
        if (old == null) {
            val s0 = slots.firstOrNull()
            sess.add(Sess(day, s0?.first ?: 480, s0?.second ?: 530))
        } else group.sortedWith(compareBy({ it.day }, { it.start })).forEach { sess.add(Sess(it.day, it.start, it.end, it.room)) }
        var active = if (old == null) 0 else sess.indexOfFirst { it.day == old.day && it.st == old.start }.coerceAtLeast(0)

        val box = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(6), dp(20), 0) }
        val name = EditText(act).apply { hint = act.getString(R.string.subject); setTextColor(INK); setHintTextColor(MUT); setSingleLine(); setText(old?.name ?: "") }
        val det = EditText(act).apply { hint = act.getString(R.string.details_hint); setTextColor(INK); setHintTextColor(MUT); setSingleLine(); setText(old?.detail ?: "") }
        fun label(t: String, top: Int = 12) { box.addView(TextView(act).apply { text = t; textSize = 12f; setTextColor(MUT) }, lp(-1, -2, t = top, b = 4)) }
        fun hrow(v: List<View>) = HorizontalScrollView(act).apply {
            isHorizontalScrollBarEnabled = false
            addView(LinearLayout(act).apply { v.forEach { addView(it, lp(-2, -2, r = 6)) } })
        }
        fun sp(t: String, fn: () -> Unit) = TextView(act).apply {
            text = t; textSize = 15f; setTextColor(INK); gravity = Gravity.CENTER; typeface = Fonts.bold
            background = round(CARD2, 10); setPadding(0, dp(10), 0, dp(10)); setOnClickListener { fn() }
        }

        val sessBox = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        fun renderS() {
            sessBox.removeAllViews()
            sess.forEachIndexed { i, s ->
                val wrap = LinearLayout(act).apply {
                    orientation = LinearLayout.VERTICAL
                    background = round(if (i == active) ACT else CARD, 12)
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                }
                val r = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
                r.addView(sp(act.resources.getStringArray(R.array.days_short)[s.day]) {
                    AlertDialog.Builder(act, dlg).setItems(days.map { act.resources.getStringArray(R.array.days_long)[it] }.toTypedArray()) { _, w -> s.day = days[w]; active = i; renderS() }.show()
                }, lp(0, -2, wt = 1.1f))
                r.addView(sp(fmtTime(s.st)) { pickTime(s.st) { v -> s.st = v; active = i; renderS() } }, lp(0, -2, l = 6, wt = 1f))
                r.addView(TextView(act).apply { text = "–"; setTextColor(MUT); gravity = Gravity.CENTER }, lp(dp(18), -2))
                r.addView(sp(fmtTime(s.en)) { pickTime(s.en) { v -> s.en = v; active = i; renderS() } }, lp(0, -2, wt = 1f))
                r.addView(sp("✕") {
                    if (sess.size > 1) { sess.removeAt(i); active = minOf(active, sess.size - 1); renderS() }
                    else toast(act.getString(R.string.need_session))
                }, lp(dp(40), -2, l = 6))
                wrap.addView(r)
                wrap.addView(EditText(act).apply {
                    hint = act.getString(R.string.session_room_hint); setTextColor(INK); setHintTextColor(MUT); setSingleLine(); textSize = 14f; setText(s.room)
                    addTextChangedListener(object : TextWatcher {
                        override fun afterTextChanged(e: Editable?) { s.room = e?.toString() ?: "" }
                        override fun beforeTextChanged(a: CharSequence?, st: Int, cn: Int, af: Int) {}
                        override fun onTextChanged(a: CharSequence?, st: Int, bf: Int, cn: Int) {}
                    })
                    setOnFocusChangeListener { _, f -> if (f) active = i }
                })
                sessBox.addView(wrap, lp(-1, -2, b = 8))
            }
            applyFont(sessBox)
        }

        if (used.isNotEmpty()) {
            label(act.getString(R.string.used_subjects), 0)
            box.addView(hrow(used.map { (n, d) -> chip(if (d.isEmpty()) n else "$n · $d", Colors.color(n)) {
                name.setText(n); det.setText(d); name.setSelection(n.length)
                other = items.firstOrNull { x -> x.name == n && x.detail == d }?.other ?: false
                pickedCustom = Colors.customColor(n); picked = if (pickedCustom != null) null else Colors.shape(n); refresh() } }))
        }
        label(act.getString(R.string.subject), if (used.isNotEmpty()) 12 else 0)
        box.addView(name); box.addView(det)
        label(act.getString(R.string.subject_type))
        val tClase = TextView(act); val tOutra = TextView(act)
        fun paintT() {
            tClase.setTextColor(if (!other) DARK else INK); tClase.background = round(if (!other) INK else CARD, 12)
            tOutra.setTextColor(if (other) DARK else INK)
            tOutra.background = if (other) StripeDrawable(INK, Color.argb(70, 128, 128, 128), dp(12).toFloat(), dp(10).toFloat(), dp(3).toFloat())
                                else StripeDrawable(CARD, Color.argb(70, 128, 128, 128), dp(12).toFloat(), dp(10).toFloat(), dp(3).toFloat())
        }
        listOf(tClase to act.getString(R.string.type_class), tOutra to act.getString(R.string.type_other)).forEach { (t, s) ->
            t.text = s; t.gravity = Gravity.CENTER; t.textSize = 14f; t.typeface = Fonts.bold
            t.setPadding(0, dp(11), 0, dp(11))
        }
        tClase.setOnClickListener { other = false; paintT() }
        tOutra.setOnClickListener { other = true; paintT() }
        val tRow = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        tRow.addView(tClase, lp(0, -2, wt = 1f)); tRow.addView(tOutra, lp(0, -2, l = 6, wt = 1f))
        box.addView(tRow)
        label(act.getString(R.string.subject_color))
        val swatches = mutableListOf<TextView>()
        fun paintPal() = swatches.forEachIndexed { i, t ->
            t.background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat(); setColor(Colors.paletteColor(i))
                if (picked == i) setStroke(dp(3), INK) else setStroke(dp(1), Color.argb(90, 128, 128, 128))
            }
        }
        val customTile = TextView(act)
        fun paintCustom() {
            val pc = pickedCustom
            customTile.text = if (pc == null) act.getString(R.string.other_color) else act.getString(R.string.custom_color)
            customTile.setTextColor(if (pc == null) INK else Colors.textOn(pc))
            customTile.background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat(); setColor(pc ?: CARD2)
                if (pc != null) setStroke(dp(3), INK) else setStroke(dp(1), Color.argb(90, 128, 128, 128))
            }
        }
        fun paintSw() { paintPal(); paintCustom() }
        for (rowN in 0..1) {
            val lr = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
            for (i in rowN * 6 until rowN * 6 + 6) {
                val t = TextView(act).apply {
                    gravity = Gravity.CENTER; textSize = 16f
                    setTextColor(Colors.textOn(Colors.paletteColor(i))); setOnClickListener { picked = i; pickedCustom = null; paintSw() }
                }
                swatches.add(t); lr.addView(t, lp(0, dp(40), l = if (i % 6 == 0) 0 else 6, wt = 1f))
            }
            box.addView(lr, lp(-1, -2, b = 6))
        }
        customTile.gravity = Gravity.CENTER; customTile.textSize = 14f
        customTile.setOnClickListener {
            pickColor(pickedCustom ?: Colors.paletteColor(picked ?: 0)) { col -> pickedCustom = col; picked = null; paintSw() }
        }
        box.addView(customTile, lp(-1, dp(40), b = 6))
        paintSw()
        refresh = { paintT(); paintSw() }; refresh()
        label(act.getString(R.string.sessions_label))
        box.addView(sessBox)
        box.addView(TextView(act).apply {
            text = act.getString(R.string.add_session); textSize = 14f; setTextColor(INK); gravity = Gravity.CENTER; typeface = Fonts.bold
            background = round(CARD, 12); setPadding(0, dp(10), 0, dp(10))
            setOnClickListener {
                val l = sess.last()
                sess.add(Sess(days.firstOrNull { it > l.day } ?: days.last(), l.st, l.en, l.room)); active = sess.size - 1; renderS()
            }
        })
        if (slots.isNotEmpty()) {
            label(act.getString(R.string.used_slots))
            box.addView(hrow(slots.map { (a2, b2) -> chip("${fmtTime(a2)}–${fmtTime(b2)}", Color.parseColor("#C9CEE8")) {
                sess[active].st = a2; sess[active].en = b2; renderS() } }))
        }
        renderS()

        applyFont(box)
        val b = AlertDialog.Builder(act, dlg)
            .setTitle(if (old == null) act.getString(R.string.new_subject) else act.getString(R.string.edit_subject))
            .setView(ScrollView(act).apply { addView(box) })
            .setPositiveButton(act.getString(R.string.save), null).setNegativeButton(act.getString(R.string.cancel), null)
        if (idx != null) b.setNeutralButton(act.getString(R.string.delete_subject)) { _, _ ->
            val snap = items.toList(); items.removeAll(group.toSet()); commit(); app.editor.showUndo(act.getString(R.string.subject_deleted), snap)
        }
        val d = b.create(); d.show()
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nm = name.text.toString().trim().replace(";", ",")
            val bad = sess.firstOrNull { it.en <= it.st }
            when {
                nm.isEmpty() -> toast(act.getString(R.string.need_name))
                bad != null -> toast(act.getString(R.string.bad_times, act.resources.getStringArray(R.array.days_long)[bad.day]))
                else -> {
                    val dt = det.text.toString().trim().replace(";", ",")
                    items.removeAll(group.toSet())
                    sess.forEach { s -> items.add(Item(s.day, s.st, s.en, nm, dt, s.room.trim().replace(";", ","), other)) }
                    items = items.distinct().toMutableList()
                    val pc = pickedCustom
                    if (pc != null) Colors.setCustomColor(act, sid, nm, pc) else picked?.let { Colors.setColor(act, sid, nm, it) }
                    commit(); d.dismiss()
                }
            }
        }
    }
}
