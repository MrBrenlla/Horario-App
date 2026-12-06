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
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.util.Calendar

/**
 * Pantallas: 0 Inicio (lista de horarios) · 1 Editor dun horario · 2 Opcións do horario · 3 Axustes da app.
 */
class MainActivity : Activity() {
    private var INK = 0
    private var MUT = 0
    private var CARD = 0
    private var CARD2 = 0
    private var DARK = 0
    private var BG = 0
    private var ACT = 0
    private var night = true
    private var RED = 0
    private val dlg: Int get() = if (night) AlertDialog.THEME_DEVICE_DEFAULT_DARK else AlertDialog.THEME_DEVICE_DEFAULT_LIGHT

    private var sid = ""                       // horario aberto no editor
    private val nd: Int get() = Data.days(this, sid)
    private var items: MutableList<Item> = mutableListOf()
    private var day = 0
    private var screen = 0
    private val REQ_IMPORT = 1
    private val REQ_EXPORT = 2
    private val REQ_FONT = 3
    private val REQ_BK_EXPORT = 4
    private val REQ_BK_IMPORT = 5
    private lateinit var undoBar: TextView
    private var undoItems: List<Item>? = null
    private val ui = android.os.Handler(android.os.Looper.getMainLooper())

    private lateinit var homeView: LinearLayout
    private lateinit var editorView: LinearLayout
    private lateinit var optionsView: LinearLayout
    private lateinit var settingsView: LinearLayout
    private lateinit var customizeView: LinearLayout
    private lateinit var tabs: LinearLayout
    private lateinit var list: LinearLayout
    private lateinit var edTitle: TextView

    companion object { private var reopen = -1 }

