package gal.horario.app

import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.*

/** Editor dun horario: pestanas de días, tarxetas de clases, desfacer. */
class EditorScreen(app: MainActivity) : Screen(app) {
    private lateinit var tabs: LinearLayout
    private lateinit var list: LinearLayout
    private lateinit var edTitle: TextView
    private lateinit var undoBar: TextView
    private var weekMode = false
    private lateinit var mode: FrameLayout
    private var undoItems: List<Item>? = null
    private val ui = android.os.Handler(android.os.Looper.getMainLooper())

    init { build() }

    private fun build() {
        val v = view
        val head = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        edTitle = TextView(act).apply {
            textSize = 26f; setTextColor(INK); typeface = Fonts.title; setSingleLine(); ellipsize = TextUtils.TruncateAt.END
            setOnClickListener { go(Nav.HOME) }
        }
        edTitle.tag = "title"
        head.addView(edTitle, lp(0, -2, r = 8, wt = 1f))
        head.addView(pill(act.getString(R.string.pending)) { AgendaSheet(app).show() }.apply { tag = "pending" }, lp(-2, -2, r = 6))
        head.addView(pill(act.getString(R.string.options)) { go(Nav.OPTIONS) }.apply { tag = "options" })
        v.addView(head, lp(-1, -2, b = 12))
        tabs = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        mode = FrameLayout(act).apply { tag = "mode" }
        v.addView(mode, lp(-1, -2, b = 8))
        tabs.tag = "days"
        v.addView(tabs, lp(-1, -2, b = 12))
        list = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        v.addView(ScrollView(act).apply { addView(list); isVerticalScrollBarEnabled = false }, lp(-1, 0, wt = 1f))
        undoBar = TextView(act).apply {
            textSize = 14f; setTextColor(INK); typeface = Fonts.bold; gravity = Gravity.CENTER
            background = round(CARD2, 16); setPadding(dp(14), dp(12), dp(14), dp(12)); visibility = View.GONE
            setOnClickListener {
                undoItems?.let { items = it.toMutableList(); commit() }
                undoItems = null; visibility = View.GONE
            }
        }
        v.addView(undoBar, lp(-1, -2, t = 8))
        v.addView(bigButton(act.getString(term(R.string.add_class))) { chooseKind() }.apply { tag = "add" }, lp(-1, -2, t = 10))
        applyFont(v)
    }

    /** Ao engadir: unha sesión que se repite cada semana ou unha solta nunha data. */
    private fun chooseKind() {
        sheet(act.getString(term(R.string.add_class)).removePrefix("+").trim()) { col, close ->
            col.option(act.getString(R.string.add_weekly), act.getString(R.string.add_weekly_detail)) { close(); app.classEditor.open(null) }
            col.option(act.getString(R.string.extra_title), act.getString(R.string.extra_detail)) {
                close(); ExtraForm(app) { Refresh.all(act); render() }.show()
            }
        }
    }

    override fun render() {
        if (day !in days) day = days.first()
        Colors.useColors(act, sid)
        edTitle.text = "‹  ${Profiles.name(act, sid)}"
        mode.removeAllViews()
        mode.addView(seg(listOf(act.getString(R.string.view_day), act.getString(R.string.view_week)), if (weekMode) 1 else 0) { weekMode = it == 1; render() })
        tabs.visibility = if (weekMode) View.GONE else View.VISIBLE
        tabs.removeAllViews()
        val names = act.resources.getStringArray(R.array.days_short)
        days.forEachIndexed { col, i ->
            val n = names[i]
            val on = i == day
            tabs.addView(TextView(act).apply {
                text = n; gravity = Gravity.CENTER; textSize = 14f; typeface = Fonts.bold
                setTextColor(if (on) DARK else INK)
                background = round(if (on) INK else CARD, 20)
                setPadding(0, dp(11), 0, dp(11))
                setOnClickListener { day = i; render() }
            }, lp(0, -2, l = if (col == 0) 0 else 5, wt = 1f))
        }
        list.removeAllViews()
        val extras = Extras.all(act, sid).filter { it.date >= Holidays.dateIn(0) }
        if (weekMode && (items.isNotEmpty() || extras.isNotEmpty())) { list.addView(WeekView(app).build()); applyFont(list); return }
        val weekly = items.withIndex().filter { it.value.day == day }.map { (idx, row) -> row to { SessionMenu(app).show(idx) } }
        val single = extras.filter { weekdayOf(it.date) == day }.map { e ->
            e.toItem() to { ExtraForm(app, e) { render() }.show() }
        }
        val rows = (weekly + single).sortedWith(compareBy({ it.first.date }, { it.first.start }))
        if (rows.isEmpty()) {
            list.addView(TextView(act).apply {
                text = if (items.isEmpty()) act.getString(term(R.string.empty_schedule))
                       else act.getString(term(R.string.no_classes_day))
                textSize = 15f; setTextColor(MUT); gravity = Gravity.CENTER
            }, lp(-1, -2, t = 50, b = 24))
        }
        rows.forEachIndexed { i, (row, open) ->
            list.addView(sessionCard(row, open).apply { if (i == 0) tag = "session" }, lp(-1, -2, b = 8))
        }
        applyFont(tabs); applyFont(list)
    }

    /** Tarxeta dunha sesión; as soltas e movidas levan un bordo descontinuo, a marca e a data. */
    private fun sessionCard(row: Item, open: () -> Unit): View {
        val card = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = if (row.other) StripeDrawable(Color.TRANSPARENT, CARD2, dp(24).toFloat(), dp(14).toFloat(), dp(9).toFloat()) else round(CARD, 24)
            if (row.date != 0) background = round(if (row.other) CARD2 else CARD, 24).apply { setStroke(dp(2), RED, dp(6).toFloat(), dp(4).toFloat()) }
            setPadding(dp(12), dp(12), dp(16), dp(12))
            setOnClickListener { open() }
        }
        card.addView(View(act).apply { background = round(Colors.color(row.name), 4) },
            LinearLayout.LayoutParams(dp(6), dp(46)).apply { rightMargin = dp(14) })
        val tx = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        if (row.date != 0) tx.addView(TextView(act).apply {
            val kind = act.getString(if (row.moved) R.string.badge_moved else R.string.badge_single)
            text = "$kind · ${Holidays.format(row.date)}"; textSize = 12f; setTextColor(RED)
        })
        tx.addView(TextView(act).apply { text = row.name; textSize = 19f; setTextColor(INK); typeface = Fonts.bold })
        val sub = listOf(row.detail, roomLabel(row.room, act.getString(term(R.string.room_format))),
            if (row.every > 1) act.getString(R.string.repeat_every, row.every) else "").filter { s -> s.isNotEmpty() }.joinToString(" · ")
        if (sub.isNotEmpty()) tx.addView(TextView(act).apply { text = sub; textSize = 13f; setTextColor(MUT) })
        card.addView(tx, lp(0, -2, wt = 1f))
        card.addView(TextView(act).apply {
            text = "${fmtTime(row.start)}\n${fmtTime(row.end)}"; textSize = 13f; setTextColor(MUT); gravity = Gravity.END
        })
        return card
    }

    fun showUndo(msg: String, snapshot: List<Item>) {
        undoItems = snapshot
        undoBar.text = act.getString(R.string.undo_bar, msg)
        undoBar.visibility = View.VISIBLE
        ui.removeCallbacksAndMessages(null)
        ui.postDelayed({ undoBar.visibility = View.GONE; undoItems = null }, 7000)
    }
}
