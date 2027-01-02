package gal.horario.app

import android.graphics.Color
import android.view.Gravity
import android.widget.*

/** Escolla «clase» ou «outra»; a segunda vai raiada, como no horario. */
class TypeSelector(app: MainActivity, initial: Boolean) : AppUi(app) {
    var other = initial
        set(value) { field = value; paint() }

    private val lesson = button(act.getString(term(R.string.type_class))) { other = false }
    private val rest = button(act.getString(term(R.string.type_other))) { other = true }
    val view = LinearLayout(act).apply {
        orientation = LinearLayout.HORIZONTAL
        addView(lesson, lp(0, -2, wt = 1f)); addView(rest, lp(0, -2, l = 6, wt = 1f))
    }

    init { paint() }

    private fun button(title: String, tap: () -> Unit) = TextView(act).apply {
        text = title; gravity = Gravity.CENTER; textSize = 14f; typeface = Fonts.bold
        setPadding(0, dp(11), 0, dp(11)); setOnClickListener { tap() }
    }

    private fun paint() {
        lesson.setTextColor(if (!other) DARK else INK); lesson.background = round(if (!other) INK else CARD, 12)
        rest.setTextColor(if (other) DARK else INK)
        rest.background = StripeDrawable(if (other) INK else CARD, Color.argb(70, 128, 128, 128),
            dp(12).toFloat(), dp(10).toFloat(), dp(3).toFloat())
    }
}
