package gal.horario.app

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.util.Calendar

class MainActivity : Activity() {
    private var INK = 0
    private var MUT = 0
    private var CARD = 0
    private var CARD2 = 0
    private var DARK = 0
    private var BG = 0
    private var ACT = 0
    private var night = true
    private val nd: Int get() = Data.days(this)
    private lateinit var frame: FrameLayout
    private lateinit var settingsView: LinearLayout
    companion object { private var reopenSettings = false }

    private fun showSettings() { renderSettings(); settingsView.visibility = View.VISIBLE }
    private fun hideSettings() { settingsView.visibility = View.GONE }
    override fun onBackPressed() {
        if (::settingsView.isInitialized && settingsView.visibility == View.VISIBLE) hideSettings() else super.onBackPressed()
    }

    private fun seg(opts: List<String>, sel: Int, pick: (Int) -> Unit): LinearLayout {
        val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        opts.forEachIndexed { i, t ->
            val on = i == sel
            r.addView(TextView(this).apply {
                text = t; gravity = Gravity.CENTER; textSize = 14f; typeface = Fonts.bold
                setTextColor(if (on) DARK else INK); background = round(if (on) INK else CARD, 20)
                setPadding(dp(6), dp(12), dp(6), dp(12)); setOnClickListener { pick(i) }
            }, lp(0, -2, l = if (i == 0) 0 else 6, wt = 1f))
        }
        return r
    }

    private fun renderSettings() {
        val v = settingsView
        v.removeAllViews()
        fun head(t: String) = TextView(this).apply { text = t; textSize = 16f; setTextColor(INK); typeface = Fonts.bold }
        fun note(t: String) = TextView(this).apply { text = t; textSize = 12f; setTextColor(MUT) }
        v.addView(TextView(this).apply {
            text = "‹  Axustes"; textSize = 28f; setTextColor(INK); typeface = Fonts.bold; setOnClickListener { hideSettings() }
        }, lp(-1, -2, b = 18))
        v.addView(head("Tema da app e do widget"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Sistema", "Claro", "Escuro"), Data.theme(this)) { i ->
            Data.setTheme(this, i); reopenSettings = true; Refresh.all(this); recreate()
        }, lp(-1, -2, b = 6))
        v.addView(note("«Sistema» segue o modo claro ou escuro do teléfono."), lp(-1, -2, b = 24))
        v.addView(head("Días do horario «${Data.activeName(this)}»"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("5 días (L–V)", "7 días (L–D)"), if (nd == 7) 1 else 0) { i ->
            Data.setDays(this, if (i == 1) 7 else 5); Refresh.all(this); renderSettings(); render()
        }, lp(-1, -2, b = 6))
        v.addView(note("Se pasas a 5 días, as clases de sábado e domingo non se borran: só se ocultan."), lp(-1, -2, b = 24))
        v.addView(head("Aspecto do widget"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Lucent (translúcido)", "Sólido"), Data.style(this)) { i ->
            Data.setStyle(this, i); Refresh.all(this); renderSettings()
        }, lp(-1, -2, b = 6))
        v.addView(note("Lucent deixa ver o fondo e segue o estilo de Nothing OS 5.0. Sólido usa cores opacas."), lp(-1, -2, b = 24))
        v.addView(head("Icono da app"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Fixo", "Segundo o tema"), if (Data.iconAuto(this)) 1 else 0) { i ->
            Data.setIconAuto(this, i == 1); Icon.sync(this); renderSettings()
        }, lp(-1, -2, b = 6))
        v.addView(note("O icono pasa á versión clara ou escura segundo o tema. Nalgúns lanzadores, ao cambialo pode desaparecer o atallo da pantalla principal e hai que volver poñelo. Actualízase ao abrir a app ou cando se refresca un widget."))
        applyFont(v)
    }
    private val RED = Color.parseColor("#D71921")
    private val dlg: Int get() = if (night) AlertDialog.THEME_DEVICE_DEFAULT_DARK else AlertDialog.THEME_DEVICE_DEFAULT_LIGHT

