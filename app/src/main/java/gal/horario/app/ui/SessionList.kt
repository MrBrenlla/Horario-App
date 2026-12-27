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

/** Unha sesión mentres se edita; `origin` é a que xa existía (null se é nova). */
class Sess(var day: Int, var st: Int, var en: Int, var room: String = "", val origin: Item? = null)

/** Filas de sesións do editor de materias: día, horas e aula. */
class SessionList(app: MainActivity, val sessions: MutableList<Sess>, private var active: Int) : AppUi(app) {
    val view = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }

    private fun pickTime(cur: Int, fn: (Int) -> Unit) =
        TimePickerDialog(act, dlg, { _, h, m -> fn(h * 60 + m) }, cur / 60, cur % 60, true).show()

    private fun sp(t: String, fn: () -> Unit) = TextView(act).apply {
        text = t; textSize = 15f; setTextColor(INK); gravity = Gravity.CENTER; typeface = Fonts.bold
        background = round(CARD2, 10); setPadding(0, dp(10), 0, dp(10)); setOnClickListener { fn() }
    }

    /** Aplica unha franxa xa usada á sesión marcada. */
    fun applySlot(start: Int, end: Int) { sessions[active].st = start; sessions[active].en = end; render() }

    fun add() {
        val l = sessions.last()
        sessions.add(Sess(days.firstOrNull { it > l.day } ?: days.last(), l.st, l.en, l.room)); active = sessions.size - 1; render()
    }

    fun render() {
        view.removeAllViews()
        sessions.forEachIndexed { i, s ->
            val wrap = LinearLayout(act).apply {
                orientation = LinearLayout.VERTICAL
                background = round(if (i == active) ACT else CARD, 12)
                setPadding(dp(6), dp(6), dp(6), dp(6))
            }
            val r = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            r.addView(sp(act.resources.getStringArray(R.array.days_short)[s.day]) {
                AlertDialog.Builder(act, dlg).setItems(days.map { act.resources.getStringArray(R.array.days_long)[it] }.toTypedArray()) { _, w -> s.day = days[w]; active = i; render() }.show()
            }, lp(0, -2, wt = 1.1f))
            r.addView(sp(fmtTime(s.st)) { pickTime(s.st) { v -> s.st = v; active = i; render() } }, lp(0, -2, l = 6, wt = 1f))
            r.addView(TextView(act).apply { text = "–"; setTextColor(MUT); gravity = Gravity.CENTER }, lp(dp(18), -2))
            r.addView(sp(fmtTime(s.en)) { pickTime(s.en) { v -> s.en = v; active = i; render() } }, lp(0, -2, wt = 1f))
            r.addView(sp("✕") {
                if (sessions.size > 1) { sessions.removeAt(i); active = minOf(active, sessions.size - 1); render() }
                else toast(act.getString(R.string.need_session))
            }, lp(dp(40), -2, l = 6))
            wrap.addView(r)
            wrap.addView(EditText(act).apply {
                hint = act.getString(term(R.string.session_room_hint)); setTextColor(INK); setHintTextColor(MUT); setSingleLine(); textSize = 14f; setText(s.room)
                addTextChangedListener(object : TextWatcher {
                    override fun afterTextChanged(e: Editable?) { s.room = e?.toString() ?: "" }
                    override fun beforeTextChanged(a: CharSequence?, st: Int, cn: Int, af: Int) {}
                    override fun onTextChanged(a: CharSequence?, st: Int, bf: Int, cn: Int) {}
                })
                setOnFocusChangeListener { _, f -> if (f) active = i }
            })
            view.addView(wrap, lp(-1, -2, b = 8))
        }
        applyFont(view)
    }
}
