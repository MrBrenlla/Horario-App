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
    /** «Agora» ou «Seguinte» do horario principal; null se non hai clases. */
    private fun nowCard(): View? {
        val id = Settings.mainId(act)
        val its = TxtFormat.parse(Profiles.load(act, id))
        if (its.isEmpty()) return null
        val cal = java.util.Calendar.getInstance()
        val dow = (cal.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
        val now = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
        val ds = Profiles.days(act, id)
        val off = Holidays.checker(act)
        val cur = if (dow in ds && !off(0)) its.firstOrNull { it.day == dow && now >= it.start && now < it.end } else null
        val nx = if (cur == null) Timeline.nextItem(its, dow, now, ds, off) else null
        val item = cur ?: nx?.first ?: return null
        val k = nx?.second ?: 0
        val label = when {
            cur != null -> act.getString(R.string.label_now)
            k == 0 -> act.getString(R.string.label_next)
            k == 1 -> act.getString(R.string.label_tomorrow)
            else -> act.getString(R.string.label_next_day, (if (k < 7) act.resources.getStringArray(R.array.days_short)[item.day] else Holidays.short(k)).uppercase())
        }
        return LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL; background = round(CARD, 24)
            setPadding(dp(20), dp(16), dp(20), dp(16)); setOnClickListener { openSchedule(id) }
            addView(TextView(act).apply { text = "● $label"; textSize = 12f; setTextColor(if (cur != null) RED else MUT) })
            addView(TextView(act).apply { text = item.name; textSize = 22f; setTextColor(INK); typeface = Fonts.bold })
            val sub = listOf("${fmtTime(item.start)}–${fmtTime(item.end)}", roomLabel(item.room, act.getString(R.string.room_format)), item.detail)
            addView(TextView(act).apply { text = sub.filter { it.isNotEmpty() }.joinToString(" · "); textSize = 13f; setTextColor(MUT) })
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
        nowCard()?.let { v.addView(it, lp(-1, -2, t = 6, b = 10)) }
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
