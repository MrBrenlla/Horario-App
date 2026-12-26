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

/** Diálogo de selección de cor libre: tono, saturación, brillo e código hexadecimal. */
class ColorPicker(act: Activity) : UiBase(act) {
    /** Selector de cor libre: tono, saturación, brillo e código hexadecimal. */
    fun show(initial: Int, onPick: (Int) -> Unit) {
        val hsv = FloatArray(3); Color.colorToHSV(initial, hsv)
        val box = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val prev = View(act)
        val warn = note("")
        val hex = EditText(act).apply { setSingleLine(); setTextColor(INK); setHintTextColor(MUT); hint = "#RRGGBB" }
        fun bar(mx: Int) = SeekBar(act).apply { max = mx; progressDrawable = android.graphics.drawable.ColorDrawable(0) }
        val hue = bar(360); val sat = bar(100); val vl = bar(100)
        var busy = false
        fun cur() = Color.HSVToColor(hsv)
        fun grad(a: Int, b: Int) = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(a, b)).apply { cornerRadius = dp(8).toFloat() }
        hue.background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(
            Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED)).apply { cornerRadius = dp(8).toFloat() }
        fun sync(fromHex: Boolean) {
            busy = true
            prev.background = round(cur(), 14)
            sat.background = grad(Color.HSVToColor(floatArrayOf(hsv[0], 0f, hsv[2])), Color.HSVToColor(floatArrayOf(hsv[0], 1f, hsv[2])))
            vl.background = grad(Color.BLACK, Color.HSVToColor(floatArrayOf(hsv[0], hsv[1], 1f)))
            hue.progress = hsv[0].toInt(); sat.progress = (hsv[1] * 100).toInt(); vl.progress = (hsv[2] * 100).toInt()
            if (!fromHex) hex.setText(String.format("#%06X", cur() and 0xFFFFFF))
            val wbg = Color.parseColor(if (night) "#1D1D1F" else "#EDEDEE")
            warn.text = if (Colors.contrastWith(cur(), wbg) < 2.0) act.getString(R.string.low_contrast) else ""
            busy = false
        }
        fun listen(b: SeekBar, set: (Float) -> Unit) = b.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { if (!busy && fromUser) { set(p.toFloat()); sync(false) } }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        listen(hue) { hsv[0] = it }; listen(sat) { hsv[1] = it / 100f }; listen(vl) { hsv[2] = it / 100f }
        hex.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(e: Editable?) {
                if (busy) return
                val t = e?.toString()?.trim() ?: ""
                if (t.length == 7 && t.startsWith("#")) try { Color.colorToHSV(Color.parseColor(t), hsv); sync(true) } catch (x: Exception) {}
            }
            override fun beforeTextChanged(a: CharSequence?, st: Int, cn: Int, af: Int) {}
            override fun onTextChanged(a: CharSequence?, st: Int, bf: Int, cn: Int) {}
        })
        box.addView(prev, lp(-1, dp(56), b = 12))
        box.addView(note(act.getString(R.string.hue)), lp(-1, -2)); box.addView(hue, lp(-1, dp(30), b = 8))
        box.addView(note(act.getString(R.string.saturation)), lp(-1, -2)); box.addView(sat, lp(-1, dp(30), b = 8))
        box.addView(note(act.getString(R.string.brightness)), lp(-1, -2)); box.addView(vl, lp(-1, dp(30), b = 8))
        box.addView(hex)
        box.addView(warn, lp(-1, -2, t = 6))
        sync(false)
        applyFont(box)
        AlertDialog.Builder(act, dlg).setTitle(act.getString(R.string.pick_color)).setView(box)
            .setPositiveButton(act.getString(R.string.ok)) { _, _ -> onPick(cur()) }
            .setNegativeButton(act.getString(R.string.cancel), null).show()
    }
}
