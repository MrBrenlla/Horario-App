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

/** Pantalla de inicio: a lista de horarios. */
class HomeScreen(app: MainActivity) : Screen(app) {
    /** Tarxetas «Agora» (se hai clase) e «Seguinte» do horario principal, coas súas notas. */
    private fun nowCards(): List<View> {
        val id = Settings.mainId(act)
        val its = TxtFormat.parse(Profiles.load(act, id))
        val (dow, now) = Moment.now()
        val ds = Profiles.days(act, id)
        val rule = Rules(act, id).scheduled
        val notes = Tasks.all(act, id)
        val current = Timeline.current(its, dow, now, ds, rule)?.let { classCard(id, it, act.getString(R.string.label_now), true, notes) }
        val next = Timeline.nextItem(its, dow, now, ds, rule)?.let { (item, k) -> classCard(id, item, nextLabel(k, item.day), false, notes) }
        return listOfNotNull(current, next)
    }

    private fun nextLabel(k: Int, day: Int) = when (k) {
        0 -> act.getString(R.string.label_next)
        1 -> act.getString(R.string.label_tomorrow)
        else -> act.getString(R.string.label_next_day, Holidays.dayName(act.resources, k, day).uppercase())
    }

    private fun classCard(id: String, item: Item, label: String, live: Boolean, notes: List<Task>) = LinearLayout(act).apply {
        orientation = LinearLayout.VERTICAL; background = round(CARD, 24)
        setPadding(dp(20), dp(16), dp(20), dp(16)); setOnClickListener { openSchedule(id) }
        addView(TextView(act).apply { text = "● $label"; textSize = 12f; setTextColor(if (live) RED else MUT) })
        addView(TextView(act).apply { text = item.name; textSize = 22f; setTextColor(INK); typeface = Fonts.bold })
        val sub = listOf("${fmtTime(item.start)}–${fmtTime(item.end)}", roomLabel(item.room, act.getString(Terms.of(act, id).id(R.string.room_format))), item.detail)
        addView(TextView(act).apply { text = sub.filter { it.isNotEmpty() }.joinToString(" · "); textSize = 13f; setTextColor(MUT) })
        // item.note leva aquí o exame, se o hai; despois van todas as notas da materia
        (listOf(item.note) + notes.filter { it.subject == item.name }.map { it.text }).filter { it.isNotEmpty() }.forEach { n ->
            addView(TextView(act).apply { text = "• $n"; textSize = 14f; setTextColor(INK) }, lp(-1, -2, t = 4))
        }
    }

    override fun render() {
        val v = view
        v.removeAllViews()
        val head = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(TextView(act).apply {
            text = android.text.SpannableString(act.getString(R.string.home_title) + " ●").apply { setSpan(android.text.style.ForegroundColorSpan(RED), length - 1, length, 0) }
            textSize = 30f; setTextColor(INK); typeface = Fonts.title
        }, lp(0, -2, wt = 1f))
        head.addView(pill(act.getString(R.string.settings)) { go(Nav.SETTINGS) })
        v.addView(head, lp(-1, -2, b = 6))
        nowCards().forEach { v.addView(it, lp(-1, -2, t = 6, b = 4)) }
        v.addView(note(act.getString(R.string.home_note)), lp(-1, -2, b = 14))
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        Profiles.all(act).forEach { (id, name) ->
            val card = LinearLayout(act).apply {
                orientation = LinearLayout.VERTICAL; background = round(CARD, 24)
                setPadding(dp(20), dp(18), dp(20), dp(18)); setOnClickListener { openSchedule(id) }
            }
            card.addView(TextView(act).apply { text = name; textSize = 20f; setTextColor(INK); typeface = Fonts.bold })
            card.addView(TextView(act).apply { text = Profiles.summary(act, id); textSize = 13f; setTextColor(MUT) }, lp(-1, -2, t = 2))
            col.addView(card, lp(-1, -2, b = 10))
        }
        v.addView(ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        v.addView(bigButton(act.getString(R.string.new_schedule)) {
            ask(act.getString(R.string.new_schedule_name), "") { n -> openSchedule(Profiles.add(act, n, null)) }
        }, lp(-1, -2, t = 10))
        v.addView(pill(act.getString(R.string.add_widget)) { PinWidget(app).show() }.apply {
            gravity = Gravity.CENTER; textSize = 15f; setPadding(0, dp(14), 0, dp(14)); background = round(CARD, 28)
        }, lp(-1, -2, t = 8))
        applyFont(v)
    }
}
