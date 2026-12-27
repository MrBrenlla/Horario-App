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

/** Paleta e cor libre dunha materia. */
class SubjectColorPicker(app: MainActivity) : AppUi(app) {
    private var picked: Int? = null
    private var pickedCustom: Int? = null
    private val swatches = mutableListOf<TextView>()
    private val customTile = TextView(act)
    val view = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }

    init { build() }

    /** Amosa a cor que xa ten a materia. */
    fun select(subject: String) {
        pickedCustom = Colors.customColor(subject)
        picked = if (pickedCustom != null) null else Colors.shape(subject)
        paintSw()
    }

    /** Garda a escolla; se non se escolleu nada, a cor asígnase soa. */
    fun save(subject: String) {
        val custom = pickedCustom
        if (custom != null) Colors.setCustomColor(act, sid, subject, custom) else picked?.let { Colors.setColor(act, sid, subject, it) }
    }

    private fun paintPal() = swatches.forEachIndexed { i, t ->
        t.background = GradientDrawable().apply {
            cornerRadius = dp(12).toFloat(); setColor(Colors.paletteColor(i))
            if (picked == i) setStroke(dp(3), INK) else setStroke(dp(1), Color.argb(90, 128, 128, 128))
        }
    }

    private fun paintCustom() {
        val pc = pickedCustom
        customTile.text = if (pc == null) act.getString(R.string.other_color) else act.getString(R.string.custom_color)
        customTile.setTextColor(if (pc == null) INK else Colors.textOn(pc))
        customTile.background = GradientDrawable().apply {
            cornerRadius = dp(12).toFloat(); setColor(pc ?: CARD2)
            if (pc != null) setStroke(dp(3), INK) else setStroke(dp(1), Color.argb(90, 128, 128, 128))
        }
    }

    private fun paintSw() { paintPal(); paintCustom() }

    private fun build() {
        for (rowN in 0..1) {
            val lr = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
            for (i in rowN * 6 until rowN * 6 + 6) {
                val t = TextView(act).apply {
                    gravity = Gravity.CENTER; textSize = 16f
                    setTextColor(Colors.textOn(Colors.paletteColor(i))); setOnClickListener { picked = i; pickedCustom = null; paintSw() }
                }
                swatches.add(t); lr.addView(t, lp(0, dp(40), l = if (i % 6 == 0) 0 else 6, wt = 1f))
            }
            view.addView(lr, lp(-1, -2, b = 6))
        }
        customTile.gravity = Gravity.CENTER; customTile.textSize = 14f
        customTile.setOnClickListener {
            pickColor(pickedCustom ?: Colors.paletteColor(picked ?: 0)) { col -> pickedCustom = col; picked = null; paintSw() }
        }
        view.addView(customTile, lp(-1, dp(40), b = 6))
        paintSw()
    }
}