    // ---------- axudas de interface ----------
    private fun applyFont(v: View) {
        if (v is TextView && v.typeface !== Fonts.bold) v.typeface = Fonts.regular
        if (v is ViewGroup) for (i in 0 until v.childCount) applyFont(v.getChildAt(i))
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun round(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }
    private fun lp(w: Int, h: Int, l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0, wt: Float = 0f) =
        LinearLayout.LayoutParams(w, h, wt).apply { setMargins(dp(l), dp(t), dp(r), dp(b)) }
    private fun toast(t: String) = Toast.makeText(this, t, Toast.LENGTH_SHORT).show()

    private fun pill(t: String, fn: () -> Unit) = TextView(this).apply {
        text = t; textSize = 13f; setTextColor(INK); background = round(CARD, 20)
        setPadding(dp(14), dp(9), dp(14), dp(9)); setOnClickListener { fn() }
    }
    private fun sectionHead(t: String) = TextView(this).apply { text = t; textSize = 16f; setTextColor(INK); typeface = Fonts.bold }
    private fun note(t: String) = TextView(this).apply { text = t; textSize = 12f; setTextColor(MUT) }
    private fun bigButton(t: String, fn: () -> Unit) = TextView(this).apply {
        text = t; textSize = 17f; setTextColor(Color.WHITE); typeface = Fonts.bold
        gravity = Gravity.CENTER; background = round(RED, 28)
        setPadding(0, dp(15), 0, dp(15)); setOnClickListener { fn() }
    }
    private fun screenView() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; fitsSystemWindows = true; setBackgroundColor(BG)
        setPadding(dp(18), dp(14), dp(18), dp(10)); visibility = View.GONE
    }
    private fun back(t: String, to: Int) = TextView(this).apply {
        text = "‹  $t"; textSize = 26f; setTextColor(INK); typeface = Fonts.bold; setOnClickListener { go(to) }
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

    private fun ask(title: String, initial: String, ok: (String) -> Unit) {
        val et = EditText(this).apply { setTextColor(INK); setHintTextColor(MUT); setText(initial); setSingleLine(); setSelection(initial.length) }
        val box = FrameLayout(this).apply { setPadding(dp(20), dp(8), dp(20), 0); addView(et) }
        applyFont(box)
        AlertDialog.Builder(this, dlg).setTitle(title).setView(box)
            .setPositiveButton("Aceptar") { _, _ -> val t = et.text.toString().trim(); if (t.isNotEmpty()) ok(t) }
            .setNegativeButton("Cancelar", null).show()
    }

    // ---------- navegación ----------
    private fun go(s: Int) {
        screen = s
        homeView.visibility = if (s == 0) View.VISIBLE else View.GONE
        editorView.visibility = if (s == 1) View.VISIBLE else View.GONE
        optionsView.visibility = if (s == 2) View.VISIBLE else View.GONE
        settingsView.visibility = if (s == 3) View.VISIBLE else View.GONE
        customizeView.visibility = if (s == 4) View.VISIBLE else View.GONE
        when (s) { 0 -> renderHome(); 1 -> render(); 2 -> renderOptions(); 3 -> renderSettings(); else -> renderCustomize() }
    }

    override fun onBackPressed() {
        when (screen) { 2 -> go(1); 4 -> go(3); 1, 3 -> go(0); else -> super.onBackPressed() }
    }

    override fun onCreate(s: Bundle?) {
        night = Data.isNight(this)
        setTheme(if (night) android.R.style.Theme_DeviceDefault_NoActionBar else android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        super.onCreate(s)
        Fonts.init(this)
        RED = Data.accent(this)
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
        Icon.sync(this)

        homeView = screenView(); editorView = screenView(); optionsView = screenView(); settingsView = screenView(); customizeView = screenView()
        buildEditor()
        val frame = FrameLayout(this)
        listOf(homeView, editorView, optionsView, settingsView, customizeView).forEach { frame.addView(it, FrameLayout.LayoutParams(-1, -1)) }
        setContentView(frame)
        if (reopen >= 0) { val r = reopen; reopen = -1; go(r) } else go(0)
        handleIntent(intent)
    }

    override fun onNewIntent(i: Intent) { super.onNewIntent(i); setIntent(i); handleIntent(i) }

    /** Tocar un widget abre directamente o horario que ese widget mostra. */
    private fun handleIntent(i: Intent?) {
        if (i == null) return
        if (i.action == Intent.ACTION_VIEW && i.data != null) { val u = i.data!!; i.action = null; importFromView(u); return }
        val want = i.getStringExtra("sid") ?: return
        i.removeExtra("sid")
        if (Data.profiles(this).any { it.first == want }) openSchedule(want)
    }

    private fun openSchedule(id: String) {
        sid = id
        items = Data.items(this, id).toMutableList()
        val dow = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
        day = if (dow < nd) dow else 0
        go(1)
    }

    // ---------- 0 · inicio ----------
    private fun renderHome() {
        val v = homeView
        v.removeAllViews()
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(TextView(this).apply {
            text = android.text.SpannableString("Horarios ●").apply { setSpan(android.text.style.ForegroundColorSpan(RED), length - 1, length, 0) }
            textSize = 30f; setTextColor(INK); typeface = Fonts.bold
        }, lp(0, -2, wt = 1f))
        head.addView(pill("Axustes") { go(3) })
        v.addView(head, lp(-1, -2, b = 6))
        v.addView(note("Toca un horario para editalo. Cada widget pode mostrar un horario distinto."), lp(-1, -2, b = 14))
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        Data.profiles(this).forEach { (id, name) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; background = round(CARD, 24)
                setPadding(dp(20), dp(18), dp(20), dp(18)); setOnClickListener { openSchedule(id) }
            }
            card.addView(TextView(this).apply { text = name; textSize = 20f; setTextColor(INK); typeface = Fonts.bold })
            card.addView(TextView(this).apply { text = Data.summary(this@MainActivity, id); textSize = 13f; setTextColor(MUT) }, lp(-1, -2, t = 2))
            col.addView(card, lp(-1, -2, b = 10))
        }
        v.addView(ScrollView(this).apply { addView(col); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        v.addView(bigButton("+  Novo horario") {
            ask("Nome do novo horario", "") { n -> openSchedule(Data.addProfile(this, n, null)) }
        }, lp(-1, -2, t = 10))
        v.addView(note("Para engadir un widget: mantén premida a pantalla principal › Widgets › Horario. Ao colocalo escolles que horario mostra."), lp(-1, -2, t = 8))
        applyFont(v)
    }

    // ---------- 1 · editor ----------
    private fun buildEditor() {
        val v = editorView
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        edTitle = TextView(this).apply {
            textSize = 26f; setTextColor(INK); typeface = Fonts.bold; setSingleLine(); ellipsize = TextUtils.TruncateAt.END
            setOnClickListener { go(0) }
        }
        head.addView(edTitle, lp(0, -2, r = 8, wt = 1f))
        head.addView(pill("Opcións") { go(2) })
        v.addView(head, lp(-1, -2, b = 12))
        tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        v.addView(tabs, lp(-1, -2, b = 12))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        v.addView(ScrollView(this).apply { addView(list); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        undoBar = TextView(this).apply {
            textSize = 14f; setTextColor(INK); typeface = Fonts.bold; gravity = Gravity.CENTER
            background = round(CARD2, 16); setPadding(dp(14), dp(12), dp(14), dp(12)); visibility = View.GONE
            setOnClickListener {
                undoItems?.let { items = it.toMutableList(); commit() }
                undoItems = null; visibility = View.GONE
            }
        }
        v.addView(undoBar, lp(-1, -2, t = 8))
        v.addView(bigButton("+  Engadir clase") { edit(null) }, lp(-1, -2, t = 10))
        applyFont(v)
    }

    private fun render() {
        if (day >= nd) day = 0
        Data.useColors(this, sid)
        edTitle.text = "‹  ${Data.name(this, sid)}"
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
                text = if (items.isEmpty()) "Este horario está baleiro.\nEngade clases, ou importa un ficheiro .txt desde «Opcións»."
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
        applyFont(tabs); applyFont(list)
    }

    // ---------- 2 · opcións do horario ----------
    private fun renderOptions() {
        val v = optionsView
        v.removeAllViews()
        v.addView(back("Opcións", 1), lp(-1, -2, b = 14))
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(sectionHead("Nome"), lp(-1, -2, b = 8))
        val et = EditText(this).apply {
            setText(Data.name(this@MainActivity, sid)); setSingleLine(); setTextColor(INK); setHintTextColor(MUT)
            background = round(CARD, 16); setPadding(dp(16), dp(12), dp(16), dp(12))
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(e: Editable?) {
                    val t = e?.toString()?.trim() ?: ""
                    if (t.isNotEmpty()) Data.renameProfile(this@MainActivity, sid, t)
                }
                override fun beforeTextChanged(a: CharSequence?, st: Int, cn: Int, af: Int) {}
                override fun onTextChanged(a: CharSequence?, st: Int, bf: Int, cn: Int) {}
            })
        }
        col.addView(et, lp(-1, -2, b = 24))
        col.addView(sectionHead("Días do horario"), lp(-1, -2, b = 8))
        col.addView(seg(listOf("5 días (L–V)", "7 días (L–D)"), if (nd == 7) 1 else 0) { i ->
            Data.setDays(this, sid, if (i == 1) 7 else 5); Refresh.all(this); renderOptions()
        }, lp(-1, -2, b = 6))
        col.addView(note("Se pasas a 5 días, as clases de sábado e domingo non se borran: só se ocultan."), lp(-1, -2, b = 24))
        col.addView(sectionHead("Clases deste horario"), lp(-1, -2, b = 8))
        val r1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        r1.addView(pill("Importar txt") { startImport() }, lp(-2, -2, r = 6))
        r1.addView(pill("Exportar txt") { startExport() }, lp(-2, -2, r = 6))
        r1.addView(pill("Borrar todo") { confirmClear() })
        col.addView(r1, lp(-1, -2, b = 8))
        val r1b = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        r1b.addView(pill("Copiar un día a outros…") { copyDayDialog() })
        col.addView(r1b, lp(-1, -2, b = 24))
        col.addView(sectionHead("Horario"), lp(-1, -2, b = 8))
        val r2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        r2.addView(pill("Duplicar") {
            val id = Data.addProfile(this, Data.name(this, sid) + " (copia)", sid)
            toast("Horario duplicado"); openSchedule(id)
        }, lp(-2, -2, r = 6))
        r2.addView(pill("Eliminar horario") { confirmDelete() }.apply { setTextColor(RED) })
        col.addView(r2, lp(-1, -2, b = 10))
        v.addView(ScrollView(this).apply { addView(col); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        applyFont(v)
    }

    private fun confirmDelete() {
        if (Data.profiles(this).size <= 1) { toast("Non podes eliminar o único horario"); return }
        AlertDialog.Builder(this, dlg)
            .setMessage("Eliminar «${Data.name(this, sid)}» con todas as súas clases?")
            .setPositiveButton("Eliminar") { _, _ -> Data.deleteProfile(this, sid); Refresh.all(this); go(0) }
            .setNegativeButton("Cancelar", null).show()
    }

    // ---------- 3 · axustes da app ----------
    private fun renderSettings() {
        val v = settingsView
        v.removeAllViews()
        v.addView(back("Axustes", 0), lp(-1, -2, b = 18))
        v.addView(pill("Personalizar: letras, cores, formas do reloxo ›") { cScroll = 0; go(4) }, lp(-2, -2, b = 22))
        v.addView(sectionHead("Tema da app e dos widgets"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Sistema", "Claro", "Escuro"), Data.theme(this)) { i ->
            Data.setTheme(this, i); reopen = 3; Refresh.all(this); recreate()
        }, lp(-1, -2, b = 6))
        v.addView(note("«Sistema» segue o modo claro ou escuro do teléfono."), lp(-1, -2, b = 24))
        v.addView(sectionHead("Aspecto dos widgets"), lp(-1, -2, b = 8))
        val styleIds = listOf(2, 0, 1)
        v.addView(seg(listOf("Nothing", "Lucent", "Cores"), styleIds.indexOf(Data.style(this))) { i ->
            Data.setStyle(this, styleIds[i]); Refresh.all(this); renderSettings()
        }, lp(-1, -2, b = 6))
        v.addView(note("Nothing: fondo plano e letra de puntos, como os widgets de Nothing OS 5.0. Lucent: translúcido. Cores: opaco, con cores fortes por materia."), lp(-1, -2, b = 24))
        v.addView(sectionHead("Icono da app"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Fixo", "Segundo o tema"), if (Data.iconAuto(this)) 1 else 0) { i ->
            Data.setIconAuto(this, i == 1); Icon.sync(this); renderSettings()
        }, lp(-1, -2, b = 6))
        v.addView(note("O icono pasa á versión clara ou escura segundo o tema. Nalgúns lanzadores, ao cambialo pode desaparecer o atallo da pantalla principal e hai que volver poñelo. Actualízase ao abrir a app ou cando se refresca un widget."))
        v.addView(sectionHead("Copia de seguridade"), lp(-1, -2, t = 24, b = 8))
        val bk = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bk.addView(pill("Exportar todos os horarios") {
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("text/plain").putExtra(Intent.EXTRA_TITLE, "horario-copia.txt"), REQ_BK_EXPORT)
        }, lp(-2, -2, r = 6))
        bk.addView(pill("Importar copia") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_BK_IMPORT)
        })
        v.addView(bk, lp(-1, -2, b = 6))
        v.addView(note("Garda todos os horarios, os días e as cores das materias nun só ficheiro."))
        applyFont(v)
    }

    // ---------- 4 · personalizar ----------
    private var previewClock = true
    private var cScroll = 0
    private lateinit var previewImg: ImageView
    private var cScrollView: ScrollView? = null

    private fun fontChanged() { Fonts.reload(this); Refresh.all(this); reopen = 4; recreate() }

    private fun colorRow(label: String, col: Int?, pick: () -> Unit): View {
        val r = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = round(CARD, 20); setPadding(dp(16), dp(12), dp(16), dp(12)); setOnClickListener { pick() }
        }
        r.addView(TextView(this).apply { text = label; textSize = 14f; setTextColor(INK) }, lp(0, -2, wt = 1f))
        if (col == null) r.addView(TextView(this).apply { text = "Automática"; textSize = 13f; setTextColor(MUT) })
        else r.addView(View(this).apply {
            background = GradientDrawable().apply { cornerRadius = dp(10).toFloat(); setColor(col); setStroke(dp(1), Color.argb(90, 128, 128, 128)) }
        }, LinearLayout.LayoutParams(dp(44), dp(28)))
        return r
    }

    private fun fontRow(label: String, cur: String, pick: (String) -> Unit): View {
        val r = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = round(CARD, 20)
            setPadding(dp(16), dp(12), dp(16), dp(12)); setOnClickListener { chooseFont(label, cur, pick) }
        }
        r.addView(TextView(this).apply { text = label; textSize = 12f; setTextColor(MUT) })
        r.addView(TextView(this).apply { text = Fonts.label(this@MainActivity, cur); textSize = 18f; setTextColor(INK); typeface = Fonts.preview(this@MainActivity, cur) })
        return r
    }

