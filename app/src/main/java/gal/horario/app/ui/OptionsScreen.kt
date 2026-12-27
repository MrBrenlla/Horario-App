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

/** Opcións dun horario: nome, días, importar/exportar, copiar día, duplicar, eliminar. */
class OptionsScreen(app: MainActivity) : Screen(app) {
    override fun render() {
        val v = view
        v.removeAllViews()
        v.addView(back(act.getString(R.string.options), Nav.EDITOR), lp(-1, -2, b = 14))
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        col.addView(sectionHead(act.getString(R.string.name)), lp(-1, -2, b = 8))
        val et = EditText(act).apply {
            setText(Profiles.name(act, sid)); setSingleLine(); setTextColor(INK); setHintTextColor(MUT)
            background = round(CARD, 16); setPadding(dp(16), dp(12), dp(16), dp(12))
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(e: Editable?) {
                    val t = e?.toString()?.trim() ?: ""
                    if (t.isNotEmpty()) Profiles.rename(act, sid, t)
                }
                override fun beforeTextChanged(a: CharSequence?, st: Int, cn: Int, af: Int) {}
                override fun onTextChanged(a: CharSequence?, st: Int, bf: Int, cn: Int) {}
            })
        }
        col.addView(et, lp(-1, -2, b = 24))
        col.addView(sectionHead(act.getString(R.string.days_section)), lp(-1, -2, b = 8))
        val chips = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        act.resources.getStringArray(R.array.days_short).forEachIndexed { d, n ->
            val on = d in days
            chips.addView(TextView(act).apply {
                text = n; gravity = Gravity.CENTER; textSize = 13f; typeface = Fonts.bold
                setTextColor(if (on) DARK else INK); background = round(if (on) INK else CARD, 20)
                setPadding(0, dp(11), 0, dp(11))
                setOnClickListener {
                    if (on && days.size == 1) toast(act.getString(R.string.need_day))
                    else { Profiles.setDays(act, sid, if (on) days - d else days + d); Refresh.all(act); render() }
                }
            }, lp(0, -2, l = if (d == 0) 0 else 4, wt = 1f))
        }
        col.addView(chips, lp(-1, -2, b = 6))
        col.addView(note(act.getString(term(R.string.days_note))), lp(-1, -2, b = 24))
        col.addView(sectionHead(act.getString(R.string.vocabulary_section)), lp(-1, -2, b = 8))
        col.addView(seg(listOf(act.getString(R.string.vocabulary_education), act.getString(R.string.vocabulary_generic)), if (Profiles.isGeneric(act, sid)) 1 else 0) { i ->
            Profiles.setGeneric(act, sid, i == 1); Refresh.all(act); render()
        }, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.vocabulary_note)), lp(-1, -2, b = 24))
        col.addView(sectionHead(act.getString(term(R.string.classes_section))), lp(-1, -2, b = 8))
        val r1 = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r1.addView(pill(act.getString(R.string.import_txt)) { app.files.startImport() }, lp(-2, -2, r = 6))
        r1.addView(pill(act.getString(R.string.export_txt)) { app.files.startExport() }, lp(-2, -2, r = 6))
        r1.addView(pill(act.getString(R.string.clear_all)) { confirmClear() })
        col.addView(r1, lp(-1, -2, b = 8))
        val r1b = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r1b.addView(pill(act.getString(R.string.copy_day)) { copyDayDialog() })
        col.addView(r1b, lp(-1, -2, b = 24))
        col.addView(sectionHead(act.getString(R.string.schedule)), lp(-1, -2, b = 8))
        val r2 = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r2.addView(pill(act.getString(R.string.duplicate)) {
            val id = Profiles.add(act, act.getString(R.string.copy_name, Profiles.name(act, sid)), sid)
            toast(act.getString(R.string.duplicated)); openSchedule(id)
        }, lp(-2, -2, r = 6))
        r2.addView(pill(act.getString(R.string.delete_schedule)) { confirmDelete() }.apply { setTextColor(RED) })
        col.addView(r2, lp(-1, -2, b = 10))
        v.addView(ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        applyFont(v)
    }

    private fun confirmDelete() {
        if (Profiles.all(act).size <= 1) { toast(act.getString(R.string.cannot_delete_last)); return }
        AlertDialog.Builder(act, dlg)
            .setMessage(act.getString(term(R.string.delete_question), Profiles.name(act, sid)))
            .setPositiveButton(act.getString(R.string.delete)) { _, _ -> Profiles.delete(act, sid); Refresh.all(act); go(Nav.HOME) }
            .setNegativeButton(act.getString(R.string.cancel), null).show()
    }

    private fun confirmClear() {
        if (items.isEmpty()) return
        AlertDialog.Builder(act, dlg)
            .setMessage(act.getString(term(R.string.clear_question)))
            .setPositiveButton(act.getString(R.string.clear)) { _, _ -> val snap = items.toList(); items.clear(); commit(); go(Nav.EDITOR); app.editor.showUndo(act.getString(term(R.string.classes_cleared)), snap) }
            .setNegativeButton(act.getString(R.string.cancel), null).show()
    }

    private fun copyDayDialog() {
        val dn = act.resources.getStringArray(R.array.days_long)
        AlertDialog.Builder(act, dlg).setTitle(act.getString(R.string.which_day)).setItems(days.map { dn[it] }.toTypedArray()) { _, w ->
            val from = days[w]
            if (items.none { it.day == from }) { toast(act.getString(term(R.string.day_empty), dn[from])); return@setItems }
            val idx = days.filter { it != from }
            val names = idx.map { dn[it] }.toTypedArray()
            val sel = BooleanArray(names.size)
            AlertDialog.Builder(act, dlg).setTitle(act.getString(R.string.copy_day_to, dn[from]))
                .setMultiChoiceItems(names, sel) { _, i, on -> sel[i] = on }
                .setPositiveButton(act.getString(R.string.copy)) { _, _ ->
                    val src = items.filter { it.day == from }
                    val add = idx.filterIndexed { i, _ -> sel[i] }.flatMap { d -> src.map { s -> s.copy(day = d) } }
                    if (add.isEmpty()) toast(act.getString(R.string.no_day_selected)) else {
                        val snap = items.toList()
                        items = (items + add).distinct().toMutableList()
                        commit(); go(Nav.EDITOR); app.editor.showUndo(act.getString(R.string.day_copied), snap)
                    }
                }.setNegativeButton(act.getString(R.string.cancel), null).show()
        }.show()
    }
}