    private fun applyFont(v: View) {
        if (v is TextView && v.typeface !== Fonts.bold) v.typeface = Fonts.regular
        if (v is ViewGroup) for (i in 0 until v.childCount) applyFont(v.getChildAt(i))
    }
    private val REQ_IMPORT = 1
    private val REQ_EXPORT = 2
    private var items: MutableList<Item> = mutableListOf()
    private lateinit var tabs: LinearLayout
    private lateinit var profilePill: TextView
    private lateinit var list: LinearLayout
    private var day = 0

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun round(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }
    private fun lp(w: Int, h: Int, l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0, wt: Float = 0f) =
        LinearLayout.LayoutParams(w, h, wt).apply { setMargins(dp(l), dp(t), dp(r), dp(b)) }
    private fun toast(t: String) = Toast.makeText(this, t, Toast.LENGTH_SHORT).show()

    override fun onCreate(s: Bundle?) {
        night = Data.isNight(this)
        setTheme(if (night) android.R.style.Theme_DeviceDefault_NoActionBar else android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        super.onCreate(s)
        Fonts.init(this)
        if (night) {
            INK = Color.parseColor("#F5F5F3"); MUT = Color.parseColor("#9C9CA4"); CARD = Color.parseColor("#1E1E22")
            CARD2 = Color.parseColor("#2B2B31"); DARK = Color.parseColor("#0F0F11"); BG = Color.parseColor("#141416"); ACT = Color.parseColor("#3A3A42")
        } else {
            INK = Color.parseColor("#131316"); MUT = Color.parseColor("#66666E"); CARD = Color.parseColor("#FFFFFF")
            CARD2 = Color.parseColor("#E6E6E3"); DARK = Color.parseColor("#F5F5F3"); BG = Color.parseColor("#ECECEA"); ACT = Color.parseColor("#D3D3CF")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
        window.statusBarColor = BG
        window.navigationBarColor = BG
        items = Data.items(this).toMutableList()
        Icon.sync(this)
        val dow = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
        day = if (dow < nd) dow else 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(BG)
            setPadding(dp(18), dp(14), dp(18), dp(10))
        }
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(TextView(this).apply {
            text = android.text.SpannableString("O meu horario ●").apply { setSpan(android.text.style.ForegroundColorSpan(RED), length - 1, length, 0) }
            textSize = 30f; setTextColor(INK); typeface = Fonts.bold
        }, lp(0, -2, wt = 1f))
        head.addView(pill("Axustes") { showSettings() })
        root.addView(head)
        root.addView(TextView(this).apply {
            text = "Elixe un día e toca unha clase para editala."; textSize = 14f; setTextColor(MUT)
        }, lp(-1, -2, b = 14))
        profilePill = TextView(this).apply {
            textSize = 14f; setTextColor(INK); typeface = Fonts.bold; background = round(CARD, 20)
            setPadding(dp(14), dp(9), dp(14), dp(9)); setOnClickListener { showProfiles() }
        }
        root.addView(profilePill, lp(-2, -2, b = 12))
        tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        root.addView(tabs, lp(-1, -2, b = 12))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(list); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        root.addView(TextView(this).apply {
            text = "+  Engadir clase"; textSize = 17f; setTextColor(Color.WHITE); typeface = Fonts.bold
            gravity = Gravity.CENTER; background = round(RED, 28)
            setPadding(0, dp(15), 0, dp(15)); setOnClickListener { edit(null) }
        }, lp(-1, -2, t = 10))
        root.addView(TextView(this).apply {
            text = "Widgets: mantén premida a pantalla principal › Widgets › Horario"
            textSize = 12f; setTextColor(MUT); gravity = Gravity.CENTER
        }, lp(-1, -2, t = 8))
        settingsView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; fitsSystemWindows = true; setBackgroundColor(BG)
            setPadding(dp(18), dp(14), dp(18), dp(10)); visibility = View.GONE
        }
        frame = FrameLayout(this)
        frame.addView(root, FrameLayout.LayoutParams(-1, -1))
        frame.addView(settingsView, FrameLayout.LayoutParams(-1, -1))
        setContentView(frame)
        applyFont(root)
        render()
        if (reopenSettings) { reopenSettings = false; showSettings() }
    }

    private fun pill(t: String, fn: () -> Unit) = TextView(this).apply {
        text = t; textSize = 13f; setTextColor(INK); background = round(CARD, 20)
        setPadding(dp(14), dp(9), dp(14), dp(9)); setOnClickListener { fn() }
    }

