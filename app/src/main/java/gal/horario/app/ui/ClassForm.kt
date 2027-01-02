package gal.horario.app

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

/** Campos do editor de materias. `group` son as sesións que xa ten (baleiro se é nova). */
class ClassForm(app: MainActivity, private val old: Item?, private val group: List<Item>) : AppUi(app) {
    private val slots = items.map { it.start to it.end }.distinct().sortedBy { it.first }
    private val name = field(term(R.string.subject), old?.name)
    private val detail = field(term(R.string.details_hint), old?.detail)
    private val type = TypeSelector(app, old?.other ?: false)
    private val colors = SubjectColorPicker(app)
    private val repeat = RepeatPicker(app, old?.every ?: 1, old?.anchor ?: 0)
    private val sessions = initialSessions()
    private val list = SessionList(app, sessions, activeSession())
    val view = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(6), dp(20), 0) }

    init {
        old?.let { colors.select(it.name) }
        addUsedSubjects()
        addDetails()
        addSessions()
        list.render()
        applyFont(view)
    }

    val subject get() = clean(name)

    /** Mensaxe de erro se falta algo; null se se pode gardar. */
    fun error(): String? {
        val bad = sessions.firstOrNull { it.en <= it.st }
        return when {
            subject.isEmpty() -> act.getString(term(R.string.need_name))
            bad != null -> act.getString(R.string.bad_times, act.resources.getStringArray(R.array.days_long)[bad.day])
            else -> null
        }
    }

    /** As sesións resultantes, cada unha coa que substitúe (null se é nova). */
    fun result(): List<Pair<Item?, Item>> = sessions.map { s ->
        s.origin to Item(s.day, s.st, s.en, subject, clean(detail), s.room.trim().replace(";", ","), type.other,
            every = repeat.every, anchor = repeat.anchor)
    }

    fun saveColor() = colors.save(subject)

    private fun clean(field: EditText) = field.text.toString().trim().replace(";", ",")

    private fun field(hint: Int, value: String?) = EditText(act).apply {
        this.hint = act.getString(hint); setTextColor(INK); setHintTextColor(MUT); setSingleLine(); setText(value ?: "")
    }

    private fun initialSessions(): MutableList<Sess> {
        if (old == null) {
            val slot = slots.firstOrNull()
            return mutableListOf(Sess(day, slot?.first ?: 480, slot?.second ?: 530))
        }
        return group.sortedWith(compareBy({ it.day }, { it.start })).map { Sess(it.day, it.start, it.end, it.room, it) }.toMutableList()
    }

    private fun activeSession() =
        if (old == null) 0 else sessions.indexOfFirst { it.day == old.day && it.st == old.start }.coerceAtLeast(0)

    private fun heading(title: Int, top: Int = 12) {
        view.addView(TextView(act).apply { text = act.getString(title); textSize = 12f; setTextColor(MUT) }, lp(-1, -2, t = top, b = 4))
    }

    private fun chip(title: String, color: Int, tap: () -> Unit) = TextView(act).apply {
        text = title; textSize = 13f; setTextColor(Colors.textOn(color)); typeface = Fonts.bold
        background = round(color, 12); setPadding(dp(12), dp(7), dp(12), dp(7)); setOnClickListener { tap() }
    }

    private fun scrollRow(chips: List<View>) = HorizontalScrollView(act).apply {
        isHorizontalScrollBarEnabled = false
        addView(LinearLayout(act).apply { chips.forEach { addView(it, lp(-2, -2, r = 6)) } })
    }

    private fun addUsedSubjects() {
        val used = items.map { it.name to it.detail }.distinct().sortedBy { it.first.lowercase() }
        if (used.isEmpty()) return
        heading(term(R.string.used_subjects), 0)
        view.addView(scrollRow(used.map { (n, d) ->
            chip(if (d.isEmpty()) n else "$n · $d", Colors.color(n)) {
                name.setText(n); detail.setText(d); name.setSelection(n.length)
                type.other = items.firstOrNull { it.name == n && it.detail == d }?.other ?: false
                colors.select(n)
            }
        }))
    }

    private fun addDetails() {
        heading(term(R.string.subject))
        view.addView(name); view.addView(detail)
        heading(term(R.string.subject_type))
        view.addView(type.view)
        heading(term(R.string.subject_color))
        view.addView(colors.view)
        view.addView(repeat.view, lp(-1, -2, t = 8))
    }

    private fun addSessions() {
        heading(term(R.string.sessions_label))
        view.addView(list.view)
        view.addView(TextView(act).apply {
            text = act.getString(R.string.add_session); textSize = 14f; setTextColor(INK); gravity = Gravity.CENTER; typeface = Fonts.bold
            background = round(CARD, 12); setPadding(0, dp(10), 0, dp(10))
            setOnClickListener { list.add() }
        })
        if (slots.isEmpty()) return
        heading(R.string.used_slots)
        view.addView(scrollRow(slots.map { (from, to) ->
            chip("${fmtTime(from)}–${fmtTime(to)}", Color.parseColor("#C9CEE8")) { list.applySlot(from, to) }
        }))
    }
}
