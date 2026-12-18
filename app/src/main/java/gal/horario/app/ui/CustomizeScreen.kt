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
        val keys = Fonts.KEYS.filter { it != "custom" || Fonts.customFile(act).exists() }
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
            .setNegativeButton("Cancelar", null).show()
    }

    private fun sampleItems(): List<Item> = listOf(
        Item(0, 510, 560, "Materia A", "Grupo 1", "12"), Item(0, 570, 620, "Materia B", "Grupo 2", ""),
        Item(0, 640, 690, "Materia C", "", "Lab 2"), Item(0, 700, 750, "Garda", "", "", true),
        Item(1, 510, 560, "Materia B", "Grupo 2", ""), Item(1, 570, 620, "Materia A", "Grupo 1", "12"),
        Item(2, 640, 690, "Materia C", "", "Lab 2"), Item(2, 700, 750, "Materia A", "Grupo 1", "12"))

    /** Vista previa co mesmo código que debuxa os widgets, nunha hora simulada dentro dunha clase. */
    private fun updatePreview() {
        if (!::previewImg.isInitialized) return
        val d = act.resources.displayMetrics.density
        val pid = Profiles.defaultId(act)
        var its = Profiles.items(act, pid)
        if (its.isEmpty()) its = sampleItems()
        Look.configure(act, pid)
        Look.px = d
        val ndp = Profiles.days(act, pid)
        val dayP = its.filter { it.day < ndp }.groupBy { it.day }.maxByOrNull { it.value.size }?.key ?: 0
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
        v.addView(back("Personalizar", Nav.SETTINGS), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Reloxo", "Horario"), if (previewClock) 0 else 1) { i -> previewClock = i == 0; render() }, lp(-1, -2, b = 8))
        previewImg = ImageView(act).apply {
            adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER
            background = round(CARD2, 20); setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        v.addView(previewImg, LinearLayout.LayoutParams(-1, dp(230)).apply { bottomMargin = dp(4) })
        v.addView(note(if (Profiles.items(act, Profiles.defaultId(act)).isEmpty()) "Vista previa simulada, con datos de exemplo (o teu horario está baleiro)." else "Vista previa simulada co teu horario."), lp(-1, -2, b = 8))

        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        // letras
        col.addView(sectionHead("Tipos de letra"), lp(-1, -2, b = 8))
        col.addView(fontRow("Letra principal (app e textos)", Settings.fontMain.get(act)) { k -> Settings.fontMain.set(act, k); fontChanged() }, lp(-1, -2, b = 8))
        col.addView(fontRow("Letra dos números grandes", Settings.fontNum.get(act)) { k -> Settings.fontNum.set(act, k); fontChanged() }, lp(-1, -2, b = 8))
        col.addView(pill("Importar letra (.ttf / .otf)") { app.files.startFontImport() }, lp(-2, -2, b = 24))
        // cores
        col.addView(sectionHead("Cores"), lp(-1, -2, b = 8))
        col.addView(colorRow("Cor de acento (vermello Nothing)", Settings.accent.get(act)) {
            pickColor(Settings.accent.get(act)) { c -> Settings.accent.set(act, c); Refresh.all(act); MainActivity.reopen = 4; act.recreate() }
        }, lp(-1, -2, b = 8))
        col.addView(colorRow("Cor de fondo (aspecto Nothing)", if (Settings.bgColor.get(act) == 0) null else Settings.bgColor.get(act)) {
            pickColor(if (Settings.bgColor.get(act) == 0) Color.parseColor("#1D1D1F") else Settings.bgColor.get(act)) { c -> Settings.bgColor.set(act, c); Refresh.all(act); render() }
        }, lp(-1, -2, b = 8))
        val r1 = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        r1.addView(pill("Fondo automático") { Settings.bgColor.set(act, 0); Refresh.all(act); render() }, lp(-2, -2, r = 6))
        r1.addView(pill("Acento Nothing") { Settings.accent.set(act, Color.parseColor("#D71921")); Refresh.all(act); MainActivity.reopen = 4; act.recreate() })
        col.addView(r1, lp(-1, -2, b = 10))
        val aLabel = note("Opacidade do fondo (aspecto Nothing): ${Settings.bgAlpha.get(act)} %")
        col.addView(aLabel)
        col.addView(slider(20, 100, Settings.bgAlpha.get(act), { p -> Settings.bgAlpha.set(act, p); aLabel.text = "Opacidade do fondo (aspecto Nothing): $p %" }, { Refresh.all(act) }), lp(-1, -2, b = 24))
        // forma
        col.addView(sectionHead("Forma dos widgets"), lp(-1, -2, b = 8))
        val rv0 = Settings.radius.get(act)
        val rLabel = note(if (rv0 < 0) "Esquinas: automáticas segundo o aspecto" else "Esquinas: $rv0 %")
        col.addView(rLabel)
        col.addView(slider(0, 50, if (rv0 < 0) 16 else rv0, { p -> Settings.radius.set(act, p); rLabel.text = "Esquinas: $p %" }, { Refresh.all(act) }))
        col.addView(pill("Esquinas automáticas") { Settings.radius.set(act, -1); Refresh.all(act); render() }, lp(-2, -2, t = 6, b = 24))
        // reloxo
        col.addView(sectionHead("Reloxo"), lp(-1, -2, b = 8))
        col.addView(seg(listOf("Anel", "Círculo", "Semi", "Liña"), Settings.clockShape.get(act)) { i -> Settings.clockShape.set(act, i); Refresh.all(act); render() }, lp(-1, -2, b = 6))
        col.addView(note("A liña só funciona co aspecto Nothing; cos outros aspectos úsase o anel."), lp(-1, -2, b = 10))
        col.addView(seg(listOf("Puntos", "Raias", "Arcos"), Settings.clockMarks.get(act)) { i -> Settings.clockMarks.set(act, i); Refresh.all(act); render() }, lp(-1, -2, b = 6))
        col.addView(note("As marcas (puntos, raias ou arcos) aplícanse ao aspecto Nothing."), lp(-1, -2, b = 24))
        // contido
        col.addView(sectionHead("Que se mostra"), lp(-1, -2, b = 6))
        col.addView(toggle("Seguinte sesión no reloxo", Settings.showNext.get(act)) { Settings.showNext.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle("Aulas", Settings.showRoom.get(act)) { Settings.showRoom.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle("Grupos", Settings.showDetail.get(act)) { Settings.showDetail.set(act, it); Refresh.all(act); updatePreview() })
        col.addView(toggle("Frecha de recargar no reloxo", Settings.showRefresh.get(act)) { Settings.showRefresh.set(act, it); Refresh.all(act) }, lp(-1, -2, b = 18))
        // texto
        val tLabel = note("Tamaño máximo do texto nas celas: ${Settings.cellScale.get(act)} %")
        col.addView(sectionHead("Texto"), lp(-1, -2, b = 8))
        col.addView(tLabel)
        col.addView(slider(60, 150, Settings.cellScale.get(act), { p -> Settings.cellScale.set(act, p); tLabel.text = "Tamaño máximo do texto nas celas: $p %" }, { Refresh.all(act) }), lp(-1, -2, b = 24))
        col.addView(pill("Restaurar toda a personalización") {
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