    private fun render() {
        if (day >= nd) day = 0
        profilePill.text = "${Data.activeName(this)}  ▾"
        tabs.removeAllViews()
        Data.SHORT.take(nd).forEachIndexed { i, n ->
            val on = i == day
            tabs.addView(TextView(this).apply {
                text = n; gravity = Gravity.CENTER; textSize = 14f; typeface = Fonts.bold
                setTextColor(if (on) DARK else INK)
                background = round(if (on) INK else CARD, 20)
                setPadding(0, dp(11), 0, dp(11))
                setOnClickListener { day = i; render() }
            }, lp(0, -2, l = if (i == 0) 0 else 5, wt = 1f))
        }
        list.removeAllViews()
        val rows = items.withIndex().filter { it.value.day == day }.sortedBy { it.value.start }
        if (rows.isEmpty()) {
            list.addView(TextView(this).apply {
                text = if (items.isEmpty()) "O horario está baleiro.\nEngade clases ou importa un ficheiro .txt."
                       else "Sen clases este día."
                textSize = 15f; setTextColor(MUT); gravity = Gravity.CENTER
            }, lp(-1, -2, t = 50, b = 24))
        }
        rows.forEach { (idx, row) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                background = if (row.other) StripeDrawable(Color.TRANSPARENT, CARD2, dp(24).toFloat(), dp(14).toFloat(), dp(9).toFloat()) else round(CARD, 24)
                setPadding(dp(12), dp(12), dp(16), dp(12))
                setOnClickListener { edit(idx) }
            }
            card.addView(View(this).apply { background = round(Data.color(row.name), 4) },
                LinearLayout.LayoutParams(dp(6), dp(46)).apply { rightMargin = dp(14) })
            val tx = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            tx.addView(TextView(this).apply { text = row.name; textSize = 19f; setTextColor(INK); typeface = Fonts.bold })
            val sub = listOf(row.detail, Data.roomLabel(row.room)).filter { s -> s.isNotEmpty() }.joinToString(" · ")
            if (sub.isNotEmpty()) tx.addView(TextView(this).apply { text = sub; textSize = 13f; setTextColor(MUT) })
            card.addView(tx, lp(0, -2, wt = 1f))
            card.addView(TextView(this).apply {
                text = "${Data.fmt(row.start)}\n${Data.fmt(row.end)}"; textSize = 13f; setTextColor(MUT); gravity = Gravity.END
            })
            list.addView(card, lp(-1, -2, b = 8))
        }
        val util = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        util.addView(pill("Importar txt") { startImport() }, lp(-2, -2, r = 6))
        util.addView(pill("Exportar txt") { startExport() }, lp(-2, -2, r = 6))
        util.addView(pill("Borrar todo") { confirmClear() })
        list.addView(util, lp(-1, -2, t = 10, b = 10))
        applyFont(tabs); applyFont(list)
    }

    private fun ask(title: String, initial: String, ok: (String) -> Unit) {
        val et = EditText(this).apply { setTextColor(INK); setHintTextColor(MUT); setText(initial); setSingleLine(); setSelection(initial.length) }
        val box = FrameLayout(this).apply { setPadding(dp(20), dp(8), dp(20), 0); addView(et) }
        applyFont(box)
        AlertDialog.Builder(this, dlg).setTitle(title).setView(box)
            .setPositiveButton("Aceptar") { _, _ -> val t = et.text.toString().trim(); if (t.isNotEmpty()) ok(t) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun reload() { items = Data.items(this).toMutableList(); Refresh.all(this); render() }

    private fun showProfiles() {
        val ps = Data.profiles(this); val act = Data.activeId(this)
        val labels = ps.map { (id, n) -> if (id == act) "✓  $n" else "     $n" } +
            listOf("+  Novo horario", "Duplicar o activo", "Renomear o activo", "Eliminar o activo")
        AlertDialog.Builder(this, dlg).setTitle("Os teus horarios")
            .setItems(labels.toTypedArray()) { _, w ->
                when {
                    w < ps.size -> { Data.setActive(this, ps[w].first); reload() }
                    w == ps.size -> ask("Nome do novo horario", "") { n -> Data.setActive(this, Data.addProfile(this, n, null)); reload() }
                    w == ps.size + 1 -> { val n = Data.activeName(this) + " (copia)"; Data.setActive(this, Data.addProfile(this, n, act)); reload() }
                    w == ps.size + 2 -> ask("Renomear horario", Data.activeName(this)) { n -> Data.renameProfile(this, act, n); render() }
                    else -> {
                        if (ps.size <= 1) toast("Non podes eliminar o único horario")
                        else AlertDialog.Builder(this, dlg)
                            .setMessage("Eliminar «${Data.activeName(this)}» con todas as súas clases?")
                            .setPositiveButton("Eliminar") { _, _ -> Data.deleteProfile(this, act); reload() }
                            .setNegativeButton("Cancelar", null).show()
                    }
                }
            }.show()
    }

    private fun commit() { if (items.any { it.day > 4 } && Data.days(this) < 7) Data.setDays(this, 7); Data.saveItems(this, items); Refresh.all(this); render() }

    private fun startImport() {
        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_IMPORT)
    }

    private fun startExport() {
        if (items.isEmpty()) { toast("Aínda non hai clases para exportar"); return }
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("text/plain").putExtra(Intent.EXTRA_TITLE,
                Data.activeName(this).filter { ch -> ch.isLetterOrDigit() || ch == ' ' || ch == '_' || ch == '-' }.ifBlank { "horario" } + ".txt"), REQ_EXPORT)
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        val uri = data?.data ?: return
        if (res != RESULT_OK) return
        try {
            if (req == REQ_EXPORT) {
                contentResolver.openOutputStream(uri, "wt")!!.use { it.write(Data.exportText(items).toByteArray(Charsets.UTF_8)) }
                toast("Horario exportado")
            } else if (req == REQ_IMPORT) {
                val t = contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }
                askImport(Data.parse(t.removePrefix("\uFEFF")))
            }
        } catch (e: Exception) { toast("Non se puido ler ou gardar o ficheiro") }
    }

    private fun askImport(n: List<Item>) {
        if (n.isEmpty()) { toast("Non atopei clases válidas no ficheiro"); return }
        if (items.isEmpty()) { items = n.toMutableList(); commit(); toast("Importadas ${n.size} clases"); return }
        AlertDialog.Builder(this, dlg)
            .setTitle("Importar ${n.size} clases")
            .setMessage("Xa tes clases gardadas. Que queres facer?")
            .setPositiveButton("Substituír") { _, _ -> items = n.toMutableList(); commit() }
            .setNeutralButton("Engadir") { _, _ -> items = (items + n).distinct().toMutableList(); commit() }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun confirmClear() {
        if (items.isEmpty()) return
        AlertDialog.Builder(this, dlg)
            .setMessage("Queres borrar todas as clases deste horario? Podes exportalas antes.")
            .setPositiveButton("Borrar") { _, _ -> items.clear(); commit() }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun chip(t: String, c: Int, fn: () -> Unit) = TextView(this).apply {
        text = t; textSize = 13f; setTextColor(Data.textOn(c)); typeface = Fonts.bold
        background = round(c, 12); setPadding(dp(12), dp(7), dp(12), dp(7)); setOnClickListener { fn() }
    }

    private class Sess(var day: Int, var st: Int, var en: Int, var room: String = "")

    private fun pickTime(cur: Int, fn: (Int) -> Unit) =
        TimePickerDialog(this, dlg, { _, h, m -> fn(h * 60 + m) }, cur / 60, cur % 60, true).show()

    private fun edit(idx: Int?) {
        val old = idx?.let { items[it] }
        val group = if (old == null) emptyList<Item>() else items.filter { it.name == old.name && it.detail == old.detail }
        val slots = items.map { it.start to it.end }.distinct().sortedBy { it.first }
        val used = items.map { it.name to it.detail }.distinct().sortedBy { it.first.lowercase() }
        val sess = mutableListOf<Sess>()
        var picked: Int? = old?.let { Data.shape(it.name) }
        var other = old?.other ?: false
        var refresh: () -> Unit = {}
        if (old == null) {
            val s0 = slots.firstOrNull()
            sess.add(Sess(day, s0?.first ?: 480, s0?.second ?: 530))
        } else group.sortedWith(compareBy({ it.day }, { it.start })).forEach { sess.add(Sess(it.day, it.start, it.end, it.room)) }
        var active = if (old == null) 0 else sess.indexOfFirst { it.day == old.day && it.st == old.start }.coerceAtLeast(0)

        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(6), dp(20), 0) }
        val name = EditText(this).apply { hint = "Materia"; setTextColor(INK); setHintTextColor(MUT); setSingleLine(); setText(old?.name ?: "") }
        val det = EditText(this).apply { hint = "Grupos, aula... (opcional)"; setTextColor(INK); setHintTextColor(MUT); setSingleLine(); setText(old?.detail ?: "") }
        fun label(t: String, top: Int = 12) { box.addView(TextView(this).apply { text = t; textSize = 12f; setTextColor(MUT) }, lp(-1, -2, t = top, b = 4)) }
        fun hrow(v: List<View>) = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(LinearLayout(this@MainActivity).apply { v.forEach { addView(it, lp(-2, -2, r = 6)) } })
        }
        fun sp(t: String, fn: () -> Unit) = TextView(this).apply {
            text = t; textSize = 15f; setTextColor(INK); gravity = Gravity.CENTER; typeface = Fonts.bold
            background = round(CARD2, 10); setPadding(0, dp(10), 0, dp(10)); setOnClickListener { fn() }
        }

        val sessBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun renderS() {
            sessBox.removeAllViews()
            sess.forEachIndexed { i, s ->
                val wrap = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = round(if (i == active) ACT else CARD, 12)
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                }
                val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
                r.addView(sp(Data.SHORT[s.day]) {
                    AlertDialog.Builder(this, dlg).setItems(Data.DAYS.sliceArray(0 until nd)) { _, w -> s.day = w; active = i; renderS() }.show()
                }, lp(0, -2, wt = 1.1f))
                r.addView(sp(Data.fmt(s.st)) { pickTime(s.st) { v -> s.st = v; active = i; renderS() } }, lp(0, -2, l = 6, wt = 1f))
                r.addView(TextView(this).apply { text = "–"; setTextColor(MUT); gravity = Gravity.CENTER }, lp(dp(18), -2))
                r.addView(sp(Data.fmt(s.en)) { pickTime(s.en) { v -> s.en = v; active = i; renderS() } }, lp(0, -2, wt = 1f))
                r.addView(sp("✕") {
                    if (sess.size > 1) { sess.removeAt(i); active = minOf(active, sess.size - 1); renderS() }
                    else toast("Debe haber polo menos unha sesión")
                }, lp(dp(40), -2, l = 6))
                wrap.addView(r)
                wrap.addView(EditText(this).apply {
                    hint = "Aula desta sesión (opcional)"; setTextColor(INK); setHintTextColor(MUT); setSingleLine(); textSize = 14f; setText(s.room)
                    addTextChangedListener(object : TextWatcher {
                        override fun afterTextChanged(e: Editable?) { s.room = e?.toString() ?: "" }
                        override fun beforeTextChanged(a: CharSequence?, st: Int, cn: Int, af: Int) {}
                        override fun onTextChanged(a: CharSequence?, st: Int, bf: Int, cn: Int) {}
                    })
                    setOnFocusChangeListener { _, f -> if (f) active = i }
                })
                sessBox.addView(wrap, lp(-1, -2, b = 8))
            }
            applyFont(sessBox)
        }

        if (used.isNotEmpty()) {
            label("Materias que xa usaches (toca para copiar)", 0)
            box.addView(hrow(used.map { (n, d) -> chip(if (d.isEmpty()) n else "$n · $d", Data.color(n)) {
                name.setText(n); det.setText(d); name.setSelection(n.length)
                other = items.firstOrNull { x -> x.name == n && x.detail == d }?.other ?: false
                picked = Data.shape(n); refresh() } }))
        }
        label("Materia", if (used.isNotEmpty()) 12 else 0)
        box.addView(name); box.addView(det)
        label("Tipo de materia")
        val tClase = TextView(this); val tOutra = TextView(this)
        fun paintT() {
            tClase.setTextColor(if (!other) DARK else INK); tClase.background = round(if (!other) INK else CARD, 12)
            tOutra.setTextColor(if (other) DARK else INK)
            tOutra.background = if (other) StripeDrawable(INK, Color.argb(70, 128, 128, 128), dp(12).toFloat(), dp(10).toFloat(), dp(3).toFloat())
                                else StripeDrawable(CARD, Color.argb(70, 128, 128, 128), dp(12).toFloat(), dp(10).toFloat(), dp(3).toFloat())
        }
        listOf(tClase to "Clase", tOutra to "Outra (raiada)").forEach { (t, s) ->
            t.text = s; t.gravity = Gravity.CENTER; t.textSize = 14f; t.typeface = Fonts.bold
            t.setPadding(0, dp(11), 0, dp(11))
        }
        tClase.setOnClickListener { other = false; paintT() }
        tOutra.setOnClickListener { other = true; paintT() }
        val tRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tRow.addView(tClase, lp(0, -2, wt = 1f)); tRow.addView(tOutra, lp(0, -2, l = 6, wt = 1f))
        box.addView(tRow)
        label("Cor da materia (se non elixes, asígnase soa)")
        val swatches = mutableListOf<TextView>()
        fun paintSw() = swatches.forEachIndexed { i, t ->
            t.background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat(); setColor(Data.paletteColor(i))
                if (picked == i) setStroke(dp(3), INK) else setStroke(dp(1), Color.argb(90, 128, 128, 128))
            }
        }
        for (rowN in 0..1) {
            val lr = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (i in rowN * 6 until rowN * 6 + 6) {
                val t = TextView(this).apply {
                    gravity = Gravity.CENTER; textSize = 16f
                    setTextColor(Data.textOn(Data.paletteColor(i))); setOnClickListener { picked = i; paintSw() }
                }
                swatches.add(t); lr.addView(t, lp(0, dp(40), l = if (i % 6 == 0) 0 else 6, wt = 1f))
            }
            box.addView(lr, lp(-1, -2, b = 6))
        }
        paintSw()
        refresh = { paintT(); paintSw() }; refresh()
        label("Sesións: día, hora e aula (cada sesión pode ter a súa)")
        box.addView(sessBox)
        box.addView(TextView(this).apply {
            text = "+  Outro día ou hora"; textSize = 14f; setTextColor(INK); gravity = Gravity.CENTER; typeface = Fonts.bold
            background = round(CARD, 12); setPadding(0, dp(10), 0, dp(10))
            setOnClickListener {
                val l = sess.last()
                sess.add(Sess(minOf(l.day + 1, nd - 1), l.st, l.en, l.room)); active = sess.size - 1; renderS()
            }
        })
        if (slots.isNotEmpty()) {
            label("Franxas que xa usaches (aplícanse á sesión marcada)")
            box.addView(hrow(slots.map { (a2, b2) -> chip("${Data.fmt(a2)}–${Data.fmt(b2)}", Color.parseColor("#C9CEE8")) {
                sess[active].st = a2; sess[active].en = b2; renderS() } }))
        }
        renderS()

        applyFont(box)
        val b = AlertDialog.Builder(this, dlg)
            .setTitle(if (old == null) "Nova materia" else "Editar materia")
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Gardar", null).setNegativeButton("Cancelar", null)
        if (idx != null) b.setNeutralButton("Eliminar materia") { _, _ -> items.removeAll(group.toSet()); commit() }
        val d = b.create(); d.show()
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nm = name.text.toString().trim().replace(";", ",")
            val bad = sess.firstOrNull { it.en <= it.st }
            when {
                nm.isEmpty() -> toast("Pon un nome á materia")
                bad != null -> toast("${Data.DAYS[bad.day]}: a hora de fin debe ser despois da de inicio")
                else -> {
                    val dt = det.text.toString().trim().replace(";", ",")
                    items.removeAll(group.toSet())
                    sess.forEach { s -> items.add(Item(s.day, s.st, s.en, nm, dt, s.room.trim().replace(";", ","), other)) }
                    items = items.distinct().toMutableList()
                    picked?.let { Data.setColor(this, nm, it) }
                    commit(); d.dismiss()
                }
            }
        }
    }
}
