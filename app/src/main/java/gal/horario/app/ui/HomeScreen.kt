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
    override fun render() {
        val v = view
        v.removeAllViews()
        val head = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(TextView(act).apply {
            text = android.text.SpannableString("Horarios ●").apply { setSpan(android.text.style.ForegroundColorSpan(RED), length - 1, length, 0) }
            textSize = 30f; setTextColor(INK); typeface = Fonts.bold
        }, lp(0, -2, wt = 1f))
        head.addView(pill("Axustes") { go(Nav.SETTINGS) })
        v.addView(head, lp(-1, -2, b = 6))
        v.addView(note("Toca un horario para editalo. Cada widget pode mostrar un horario distinto."), lp(-1, -2, b = 14))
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
        v.addView(bigButton("+  Novo horario") {
            ask("Nome do novo horario", "") { n -> openSchedule(Profiles.add(act, n, null)) }
        }, lp(-1, -2, t = 10))
        v.addView(note("Para engadir un widget: mantén premida a pantalla principal › Widgets › Horario. Ao colocalo escolles que horario mostra."), lp(-1, -2, t = 8))
        applyFont(v)
    }
}
