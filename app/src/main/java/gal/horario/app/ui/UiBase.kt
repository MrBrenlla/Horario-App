package gal.horario.app

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

/**
 * Axudas para construír vistas (todo en código, sen XML) e acceso á paleta. Base de todas as pantallas.
 * Cada Activity chama antes a `Palette.init(ctx)`.
 */
open class UiBase(protected val act: Activity) {
    protected val INK: Int get() = Palette.INK
    protected val MUT: Int get() = Palette.MUT
    protected val CARD: Int get() = Palette.CARD
    protected val CARD2: Int get() = Palette.CARD2
    protected val DARK: Int get() = Palette.DARK
    protected val BG: Int get() = Palette.BG
    protected val ACT: Int get() = Palette.ACT
    protected val RED: Int get() = Palette.RED
    protected val dlg: Int get() = Palette.dlg
    protected val night: Boolean get() = Palette.night

    /** Gancho que chama `slider` mentres se move (para actualizar vistas previas). */
    protected open fun onSliderMoved() {}

    /** Selector de cor libre (ver ColorPicker). */
    protected fun pickColor(initial: Int, onPick: (Int) -> Unit) = ColorPicker(act).show(initial, onPick)

    protected fun applyFont(v: View) {
        if (v is TextView && v.typeface !== Fonts.bold && v.typeface !== Fonts.title) v.typeface = Fonts.regular
        if (v is ViewGroup) for (i in 0 until v.childCount) applyFont(v.getChildAt(i))
    }

    protected fun dp(v: Int) = (v * act.resources.displayMetrics.density).toInt()

    protected fun round(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }

    protected fun lp(w: Int, h: Int, l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0, wt: Float = 0f) =
        LinearLayout.LayoutParams(w, h, wt).apply { setMargins(dp(l), dp(t), dp(r), dp(b)) }

    protected fun toast(t: String) = Toast.makeText(act, t, Toast.LENGTH_SHORT).show()

    protected fun pill(t: String, fn: () -> Unit) = TextView(act).apply {
        text = t; textSize = 13f; setTextColor(INK); background = round(CARD, 20)
        setPadding(dp(14), dp(9), dp(14), dp(9)); setOnClickListener { fn() }
        // zona táctil cómoda
        gravity = Gravity.CENTER; minHeight = dp(44); minWidth = dp(44)
    }

    protected fun sectionHead(t: String) = TextView(act).apply { text = t; textSize = 16f; setTextColor(INK); typeface = Fonts.bold }

    protected fun note(t: String) = TextView(act).apply { text = t; textSize = 12f; setTextColor(MUT) }

    protected fun bigButton(t: String, fn: () -> Unit) = TextView(act).apply {
        text = t; textSize = 17f; setTextColor(Colors.textOn(RED)); typeface = Fonts.bold
        gravity = Gravity.CENTER; background = round(RED, 28)
        setPadding(0, dp(15), 0, dp(15)); setOnClickListener { fn() }
    }

    protected fun screenView() = LinearLayout(act).apply {
        orientation = LinearLayout.VERTICAL; setBackgroundColor(BG)
        setPadding(dp(18), dp(14), dp(18), dp(10)); visibility = View.GONE
        padForSystemBars()
    }

    protected fun seg(opts: List<String>, sel: Int, pick: (Int) -> Unit): LinearLayout {
        val r = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        opts.forEachIndexed { i, t ->
            val on = i == sel
            r.addView(TextView(act).apply {
                text = t; gravity = Gravity.CENTER; textSize = 14f; typeface = Fonts.bold
                setTextColor(if (on) DARK else INK); background = round(if (on) INK else CARD, 20)
                setPadding(dp(6), dp(12), dp(6), dp(12)); setOnClickListener { pick(i) }
            }, lp(0, -2, l = if (i == 0) 0 else 6, wt = 1f))
        }
        return r
    }

    protected fun ask(title: String, initial: String, ok: (String) -> Unit) {
        val et = EditText(act).apply { setTextColor(INK); setHintTextColor(MUT); setText(initial); setSingleLine(); setSelection(initial.length) }
        val box = FrameLayout(act).apply { setPadding(dp(20), dp(8), dp(20), 0); addView(et) }
        applyFont(box)
        AlertDialog.Builder(act, dlg).setTitle(title).setView(box)
            .setPositiveButton(act.getString(R.string.ok)) { _, _ -> val t = et.text.toString().trim(); if (t.isNotEmpty()) ok(t) }
            .setNegativeButton(act.getString(R.string.cancel), null).show()
    }