    private fun chooseFont(title: String, cur: String, pick: (String) -> Unit) {
        val keys = Fonts.KEYS.filter { it != "custom" || Fonts.customFile(this).exists() }
        val names = keys.map { Fonts.label(this, it) }
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_single_choice, names) {
            override fun getView(p: Int, cv: View?, parent: ViewGroup): View {
                val v = super.getView(p, cv, parent)
                if (v is TextView) { v.typeface = Fonts.preview(this@MainActivity, keys[p]); v.textSize = 18f }
                return v
            }
        }
        AlertDialog.Builder(this, dlg).setTitle(title)
            .setSingleChoiceItems(adapter, keys.indexOf(cur)) { d, w -> pick(keys[w]); d.dismiss() }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun startFontImport() {
        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_FONT)
    }

    private fun importFont(uri: android.net.Uri) {
        val f = Fonts.customFile(this)
        contentResolver.openInputStream(uri)!!.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
        if (Typeface.Builder(f).build() == null) { f.delete(); toast("Ese ficheiro non é unha tipografía válida"); return }
        var name = ""
        contentResolver.query(uri, null, null, null, null)?.use { cu ->
            if (cu.moveToFirst()) {
                val ix = cu.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (ix >= 0) name = cu.getString(ix) ?: ""
            }
        }
        Data.setCustomFontName(this, name)
        toast("Letra importada: xa a podes elixir"); renderCustomize()
    }

    private fun slider(min: Int, max: Int, value: Int, onChange: (Int) -> Unit, onDone: () -> Unit) = SeekBar(this).apply {
        this.max = max - min; progress = value - min
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) { onChange(p + min); updatePreview() } }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) { onDone() }
        })
    }

    private fun toggle(label: String, on: Boolean, fn: (Boolean) -> Unit) = Switch(this).apply {
        text = label; isChecked = on; setTextColor(INK); textSize = 14f
        setPadding(0, dp(6), 0, dp(6)); setOnCheckedChangeListener { _, v -> fn(v) }
    }

    /** Selector de cor libre: tono, saturación, brillo e código hexadecimal. */
    private fun pickColor(initial: Int, onPick: (Int) -> Unit) {
        val hsv = FloatArray(3); Color.colorToHSV(initial, hsv)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val prev = View(this)
        val warn = note("")
        val hex = EditText(this).apply { setSingleLine(); setTextColor(INK); setHintTextColor(MUT); hint = "#RRGGBB" }
        fun bar(mx: Int) = SeekBar(this).apply { max = mx; progressDrawable = android.graphics.drawable.ColorDrawable(0) }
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
            warn.text = if (Data.contrastWith(cur(), wbg) < 2.0) "Aviso: esta cor vese pouco sobre o fondo dos widgets." else ""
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
        box.addView(note("Tono"), lp(-1, -2)); box.addView(hue, lp(-1, dp(30), b = 8))
        box.addView(note("Saturación"), lp(-1, -2)); box.addView(sat, lp(-1, dp(30), b = 8))
        box.addView(note("Brillo"), lp(-1, -2)); box.addView(vl, lp(-1, dp(30), b = 8))
        box.addView(hex)
        box.addView(warn, lp(-1, -2, t = 6))
        sync(false)
        applyFont(box)
        AlertDialog.Builder(this, dlg).setTitle("Elixe unha cor").setView(box)
            .setPositiveButton("Aceptar") { _, _ -> onPick(cur()) }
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
        val d = resources.displayMetrics.density
        val pid = Data.defaultId(this)
        var its = Data.items(this, pid)
        if (its.isEmpty()) its = sampleItems()
        Renderer.configure(this, pid)
        Renderer.px = d
        val ndp = Data.days(this, pid)
        val dayP = its.filter { it.day < ndp }.groupBy { it.day }.maxByOrNull { it.value.size }?.key ?: 0
        val ofDay = its.filter { it.day == dayP }.sortedBy { it.start }
        val mid = ofDay.getOrNull(ofDay.size / 2)
        val nowP = if (mid != null) mid.start + (mid.end - mid.start) / 3 else 600
        val bmp = if (previewClock) Renderer.clock((180 * d).toInt(), (180 * d).toInt(), its, dayP, nowP, true, dayP)
                  else Renderer.schedule((330 * d).toInt(), (230 * d).toInt(), its, dayP, nowP)
        previewImg.setImageBitmap(bmp)
    }

    private fun renderCustomize() {
        cScrollView?.let { cScroll = it.scrollY }
        val v = customizeView
        v.removeAllViews()
        v.addView(back("Personalizar", 3), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Reloxo", "Horario"), if (previewClock) 0 else 1) { i -> previewClock = i == 0; renderCustomize() }, lp(-1, -2, b = 8))
        previewImg = ImageView(this).apply {
            adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER
            background = round(CARD2, 20); setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        v.addView(previewImg, LinearLayout.LayoutParams(-1, dp(230)).apply { bottomMargin = dp(4) })
        v.addView(note(if (Data.items(this, Data.defaultId(this)).isEmpty()) "Vista previa simulada, con datos de exemplo (o teu horario está baleiro)." else "Vista previa simulada co teu horario."), lp(-1, -2, b = 8))

        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        // letras
        col.addView(sectionHead("Tipos de letra"), lp(-1, -2, b = 8))
        col.addView(fontRow("Letra principal (app e textos)", Data.fontMain(this)) { k -> Data.setFontMain(this, k); fontChanged() }, lp(-1, -2, b = 8))
        col.addView(fontRow("Letra dos números grandes", Data.fontNum(this)) { k -> Data.setFontNum(this, k); fontChanged() }, lp(-1, -2, b = 8))
        col.addView(pill("Importar letra (.ttf / .otf)") { startFontImport() }, lp(-2, -2, b = 24))
        // cores
        col.addView(sectionHead("Cores"), lp(-1, -2, b = 8))
        col.addView(colorRow("Cor de acento (vermello Nothing)", Data.accent(this)) {
            pickColor(Data.accent(this)) { c -> Data.setAccent(this, c); Refresh.all(this); reopen = 4; recreate() }
        }, lp(-1, -2, b = 8))
        col.addView(colorRow("Cor de fondo (aspecto Nothing)", if (Data.bgColor(this) == 0) null else Data.bgColor(this)) {
            pickColor(if (Data.bgColor(this) == 0) Color.parseColor("#1D1D1F") else Data.bgColor(this)) { c -> Data.setBgColor(this, c); Refresh.all(this); renderCustomize() }
        }, lp(-1, -2, b = 8))
        val r1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        r1.addView(pill("Fondo automático") { Data.setBgColor(this, 0); Refresh.all(this); renderCustomize() }, lp(-2, -2, r = 6))
        r1.addView(pill("Acento Nothing") { Data.setAccent(this, Color.parseColor("#D71921")); Refresh.all(this); reopen = 4; recreate() })
        col.addView(r1, lp(-1, -2, b = 10))
        val aLabel = note("Opacidade do fondo (aspecto Nothing): ${Data.bgAlpha(this)} %")
        col.addView(aLabel)
        col.addView(slider(20, 100, Data.bgAlpha(this), { p -> Data.setBgAlpha(this, p); aLabel.text = "Opacidade do fondo (aspecto Nothing): $p %" }, { Refresh.all(this) }), lp(-1, -2, b = 24))
        // forma
        col.addView(sectionHead("Forma dos widgets"), lp(-1, -2, b = 8))
        val rv0 = Data.radius(this)
        val rLabel = note(if (rv0 < 0) "Esquinas: automáticas segundo o aspecto" else "Esquinas: $rv0 %")
        col.addView(rLabel)
        col.addView(slider(0, 50, if (rv0 < 0) 16 else rv0, { p -> Data.setRadius(this, p); rLabel.text = "Esquinas: $p %" }, { Refresh.all(this) }))
        col.addView(pill("Esquinas automáticas") { Data.setRadius(this, -1); Refresh.all(this); renderCustomize() }, lp(-2, -2, t = 6, b = 24))
        // reloxo
        col.addView(sectionHead("Reloxo"), lp(-1, -2, b = 8))
        col.addView(seg(listOf("Anel", "Círculo", "Semi", "Liña"), Data.clockShape(this)) { i -> Data.setClockShape(this, i); Refresh.all(this); renderCustomize() }, lp(-1, -2, b = 6))
        col.addView(note("A liña só funciona co aspecto Nothing; cos outros aspectos úsase o anel."), lp(-1, -2, b = 10))
        col.addView(seg(listOf("Puntos", "Raias", "Arcos"), Data.clockMarks(this)) { i -> Data.setClockMarks(this, i); Refresh.all(this); renderCustomize() }, lp(-1, -2, b = 6))
        col.addView(note("As marcas (puntos, raias ou arcos) aplícanse ao aspecto Nothing."), lp(-1, -2, b = 24))
        // contido
        col.addView(sectionHead("Que se mostra"), lp(-1, -2, b = 6))
        col.addView(toggle("Seguinte sesión no reloxo", Data.showNext(this)) { Data.setShowNext(this, it); Refresh.all(this); updatePreview() })
        col.addView(toggle("Aulas", Data.showRoom(this)) { Data.setShowRoom(this, it); Refresh.all(this); updatePreview() })
        col.addView(toggle("Grupos", Data.showDetail(this)) { Data.setShowDetail(this, it); Refresh.all(this); updatePreview() })
        col.addView(toggle("Frecha de recargar no reloxo", Data.showRefresh(this)) { Data.setShowRefresh(this, it); Refresh.all(this) }, lp(-1, -2, b = 18))
        // texto
        val tLabel = note("Tamaño máximo do texto nas celas: ${Data.cellScale(this)} %")
        col.addView(sectionHead("Texto"), lp(-1, -2, b = 8))
        col.addView(tLabel)
        col.addView(slider(60, 150, Data.cellScale(this), { p -> Data.setCellScale(this, p); tLabel.text = "Tamaño máximo do texto nas celas: $p %" }, { Refresh.all(this) }), lp(-1, -2, b = 24))
        col.addView(pill("Restaurar toda a personalización") {
            Data.resetCustom(this); Fonts.reload(this); Refresh.all(this); reopen = 4; recreate()
        }.apply { setTextColor(RED) }, lp(-2, -2, b = 12))
        val sv = ScrollView(this).apply { addView(col); isVerticalScrollBarEnabled = false }
        cScrollView = sv
        v.addView(sv, lp(-1, 0, wt = 1f))
        sv.post { sv.scrollTo(0, cScroll) }
        updatePreview()
        applyFont(v)
    }

    // ---------- desfacer, copiar días, abrir ficheiros ----------
    private fun showUndo(msg: String, snapshot: List<Item>) {
        undoItems = snapshot
        undoBar.text = "$msg  ·  DESFACER"
        undoBar.visibility = View.VISIBLE
        ui.removeCallbacksAndMessages(null)
        ui.postDelayed({ undoBar.visibility = View.GONE; undoItems = null }, 7000)
    }

    private fun copyDayDialog() {
        val dn = Data.DAYS.sliceArray(0 until nd)
        AlertDialog.Builder(this, dlg).setTitle("Que día queres copiar?").setItems(dn) { _, from ->
            if (items.none { it.day == from }) { toast("${dn[from]} non ten clases"); return@setItems }
            val idx = (0 until nd).filter { it != from }
            val names = idx.map { dn[it] }.toTypedArray()
            val sel = BooleanArray(names.size)
            AlertDialog.Builder(this, dlg).setTitle("Copiar ${dn[from]} a…")
                .setMultiChoiceItems(names, sel) { _, i, on -> sel[i] = on }
                .setPositiveButton("Copiar") { _, _ ->
                    val src = items.filter { it.day == from }
                    val add = idx.filterIndexed { i, _ -> sel[i] }.flatMap { d -> src.map { s -> s.copy(day = d) } }
                    if (add.isEmpty()) toast("Non marcaches ningún día") else {
                        val snap = items.toList()
                        items = (items + add).distinct().toMutableList()
                        commit(); go(1); showUndo("Día copiado", snap)
                    }
                }.setNegativeButton("Cancelar", null).show()
        }.show()
    }

    /** "Abrir con Horario" desde un txt: crea un horario novo (ou restaura unha copia de seguridade). */
    private fun importFromView(uri: android.net.Uri) {
        try {
            val t = contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }.removePrefix("\uFEFF")
            if (t.contains("#@horario;")) {
                val k = Data.importAll(this, t)
                toast("Importados $k horarios"); go(0); return
            }
            val n = Data.parse(t)
            if (n.isEmpty()) { toast("Non atopei clases válidas no ficheiro"); return }
            ask("Importar ${n.size} sesións como novo horario", "Horario importado") { name ->
                val id = Data.addProfile(this, name, null)
                if (n.any { it.day > 4 }) Data.setDays(this, id, 7)
                Data.saveItems(this, id, n)
                Refresh.all(this); openSchedule(id)
            }
        } catch (e: Exception) { toast("Non se puido ler o ficheiro") }
    }

    // ---------- datos ----------
    private fun commit() {
        if (items.any { it.day > 4 } && Data.days(this, sid) < 7) Data.setDays(this, sid, 7)
        Data.saveItems(this, sid, items); Refresh.all(this); render()
    }

    private fun startImport() {
        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_IMPORT)
    }

    private fun startExport() {
        if (items.isEmpty()) { toast("Aínda non hai clases para exportar"); return }
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("text/plain").putExtra(Intent.EXTRA_TITLE,
                Data.name(this, sid).filter { ch -> ch.isLetterOrDigit() || ch == ' ' || ch == '_' || ch == '-' }.ifBlank { "horario" } + ".txt"), REQ_EXPORT)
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
            } else if (req == REQ_FONT) {
                importFont(uri)
            } else if (req == REQ_BK_EXPORT) {
                contentResolver.openOutputStream(uri, "wt")!!.use { it.write(Data.exportAll(this).toByteArray(Charsets.UTF_8)) }
                toast("Copia exportada")
            } else if (req == REQ_BK_IMPORT) {
                val t = contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }.removePrefix("\uFEFF")
                val n = Data.importAll(this, t)
                if (n == 0) toast("Non parece unha copia de Horario") else { toast("Importados $n horarios"); go(0) }
            }
        } catch (e: Exception) { toast("Non se puido ler ou gardar o ficheiro") }
    }

    private fun askImport(n: List<Item>) {
        if (n.isEmpty()) { toast("Non atopei clases válidas no ficheiro"); return }
        if (items.isEmpty()) { items = n.toMutableList(); commit(); toast("Importadas ${n.size} clases"); go(1); return }
        AlertDialog.Builder(this, dlg)
            .setTitle("Importar ${n.size} clases")
            .setMessage("Este horario xa ten clases. Que queres facer?")
            .setPositiveButton("Substituír") { _, _ -> items = n.toMutableList(); commit(); go(1) }
            .setNeutralButton("Engadir") { _, _ -> items = (items + n).distinct().toMutableList(); commit(); go(1) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun confirmClear() {
        if (items.isEmpty()) return
        AlertDialog.Builder(this, dlg)
            .setMessage("Queres borrar todas as clases deste horario? Podes exportalas antes.")
            .setPositiveButton("Borrar") { _, _ -> val snap = items.toList(); items.clear(); commit(); go(1); showUndo("Clases borradas", snap) }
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
        Data.useColors(this, sid)
        val old = idx?.let { items[it] }
        val group = if (old == null) emptyList<Item>() else items.filter { it.name == old.name && it.detail == old.detail }
        val slots = items.map { it.start to it.end }.distinct().sortedBy { it.first }
        val used = items.map { it.name to it.detail }.distinct().sortedBy { it.first.lowercase() }
        val sess = mutableListOf<Sess>()
        var pickedCustom: Int? = old?.let { Data.customColor(it.name) }
        var picked: Int? = old?.let { if (pickedCustom != null) null else Data.shape(it.name) }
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
                pickedCustom = Data.customColor(n); picked = if (pickedCustom != null) null else Data.shape(n); refresh() } }))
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
        fun paintPal() = swatches.forEachIndexed { i, t ->
            t.background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat(); setColor(Data.paletteColor(i))
                if (picked == i) setStroke(dp(3), INK) else setStroke(dp(1), Color.argb(90, 128, 128, 128))
            }
        }
        val customTile = TextView(this)
        fun paintCustom() {
            val pc = pickedCustom
            customTile.text = if (pc == null) "Outra cor…" else "Cor personalizada"
            customTile.setTextColor(if (pc == null) INK else Data.textOn(pc))
            customTile.background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat(); setColor(pc ?: CARD2)
                if (pc != null) setStroke(dp(3), INK) else setStroke(dp(1), Color.argb(90, 128, 128, 128))
            }
        }
        fun paintSw() { paintPal(); paintCustom() }
        for (rowN in 0..1) {
            val lr = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (i in rowN * 6 until rowN * 6 + 6) {
                val t = TextView(this).apply {
                    gravity = Gravity.CENTER; textSize = 16f
                    setTextColor(Data.textOn(Data.paletteColor(i))); setOnClickListener { picked = i; pickedCustom = null; paintSw() }
                }
                swatches.add(t); lr.addView(t, lp(0, dp(40), l = if (i % 6 == 0) 0 else 6, wt = 1f))
            }
            box.addView(lr, lp(-1, -2, b = 6))
        }
        customTile.gravity = Gravity.CENTER; customTile.textSize = 14f
        customTile.setOnClickListener {
            pickColor(pickedCustom ?: Data.paletteColor(picked ?: 0)) { col -> pickedCustom = col; picked = null; paintSw() }
        }
        box.addView(customTile, lp(-1, dp(40), b = 6))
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
        if (idx != null) b.setNeutralButton("Eliminar materia") { _, _ ->
            val snap = items.toList(); items.removeAll(group.toSet()); commit(); showUndo("Materia eliminada", snap)
        }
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
                    val pc = pickedCustom
                    if (pc != null) Data.setCustomColor(this, sid, nm, pc) else picked?.let { Data.setColor(this, sid, nm, it) }
                    commit(); d.dismiss()
                }
            }
        }
    }
}
