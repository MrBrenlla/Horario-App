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
        v.addView(back("Opcións", Nav.EDITOR), lp(-1, -2, b = 14))
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        col.addView(sectionHead("Nome"), lp(-1, -2, b = 8))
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
        col.addView(sectionHead("Días do horario"), lp(-1, -2, b = 8))
        col.addView(seg(listOf("5 días (L–V)", "7 días (L–D)"), if (nd == 7) 1 else 0) { i ->
            Profiles.setDays(act, sid, if (i == 1) 7 else 5); Refresh.all(act); render()
        }, lp(-1, -2, b = 6))
        col.addView(note("Se pasas a 5 días, as clases de sábado e domingo non se borran: só se ocultan."), lp(-1, -2, b = 24))
        col.addView(sectionHead("Clases deste horario"), lp(-1, -2, b = 8))
        val r1 = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r1.addView(pill("Importar txt") { app.files.startImport() }, lp(-2, -2, r = 6))
        r1.addView(pill("Exportar txt") { app.files.startExport() }, lp(-2, -2, r = 6))
        r1.addView(pill("Borrar todo") { confirmClear() })
        col.addView(r1, lp(-1, -2, b = 8))
        val r1b = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r1b.addView(pill("Copiar un día a outros…") { copyDayDialog() })
        col.addView(r1b, lp(-1, -2, b = 24))
        col.addView(sectionHead("Horario"), lp(-1, -2, b = 8))
        val r2 = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r2.addView(pill("Duplicar") {
            val id = Profiles.add(act, Profiles.name(act, sid) + " (copia)", sid)
            toast("Horario duplicado"); openSchedule(id)
        }, lp(-2, -2, r = 6))
        r2.addView(pill("Eliminar horario") { confirmDelete() }.apply { setTextColor(RED) })
        col.addView(r2, lp(-1, -2, b = 10))
        v.addView(ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        applyFont(v)
    }

    private fun confirmDelete() {
        if (Profiles.all(act).size <= 1) { toast("Non podes eliminar o único horario"); return }
        AlertDialog.Builder(act, dlg)
            .setMessage("Eliminar «${Profiles.name(act, sid)}» con todas as súas clases?")
            .setPositiveButton("Eliminar") { _, _ -> Profiles.delete(act, sid); Refresh.all(act); go(Nav.HOME) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun confirmClear() {
        if (items.isEmpty()) return
        AlertDialog.Builder(act, dlg)
            .setMessage("Queres borrar todas as clases deste horario? Podes exportalas antes.")
            .setPositiveButton("Borrar") { _, _ -> val snap = items.toList(); items.clear(); commit(); go(Nav.EDITOR); app.editor.showUndo("Clases borradas", snap) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun copyDayDialog() {
        val dn = Days.LONG.sliceArray(0 until nd)
        AlertDialog.Builder(act, dlg).setTitle("Que día queres copiar?").setItems(dn) { _, from ->
            if (items.none { it.day == from }) { toast("${dn[from]} non ten clases"); return@setItems }
            val idx = (0 until nd).filter { it != from }
            val names = idx.map { dn[it] }.toTypedArray()
            val sel = BooleanArray(names.size)
            AlertDialog.Builder(act, dlg).setTitle("Copiar ${dn[from]} a…")
                .setMultiChoiceItems(names, sel) { _, i, on -> sel[i] = on }
                .setPositiveButton("Copiar") { _, _ ->
                    val src = items.filter { it.day == from }
                    val add = idx.filterIndexed { i, _ -> sel[i] }.flatMap { d -> src.map { s -> s.copy(day = d) } }
                    if (add.isEmpty()) toast("Non marcaches ningún día") else {
                        val snap = items.toList()
                        items = (items + add).distinct().toMutableList()
                        commit(); go(Nav.EDITOR); app.editor.showUndo("Día copiado", snap)
                    }
                }.setNegativeButton("Cancelar", null).show()
        }.show()
    }
}
