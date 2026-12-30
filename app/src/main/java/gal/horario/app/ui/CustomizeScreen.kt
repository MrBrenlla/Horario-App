package gal.horario.app

import android.view.Gravity
import android.app.AlertDialog
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.*

/** Axustes › Personalizar: letras, cores, formas do reloxo... con vista previa. */
class CustomizeScreen(app: MainActivity) : Screen(app) {
    /** Widget da vista previa: 0 reloxo, 1 semana, 2 seguinte. */
    private var previewKind = 0
    var cScroll = 0
    private lateinit var previewImg: ImageView
    private var cScrollView: ScrollView? = null

    override fun onSliderMoved() = updatePreview()

    private lateinit var refreshIcon: ImageView

    /** Cambios que afectan tamén á app: actualizar os widgets e volver crear a pantalla. */
    private fun restyle() { Fonts.reload(act); Refresh.all(act); MainActivity.reopen = Nav.CUSTOMIZE; act.recreate() }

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

    /** Vista previa co mesmo código que debuxa os widgets, nunha hora simulada dentro dunha clase. */
    private fun updatePreview() {
        if (!::previewImg.isInitialized) return
        val d = act.resources.displayMetrics.density
        val pid = Profiles.defaultId(act)
        var its = Profiles.items(act, pid)
        if (its.isEmpty()) its = SampleSchedule.items(act, Terms.of(act, pid))
        Look.configure(act, pid)
        Look.px = d
        val ndp = Profiles.days(act, pid)
        val dayP = its.filter { it.day in ndp }.groupBy { it.day }.maxByOrNull { it.value.size }?.key ?: 0
        val ofDay = its.filter { it.day == dayP }.sortedBy { it.start }
        val mid = ofDay.getOrNull(ofDay.size / 2)
        val nowP = if (mid != null) mid.start + (mid.end - mid.start) / 3 else 600
        // tamaño en dp de cada widget, sen pasar do ancho da pantalla
        val maxW = act.resources.displayMetrics.widthPixels / d - 56
        val (wDp, hDp) = when (previewKind) { 0 -> 200f to 200f; 1 -> 330f to 214f; else -> 220f to 110f }
        val w = (minOf(wDp, maxW) * d).toInt()
        val h = (hDp * d).toInt()
        val bmp = when (previewKind) {
            0 -> ClockRenderer.draw(w, h, its, dayP, nowP, true, dayP)
            1 -> ScheduleRenderer.draw(w, h, its, dayP, nowP)
            else -> NextCardRenderer.draw(w, h, its, dayP, nowP)
        }
        previewImg.layoutParams = FrameLayout.LayoutParams(w, h)
        previewImg.setImageBitmap(bmp)
        refreshIcon.visibility = if (previewKind == 0 && Settings.showRefresh.get(act)) View.VISIBLE else View.GONE
        refreshIcon.setColorFilter(Look.iconTint())
    }

