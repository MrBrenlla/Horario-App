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

/** Axustes › Personalizar: letras, cores, formas do reloxo... con vista previa. */
class CustomizeScreen(app: MainActivity) : Screen(app) {
    private var previewClock = true
    var cScroll = 0
    private lateinit var previewImg: ImageView
    private var cScrollView: ScrollView? = null

    override fun onSliderMoved() = updatePreview()

    private fun fontChanged() { Fonts.reload(act); Refresh.all(act); MainActivity.reopen = 4; act.recreate() }

    private fun fontRow(label: String, cur: String, pick: (String) -> Unit): View {
        val r = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL; background = round(CARD, 20)
            setPadding(dp(16), dp(12), dp(16), dp(12)); setOnClickListener { chooseFont(label, cur, pick) }
        }
        r.addView(TextView(act).apply { text = label; textSize = 12f; setTextColor(MUT) })
        r.addView(TextView(act).apply { text = Fonts.label(act, cur); textSize = 18f; setTextColor(INK); typeface = Fonts.preview(act, cur) })
        return r
    }

    private fun chooseFont(title: String, cur: String, pick: (String) -> Unit) {
        val keys = Fonts.keys().filter { it != "custom" || Fonts.customFile(act).exists() }
        val names = keys.map { Fonts.label(act, it) }
        val adapter = object : ArrayAdapter<String>(act, android.R.layout.simple_list_item_single_choice, names) {
            override fun getView(p: Int, cv: View?, parent: ViewGroup): View {
                val v = super.getView(p, cv, parent)
                if (v is TextView) { v.typeface = Fonts.preview(act, keys[p]); v.textSize = 18f }
                return v
            }
        }
        AlertDialog.Builder(act, dlg).setTitle(title)
            .setSingleChoiceItems(adapter, keys.indexOf(cur)) { d, w -> pick(keys[w]); d.dismiss() }
            .setNegativeButton(act.getString(R.string.cancel), null).show()
    }

    private fun sampleItems(words: Terms): List<Item> = listOf(
        Item(0, 510, 560, act.getString(words.id(R.string.sample_subject_a)), act.getString(words.id(R.string.sample_group_1)), "12"), Item(0, 570, 620, act.getString(words.id(R.string.sample_subject_b)), act.getString(words.id(R.string.sample_group_2)), ""),
        Item(0, 640, 690, act.getString(words.id(R.string.sample_subject_c)), "", "Lab 2"), Item(0, 700, 750, act.getString(R.string.sample_duty), "", "", true),
        Item(1, 510, 560, act.getString(words.id(R.string.sample_subject_b)), act.getString(words.id(R.string.sample_group_2)), ""), Item(1, 570, 620, act.getString(words.id(R.string.sample_subject_a)), act.getString(words.id(R.string.sample_group_1)), "12"),
        Item(2, 640, 690, act.getString(words.id(R.string.sample_subject_c)), "", "Lab 2"), Item(2, 700, 750, act.getString(words.id(R.string.sample_subject_a)), act.getString(words.id(R.string.sample_group_1)), "12"))

    /** Vista previa co mesmo código que debuxa os widgets, nunha hora simulada dentro dunha clase. */
    private fun updatePreview() {
        if (!::previewImg.isInitialized) return
        val d = act.resources.displayMetrics.density
        val pid = Profiles.defaultId(act)
        var its = Profiles.items(act, pid)
        if (its.isEmpty()) its = sampleItems(Terms.of(act, pid))
        Look.configure(act, pid)
        Look.px = d
        val ndp = Profiles.days(act, pid)
        val dayP = its.filter { it.day in ndp }.groupBy { it.day }.maxByOrNull { it.value.size }?.key ?: 0
        val ofDay = its.filter { it.day == dayP }.sortedBy { it.start }
        val mid = ofDay.getOrNull(ofDay.size / 2)
        val nowP = if (mid != null) mid.start + (mid.end - mid.start) / 3 else 600
        val bmp = if (previewClock) ClockRenderer.draw((180 * d).toInt(), (180 * d).toInt(), its, dayP, nowP, true, dayP)
                  else ScheduleRenderer.draw((330 * d).toInt(), (230 * d).toInt(), its, dayP, nowP)
        previewImg.setImageBitmap(bmp)
    }

    override fun render() {
        cScrollView?.let { cScroll = it.scrollY }
        val v = view
        v.removeAllViews()
        v.addView(back(act.getString(R.string.customize), Nav.SETTINGS), lp(-1, -2, b = 8))
        v.addView(seg(listOf(act.getString(R.string.clock), act.getString(R.string.schedule)), if (previewClock) 0 else 1) { i -> previewClock = i == 0; render() }, lp(-1, -2, b = 8))
        previewImg = ImageView(act).apply {
            adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER
            background = round(CARD2, 20); setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        v.addView(previewImg, LinearLayout.LayoutParams(-1, dp(230)).apply { bottomMargin = dp(4) })
        v.addView(note(if (Profiles.items(act, Profiles.defaultId(act)).isEmpty()) act.getString(R.string.preview_sample) else act.getString(R.string.preview_own)), lp(-1, -2, b = 8))

        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        // letras
        col.addView(sectionHead(act.getString(R.string.fonts_section)), lp(-1, -2, b = 8))
        col.addView(fontRow(act.getString(R.string.font_main), Settings.font(act, Settings.fontMain, "fontMain")) { k -> Settings.fontMain.set(act, k); fontChanged() }, lp(-1, -2, b = 8))
        col.addView(fontRow(act.getString(R.string.font_numbers), Settings.font(act, Settings.fontNum, "fontNum")) { k -> Settings.fontNum.set(act, k); fontChanged() }, lp(-1, -2, b = 8))
        col.addView(pill(act.getString(R.string.font_import)) { app.files.startFontImport() }, lp(-2, -2, b = 24))
        // cores
        col.addView(sectionHead(act.getString(R.string.colors_section)), lp(-1, -2, b = 8))
        col.addView(colorRow(act.getString(R.string.accent_color), Settings.accent.get(act)) {
            pickColor(Settings.accent.get(act)) { c -> Settings.accent.set(act, c); Refresh.all(act); MainActivity.reopen = 4; act.recreate() }
        }, lp(-1, -2, b = 8))
        col.addView(colorRow(act.getString(R.string.bg_color), if (Settings.bgColor.get(act) == 0) null else Settings.bgColor.get(act)) {
            pickColor(if (Settings.bgColor.get(act) == 0) Color.parseColor("#1D1D1F") else Settings.bgColor.get(act)) { c -> Settings.bgColor.set(act, c); Refresh.all(act); render() }
        }, lp(-1, -2, b = 8))
        val r1 = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r1.addView(pill(act.getString(R.string.bg_auto)) { Settings.bgColor.set(act, 0); Refresh.all(act); render() }, lp(-2, -2, r = 6))
        r1.addView(pill(act.getString(R.string.accent_nothing)) { Settings.accent.set(act, Color.parseColor("#D71921")); Refresh.all(act); MainActivity.reopen = 4; act.recreate() })
        col.addView(r1, lp(-1, -2, b = 10))
        val aLabel = note(act.getString(R.string.opacity, Settings.bgAlpha.get(act)))
        col.addView(aLabel)
        col.addView(slider(20, 100, Settings.bgAlpha.get(act), { p -> Settings.bgAlpha.set(act, p); aLabel.text = act.getString(R.string.opacity, p) }, { Refresh.all(act) }), lp(-1, -2, b = 24))
        // forma
        col.addView(sectionHead(act.getString(R.string.shape_section)), lp(-1, -2, b = 8))
        val rv0 = Settings.radius.get(act)
        val rLabel = note(if (rv0 < 0) act.getString(R.string.corners_auto_label) else act.getString(R.string.corners, rv0))
        col.addView(rLabel)
        col.addView(slider(0, 50, if (rv0 < 0) 16 else rv0, { p -> Settings.radius.set(act, p); rLabel.text = act.getString(R.string.corners, p) }, { Refresh.all(act) }))
        col.addView(pill(act.getString(R.string.corners_auto)) { Settings.radius.set(act, -1); Refresh.all(act); render() }, lp(-2, -2, t = 6, b = 24))
        // reloxo
        col.addView(sectionHead(act.getString(R.string.clock)), lp(-1, -2, b = 8))
        col.addView(seg(listOf(act.getString(R.string.shape_ring), act.getString(R.string.shape_circle), act.getString(R.string.shape_semi), act.getString(R.string.shape_line)), Settings.clockShape.get(act)) { i -> Settings.clockShape.set(act, i); Refresh.all(act); render() }, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.line_note)), lp(-1, -2, b = 10))
        col.addView(seg(listOf(act.getString(R.string.marks_dots), act.getString(R.string.marks_dashes), act.getString(R.string.marks_arcs)), Settings.clockMarks.get(act)) { i -> Settings.clockMarks.set(act, i); Refresh.all(act); render() }, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.marks_note)), lp(-1, -2, b = 24))
        // contido
        col.addView(sectionHead(act.getString(R.string.shown_section)), lp(-1, -2, b = 6))
        col.addView(toggle(act.getString(R.string.show_next), Settings.showNext.get(act)) { Settings.showNext.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle(act.getString(term(R.string.show_rooms)), Settings.showRoom.get(act)) { Settings.showRoom.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle(act.getString(term(R.string.show_groups)), Settings.showDetail.get(act)) { Settings.showDetail.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle(act.getString(R.string.show_refresh), Settings.showRefresh.get(act)) { Settings.showRefresh.set(act, it); Refresh.all(act) }, lp(-1, -2, b = 18))
        // texto
        val tLabel = note(act.getString(R.string.cell_text, Settings.cellScale.get(act)))
        col.addView(sectionHead(act.getString(R.string.text_section)), lp(-1, -2, b = 8))
        col.addView(tLabel)
        col.addView(slider(60, 150, Settings.cellScale.get(act), { p -> Settings.cellScale.set(act, p); tLabel.text = act.getString(R.string.cell_text, p) }, { Refresh.all(act) }), lp(-1, -2, b = 24))
        col.addView(pill(act.getString(R.string.reset_custom)) {
            Settings.resetCustom(act); Fonts.reload(act); Refresh.all(act); MainActivity.reopen = 4; act.recreate()
        }.apply { setTextColor(RED) }, lp(-2, -2, b = 12))
        val sv = ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }
        cScrollView = sv
        v.addView(sv, lp(-1, 0, wt = 1f))
        sv.post { sv.scrollTo(0, cScroll) }
        updatePreview()
        applyFont(v)
    }
}