    protected fun colorRow(label: String, col: Int?, pick: () -> Unit): View {
        val r = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = round(CARD, 20); setPadding(dp(16), dp(12), dp(16), dp(12)); setOnClickListener { pick() }
        }
        r.addView(TextView(act).apply { text = label; textSize = 14f; setTextColor(INK) }, lp(0, -2, wt = 1f))
        if (col == null) r.addView(TextView(act).apply { text = act.getString(R.string.automatic); textSize = 13f; setTextColor(MUT) })
        else r.addView(View(act).apply {
            background = GradientDrawable().apply { cornerRadius = dp(10).toFloat(); setColor(col); setStroke(dp(1), Color.argb(90, 128, 128, 128)) }
        }, LinearLayout.LayoutParams(dp(44), dp(28)))
        return r
    }

    protected fun slider(min: Int, max: Int, value: Int, onChange: (Int) -> Unit, onDone: () -> Unit) = SeekBar(act).apply {
        this.max = max - min; progress = value - min
        thumbTintList = android.content.res.ColorStateList.valueOf(RED); progressTintList = thumbTintList
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) { onChange(p + min); onSliderMoved() } }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) { onDone() }
        })
    }

    protected fun toggle(label: String, on: Boolean, fn: (Boolean) -> Unit) = Switch(act).apply {
        text = label; isChecked = on; setTextColor(INK); textSize = 14f
        val tint = android.content.res.ColorStateList(arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()), intArrayOf(RED, MUT))
        thumbTintList = tint; trackTintList = tint
        setPadding(0, dp(6), 0, dp(6)); setOnCheckedChangeListener { _, v -> fn(v) }
    }

    protected fun label(t: String) = TextView(act).apply { text = t; textSize = 15f; setTextColor(INK); typeface = Fonts.bold }

    protected fun card(tap: () -> Unit) = LinearLayout(act).apply {
        orientation = LinearLayout.VERTICAL; background = round(CARD, 24)
        setPadding(dp(16), dp(16), dp(16), dp(16)); setOnClickListener { tap() }
    }

    /** Diálogo propio con estética Nothing: fondo plano, título en puntos e tarxetas redondeadas. */
    protected fun sheet(title: String, cancelable: Boolean = true, onCancel: () -> Unit = {}, fill: (LinearLayout, () -> Unit) -> Unit) {
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(20), dp(18), dp(10)) }
        val head = TextView(act).apply { text = title; textSize = 28f; setTextColor(INK) }
        col.addView(head, lp(-1, -2, b = 14))
        val d = AlertDialog.Builder(act, dlg).setView(ScrollView(act).apply { addView(col) }).create()
        fill(col) { d.dismiss() }
        applyFont(col)
        head.typeface = Fonts.dot
        d.setCancelable(cancelable)
        d.setOnCancelListener { onCancel() }
        d.window?.setBackgroundDrawable(round(BG, 28))
        d.show()
    }

    /** Confirmación con estética Nothing antes de quitar algo. `back` chámase ao cancelar. */
    protected fun confirm(question: Int, detail: String, action: Int, back: () -> Unit, ok: () -> Unit) {
        sheet(act.getString(question)) { col, close ->
            col.addView(note(detail).apply { textSize = 15f }, lp(-1, -2, b = 14))
            val yes = card { close(); ok() }
            yes.addView(label(act.getString(action)).apply { setTextColor(RED) })
            col.addView(yes, lp(-1, -2, b = 8))
            val no = card { close(); back() }
            no.addView(label(act.getString(R.string.cancel)))
            col.addView(no, lp(-1, -2, b = 8))
        }
    }

    /** Tarxeta tocable cunha soa liña, para as listas dos diálogos. */
    protected fun LinearLayout.option(text: String, detail: String? = null, tap: () -> Unit) {
        val c = card(tap)
        c.addView(label(text))
        if (detail != null) c.addView(note(detail))
        addView(c, lp(-1, -2, b = 8))
    }
}