    /** A imaxe do widget coa frecha de recargar por riba, igual ca en `widget_image.xml`. */
    private fun preview(): View {
        previewImg = ImageView(act)
        refreshIcon = ImageView(act).apply { setImageResource(R.drawable.ic_refresh); setPadding(dp(6), dp(6), dp(6), dp(6)) }
        val widget = FrameLayout(act)
        widget.addView(previewImg)
        widget.addView(refreshIcon, FrameLayout.LayoutParams(dp(30), dp(30), Gravity.TOP or Gravity.END).apply { setMargins(dp(6), dp(6), dp(6), dp(6)) })
        return FrameLayout(act).apply {
            background = round(CARD2, 20)
            addView(widget, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        }
    }

    private fun addBaseStyles(col: LinearLayout) {
        val ids = listOf(Style.SYSTEM, Style.NOTHING, Style.LUCENT, Style.COLORS, Style.CONTRAST)
        val names = listOf(R.string.system, R.string.style_minimal, R.string.style_lucent, R.string.style_colors, R.string.style_contrast).map { act.getString(it) }
        val look = Settings.look(act)
        col.addView(sectionHead(act.getString(R.string.style_section)), lp(-1, -2, b = 8))
        // dúas filas: cinco opcións nunha soa non caben
        listOf(0 to 3, 3 to 5).forEach { (from, to) ->
            col.addView(seg(names.subList(from, to), ids.subList(from, to).indexOf(look)) { i -> Settings.style.set(act, ids[from + i]); restyle() }, lp(-1, -2, b = 6))
        }
        col.addView(note(act.getString(R.string.style_note)), lp(-1, -2, b = 8))
        col.addView(pill(act.getString(R.string.reset_style, names[ids.indexOf(look)])) { Settings.resetCustom(act); restyle() }, lp(-2, -2, b = 24))
    }

    private fun addColors(col: LinearLayout) {
        col.addView(sectionHead(act.getString(R.string.colors_section)), lp(-1, -2, b = 8))
        val accent = Settings.accent.get(act)
        col.addView(colorRow(act.getString(R.string.accent_color), accent.takeIf { it != 0 }) {
            pickColor(Look.RED) { c -> Settings.accent.set(act, c); restyle() }
        }, lp(-1, -2, b = 8))
        val bg = Settings.bgColor.get(act)
        col.addView(colorRow(act.getString(R.string.bg_color), bg.takeIf { it != 0 }) {
            pickColor(Look.NBG) { c -> Settings.bgColor.set(act, c); restyle() }
        }, lp(-1, -2, b = 8))
        val row = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(pill(act.getString(R.string.accent_auto)) { Settings.accent.reset(act); restyle() }, lp(-2, -2, r = 6))
        row.addView(pill(act.getString(R.string.bg_auto)) { Settings.bgColor.reset(act); restyle() })
        col.addView(HorizontalScrollView(act).apply { addView(row); isHorizontalScrollBarEnabled = false }, lp(-1, -2, b = 10))
        val label = note(act.getString(R.string.opacity, Settings.bgAlpha.get(act)))
        col.addView(label)
        col.addView(slider(20, 100, Settings.bgAlpha.get(act), { p -> Settings.bgAlpha.set(act, p); label.text = act.getString(R.string.opacity, p) }, { Refresh.all(act) }), lp(-1, -2, b = 24))
    }

    override fun render() {
        cScrollView?.let { cScroll = it.scrollY }
        val v = view
        v.removeAllViews()
        v.addView(back(act.getString(R.string.customize), Nav.SETTINGS), lp(-1, -2, b = 8))
        v.addView(seg(listOf(R.string.clock, R.string.schedule, R.string.preview_next).map { act.getString(it) }, previewKind) { i -> previewKind = i; render() }, lp(-1, -2, b = 8))
        v.addView(preview(), LinearLayout.LayoutParams(-1, dp(230)).apply { bottomMargin = dp(4) })
        v.addView(note(if (Profiles.items(act, Profiles.defaultId(act)).isEmpty()) act.getString(R.string.preview_sample) else act.getString(R.string.preview_own)), lp(-1, -2, b = 8))

        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        addBaseStyles(col)
        // letras
        col.addView(sectionHead(act.getString(R.string.fonts_section)), lp(-1, -2, b = 8))
        col.addView(fontRow(act.getString(R.string.font_main), Settings.font(act, Settings.fontMain, "fontMain")) { k -> Settings.fontMain.set(act, k); restyle() }, lp(-1, -2, b = 8))
        col.addView(fontRow(act.getString(R.string.font_numbers), Settings.font(act, Settings.fontNum, "fontNum")) { k -> Settings.fontNum.set(act, k); restyle() }, lp(-1, -2, b = 8))
        col.addView(pill(act.getString(R.string.font_import)) { app.files.startFontImport() }, lp(-2, -2, b = 24))
        addColors(col)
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
        col.addView(seg(listOf(act.getString(R.string.marks_dots), act.getString(R.string.marks_dashes), act.getString(R.string.marks_arcs)), Settings.marks(act)) { i -> Settings.clockMarks.set(act, i); Refresh.all(act); render() }, lp(-1, -2, b = 6))
        col.addView(View(act), lp(-1, dp(1), b = 18))
        // contido
        col.addView(sectionHead(act.getString(R.string.shown_section)), lp(-1, -2, b = 6))
        col.addView(toggle(act.getString(R.string.show_next), Settings.showNext.get(act)) { Settings.showNext.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle(act.getString(term(R.string.show_rooms)), Settings.showRoom.get(act)) { Settings.showRoom.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle(act.getString(term(R.string.show_groups)), Settings.showDetail.get(act)) { Settings.showDetail.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle(act.getString(R.string.show_refresh), Settings.showRefresh.get(act)) { Settings.showRefresh.set(act, it); Refresh.all(act); updatePreview() }, lp(-1, -2, b = 18))
        // texto
        val tLabel = note(act.getString(R.string.cell_text, Settings.cellScale.get(act)))
        col.addView(sectionHead(act.getString(R.string.text_section)), lp(-1, -2, b = 8))
        col.addView(tLabel)
        col.addView(slider(60, 150, Settings.cellScale.get(act), { p -> Settings.cellScale.set(act, p); tLabel.text = act.getString(R.string.cell_text, p) }, { Refresh.all(act) }), lp(-1, -2, b = 24))
        val sv = ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }
        cScrollView = sv
        v.addView(sv, lp(-1, 0, wt = 1f))
        sv.post { sv.scrollTo(0, cScroll) }
        updatePreview()
        applyFont(v)
    }
}
